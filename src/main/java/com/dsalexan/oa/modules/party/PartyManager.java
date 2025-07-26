package com.dsalexan.oa.modules.party;

import com.dsalexan.oa.OA;
import com.dsalexan.oa.events.PartyMembershipChangedEvent;
import com.dsalexan.oa.network.NetworkHandler;
import com.dsalexan.oa.network.party.S2CPartySyncPacket;
import com.dsalexan.oa.utils.DistanceUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.server.ServerLifecycleHooks;

/**
 * Manages all parties in the game.
 * This class provides static methods for creating, managing, and querying parties.
 * It maintains a mapping between players and their associated parties.
 */
public class PartyManager {
    /** Maps party leader UUIDs to their associated parties (this is the one true source of truth for parties) */
    private static final Map<UUID, Party> partiesByLeader = new HashMap<>();

    /** Maps player UUIDs to their associated parties (lazy cache) */
    private static Map<UUID, Party> playerToParty = null;

    /** Maps player UUIDs to their associated party invites */
    private static final Map<UUID, PartyInvite> pendingInvites = new HashMap<>();

    /** Counter for tracking the number of ticks since the last party invite check */
    private static int tickCounter = 0;
    private static final int TICK_INTERVAL = 20; // ~1 second, interval in ticks for checking expired invites

    // #region Cache Management

    /*
     * Cache Flow:
     * 1. Cache starts as null
     * 2. Any read operation (isInParty, getParty) calls buildCache() if needed
     * 3. Any write operation (addToCache, removeFromCache) calls buildCache() if needed
     * 4. Cache is invalidated only when source of truth changes externally (loadFromStorage)
     * 5. This ensures cache is always consistent and available when needed
     */

    /**
     * Builds the cache if it doesn't exist.
     * This ensures the cache is always available for read/write operations.
     */
    private static void buildCache() {
        if (playerToParty != null) return;

        playerToParty = new HashMap<>();
        for (Party party : partiesByLeader.values())  // Source of truth
            for (UUID member : party.getMembers()) 
                playerToParty.put(member, party);     // Cache
        
        OA.LOGGER.debug("[" + OA.MOD_ID + "] Built cache with " + playerToParty.size() + " entries from " + partiesByLeader.size() + " parties");
    }

    /**
     * Invalidates the cache, forcing a rebuild on next access.
     * Should only be called when the source of truth changes externally
     * (e.g., loading from storage) or when cache consistency is in doubt.
     */
    private static void invalidateCache() { playerToParty = null; }
    
    /**
     * Emergency cache invalidation for debugging or recovery.
     * Use this if you suspect cache inconsistency.
     */
    public static void forceCacheRebuild() { invalidateCache(); }
    
    /**
     * Validates cache consistency with the source of truth.
     * Returns true if cache is consistent, false otherwise.
     * For debugging purposes only.
     */
    public static boolean validateCacheConsistency() {
        if (playerToParty == null) return true; // Cache not built yet
        
        // Check that every cached entry exists in source of truth
        for (Map.Entry<UUID, Party> entry : playerToParty.entrySet()) {
            UUID playerUUID = entry.getKey();
            Party cachedParty = entry.getValue();
            
            // Check if this party still exists in source of truth
            if (!partiesByLeader.containsValue(cachedParty)) return false;
            
            // Check if this player is still a member of this party
            if (!cachedParty.getMembers().contains(playerUUID)) return false;
        }
        
        // Check that every member in source of truth is cached
        for (Party party : partiesByLeader.values()) {
            for (UUID member : party.getMembers()) {
                if (!playerToParty.containsKey(member) || playerToParty.get(member) != party) {
                    return false;
                }
            }
        }
        
        return true;
    }
    
    private static void addToCache(UUID playerUUID, Party party) {
        buildCache(); // Ensure cache exists
        playerToParty.put(playerUUID, party);  // Cache
    }
    
    private static void removeFromCache(UUID playerUUID) {
        buildCache(); // Ensure cache exists
        playerToParty.remove(playerUUID);      // Cache
    }
    
    private static void updateCacheForParty(Party party) {
        buildCache(); // Ensure cache exists
        
        // Remove old entries for this party
        playerToParty.entrySet().removeIf(entry -> entry.getValue() == party);  // Cache
        
        // Add new entries
        for (UUID member : party.getMembers()) 
            playerToParty.put(member, party);  // Cache
    }

