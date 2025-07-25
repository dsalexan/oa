package com.dsalexan.oa.network.party;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

import com.dsalexan.oa.client.ClientPartyData;

/**
 * A packet that syncs the party data to the client.
 */
public class S2CPartySyncPacket {
    private final UUID leaderUUID;
    private final Map<UUID, String> members;

    /**
     * @param leaderUUID The UUID of the party leader
     * @param members A map of member UUIDs to their names
     */
    public S2CPartySyncPacket(UUID leaderUUID, Map<UUID, String> members) {
        this.leaderUUID = leaderUUID;
        this.members = members;
    }

    /**
     * Encodes the packet into a buffer.
     * @param message The packet to encode
     * @param buffer The buffer to write to
     */
    public static void encode(S2CPartySyncPacket message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.leaderUUID != null);
        if (message.leaderUUID != null) buffer.writeUUID(message.leaderUUID);
        buffer.writeInt(message.members.size());
        for (Map.Entry<UUID, String> entry : message.members.entrySet()) {
            buffer.writeUUID(entry.getKey());
            buffer.writeUtf(entry.getValue());
        }
    }

    /**
     * Decodes the packet from a buffer.
     * @param buffer The buffer to read from
     * @return The decoded packet
     */
    public static S2CPartySyncPacket decode(FriendlyByteBuf buffer) {
        boolean hasLeader = buffer.readBoolean();
        UUID leader = hasLeader ? buffer.readUUID() : null;
        int size = buffer.readInt();

        Map<UUID, String> members = new HashMap<>();
        for (int i = 0; i < size; i++) {
            UUID id = buffer.readUUID();
            String name = buffer.readUtf();
            members.put(id, name);
        }

        return new S2CPartySyncPacket(leader, members);
    }

    /**
     * Handles the packet on the client, updating the client's party data.
     * @param message The packet to handle
     * @param context The network context
     */
    public static void handle(S2CPartySyncPacket message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            // TODO: How do I now this is running on the client?
            if (message.leaderUUID == null) ClientPartyData.clearParty();  // Clear party data
            else ClientPartyData.setParty(message.leaderUUID, message.members);  // Set party data
        });

        context.get().setPacketHandled(true);
    }
}
