package com.dsalexan.oa.network.party;

import com.dsalexan.oa.client.ClientPartyData;
import com.dsalexan.oa.modules.party.PartyEffectType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * A packet that is sent from the server to the client to inform the client of the party effects status.
 * Can represent either incoming effects (effects the player is receiving) or outgoing effects (effects the player is providing to others).
 */
public record S2CPartyEffectsStatusPacket(Map<PartyEffectType, List<UUID>> effects, boolean isOutgoing) {
    
    /**
     * Encodes the packet data into a buffer
     * @param message The packet to encode
     * @param buffer The buffer to write the packet data to
     */
    public static void encode(S2CPartyEffectsStatusPacket message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.isOutgoing());
        buffer.writeInt(message.effects().size());
        for (Map.Entry<PartyEffectType, List<UUID>> entry : message.effects().entrySet()) {
            buffer.writeEnum(entry.getKey());
            List<UUID> sourcePlayers = entry.getValue();
            buffer.writeInt(sourcePlayers.size());
            for (UUID sourcePlayer : sourcePlayers) {
                buffer.writeUUID(sourcePlayer);
            }
        }
    }
    
    /**
     * Decodes the packet data from a buffer
     * @param buffer The buffer to read the packet data from
     * @return The decoded packet
     */
    public static S2CPartyEffectsStatusPacket decode(FriendlyByteBuf buffer) {
        boolean isOutgoing = buffer.readBoolean();
        int size = buffer.readInt();
        Map<PartyEffectType, List<UUID>> effects = new HashMap<>();
        
        for (int i = 0; i < size; i++) {
            PartyEffectType type = buffer.readEnum(PartyEffectType.class);
            int sourceCount = buffer.readInt();
            List<UUID> sourcePlayers = new ArrayList<>();
            for (int j = 0; j < sourceCount; j++) {
                sourcePlayers.add(buffer.readUUID());
            }
            effects.put(type, sourcePlayers);
        }
        
        return new S2CPartyEffectsStatusPacket(effects, isOutgoing);
    }
    
    /**
     * Handles the packet on the client side, informing the client of the party effects status
     * @param message The packet to handle
     * @param context The network context
     */
    public static void handle(S2CPartyEffectsStatusPacket message, Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            if (message.isOutgoing()) {
                // Handle outgoing effects (effects the player is providing to others)
                Map<UUID, List<PartyEffectType>> outgoingPartyEffects = new HashMap<>();
                for (Map.Entry<PartyEffectType, List<UUID>> entry : message.effects().entrySet()) {
                    PartyEffectType effectType = entry.getKey();
                    for (UUID targetUUID : entry.getValue()) {
                        outgoingPartyEffects.computeIfAbsent(targetUUID, k -> new ArrayList<>()).add(effectType);
                    }
                }
                ClientPartyData.setOutgoingPartyEffects(outgoingPartyEffects);
            } else {
                // Handle incoming effects (effects the player is receiving)
                ClientPartyData.clearIncomingPartyEffects();
                for (Map.Entry<PartyEffectType, List<UUID>> entry : message.effects().entrySet()) {
                    if (!entry.getValue().isEmpty()) {
                        ClientPartyData.setStackableIncomingPartyEffect(entry.getKey(), entry.getValue());
                    }
                }
            }
        });
        
        context.get().setPacketHandled(true);
    }
} 