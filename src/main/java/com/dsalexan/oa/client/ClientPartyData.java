package com.dsalexan.oa.client;

import com.dsalexan.oa.modules.party.PartyEffect;
import com.dsalexan.oa.modules.party.PartyEffectType;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages client-side party data including party membership, effects, and notifications.
 * This class handles all party-related data that needs to be synchronized from the server.
 */
public class ClientPartyData {
    public record XPNotification(int amount, long timestamp) {}

    private static UUID leaderUUID;
    private static Map<UUID, String> members = new HashMap<>(); // memberUUID -> memberName

    private static Map<UUID, List<XPNotification>> xpNotifications = new HashMap<>(); // sourceUUID -> List<XPNotification>

    private static final int XP_NOTIFICATION_EXPIRATION_TIME = 3000; // 3 seconds

    private static Map<PartyEffectType, PartyEffect> incomingPartyEffects = new HashMap<>(); // type -> effect data (effects player is receiving)
    private static Map<UUID, List<PartyEffectType>> outgoingPartyEffects = new HashMap<>(); // targetUUID -> List<PartyEffectType> (effects player is providing to others)

    // #region Party Membership Management

    /**
     * Checks if the player is currently in a party.
     * @return true if the player is in a party, false otherwise
     */
    public static boolean isInAParty() {
        return leaderUUID != null;
    }

    /**
     * Checks if a player is the leader of the party.
     * @param memberUUID The UUID of the player to check
     * @return true if the player is the leader of the party, false otherwise
     */
    public static boolean isLeader(UUID memberUUID) {
        return leaderUUID != null && leaderUUID.equals(memberUUID);
    }

    /**
     * Checks if a player is a member of the party.
     * @param memberUUID The UUID of the player to check
     * @return true if the player is a member of the party, false otherwise
     */
    public static boolean isMember(UUID memberUUID) {
        return members.containsKey(memberUUID);
    }

    /**
     * Gets the UUID of the party leader.
     * @return The UUID of the party leader
     */
    public static UUID getLeaderUUID() {
        return leaderUUID;
    }

    /**
     * Gets the members of the party.
     * @return A map of member UUIDs to their names
     */
    public static Map<UUID, String> getMembers() {
        return new HashMap<>(members);  // Return a copy to prevent external modification
    }

    /**
     * Gets the name of a member of the party.
     * @param memberUUID The UUID of the member to get the name of
     * @return The name of the member, or null if not found
     */
    public static String getMemberName(UUID memberUUID) {
        return members.get(memberUUID);
    }

    /**
     * Gets all member UUIDs in the party.
     * @return A set of member UUIDs
     */
    public static java.util.Set<UUID> getMemberUUIDs() {
        return new java.util.HashSet<>(members.keySet());
    }

    /**
     * Sets the party data on the client.
     * @param leaderUUID The UUID of the party leader
     * @param members A map of member UUIDs to their names
     */
    public static void setParty(UUID leaderUUID, Map<UUID, String> members) {
        ClientPartyData.leaderUUID = leaderUUID;
        ClientPartyData.members.clear();
        ClientPartyData.members.putAll(members);  // Copy data, don't reassign reference
    }

    /**
     * Clears the party data on the client.
     */
    public static void clearParty() {
        leaderUUID = null;
        members.clear();
        clearIncomingPartyEffects();
        clearOutgoingPartyEffects();
    }

    // #endregion

    // #region Incoming Party Effects Management

    /**
     * Checks if the player has a specific incoming party effect.
     * @param type The type of effect to check
     * @return true if the effect is active, false otherwise
     */
    public static boolean hasIncomingPartyEffect(PartyEffectType type) {
        return incomingPartyEffects.containsKey(type);
    }

    /**
     * Gets the source player for a specific incoming party effect.
     * @param type The type of effect
     * @return The UUID of the source player, or null if effect not found
     */
    public static UUID getIncomingPartyEffectSource(PartyEffectType type) {
        PartyEffect effect = incomingPartyEffects.get(type);
        return effect != null && !effect.sourceUUIDs().isEmpty() ? effect.sourceUUIDs().get(0) : null;
    }

    /**
     * Gets all source players for a specific incoming party effect.
     * @param type The type of effect
     * @return The list of source player UUIDs, or empty list if effect not found
     */
    public static List<UUID> getIncomingPartyEffectSources(PartyEffectType type) {
        PartyEffect effect = incomingPartyEffects.get(type);
        return effect != null ? effect.sourceUUIDs() : new ArrayList<>();
    }

    /**
     * Gets all active incoming party effects.
     * @return A set of all active effect types
     */
    public static Set<PartyEffectType> getIncomingPartyEffects() {
        return new HashSet<>(incomingPartyEffects.keySet());
    }

    /**
     * Gets all active incoming party effects for a specific source player.
     * @param sourceUUID The UUID of the player to check
     * @return A set of all active effect types from that source
     */
    public static Set<PartyEffectType> getIncomingPartyEffects(UUID sourceUUID) {
        return incomingPartyEffects.entrySet().stream()
            .filter(entry -> entry.getValue().sourceUUIDs().contains(sourceUUID))
            .map(Map.Entry::getKey)
            .collect(Collectors.toSet());
    }