    // #endregion

    /**
     * Fires a PartyMembershipChangedEvent for the given affected players.
     * @param affectedPlayerUUIDs List of player UUIDs whose party membership changed
     */
    private static void firePartyMembershipChangedEvent(List<UUID> affectedPlayerUUIDs) {
        PartyMembershipChangedEvent event = new PartyMembershipChangedEvent(affectedPlayerUUIDs);
        MinecraftForge.EVENT_BUS.post(event);
    }

    // #region Accessors

    /**
     * Checks if a player is currently in a party.
     * 
     * @param player The UUID of the player to check
     * @return true if the player is in a party, false otherwise
     */
    public static boolean isInAParty(UUID player) {
        buildCache();

        return playerToParty.containsKey(player);
    }

    /**
     * Gets the party that a player belongs to.
     * 
     * @param player The UUID of the player to find the party for
     * @return The party the player belongs to, or null if the player is not in a party
     */
    public static Party getParty(UUID player) {
        buildCache();

        Party party = playerToParty.get(player);
        if (party == null) {
            OA.LOGGER.debug("[" + OA.MOD_ID + "] No party found for player " + player + ". Cache size: " + playerToParty.size());
        }
        return party;
    }

    /**
     * Gets all parties.
     * 
     * @return All parties
     */
    public static Collection<Party> getAllParties() {
        return partiesByLeader.values();
    }
    
    /**
     * Gets map of parties by leader UUID
     * @return Map of parties by leader UUID
     */
    public static Map<UUID, Party> getPartyMap() {
        return partiesByLeader;
    }

    // #endregion
    
    // #region Party Management

    /**
     * Creates a new party with the specified player as the leader.
     * A player can only be the leader of one party at a time.
     * 
     * @param leader The UUID of the player who will be the party leader
     * @return true if the party was successfully created, false if the player is already in a party
     */
    public static boolean createParty(UUID leader) {
        if (isInAParty(leader)) return false;

        Party party = new Party(leader);
        partiesByLeader.put(leader, party);  // Source of truth
        addToCache(leader, party);           // Cache
        syncPartyToAllMembers(party);        // Client sync
        handlePartyDataChanged();            // Storage

        // Fire event for the new party leader
        firePartyMembershipChangedEvent(List.of(leader));

        return true;
    }

    /**
     * Adds a player to an existing party.
     * A player can only be a member of one party at a time.
     * 
     * @param player The UUID of the player to add to the party
     * @param leader The UUID of the party leader
     * @return true if the player was successfully added to the party, false if the party doesn't exist or the player is already in a party
     */
    public static boolean addPlayerToParty(UUID playerUUID, UUID leaderUUID) {
        Party party = getParty(leaderUUID); // Cache
        if (party == null || isInAParty(playerUUID)) return false;

        party.addMember(playerUUID);         // Update party object
        addToCache(playerUUID, party);       // Cache
        syncPartyToAllMembers(party);        // Client sync
        handlePartyDataChanged();            // Storage

        // Send notifications using the message manager
        PartyMessageManager.sendPlayerJoinedPartyMessage(party, playerUUID);
        PartyMessageManager.sendJoinedPartyMessage(playerUUID, leaderUUID);

        // Fire event for all affected players (new member + existing members)
        List<UUID> affectedPlayers = new ArrayList<>(party.getMembers());
        firePartyMembershipChangedEvent(affectedPlayers);

        return true;
    }

    /**
     * Removes a player from their current party.
     * If the player is the party leader, the party will be disbanded.
     * If the party becomes empty after removal, it will be disbanded.
     * 
     * @param player The UUID of the player to remove from their party
     */
    public static void leaveParty(UUID player) {
        Party party = getParty(player); // Cache
        if (party == null) return;

        // Collect affected players before removing
        List<UUID> affectedPlayers = new ArrayList<>(party.getMembers());

        party.removeMember(player);          // Update party object
        removeFromCache(player);             // Cache
        clearPartyOnClient(player);          // Client sync
        handlePartyDataChanged();            // Storage

        if (party.getLeader().equals(player) || party.isEmpty()) {
            disbandParty(party);
        } else {
            // Send notifications using the message manager
            PartyMessageManager.sendPlayerLeftPartyMessage(party, player);
            PartyMessageManager.sendLeftPartyMessage(player, party.getLeader());
            
            // Fire event for remaining members
            firePartyMembershipChangedEvent(affectedPlayers);
        }
    }

