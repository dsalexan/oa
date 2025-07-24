package com.dsalexan.oa.network;

import com.dsalexan.oa.capabilities.damage_absorption.DamageAbsorptionCapability;
import com.dsalexan.oa.capabilities.damage_absorption.DamageAbsorptionData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public record PacketDamageAbsorptionMarkEntity(int entityID) {
    public static void encode(PacketDamageAbsorptionMarkEntity message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.entityID());
    }

    public static PacketDamageAbsorptionMarkEntity decode(FriendlyByteBuf buffer) {
        return new PacketDamageAbsorptionMarkEntity(buffer.readInt());
    }

    public static void handle(PacketDamageAbsorptionMarkEntity message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer sender = context.get().getSender();
            if (sender == null) return;

            ServerLevel level = sender.serverLevel();

            Entity target = level.getEntity(message.entityID());
            if (target == null) return;

            if (sender == target) {
                sender.displayClientMessage(Component.literal("You cannot apply damage absorption to yourself."), true);
                return;
            }

            DamageAbsorptionData damageAbsorptionData = DamageAbsorptionCapability.get(sender);
            if (damageAbsorptionData == null) {
                sender.displayClientMessage(Component.literal("Damage absorption capability not found in source."), true);
                return;
            }

            boolean isMarked = damageAbsorptionData.isMarked(target.getUUID());
            damageAbsorptionData.setMarked(target.getUUID(), !isMarked);

            if (!isMarked) sender.displayClientMessage(Component.literal("✅ Marked " + target.getName().getString() + " for damage absorption."), false);
            else sender.displayClientMessage(Component.literal("❌ Unmarked " + target.getName().getString() + " from protection."), false);

            // sync state with client
            ModMessages.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> target), new PacketSyncDamageAbsorptionMarked(target.getId(), target.getUUID(), !isMarked));
        });

        context.get().setPacketHandled(true);
    }
}
