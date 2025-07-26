package com.dsalexan.oa.events;

import com.dsalexan.oa.OA;
import com.dsalexan.oa.client.ClientPartyData;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.HttpUtil;
import net.minecraft.world.level.GameType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.text.MessageFormat;

// THIS IS A CLIENT-SIDE EVENT HANDLER
// The 'value = Dist.CLIENT' tells Forge to only load this class on the game client.
@Mod.EventBusSubscriber(modid = OA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {
    private static final int CLEANUP_NOTIFICATIONS_INTERVAL = 60; // 3 seconds

    // Flag to ensure we only try this once per world session.
    private static boolean hasAttemptedToOpen = false;

    // Counter for XP notification cleanup (every 60 ticks = 3 seconds)
    private static int cleanupCounterNotifications = 0;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        // Only run at the end of a tick
        if (event.phase == TickEvent.Phase.END) {
            Minecraft instance = Minecraft.getInstance();

            onClientTick_cleanupExpiredNotifications(instance);
            onClientTick_openToLAN(instance);
        }
    }

    /**
     * This event fires when the client disconnects from a world.
     * We use it to reset our flag.
     */
    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        hasAttemptedToOpen = false;
        
        cleanupCounterNotifications = 0;  // Reset cleanup counter
        ClientPartyData.cleanupExpiredNotifications();  // Final cleanup
        
        ClientPartyData.clearParty();  // Clear party data when logging out

        OA.LOGGER.info("[" + OA.MOD_ID + "] World unloaded. Ready for next session.");
    }

    /**
     * Opens the world to LAN if the player is in a single-player world and the server is not published.
     * @param instance The Minecraft instance
     */
    private static void onClientTick_openToLAN(Minecraft instance) {
            // Check if the player and world are loaded, and we're in a single-player world
            if (instance.player != null && instance.level != null && instance.hasSingleplayerServer()) {
                MinecraftServer server = instance.getSingleplayerServer();

                // If the server exists, isn't published, and we haven't tried yet...
                if (server != null && !server.isPublished() && !hasAttemptedToOpen) {
                    // Mark that we've tried.
                    hasAttemptedToOpen = true;
                    OA.LOGGER.info("[" + OA.MOD_ID + "] Client is ready. Attempting to open to LAN...");

                int port = 61605; //HttpUtil.getAvailablePort();
                    boolean success = server.publishServer(GameType.SURVIVAL, true, port);

                if (success) {
                    String message = MessageFormat.format("[{0}] Successfully opened to LAN on port {1}", OA.MOD_ID, port);
                    OA.LOGGER.info(message);
                    
                    // Broadcast to all online players
                    server.getPlayerList().getPlayers().forEach(onlinePlayer -> onlinePlayer.displayClientMessage(Component.literal(message), false));
                } else {
                    String message = MessageFormat.format("[{0}] Failed to open world to LAN from client-side task.", OA.MOD_ID);
                    OA.LOGGER.error(message);
                    
                    // Broadcast to all online players
                    server.getPlayerList().getPlayers().forEach(onlinePlayer -> onlinePlayer.displayClientMessage(Component.literal(message), false));
                }
            }
        }
    }

    /**
     * Cleans up expired XP notifications every 60 ticks (3 seconds)
     */
    private static void onClientTick_cleanupExpiredNotifications(Minecraft instance) {
        if (instance.player == null) return;

        if (++cleanupCounterNotifications >= CLEANUP_NOTIFICATIONS_INTERVAL) {
            ClientPartyData.cleanupExpiredNotifications();  
            cleanupCounterNotifications = 0;
    }
    }


}
