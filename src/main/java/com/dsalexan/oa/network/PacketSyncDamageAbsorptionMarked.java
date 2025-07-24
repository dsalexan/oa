package com.dsalexan.oa.network;

import com.dsalexan.oa.client.ClientDamageAbsorptionMarkedEntities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record PacketSyncDamageAbsorptionMarked(int entityID, UUID entityUUID, boolean marked) {
    public static void encode(PacketSyncDamageAbsorptionMarked message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.entityID());
        buffer.writeUUID(message.entityUUID());
        buffer.writeBoolean(message.marked());
    }

    public static PacketSyncDamageAbsorptionMarked decode(FriendlyByteBuf buffer) {
        return new PacketSyncDamageAbsorptionMarked(buffer.readInt(), buffer.readUUID(), buffer.readBoolean());
    }

    public static void handle(PacketSyncDamageAbsorptionMarked message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            // Client-side only: update local cache
            ClientDamageAbsorptionMarkedEntities.onSync(message.entityID(), message.entityUUID(), message.marked());
        });

        context.get().setPacketHandled(true);
    }
}
