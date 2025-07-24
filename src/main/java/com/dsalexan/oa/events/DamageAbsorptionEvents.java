package com.dsalexan.oa.events;

import com.dsalexan.oa.OAMod;
import com.dsalexan.oa.capabilities.damage_absorption.DamageAbsorptionCapability;
import com.dsalexan.oa.capabilities.damage_absorption.DamageAbsorptionData;
import com.dsalexan.oa.config.CommonConfig;
import com.dsalexan.oa.network.ModMessages;
import com.dsalexan.oa.network.PacketSyncDamageAbsorptionMarked;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = OAMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DamageAbsorptionEvents {
    private static final long SYNC_COOLDOWN_MS = 5_000;
    // protectorUUID -> marketTargetUUID -> Timestamp
    private static final Map<UUID, Map<UUID, Long>> lastDamageAbsorptionMarkedSyncs = new HashMap<>();

    private static void syncDamageAbsorptionMarkedEntities(Player player, boolean force) {
        if (!(player instanceof ServerPlayer protector)) return;

        DamageAbsorptionData damageAbsorptionData = DamageAbsorptionCapability.get(protector);
        if (damageAbsorptionData == null) return;

        long now = System.currentTimeMillis();
        Map<UUID, Long> syncs = lastDamageAbsorptionMarkedSyncs.computeIfAbsent(protector.getUUID(), k -> new HashMap<>());

        for (UUID uuid : damageAbsorptionData.getMarkedEntities()) {
            // Dont even do anything if it was last synced recently
            if (!force) {
                long last = syncs.getOrDefault(uuid, 0L);
                if (now - last < SYNC_COOLDOWN_MS) continue;
            }

            // Get target by UUID
            Entity target = null;
            for (Entity entity : protector.serverLevel().getEntities().getAll())
                if (entity.getUUID().equals(uuid)) target = entity;
            if (target == null) continue;

            // Check if it is within mark range
            double range = CommonConfig.damageAbsorptionMarkRange;
            double distance = protector.distanceToSqr(target);
            if (distance > range * range) continue;

            ModMessages.CHANNEL.send(
                    PacketDistributor.PLAYER.with(() -> protector),
                    new PacketSyncDamageAbsorptionMarked(target.getId(), target.getUUID(), true)
            );

            syncs.put(uuid, now);
        }
    }

    @SubscribeEvent
    public static void onAttackCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player player)) return;

        event.addCapability(
                ResourceLocation.fromNamespaceAndPath(OAMod.MOD_ID, "damage_absorption"),
                new ICapabilitySerializable<CompoundTag>() {
                    final DamageAbsorptionData instance = new DamageAbsorptionData();
                    final LazyOptional<DamageAbsorptionData> optional = LazyOptional.of(() -> instance);

                    @Override
                    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
                        return cap == DamageAbsorptionCapability.DAMAGE_ABSORPTION_CAPABILITY ? optional.cast() : LazyOptional.empty();
                    }

                    @Override
                    public CompoundTag serializeNBT() {
                        return instance.save();
                    }

                    @Override
                    public void deserializeNBT(CompoundTag nbt) {
                        instance.load(nbt);
                    }
                }
        );
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        event.getOriginal().getCapability(DamageAbsorptionCapability.DAMAGE_ABSORPTION_CAPABILITY).ifPresent(original -> {
            event.getEntity().getCapability(DamageAbsorptionCapability.DAMAGE_ABSORPTION_CAPABILITY).ifPresent(clone -> {
                clone.load(original.save());
            });
        });
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        syncDamageAbsorptionMarkedEntities(player, true);
    }

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        syncDamageAbsorptionMarkedEntities(player, true);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side != LogicalSide.SERVER || event.phase != TickEvent.Phase.END) return;

        syncDamageAbsorptionMarkedEntities(event.player, false);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        UUID uuid = player.getUUID();
        lastDamageAbsorptionMarkedSyncs.remove(uuid);

        System.out.println("[SyncCleanup] Removed sync tracker for player " + player.getName().getString());
    }
}
