package com.dsalexan.oa.events;

import com.dsalexan.oa.OA;

import com.dsalexan.oa.TaskQueue;
import com.dsalexan.oa.modules.party.PartyManager;
import com.dsalexan.oa.modules.party.PartyStorage;
import com.dsalexan.oa.modules.party.PartyEffectsManager;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = OA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ServerEvents {
    
    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        // Ensure party data is loaded from storage
        PartyStorage.getInstance();
        OA.LOGGER.info("[" + OA.MOD_ID + "] Party system initialized on server start");
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            // Run task queue
            Runnable task;
            while ((task = TaskQueue.SERVER_QUEUE.poll()) != null) task.run();
        }
    }

}
