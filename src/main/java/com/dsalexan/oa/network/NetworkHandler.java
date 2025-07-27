package com.dsalexan.oa.network;

import com.dsalexan.oa.OA;

import com.dsalexan.oa.integrations.hardcorerevival.network.C2SHardcoreRevivalRescuePacket;
import com.dsalexan.oa.integrations.hardcorerevival.network.S2CHardcoreRevivalRescueProcessPacket;
import com.dsalexan.oa.network.party.S2CPartySyncPacket;
import com.dsalexan.oa.network.party.S2CPartyXPNotificationPacket;
import com.dsalexan.oa.network.party.S2CPartyEffectsStatusPacket;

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

        CHANNEL.registerMessage(
                id++,
                S2CPartyEffectsStatusPacket.class,
                S2CPartyEffectsStatusPacket::encode,
                S2CPartyEffectsStatusPacket::decode,
                S2CPartyEffectsStatusPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );

        CHANNEL.registerMessage(
                id++,
                C2SHardcoreRevivalRescuePacket.class,
                C2SHardcoreRevivalRescuePacket::encode,
                C2SHardcoreRevivalRescuePacket::decode,
                C2SHardcoreRevivalRescuePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER)
        );

        CHANNEL.registerMessage(
                id++,
                S2CHardcoreRevivalRescueProcessPacket.class,
                S2CHardcoreRevivalRescueProcessPacket::encode,
                S2CHardcoreRevivalRescueProcessPacket::decode,
                S2CHardcoreRevivalRescueProcessPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT)
        );
    }
}
