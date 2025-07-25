package com.dsalexan.oa.network.party;

import java.util.UUID;
import java.util.function.Supplier;

import com.dsalexan.oa.client.ClientPartyData;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public class S2CPartyXPNotificationPacket {
    private final UUID sourceUUID;
    private final int amount;

    /**
     * Creates a new S2CPartyXPNotificationPacket.
     * @param sourceUUID The UUID of the member from which the XP originated
     * @param amount The amount of XP
     */
    public S2CPartyXPNotificationPacket(UUID sourceUUID, int amount) {
        this.sourceUUID = sourceUUID;
        this.amount = amount;
    }

    /**
     * Encodes the packet into a buffer.
     * @param message The packet to encode
     * @param buffer The buffer to write to
     */
    public static void encode(S2CPartyXPNotificationPacket message, FriendlyByteBuf buffer) {
        buffer.writeUUID(message.sourceUUID);
        buffer.writeInt(message.amount);
    }

    /**
     * Decodes the packet from a buffer.
     * @param buffer The buffer to read from
     * @return The decoded packet
     */
    public static S2CPartyXPNotificationPacket decode(FriendlyByteBuf buffer) {
        UUID sourceUUID = buffer.readUUID();
        int amount = buffer.readInt();

        return new S2CPartyXPNotificationPacket(sourceUUID, amount);
    }

    /**
     * Handles the packet on the client, updating the client's party data.
     * @param message The packet to handle
     * @param context The network context
     */
    public static void handle(S2CPartyXPNotificationPacket message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ClientPartyData.addXPNotification(message.sourceUUID, message.amount);
        });
        context.get().setPacketHandled(true);
    }
}
