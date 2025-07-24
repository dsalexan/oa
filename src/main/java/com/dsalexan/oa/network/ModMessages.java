package com.dsalexan.oa.network;

import com.dsalexan.oa.OAMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {
    public static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(OAMod.MOD_ID, "main"))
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
    }
}
