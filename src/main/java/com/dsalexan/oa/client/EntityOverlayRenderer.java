package com.dsalexan.oa.client;

import com.dsalexan.oa.OAMod;
import com.dsalexan.oa.capabilities.damage_absorption.DamageAbsorptionCapability;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = OAMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class EntityOverlayRenderer {
    private static final int ICON_SIZE = 7;

    private static final ResourceLocation DAMAGE_ABSORPTION_ICON = ResourceLocation.fromNamespaceAndPath(OAMod.MOD_ID, "textures/gui/damage_absorption_icon.png");

    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<LivingEntity, ?> event) {
        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null) return;
        if (!DamageAbsorptionCapability.has(instance.player)) return;

        Entity entity = event.getEntity();
        PoseStack ms = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        int light = event.getPackedLight();

        ms.pushPose();

        // Position above the entity's head
        double yOffset = entity.getEyeHeight() + 0.5;
        ms.translate(0, yOffset, 0);

        // Ensure icon faces the camera
        Camera cam = Minecraft.getInstance().gameRenderer.getMainCamera();
        ms.mulPose(cam.rotation());
        ms.scale(-0.025f, -0.025f, 0.025f);

        // Now draw the quad
        VertexConsumer builder = buffers.getBuffer(RenderType.text(DAMAGE_ABSORPTION_ICON));
        Matrix4f mat = ms.last().pose();
        Matrix3f mat3 = ms.last().normal();

        float size = ICON_SIZE;
        float half = size / 2f;

        // Correct vertex format — order matters:
        // position → color → uv → uv2 → normal → endVertex
        builder.vertex(mat, -half, -half, 0)
                .color(255, 255, 255, 255)
                .uv(0, 0)
                .uv2(light)
                .normal(mat3, 0, 1, 0)
                .endVertex();

        builder.vertex(mat, -half,  half, 0)
                .color(255, 255, 255, 255)
                .uv(0, 1)
                .uv2(light)
                .normal(mat3, 0, 1, 0)
                .endVertex();

        builder.vertex(mat,  half,  half, 0)
                .color(255, 255, 255, 255)
                .uv(1, 1)
                .uv2(light)
                .normal(mat3, 0, 1, 0)
                .endVertex();

        builder.vertex(mat,  half, -half, 0)
                .color(255, 255, 255, 255)
                .uv(1, 0)
                .uv2(light)
                .normal(mat3, 0, 1, 0)
                .endVertex();

        ms.popPose();
    }
}
