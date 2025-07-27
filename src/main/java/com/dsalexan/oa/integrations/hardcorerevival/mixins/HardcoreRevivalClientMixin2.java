package com.dsalexan.oa.integrations.hardcorerevival.mixins;

import com.dsalexan.oa.integrations.hardcorerevival.events.ClientEvents;
import com.dsalexan.oa.integrations.hardcorerevival.network.C2SHardcoreRevivalRescuePacket;
import com.dsalexan.oa.network.NetworkHandler;
import net.blay09.mods.balm.api.event.client.GuiDrawEvent;
import net.blay09.mods.hardcorerevival.HardcoreRevival;
import net.blay09.mods.hardcorerevival.capability.HardcoreRevivalData;
import net.blay09.mods.hardcorerevival.client.HardcoreRevivalClient;
import net.blay09.mods.hardcorerevival.client.KnockoutScreen;
import net.blay09.mods.hardcorerevival.config.HardcoreRevivalConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HardcoreRevivalClient.class)
public abstract class HardcoreRevivalClientMixin2 {
    @Inject(method = "initialize", at = @At("HEAD"), cancellable = true, remap = false)
    private static void initialize(CallbackInfo ci){
        if (Minecraft.getInstance().player != null)
            Minecraft.getInstance().player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Hello from HardcoreRevivalClientMixin!"));

        ci.cancel();
    }
}
