package com.dsalexan.oa.events;

import com.dsalexan.oa.OAMod;

import com.dsalexan.oa.TaskQueue;
import com.dsalexan.oa.capabilities.damage_absorption.DamageAbsorptionCapability;
import com.dsalexan.oa.capabilities.damage_absorption.DamageAbsorptionData;
import com.dsalexan.oa.config.CommonConfig;
import com.dsalexan.oa.network.ModMessages;
import com.dsalexan.oa.network.PacketSyncDamageAbsorptionMarked;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ForgeConfig;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = OAMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ServerEvents {
    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
        // Do something when the server starts
        OAMod.LOGGER.info("HELLO from server starting");
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            Runnable task;
            while ((task = TaskQueue.SERVER_QUEUE.poll()) != null) task.run();
        }
    }
}
