package com.dsalexan.oa.utils;

import com.dsalexan.oa.modules.party.Party;
import net.minecraft.world.entity.player.Player;

import java.util.Set;
import java.util.UUID;

/**
 * Utility class for distance-related calculations in the party system.
 * Provides methods for calculating distances between players and finding nearby party members.
 */
public class DistanceUtils {
    
    /**
     * Gets the distance between two players.
     * 
     * @param player1 The first player
     * @param player2 The second player
     * @return The distance in blocks, or -1 if either player is null or not in the same level
     */
    public static int getDistanceBetweenPlayers(Player player1, Player player2) {
        if (player1 == null || player2 == null || player1.level() != player2.level()) return -1;
        return (int) player1.distanceTo(player2);
    }
} 