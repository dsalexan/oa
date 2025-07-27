package com.dsalexan.oa.integrations.hardcorerevival.events;

import com.dsalexan.oa.OA;
import com.dsalexan.oa.integrations.hardcorerevival.config.HardcoreRevivalConfig;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {
    public static int rescueAttemptTickCounter = 0;
    
    public static int RESCUE_ATTEMPT_TICK_INTERVAL () {
        HardcoreRevivalConfig config = HardcoreRevivalConfig.get();
        return config != null ? config.rescueAttemptTickInterval : 10; // Default fallback
    }
}
