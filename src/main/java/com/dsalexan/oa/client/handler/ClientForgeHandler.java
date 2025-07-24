package com.dsalexan.oa.client.handler;

import com.dsalexan.oa.OAMod;
import com.dsalexan.oa.client.Keybindings;
import com.dsalexan.oa.config.CommonConfig;
import com.dsalexan.oa.network.ModMessages;
import com.dsalexan.oa.network.PacketDamageAbsorptionMarkEntity;
import com.dsalexan.oa.network.PacketSyncDamageAbsorptionMarked;
import com.google.common.graph.EndpointPair;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid = OAMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeHandler {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null || instance.level == null) return;
        if (Keybindings.INSTANCE.damageAbsorptionKey.consumeClick()) onDamageAbsorptionKeyPressed(event, instance);
    }

    public static void onDamageAbsorptionKeyPressed(TickEvent.ClientTickEvent event, Minecraft instance) {
        var cameraPosition = instance.player.getEyePosition(1.0f);
        var lookVector = instance.player.getViewVector(1.0f).scale(20);
        var endPosition = cameraPosition.add(lookVector);

        // Trace blocks to stop at the first obstacle
        HitResult blockHit = instance.level.clip(new ClipContext(
                cameraPosition, endPosition,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                instance.player
        ));

        Vec3 blockStopPosition = (blockHit.getType() == HitResult.Type.MISS) ? endPosition : blockHit.getLocation();
        AABB box = instance.player.getBoundingBox().expandTowards(lookVector).inflate(1.0);

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                instance.level,
                instance.player,
                cameraPosition,
                blockStopPosition,
                box,
                e -> e.getType().getCategory() == MobCategory.CREATURE
                        || e.getType().getCategory() == MobCategory.AMBIENT
                        || e instanceof Villager
                        || e instanceof TamableAnimal
                        || e instanceof IronGolem
                        || e instanceof Player
        );

        if (entityHit != null) {
            Entity entity = entityHit.getEntity();
            ModMessages.CHANNEL.sendToServer(new PacketDamageAbsorptionMarkEntity(entity.getId()));
        }
    }
}
