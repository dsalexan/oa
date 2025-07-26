package com.dsalexan.oa.events;

import net.minecraftforge.eventbus.api.Event;

import java.util.List;
import java.util.UUID;

/**
 * Custom event fired when party membership changes.
 * This allows other systems to react to party membership changes without tight coupling.
 */
public class PartyMembershipChangedEvent extends Event {
    private final List<UUID> affectedPlayerUUIDs;

    public PartyMembershipChangedEvent(List<UUID> affectedPlayerUUIDs) {
        this.affectedPlayerUUIDs = affectedPlayerUUIDs;
    }

    public List<UUID> getAffectedPlayerUUIDs() {
        return affectedPlayerUUIDs;
    }
}   