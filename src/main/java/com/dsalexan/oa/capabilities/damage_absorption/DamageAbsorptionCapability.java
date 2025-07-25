package com.dsalexan.oa.capabilities.damage_absorption;

import com.dsalexan.oa.ModAttributes;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class DamageAbsorptionCapability {
    public enum CapabilitySetData {
        NOT_SET,
        SET,
        MISSING_CAPABILITY
    }
    public static final Capability<DamageAbsorptionData> DAMAGE_ABSORPTION_CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    public static DamageAbsorptionData get(Player player) {
        LazyOptional<DamageAbsorptionData> lazyDamageAbsorptionData = player.getCapability(DAMAGE_ABSORPTION_CAPABILITY);
        if (!lazyDamageAbsorptionData.isPresent()) return null;

        return lazyDamageAbsorptionData.orElseThrow(() -> new IllegalStateException("DamageAbsorptionCapability not attached to source player"));
    }

    public static CapabilitySetData set(Entity target, Player protector, boolean value) {
        if (protector == target) return CapabilitySetData.NOT_SET;

        DamageAbsorptionData data = get(protector);
        if (data == null) return CapabilitySetData.MISSING_CAPABILITY;

        data.setMarked(target.getUUID(), value);
        return CapabilitySetData.SET;
    }

    public static boolean has(Entity protector) {
        LazyOptional<DamageAbsorptionData> lazyDamageAbsorptionData = protector.getCapability(DAMAGE_ABSORPTION_CAPABILITY);
        return lazyDamageAbsorptionData.isPresent();
    }

    public static boolean isMarked(Entity target, Player protector) {
        if (protector == target) return false;

        double damageAbsorptionValue = protector.getAttributeValue(ModAttributes.DAMAGE_ABSORPTION.get());
        if (damageAbsorptionValue <= 0) return false;

        DamageAbsorptionData data = get(protector);
        if (data == null) return false;

        return data.isMarked(target.getUUID());
    }
}