    /**
     * Sets an incoming party effect for the player (effect the player is receiving).
     * @param type The type of effect
     * @param sourcePlayer The UUID of the party member providing the effect
     */
    public static void setIncomingPartyEffect(PartyEffectType type, UUID sourcePlayer) {
        // Damage absorption is persistent, other effects might be temporary
        if (type == PartyEffectType.DAMAGE_ABSORPTION) {
            incomingPartyEffects.put(type, PartyEffect.createPersistent(type, sourcePlayer));
        } else {
            // Default to temporary for future effects
            incomingPartyEffects.put(type, PartyEffect.createTemporary(type, sourcePlayer));
        }
    }

    /**
     * Sets a stackable incoming party effect for the player (effect the player is receiving).
     * @param type The type of effect
     * @param sourcePlayers The UUIDs of party members providing the effect
     */
    public static void setStackableIncomingPartyEffect(PartyEffectType type, List<UUID> sourcePlayers) {
        // Damage absorption is persistent and stackable
        if (type == PartyEffectType.DAMAGE_ABSORPTION) {
            incomingPartyEffects.put(type, PartyEffect.createPersistentStackable(type, sourcePlayers));
        } else {
            // Default to temporary for future effects
            incomingPartyEffects.put(type, PartyEffect.createTemporaryStackable(type, sourcePlayers));
        }
    }

    /**
     * Removes an incoming party effect from the player.
     * @param type The type of effect to remove
     */
    public static void removeIncomingPartyEffect(PartyEffectType type) {
        incomingPartyEffects.remove(type);
    }

    /**
     * Clears all incoming party effects.
     */
    public static void clearIncomingPartyEffects() {
        incomingPartyEffects.clear();
    }



    // #endregion

    // #region Outgoing Party Effects Management

    /**
     * Gets all outgoing party effects that the viewer is providing to the target player.
     * This is used for nameplate rendering to show which effects the viewer is giving to others.
     * @param viewerUUID The UUID of the player viewing the nameplate
     * @param targetUUID The UUID of the player being viewed
     * @return A set of effect types the viewer is providing to the target
     */
    public static Set<PartyEffectType> getOutgoingPartyEffects(UUID viewerUUID, UUID targetUUID) {
        List<PartyEffectType> effects = outgoingPartyEffects.get(targetUUID);
        return effects != null ? new HashSet<>(effects) : new HashSet<>();
    }

    /**
     * Sets the outgoing party effects that the viewer is providing to other players.
     * This is called by the server via network packet.
     * @param outgoingPartyEffects Map of target UUID to list of effect types being provided
     */
    public static void setOutgoingPartyEffects(Map<UUID, List<PartyEffectType>> outgoingPartyEffects) {
        ClientPartyData.outgoingPartyEffects.clear();
        ClientPartyData.outgoingPartyEffects.putAll(outgoingPartyEffects);
    }

    /**
     * Clears the outgoing party effects data.
     */
    public static void clearOutgoingPartyEffects() {
        outgoingPartyEffects.clear();
    }

    // #endregion

    // #region XP Notifications Management

    /**
     * Gets the most recent XP notification from the client.
     * @param sourceUUID The UUID of the member from which the XP originated
     * @return The most recent XP notification, or null if not found
     */
    public static XPNotification getXPNotification(UUID sourceUUID) {
        List<XPNotification> notifications = xpNotifications.get(sourceUUID);
        if (notifications == null || notifications.isEmpty()) return null;

        // Get the most recent notification
        XPNotification notification = notifications.get(notifications.size() - 1);
        
        long age = System.currentTimeMillis() - notification.timestamp();
        if (age > XP_NOTIFICATION_EXPIRATION_TIME) {
            xpNotifications.remove(sourceUUID);

            return null;
        }

        return notification;  // Records are immutable, so safe to return directly
    }

    /**
     * Gets all XP notifications for a specific player.
     * @param sourceUUID The UUID of the member from which the XP originated
     * @return A list of XP notifications, or empty list if none found
     */
    public static List<XPNotification> getAllXPNotifications(UUID sourceUUID) {
        List<XPNotification> notifications = xpNotifications.get(sourceUUID);
        if (notifications == null) return new ArrayList<>();
        
        // Filter out expired notifications
        long currentTime = System.currentTimeMillis();
        return notifications.stream()
            .filter(notification -> currentTime - notification.timestamp() <= XP_NOTIFICATION_EXPIRATION_TIME)
            .toList();
    }

    /**
     * Gets the total XP amount from all notifications for a specific player.
     * @param sourceUUID The UUID of the member from which the XP originated
     * @return The total XP amount, or 0 if no valid notifications
     */
    public static int getTotalXPFromPlayer(UUID sourceUUID) {
        return getAllXPNotifications(sourceUUID).stream()
            .mapToInt(XPNotification::amount)
            .sum();
    }

    /**
     * Adds XP notification to the client.
     * @param sourceUUID The UUID of the member from which the XP originated
     * @param amount The amount of XP
     */
    public static void addXPNotification(UUID sourceUUID, int amount) {
        xpNotifications.computeIfAbsent(sourceUUID, k -> new ArrayList<>()).add(new XPNotification(amount, System.currentTimeMillis()));
    }

    /**
     * Cleans up expired XP notifications.
     * Call this periodically to prevent memory leaks.
     */
    public static void cleanupExpiredNotifications() {
        long currentTime = System.currentTimeMillis();
        xpNotifications.entrySet().removeIf(entry -> {
            List<XPNotification> notifications = entry.getValue();
            notifications.removeIf(notification -> currentTime - notification.timestamp() > XP_NOTIFICATION_EXPIRATION_TIME);
            return notifications.isEmpty();
        });
    }

    // #endregion
}
