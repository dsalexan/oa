package com.dsalexan.oa.events;

import com.dsalexan.oa.*;
import com.dsalexan.oa.config.CommonConfig;
import com.dsalexan.oa.modules.party.PartyManager;
import com.dsalexan.oa.modules.party.PartyEffectsManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.*;

@Mod.EventBusSubscriber(modid = OA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DamageEvents {
    private static final Set<UUID> JUST_DAMAGED_FROM_DAMAGE_ABSORPTION = Collections.newSetFromMap(new WeakHashMap<>());

    // #region Thorns Damage Reflection

    @SubscribeEvent
    public static void onLivingHurt_Thorns(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        double thornsMultiplier = player.getAttributeValue(ModAttributes.THORNS.get());
        if (thornsMultiplier <= 0) return;

        if (event.getSource().getEntity() instanceof LivingEntity attacker) {
            DamageSource damageSource = event.getSource();
            if (damageSource.is(ModTags.NO_THORNS)) return;

            float incomingDamage = event.getAmount();
            float reflectedDamage = (float)(incomingDamage * thornsMultiplier);

            DamageSource thornsSource = attacker.level().damageSources().thorns(player);
            attacker.hurt(thornsSource, (float)reflectedDamage);
        }
    }

    // #endregion

    // #region Party Damage Absorption

    @SubscribeEvent
    public static void onLivingHurt_DamageAbsorption(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        MinecraftServer server = target.level().getServer();

        if (!CommonConfig.damageAbsorptionInPartyEnabled) return; // Check if party-based damage absorption is enabled
        if (!(target instanceof ServerPlayer targetPlayer)) return; // Only protect players (party members)
        if (!PartyManager.isInAParty(targetPlayer.getUUID())) return; // Check if target is in a party

        // Find nearby party members that can protect (using centralized logic)
        List<ServerPlayer> validProtectors = PartyEffectsManager.findPartyMembersInRange(targetPlayer, CommonConfig.damageAbsorptionRange, protector -> {
            return protector.getAttributeValue(ModAttributes.DAMAGE_ABSORPTION.get()) > 0;
        });
        if (validProtectors.isEmpty()) return;

        DamageSource originalSource = event.getSource();
        DamageSource damageAbsorptionSource = ModDamageTypes.damageAbsorption(target.level(), originalSource.getDirectEntity(), originalSource.getEntity());

        float originalDamage = event.getAmount();

        float totalAbsorbed = 0f;
        for (ServerPlayer protector : validProtectors) {
            double damageAbsorptionValue = protector.getAttributeValue(ModAttributes.DAMAGE_ABSORPTION.get());

            float absorbed = (float)(originalDamage * damageAbsorptionValue);
            if (absorbed <= 0) continue;

            // Clamp to avoid exceeding total damage
            if (totalAbsorbed + absorbed > originalDamage) absorbed = originalDamage - totalAbsorbed;
            if (absorbed <= 0) continue;

            totalAbsorbed += absorbed;

            // Deal absorbed damage to protector
            JUST_DAMAGED_FROM_DAMAGE_ABSORPTION.add(protector.getUUID());
            protector.hurt(damageAbsorptionSource, absorbed);

            // Feedback on protector
            if (protector.level() instanceof ServerLevel protectorLevel) {
                protectorLevel.sendParticles(
                        ParticleTypes.DAMAGE_INDICATOR,
                        protector.getX(),
                        protector.getY() + 1.0D,
                        protector.getZ(),
                        1,    // count
                        0.0,  // offsetX
                        0.3,  // offsetY
                        0.0,  // offsetZ
                        0.0   // speed
                );
            }
        }

        // Reduce damage to target
        if (totalAbsorbed >= originalDamage) event.setCanceled(true);
        else event.setAmount(originalDamage - totalAbsorbed);

        // Feedback on protected target
        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    target.getX(), target.getY() + 1.0D, target.getZ(),
                    1, // count
                    0, 0.25, 0, 0.0
            );
        }
    }

    // #endregion

    // #region Knockback Prevention

    @SubscribeEvent
    public static void onLivingKnockBack(LivingKnockBackEvent event) {
        LivingEntity victim = event.getEntity();
        UUID uuid = victim.getUUID();
        if (JUST_DAMAGED_FROM_DAMAGE_ABSORPTION.remove(uuid)) {
            JUST_DAMAGED_FROM_DAMAGE_ABSORPTION.remove(uuid);
            event.setCanceled(true);
        }
    }

    // #endregion
}
