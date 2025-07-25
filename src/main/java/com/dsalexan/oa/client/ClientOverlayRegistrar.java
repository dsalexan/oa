package com.dsalexan.oa.client;

import com.dsalexan.oa.OAMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OAMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientOverlayRegistrar {
    @SubscribeEvent
    public static void onRegisterGUIOverlaysEvent(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("damage_absorption_marked_entities", DamageAbsorptionClientOverlay::renderMarkedEntitiesOverlay);
        event.registerAboveAll("damage_absorption_marked_icon", DamageAbsorptionClientOverlay::renderArmorHUDOverlay);
    }
}
