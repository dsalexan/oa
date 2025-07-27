package com.dsalexan.oa.integrations.hardcorerevival.mixins;

import com.dsalexan.oa.integrations.hardcorerevival.events.ClientEvents;
import com.dsalexan.oa.network.NetworkHandler;
import com.dsalexan.oa.integrations.hardcorerevival.network.C2SHardcoreRevivalRescuePacket;

import net.blay09.mods.balm.api.event.client.GuiDrawEvent;
import net.blay09.mods.hardcorerevival.HardcoreRevival;
import net.blay09.mods.hardcorerevival.capability.HardcoreRevivalData;
import net.blay09.mods.hardcorerevival.client.HardcoreRevivalClient;
import net.blay09.mods.hardcorerevival.client.KnockoutScreen;

import net.blay09.mods.hardcorerevival.config.HardcoreRevivalConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;

import org.checkerframework.checker.units.qual.A;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HardcoreRevivalClient.class)
public abstract class HardcoreRevivalClientMixin {
    @Shadow(remap = false)
    private static boolean wasKnockedOut;

    @Shadow(remap = false)
    private static boolean isRescuing;

    @Shadow(remap = false)
    private static int targetEntity = -1;

    @Shadow(remap = false)
    private static float targetProgress;

    @Shadow(remap = false)
    private static boolean beingRescued;

    @Shadow(remap = false)
    private static boolean isKnockedOut() { throw new AssertionError("This method should be shadowed"); }

    /**
     * Handles the player being knocked out during tick.
     * @param client
     */
    private static void handleBeingKnockedOut(Minecraft client) {
        assert client.player != null;
        LocalPlayer player = client.player;

        // If player just got knocked out
        if (!wasKnockedOut) {
            player.setPose(Pose.FALL_FLYING);

            // Use reflection to access the protected constructor and show knockout screen
            try {
                KnockoutScreen screen = KnockoutScreen.class.getDeclaredConstructor().newInstance();
                client.setScreen(screen);
            } catch (Exception e) {
                client.setScreen(null); // Or handle the error appropriately
            }
            wasKnockedOut = true;
        }

        HardcoreRevivalData revivalData = HardcoreRevival.getRevivalData(player);
        revivalData.setKnockoutTicksPassed(revivalData.getKnockoutTicksPassed() + ClientEvents.RESCUE_ATTEMPT_TICK_INTERVAL());
    }

    /**
     * Handles the player being awake during tick.
     * @param client
     */
    private static void handleBeingAwake(Minecraft client) {
        assert client.player != null;
        LocalPlayer player = client.player;

        // If player just woke up
        if (wasKnockedOut) {
            player.setForcedPose(null);
            wasKnockedOut = false;
        }

        // If knockout screen is still shown, close it
        if (client.screen instanceof KnockoutScreen) client.setScreen(null);

//        boolean isRescueAttempt = checkRescueAttempt(client);
//        if (!isRescueAttempt && isRescuing) {
//            // inform server that should stop rescue process
//            NetworkHandler.CHANNEL.sendToServer(new C2SHardcoreRevivalRescuePacket(false));
//            isRescuing = false;
//        }
    }

    /**
     * Checks and handles rescue attempts.
     * @param client
     * @return true if it is a rescue attempt, false otherwise
     */
    private static boolean checkRescueAttempt(Minecraft client) {
        assert client.player != null;

        // RMC hold for a non-spectador alive player
        if (!client.options.keyUse.isDown()) return false;
        if (!client.player.isAlive()) return false;
        if (client.player.isSpectator()) return false;

        // Cannot be knowcked out to rescue someone
        var revivalData = HardcoreRevival.getClientRevivalData();
        if (revivalData.isKnockedOut()) return false;

        // If we are already rescuing someone at this point, the process is ongoing
        //      No need to warn the server again
        if (isRescuing) return true;

        // Must be looking at another player
        //      Fast estimation: check if the player is looking at another player within X blocks (e.g., 4 blocks)
        final double maxDistance = HardcoreRevivalConfig.getActive().rescueDistance;
        var level = client.level;
        var player = client.player;
        var lookVec = player.getLookAngle();
        var eyePos = player.getEyePosition(1.0f);

        boolean isLookingAtPlayer = false;
        for (var otherPlayer : level.players()) {
            if (otherPlayer == player) continue;
            if (!otherPlayer.isAlive()) continue;

            var toOther = otherPlayer.getEyePosition(1.0f).subtract(eyePos);
            double distance = toOther.length();
            if (distance > maxDistance) continue;
            toOther = toOther.normalize();
            double dot = lookVec.dot(toOther);
            if (dot > 0.98) { // ~11.5 degree cone
                isLookingAtPlayer = true;
                break;
            }
        }

        if (!isLookingAtPlayer) return false;

        // Send rescue packet to server, probably it is a rescue attempt
        NetworkHandler.CHANNEL.sendToServer(new C2SHardcoreRevivalRescuePacket(true));
        isRescuing = true;

        return true;
    }

    /**
     * @reason This is a mixin to override the original onClientTick method to add rescue attempt detection (and redirect packet sending to OA's network handler).
     * @author dsalexan
     */
    @Inject(method = "onClientTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void onClientTick(Minecraft client, CallbackInfo ci) {
        ci.cancel();

        ClientEvents.rescueAttemptTickCounter++;
        if (ClientEvents.rescueAttemptTickCounter >= ClientEvents.RESCUE_ATTEMPT_TICK_INTERVAL()) {
            ClientEvents.rescueAttemptTickCounter = 0;
            if (client.player == null) return;

            if (isKnockedOut()) handleBeingKnockedOut(client);
            else handleBeingAwake(client);
        }
    }

    @Inject(method = "onGuiDrawPost", at = @At("HEAD"), cancellable = true, remap = false)
    private static void onGuiDrawPost(GuiDrawEvent.Post event, CallbackInfo ci) {
        // No need to show rescuing messages through Hardcore Revival
        if (!isKnockedOut()) ci.cancel();
    }
}
