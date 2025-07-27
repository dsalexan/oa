package com.dsalexan.oa.integrations.hardcorerevival.network;

import net.blay09.mods.hardcorerevival.HardcoreRevival;
import net.blay09.mods.hardcorerevival.config.HardcoreRevivalConfig;
import net.blay09.mods.hardcorerevival.network.RescueMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/**
 * This packet is sent from client to server when the player tries to rescue another player.
 */
public record C2SHardcoreRevivalRescuePacket (boolean doRescue) {
    public static void encode(C2SHardcoreRevivalRescuePacket message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.doRescue());
    }

    public static C2SHardcoreRevivalRescuePacket decode(FriendlyByteBuf buffer) {
        return new C2SHardcoreRevivalRescuePacket(buffer.readBoolean());
    }

    public static void handle(C2SHardcoreRevivalRescuePacket message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            boolean doRescue = message.doRescue();
            RescueMessage.handle(player, new RescueMessage(doRescue));
        });

        context.get().setPacketHandled(true);
    }
}
