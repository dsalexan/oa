package com.dsalexan.oa.client;

import com.dsalexan.oa.OA;
import com.dsalexan.oa.client.PartyProtectionOverlay;
import com.dsalexan.oa.integrations.hardcorerevival.client.HardcoreRevivalOverlay;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientOverlayRegistrar {
    @SubscribeEvent
    public static void onRegisterGUIOverlaysEvent(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("party_effects", PartyEffectsHUDOverlay::renderOverlay);
//        event.registerAboveAll("hardcore_revival", HardcoreRevivalOverlay::renderOverlay);
        // event.registerAboveAll("party_protection", PartyProtectionOverlay::renderPartyProtectionOverlay);
    }
}
