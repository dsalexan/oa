package com.dsalexan.oa;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Caches player names for improved performance.
 * Provides fast UUID-to-name lookups with automatic cache management.
 */
@Mod.EventBusSubscriber
public class PlayerNameCache {
    /** Cache mapping UUIDs to player names */
    private static final Map<UUID, String> nameCache = new HashMap<>();
    
    /**
     * Gets the name of a player from their UUID.
     * Uses a cache for better performance.
     * 
     * @param uuid The UUID of the player to get the name of
     * @return The name of the player, or "Unknown" if the player is not found
     */
    public static String fromUUID(UUID uuid) {
        // Check cache first
        String cachedName = nameCache.get(uuid);
        if (cachedName != null) {
            return cachedName;
        }
        
        // Fallback to server lookup
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return "Unknown";
        
        ServerPlayer player = server.getPlayerList().getPlayer(uuid);
        if (player == null) return null;

        String playerName = player.getName().getString();
        
        // Cache the result (even "Unknown" to avoid repeated lookups)
        nameCache.put(uuid, playerName);
        
        return playerName;
    }
    
    /**
     * Clears the name cache when a player joins.
     * This ensures we get the most up-to-date name.
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            String playerName = player.getName().getString();
            nameCache.put(player.getUUID(), playerName);
        }
    }
    
    /**
     * Removes a player from the cache when they leave.
     * This prevents stale data for players who have left.
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            nameCache.remove(player.getUUID());
        }
    }
    
    /**
     * Clears the name cache when the server starts.
     * This ensures we get the most up-to-date name.
     */
    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        PlayerNameCache.clearNameCache(); // Start fresh
    }
    
    /**
     * Clears the entire name cache.
     * Useful for debugging or when you need to force a refresh.
     */
    public static void clearNameCache() {
        nameCache.clear();
    }
    
    /**
     * Gets the current size of the name cache.
     * Useful for monitoring cache performance.
     * 
     * @return The number of cached entries
     */
    public static int getCacheSize() {
        return nameCache.size();
    }
} 