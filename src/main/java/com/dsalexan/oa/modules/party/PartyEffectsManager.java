package com.dsalexan.oa.modules.party;

import com.dsalexan.oa.AttributeRegistry;
import com.dsalexan.oa.config.CommonConfig;
import com.dsalexan.oa.network.NetworkHandler;
import com.dsalexan.oa.network.party.S2CPartyEffectsStatusPacket;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Manages party effects for all players.
 * Handles calculation, updates, and synchronization of party effects.
 */
public class PartyEffectsManager {
    private static int updateCounter = 0;
    private static final int UPDATE_INTERVAL = 20; // Update every second (20 ticks)

    // #region Effect Calculation

    /**
     * Calculates incoming party effects for a player.
     * @param player The player to calculate effects for
     * @return Map of effect types to source player UUIDs
     */
    private static Map<PartyEffectType, List<UUID>> calculateIncomingPartyEffects(ServerPlayer player) {
        Map<PartyEffectType, List<UUID>> incomingPartyEffects = new HashMap<>();

        // Check for damage absorption effect (persistent - only active when protectors are nearby)
        if (CommonConfig.damageAbsorptionInPartyEnabled && PartyManager.isInAParty(player.getUUID())) {
            List<ServerPlayer> validProtectors = findPartyMembersInRange(player, CommonConfig.damageAbsorptionRange, protector -> {
                return protector.getAttributeValue(AttributeRegistry.DAMAGE_ABSORPTION.get()) > 0;
            });

            if (!validProtectors.isEmpty()) {
                // For stackable effects, we track all valid protectors
                List<UUID> protectorUUIDs = validProtectors.stream().map(ServerPlayer::getUUID).toList();
                incomingPartyEffects.put(PartyEffectType.DAMAGE_ABSORPTION, protectorUUIDs);
            }
            // Note: If no valid protectors found, damage absorption effect is NOT added to incomingPartyEffects
            // This means it will be removed from the client when the packet is sent
        }

        // Future effects can be added here:
        // if (CommonConfig.healingAuraEnabled && PartyManager.isInAParty(player.getUUID())) {
        //     List<ServerPlayer> healers = findPartyMembersInRange(player, CommonConfig.healingAuraRange, healer -> {
        //         return healer.getAttributeValue(AttributeRegistry.HEALING_AURA.get()) > 0;
        //     });
        //     if (!healers.isEmpty()) {
        //         incomingPartyEffects.put(PartyEffectType.HEALING_AURA, healers.get(0).getUUID());
        //     }
        // }
        //
        // if (CommonConfig.shieldProjectionEnabled && PartyManager.isInAParty(player.getUUID())) {
        //     List<ServerPlayer> shielders = findPartyMembersInRange(player, CommonConfig.shieldProjectionRange, shielder -> {
        //         return shielder.getAttributeValue(AttributeRegistry.SHIELD_PROJECTION.get()) > 0;
        //     });
        //     if (!shielders.isEmpty()) {
        //         incomingPartyEffects.put(PartyEffectType.SHIELD_PROJECTION, shielders.get(0).getUUID());
        //     }
        // }

        return incomingPartyEffects;
    }

    /**
     * Calculates outgoing party effects that a player is providing to others.
     * @param provider The player providing effects
     * @return Map of target UUID to list of effect types being provided
     */
    private static Map<UUID, List<PartyEffectType>> calculateOutgoingPartyEffects(ServerPlayer provider) {
        Map<UUID, List<PartyEffectType>> outgoingPartyEffects = new HashMap<>();
        
        if (!PartyManager.isInAParty(provider.getUUID())) return outgoingPartyEffects;
        
        // TODO: Dont calculate effects twice, calculate once and properly handle as incoming/outgoing
        // Check if provider has damage absorption attribute
        if (provider.getAttributeValue(AttributeRegistry.DAMAGE_ABSORPTION.get()) > 0) {
            // Find all party members within range that this player is protecting
            List<ServerPlayer> protectedPlayers = findPartyMembersInRange(provider, CommonConfig.damageAbsorptionRange, target -> {
                // Target must be different from provider
                return target != provider;
            });
            
            // Add damage absorption effect for each protected player
            for (ServerPlayer protectedPlayer : protectedPlayers) {
                outgoingPartyEffects.computeIfAbsent(protectedPlayer.getUUID(), k -> new ArrayList<>())
                    .add(PartyEffectType.DAMAGE_ABSORPTION);
            }
        }
        
        return outgoingPartyEffects;
    }

