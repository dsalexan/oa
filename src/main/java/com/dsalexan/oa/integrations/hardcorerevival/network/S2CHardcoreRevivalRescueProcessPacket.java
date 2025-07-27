package com.dsalexan.oa.integrations.hardcorerevival.network;

import net.blay09.mods.hardcorerevival.client.HardcoreRevivalClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * This packet is sent from server to client to update the rescue progress for target knoeck out player.
 */
public record S2CHardcoreRevivalRescueProcessPacket (int entityID, float progress) {
    /**
     * Encodes the packet into a buffer.
     * @param message
     * @param buffer
     */
    public static void encode(S2CHardcoreRevivalRescueProcessPacket message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.entityID());
        buffer.writeFloat(message.progress());
    }

    /**
     * Decodes the packet from a buffer.
     * @param buffer
     * @return
     */
    public static S2CHardcoreRevivalRescueProcessPacket decode(FriendlyByteBuf buffer) {
        return new S2CHardcoreRevivalRescueProcessPacket(buffer.readInt(), buffer.readFloat());
    }

    public static void handle(S2CHardcoreRevivalRescueProcessPacket message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ServerPlayer player = context.get().getSender();
            if (player == null) return;
            
            HardcoreRevivalClient.setRevivalProgress(message.entityID(), message.progress());
        });

        context.get().setPacketHandled(true);
    }
}
