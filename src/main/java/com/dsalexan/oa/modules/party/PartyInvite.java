package com.dsalexan.oa.modules.party;

import java.util.UUID;

/**
 * Represents a party invitation from one player to another.
 * Party invites have a time limit and automatically expire after 60 seconds.
 * This class is used to manage the invitation process for joining parties.
 */
public class PartyInvite {
    /** The UUID of the player who sent the invitation */
    public final UUID sender;
    /** The UUID of the player who received the invitation */
    public final UUID target;
    /** The timestamp when the invitation was created (in milliseconds since epoch) */
    public final long timeCreated;

    /**
     * Creates a new party invitation from the sender to the target player.
     * The invitation is automatically timestamped with the current time.
     * 
     * @param sender The UUID of the player sending the invitation
     * @param target The UUID of the player receiving the invitation
     */
    public PartyInvite(UUID sender, UUID target) {
        this.sender = sender;
        this.target = target;
        this.timeCreated = System.currentTimeMillis();
    }

    /**
     * Checks if this party invitation has expired.
     * Party invitations expire after 60 seconds from creation.
     * 
     * @return true if the invitation has expired, false if it's still valid
     */
    public boolean isExpired() {
        return System.currentTimeMillis() - timeCreated > 60000; // 60 seconds
    }
}