    /**
     * Disbands a party by removing all members from the party mapping.
     * This method is called when a party leader leaves or when a party becomes empty.
     * 
     * @param party The party to disband
     */
    public static void disbandParty(Party party) {
        // Collect affected players before disbanding
        List<UUID> affectedPlayers = new ArrayList<>(party.getMembers());
        
        // Send notification using the message manager
        PartyMessageManager.sendPartyDisbandedMessage(party);

        partiesByLeader.remove(party.getLeader());  // Source of truth
        for (UUID member : party.getMembers()) {
            removeFromCache(member);                // Cache
            clearPartyOnClient(member);             // Client sync
        }
        handlePartyDataChanged();                   // Storage

        // Fire event for all disbanded members
        firePartyMembershipChangedEvent(affectedPlayers);
    }

    // #endregion

    // #region Party Invite Management

    /**
     * Sends a party invite to a player.
     * 
     * @param from The UUID of the player sending the invite
     * @param to The UUID of the player receiving the invite
     * @return true if the invite was sent successfully, false if the sender is not in a party or is trying to invite themselves
     */
    public static boolean sendInvite(UUID from, UUID to) {
        if (!isInAParty(from) || from.equals(to)) return false;  // Consistent with our pattern
        pendingInvites.put(to, new PartyInvite(from, to));
        return true;
    }

    /**
     * Gets the first pending invite for a player.
     * 
     * @param player The UUID of the player to check for invites
     * @return The first pending invite, or null if no invite exists or it has expired
     */
    public static PartyInvite getFirstPendingInvite(UUID player) {
        return pendingInvites.values().stream()
                .filter(inv -> inv.target.equals(player) && !inv.isExpired())
                .findFirst()
                .orElse(null);
        }

    /**
     * Gets a pending invite for a specific player from a specific sender.
     * 
     * @param to The UUID of the player receiving the invite
     * @param from The UUID of the player sending the invite
     * @return The pending invite, or null if no invite exists or it has expired
     */
    public static PartyInvite getPendingInvite(UUID to, UUID from) {
        return pendingInvites.values().stream()
                .filter(inv -> inv.target.equals(to) && inv.sender.equals(from) && !inv.isExpired())
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Accepts a party invite from a player.
     * Only works if there is exactly one pending invitation.
     * 
     * @param player The UUID of the player accepting the invite
     * @return true if the invite was accepted successfully, false if there are multiple invites, no invites, or the invite is expired
     */
    public static boolean acceptInvite(UUID player) {        
        // Check if there are multiple pending invites
        long validInviteCount = getPendingInviteCount(player);        
        if (validInviteCount > 1) return false; // Multiple invites exist, require specific player selection

        PartyInvite invite = getFirstPendingInvite(player);
    
        boolean success = addPlayerToParty(player, invite.sender);
        pendingInvites.remove(player);
        return success;
    }

    /**
     * Accepts a party invite from a specific player.
     * 
     * @param player The UUID of the player accepting the invite
     * @param fromPlayer The UUID of the player who sent the invite
     * @return true if the invite was accepted successfully, false if the invite is expired or doesn't exist
     */
    public static boolean acceptInviteFromPlayer(UUID player, UUID fromPlayer) {
        PartyInvite invite = getPendingInvite(player, fromPlayer);
        if (invite == null) return false;
    
        boolean success = addPlayerToParty(player, invite.sender);
        pendingInvites.remove(player);
        return success;
    }

    /**
     * Gets the count of valid pending invites for a player.
     * 
     * @param player The UUID of the player to check for invites
     * @return The number of valid pending invites
     */
    public static long getPendingInviteCount(UUID player) {
        return pendingInvites.values().stream()
                .filter(inv -> inv.target.equals(player) && !inv.isExpired())
                .count();
    }

    /**
     * Checks for expired party invites and sends a message to the target player.
     */
    public static void syncExpiredPendingInvites(MinecraftServer server) { 
        if (tickCounter++ < TICK_INTERVAL) return; // ~1 second
        
        tickCounter = 0;

        Iterator<Map.Entry<UUID, PartyInvite>> iterator = pendingInvites.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, PartyInvite> entry = iterator.next();
            PartyInvite invite = entry.getValue();

            if (invite.isExpired()) {
                ServerPlayer target = server.getPlayerList().getPlayer(invite.target);
                if (target != null) PartyMessageManager.sendInviteExpiredMessage(invite.target, invite.sender);
                iterator.remove(); // Remove the expired invite regardless of online status
            }
        }
    }