    /**
     * Converts the Map<UUID, List<PartyEffectType>> to Map<PartyEffectType, List<UUID>> for outgoing effects.
     * This is necessary because the S2CPartyEffectsStatusPacket expects a different structure.
     * @param outgoingPartyEffects The input map
     * @return The converted map
     */
    private static Map<PartyEffectType, List<UUID>> convertToOutgoingFormat(Map<UUID, List<PartyEffectType>> outgoingPartyEffects) {
        Map<PartyEffectType, List<UUID>> outgoingEffects = new HashMap<>();
        for (Map.Entry<UUID, List<PartyEffectType>> entry : outgoingPartyEffects.entrySet()) {
            UUID targetUUID = entry.getKey();
            List<PartyEffectType> effectTypes = entry.getValue();
            for (PartyEffectType effectType : effectTypes) {
                outgoingEffects.computeIfAbsent(effectType, k -> new ArrayList<>())
                    .add(targetUUID);
            }
        }
        return outgoingEffects;
    }

    // #endregion

    // #region Party Member Finding

    /**
     * Generic function to find party members within a specified range that match a predicate.
     * @param target The player to search around
     * @param range The search range (will be used to inflate the bounding box)
     * @param additionalPredicate Additional conditions the party member must meet
     * @return List of valid party members
     */
    public static List<ServerPlayer> findPartyMembersInRange(ServerPlayer target, double range, java.util.function.Predicate<ServerPlayer> additionalPredicate) {
        return target.level().getEntitiesOfClass(ServerPlayer.class,
                target.getBoundingBox().inflate(range),
                protector -> {
                    // Must be a different player
                    if (protector == target) return false;
                    
                    // Must be in the same party
                    if (!PartyManager.isInAParty(protector.getUUID())) return false;
                    
                    // Check if they're in the same party
                    if (PartyManager.getParty(target.getUUID()) != PartyManager.getParty(protector.getUUID())) return false;
                    
                    // Apply the additional predicate
                    return additionalPredicate.test(protector);
                });
    }

    /**
     * Finds the closest party member within a specified range that matches a predicate.
     * @param target The player to search around
     * @param range The search range (will be used to inflate the bounding box)
     * @param additionalPredicate Additional conditions the party member must meet
     * @return The closest valid party member, or null if none found
     */
    public static ServerPlayer findClosestPartyMemberInRange(ServerPlayer target, double range, java.util.function.Predicate<ServerPlayer> additionalPredicate) {
        List<ServerPlayer> validMembers = findPartyMembersInRange(target, range, additionalPredicate);
        
        if (validMembers.isEmpty()) return null;
        
        // Find the closest one
        return validMembers.stream()
                .min((a, b) -> {
                    double distanceA = target.distanceToSqr(a);
                    double distanceB = target.distanceToSqr(b);
                    return Double.compare(distanceA, distanceB);
                })
                .orElse(null);
    }

    // #endregion

    // #region Client Sync

    /**
     * Syncs party effects for all online players.
     * @param server The server instance
     */
    public static void syncPartyEffectsForAllPlayers(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!PartyManager.isInAParty(player.getUUID())) continue;
            syncPartyEffectsForPlayer(player);
        }
    }

    /**
     * Syncs party effects for a specific player.
     * @param player The player to sync effects for
     */
    public static void syncPartyEffectsForPlayer(ServerPlayer player) {
        if (!PartyManager.isInAParty(player.getUUID())) return;

        // Send incoming effects (effects the player is receiving)
        Map<PartyEffectType, List<UUID>> incomingPartyEffects = calculateIncomingPartyEffects(player);        
        NetworkHandler.CHANNEL.send(
            PacketDistributor.PLAYER.with(() -> player), 
            new S2CPartyEffectsStatusPacket(incomingPartyEffects, false)
        );

        // Send outgoing effects (effects the player is providing to others)
        Map<UUID, List<PartyEffectType>> outgoingPartyEffects = calculateOutgoingPartyEffects(player);
        Map<PartyEffectType, List<UUID>> outgoingEffects = convertToOutgoingFormat(outgoingPartyEffects);
        NetworkHandler.CHANNEL.send(
            PacketDistributor.PLAYER.with(() -> player), 
            new S2CPartyEffectsStatusPacket(outgoingEffects, true)
        );
    }

    // #endregion

    // #region Event Handlers

    /**
     * Called when party membership changes to sync party effects for all affected players.
     * @param server The server instance
     * @param affectedPlayerUUIDs UUIDs of players whose party status changed
     */
    public static void onPartyMembershipChanged(MinecraftServer server, List<UUID> affectedPlayerUUIDs) {
        for (UUID playerUUID : affectedPlayerUUIDs) {
            ServerPlayer player = server.getPlayerList().getPlayer(playerUUID);
            syncPartyEffectsForPlayer(player);
        }
    }

    // #endregion
}   