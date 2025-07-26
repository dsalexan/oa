package com.dsalexan.oa.modules.party;

/**
 * Represents different types of effects that can be applied between party members.
 * 
 * Effect Persistence:
 * - DAMAGE_ABSORPTION: Persistent - stays active as long as protectors are nearby
 * - Future effects: Can be either persistent or temporary based on their nature
 */
public enum PartyEffectType {
    DAMAGE_ABSORPTION("Damage Absorption"), // Persistent effect
    // Future effects can be added here:
    // HEALING_AURA("Healing Aura"), // Could be temporary with cooldown
    // SHIELD_PROJECTION("Shield Projection"), // Could be persistent
    // etc.
    ;
    
    private final String displayName;
    
    PartyEffectType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
} 