    // #endregion

    // #region Distance Utils

    /**
     * Gets all party members within a specified distance of a player.
     * 
     * @param player The player to check around
     * @param party The party to check
     * @param maxDistance The maximum distance in blocks
     * @return A set of player UUIDs within the specified distance (including the player themselves)
     */
    public static Set<UUID> getMembersWithinDistance(Player player, Party party, int maxDistance) {
        if (player == null || party == null) return Set.of();

        Set<UUID> nearbyMembers = new java.util.HashSet<>();
        Set<UUID> members = party.getMembers();
        
        for (UUID memberUUID : members) {
            if (memberUUID.equals(player.getUUID())) {  // Always include the player themselves
                nearbyMembers.add(memberUUID); // Always include the player themselves
                continue;
            }

            Player other = player.level().getPlayerByUUID(memberUUID);
            if (other != null && DistanceUtils.getDistanceBetweenPlayers(player, other) <= maxDistance) nearbyMembers.add(memberUUID);
        }
        
        return nearbyMembers;
    }

    // #endregion

    // #region Persistence

    /**
     * Load parties from disk
     * @param stored Parties to load
     */
    public static void loadFromStorage(Map<UUID, Party> stored) {
        partiesByLeader.clear();
        partiesByLeader.putAll(stored);  // Source of truth
        invalidateCache();               // Cache (force rebuild)
        
        OA.LOGGER.info("[" + OA.MOD_ID + "] PartyManager loaded " + stored.size() + " parties from storage");
        OA.LOGGER.info("[" + OA.MOD_ID + "] Parties by leader: " + partiesByLeader.keySet());
    }
    
    /**
     * Get parties for storage
     * @return Parties for storage (leader UUID -> party)
     */
    public static Map<UUID, Party> getPartiesForStorage() {
        return partiesByLeader;
    }

    /**
     * Handle party data changed
     */
    public static void handlePartyDataChanged() {
        PartyStorage.getInstance().markDirty();  // Storage
    }

    // #endregion   

    // #region Client Sync

    /**
     * Syncs the party data to all members of the party.
     * @param party The party to sync
     */
    public static void syncPartyToAllMembers(Party party) {
        Map<UUID, String> memberData = new HashMap<>();
    
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        // Include all party members (online and offline) for complete client data
        for (UUID uuid : party.getMembers()) {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player != null) {
                memberData.put(uuid, player.getName().getString());
            } else {
                // For offline players, use cached name or fallback
                String cachedName = com.dsalexan.oa.PlayerNameCache.fromUUID(uuid);
                memberData.put(uuid, cachedName != null ? cachedName : "(Offline)");
            }
        }
    
        // Send to all online party members
        for (UUID uuid : party.getMembers()) {
            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            if (player != null) 
                NetworkHandler.CHANNEL.send(
                    PacketDistributor.PLAYER.with(() -> player),
                    new S2CPartySyncPacket(party.getLeader(), memberData)
                );
        }
    }

    /**
     * Syncs party data to a specific player.
     * @param playerUUID The UUID of the player to sync party data to
     */
    public static void syncPartyToPlayer(UUID playerUUID) {
        Party party = getParty(playerUUID);
        if (party == null) return;
        
        syncPartyToAllMembers(party);  // This will include the specific player
    }

    /**
     * Clears the party data on the client.
     * @param playerUUID The UUID of the player to clear the party data for
     */
    public static void clearPartyOnClient(UUID playerUUID) {
        ServerPlayer player = ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayer(playerUUID);
        if (player == null) return;

        NetworkHandler.CHANNEL.send(
            PacketDistributor.PLAYER.with(() -> player),
            new S2CPartySyncPacket(null, Collections.emptyMap())
        );
    }

    // #endregion
}
