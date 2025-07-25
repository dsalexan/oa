package com.dsalexan.oa.network;

import com.dsalexan.oa.OA;

import com.dsalexan.oa.network.party.S2CPartySyncPacket;
import com.dsalexan.oa.network.party.S2CPartyXPNotificationPacket;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class NetworkHandler {
    public static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(OA.MOD_ID, "main"))
            .networkProtocolVersion(() -> PROTOCOL_VERSION)
            .clientAcceptedVersions(PROTOCOL_VERSION::equals)
            .serverAcceptedVersions(PROTOCOL_VERSION::equals)
            .simpleChannel();

    private static int id = 0;

    public static void register() {
        CHANNEL.registerMessage(
                id++,
                PacketDamageAbsorptionMarkEntity.class,
                PacketDamageAbsorptionMarkEntity::encode,
                PacketDamageAbsorptionMarkEntity::decode,
                PacketDamageAbsorptionMarkEntity::handle
        );

        CHANNEL.registerMessage(
                id++,
                PacketSyncDamageAbsorptionMarked.class,
                PacketSyncDamageAbsorptionMarked::encode,
                PacketSyncDamageAbsorptionMarked::decode,
                PacketSyncDamageAbsorptionMarked::handle
        );

        CHANNEL.registerMessage(
                id++,
                S2CPartySyncPacket.class,
                S2CPartySyncPacket::encode,
                S2CPartySyncPacket::decode,
                S2CPartySyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT) // direction
        );

        CHANNEL.registerMessage(
                id++,
                S2CPartyXPNotificationPacket.class,
                S2CPartyXPNotificationPacket::encode,
                S2CPartyXPNotificationPacket::decode,
                S2CPartyXPNotificationPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }
}
