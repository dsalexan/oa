package com.dsalexan.oa.client.handler;

import com.dsalexan.oa.OA;

import com.dsalexan.oa.client.Keybindings;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeHandler {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null || instance.level == null) return;
//        if (Keybindings.INSTANCE.damageAbsorptionKey.consumeClick()) onDamageAbsorptionKeyPressed(event, instance);
    }
}
