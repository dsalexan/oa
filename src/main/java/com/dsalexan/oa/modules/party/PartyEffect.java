package com.dsalexan.oa.modules.party;

import java.util.List;
import java.util.UUID;

/**
 * Represents a party effect applied to a player.
 * @param type The type of effect
 * @param sourceUUIDs The UUIDs of party members providing the effect (for stackable effects)
 * @param timestamp When the effect was applied (for cleanup)
 * @param isPersistent Whether this effect persists until manually removed
 * @param isStackable Whether this effect can stack from multiple sources
 */
public record PartyEffect(PartyEffectType type, List<UUID> sourceUUIDs, long timestamp, boolean isPersistent, boolean isStackable) {
    
    /**
     * Creates a new persistent party effect (no expiration).
     */
    public static PartyEffect createPersistent(PartyEffectType type, UUID sourceUUID) {
        return new PartyEffect(type, List.of(sourceUUID), System.currentTimeMillis(), true, false);
    }
    
    /**
     * Creates a new persistent stackable party effect (no expiration).
     */
    public static PartyEffect createPersistentStackable(PartyEffectType type, List<UUID> sourceUUIDs) {
        return new PartyEffect(type, sourceUUIDs, System.currentTimeMillis(), true, true);
    }
    
    /**
     * Creates a new temporary party effect with expiration.
     */
    public static PartyEffect createTemporary(PartyEffectType type, UUID sourceUUID) {
        return new PartyEffect(type, List.of(sourceUUID), System.currentTimeMillis(), false, false);
    }
    
    /**
     * Creates a new temporary stackable party effect with expiration.
     */
    public static PartyEffect createTemporaryStackable(PartyEffectType type, List<UUID> sourceUUIDs) {
        return new PartyEffect(type, sourceUUIDs, System.currentTimeMillis(), false, true);
    }
    
    /**
     * Checks if this effect has expired.
     * @param expirationTime Time in milliseconds after which the effect expires
     * @return true if the effect has expired (only applies to non-persistent effects)
     */
    public boolean isExpired(long expirationTime) {
        if (isPersistent) return false;
        return System.currentTimeMillis() - timestamp > expirationTime;
    }
    
    /**
     * Checks if this effect is persistent (doesn't expire).
     * @return true if the effect is persistent
     */
    public boolean isPersistent() {
        return isPersistent;
    }
} 