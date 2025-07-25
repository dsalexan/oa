package com.dsalexan.oa.modules.party;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a party of players in the game.
 * A party consists of a leader and multiple members, where the leader is also a member.
 * Parties are used for collaborative gameplay features and damage sharing mechanics.
 */
public class Party {
    /** The UUID of the party leader */
    private final UUID leader;
    /** Set of all party member UUIDs, including the leader */
    private final Set<UUID> members = new HashSet<>();

    /**
     * Creates a new party with the specified player as the leader.
     * The leader is automatically added as the first member of the party.
     * 
     * @param leader The UUID of the player who will be the party leader
     */
    public Party(UUID leader) {
        this.leader = leader;
        members.add(leader);
    }

    /**
     * Adds a player to the party.
     * 
     * @param playerId The UUID of the player to add to the party
     * @return true if the player was successfully added, false if the player was already a member
     */
    public boolean addMember(UUID playerId) {
        return members.add(playerId);
    }

    /**
     * Removes a player from the party.
     * The party leader cannot be removed using this method.
     * 
     * @param playerId The UUID of the player to remove from the party
     * @return true if the player was successfully removed, false if the player is the leader or was not a member
     */
    public boolean removeMember(UUID playerId) {
        if (playerId.equals(leader)) return false;
        return members.remove(playerId);
    }

    /**
     * Checks if a player is a member of this party.
     * 
     * @param playerId The UUID of the player to check
     * @return true if the player is a member of this party, false otherwise
     */
    public boolean isMember(UUID playerId) {
        return members.contains(playerId);
    }

    /**
     * Checks if a player is the leader of this party.
     * 
     * @param playerId The UUID of the player to check
     * @return true if the player is the party leader, false otherwise
     */
    public boolean isLeader(UUID playerId) {
        return playerId.equals(leader);
    }

    /**
     * Gets the UUID of the party leader.
     * 
     * @return The UUID of the party leader
     */
    public UUID getLeader() {
        return leader;
    }

    /**
     * Gets an unmodifiable view of all party members.
     * This includes the leader as well as all other members.
     * 
     * @return An unmodifiable Set containing all party member UUIDs
     */
    public Set<UUID> getMembers() {
        return Collections.unmodifiableSet(members);
    }

    /**
     * Checks if the party has no members.
     * 
     * @return true if the party has no members, false otherwise
     */
    public boolean isEmpty() {
        return members.isEmpty();
    }
}
