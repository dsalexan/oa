package com.dsalexan.oa.client;

import com.dsalexan.oa.OA;
import com.dsalexan.oa.modules.party.PartyEffectType;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = OA.MOD_ID, value = Dist.CLIENT)
public class NameplateRenderer {
    private static final ResourceLocation PARTY_MEMBER_ICON = ResourceLocation.fromNamespaceAndPath(OA.MOD_ID, "textures/gui/party_member_icon_8.png");
    private static final ResourceLocation DAMAGE_ABSORPTION_ICON = ResourceLocation.fromNamespaceAndPath(OA.MOD_ID, "textures/gui/damage_absorption_icon_2.png");

    private static final int ICON_HEIGHT = 8;
    private static final int ICON_WIDTH = 8;
    private static final int ICON_GAP = 1; // Gap between icons and nameplate

    @SubscribeEvent
    public static void onRenderNameplate(RenderLivingEvent.Post<Player, ?> event) {
        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null) return;
        if (!ClientPartyData.isInAParty()) return;

        Entity entity = event.getEntity();
        if (!(entity instanceof Player)) return;
        if (entity == instance.player) return;
        if (!ClientPartyData.isMember(entity.getUUID())) return;

        if (!entity.shouldShowName() && !entity.isCustomNameVisible()) return;
        if (entity instanceof AbstractClientPlayer clientPlayer && clientPlayer.isCrouching()) return;

        // Check if the viewer player is providing any party effects to the target player
        UUID viewerUUID = instance.player.getUUID();
        UUID targetUUID = entity.getUUID();
        
        Set<PartyEffectType> outgoingPartyEffects = ClientPartyData.getOutgoingPartyEffects(viewerUUID, targetUUID);

        PoseStack stack = event.getPoseStack();

        stack.pushPose();

        String playerName = entity.getName().getString();
        int nameplateWidth = instance.font.width(playerName);        
        
        // Move to nameplate height
        stack.translate(0, entity.getBbHeight() + 0.4, 0);
        stack.mulPose(instance.getEntityRenderDispatcher().cameraOrientation());
        stack.mulPose(Axis.YP.rotationDegrees(180)); // flip to face camera
        float scale = 0.025f;
        stack.scale(scale, scale, scale);

        // Position icon to the left of the nameplate with a small gap
        int nameplateOffset = -(nameplateWidth / 2 + ICON_GAP);
        stack.translate(nameplateOffset, 0, 0);
        
        // Stride left to acomodate all icons to the left of nameplate
        int totalIcons = 1 + outgoingPartyEffects.size(); 
        int totalIconWidth = totalIcons * ICON_WIDTH + (totalIcons - 1) * ICON_GAP;
        stack.translate(-totalIconWidth, 0, 0);

        // Render effects provider icon first (leftmost)
        for (PartyEffectType effectType : outgoingPartyEffects) {
            switch (effectType) {
                case DAMAGE_ABSORPTION:
                    renderIcon(stack, event.getMultiBufferSource(), DAMAGE_ABSORPTION_ICON);
                    break;
                default:
                    renderIcon(stack, event.getMultiBufferSource(), PARTY_MEMBER_ICON); // render party member icon as effect default just to know so we can add more effects later
                    break;
            }

            stack.translate(10, 0, 0);
        }
        
        // Render party member icon
        renderIcon(stack, event.getMultiBufferSource(), PARTY_MEMBER_ICON);

        stack.popPose();
    }
    
    private static void renderIcon(PoseStack stack, MultiBufferSource bufferSource, ResourceLocation iconTexture) {
        RenderSystem.enableBlend();
        VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(iconTexture));

        int light = 15728880; // full brightness
        int overlay = OverlayTexture.NO_OVERLAY;

        Matrix4f position = stack.last().pose();
        Matrix3f normal = stack.last().normal();

        int halfWidth = ICON_WIDTH / 2;
        int halfHeight = ICON_HEIGHT / 2;

        // Translate to icon position
        stack.pushPose();

        buffer.vertex(position, -halfWidth, -halfHeight, 0)
                .color(255, 255, 255, 255)
                .uv(0, 1)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(normal, 0, 1, 0)
                .endVertex();

        buffer.vertex(position, -halfWidth, halfHeight, 0)
                .color(255, 255, 255, 255)
                .uv(0, 0)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(normal, 0, 1, 0)
                .endVertex();

        buffer.vertex(position, halfWidth, halfHeight, 0)
                .color(255, 255, 255, 255)
                .uv(1, 0)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(normal, 0, 1, 0)
                .endVertex();

        buffer.vertex(position, halfWidth, -halfHeight, 0)
                .color(255, 255, 255, 255)
                .uv(1, 1)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(normal, 0, 1, 0)
                .endVertex();

        stack.popPose();
    }

    private void oldFunctionDoNotRemove() {
        
//         PoseStack stack = event.getPoseStack();

//         stack.pushPose();

//         String playerName = entity.getName().getString();
//         int nameplateWidth = instance.font.width(playerName);        
        
//         // Move to nameplate height
//         stack.translate(0, entity.getBbHeight() + 0.4, 0);
//         stack.mulPose(instance.getEntityRenderDispatcher().cameraOrientation());
//         stack.mulPose(Axis.YP.rotationDegrees(180)); // flip to face camera
//         float scale = 0.025f;
//         stack.scale(scale, scale, scale);
        
//         // Position icon to the left of the nameplate with a small gap
//         int iconOffset = -(nameplateWidth / 2 + ICON_WIDTH + ICON_GAP);
//         stack.translate(iconOffset, 0, 0);

//         RenderSystem.enableBlend();
//         VertexConsumer buffer = event.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(PARTY_MEMBER_ICON));

//         int light = 15728880; // full brightness
//         int overlay = OverlayTexture.NO_OVERLAY;

//         Matrix4f position = stack.last().pose();
//         Matrix3f normal = stack.last().normal();
//         int alpha = 255; // Always fully visible

//         int halfWidth = ICON_WIDTH / 2;
//         int halfHeight = ICON_HEIGHT / 2;

// //        if (instance.player.connection != null) instance.player.sendSystemMessage(net.minecraft.network.chat.Component.literal("[DEBUG] Rendering nameplate icon for " + playerName));

//         buffer.vertex(position, -halfWidth, -halfHeight, 0)
//                 .color(255, 255, 255, 255)
//                 .uv(0, 1)
//                 .overlayCoords(overlay)
//                 .uv2(light)
//                 .normal(normal, 0, 1, 0)
//                 .endVertex();

//         buffer.vertex(position, -halfWidth, halfHeight, 0)
//                 .color(255, 255, 255, 255)
//                 .uv(0, 0)
//                 .overlayCoords(overlay)
//                 .uv2(light)
//                 .normal(normal, 0, 1, 0)
//                 .endVertex();

//         buffer.vertex(position, halfWidth, halfHeight, 0)
//                 .color(255, 255, 255, 255)
//                 .uv(1, 0)
//                 .overlayCoords(overlay)
//                 .uv2(light)
//                 .normal(normal, 0, 1, 0)
//                 .endVertex();

//         buffer.vertex(position, halfWidth, -halfHeight, 0)
//                 .color(255, 255, 255, 255)
//                 .uv(1, 1)
//                 .overlayCoords(overlay)
//                 .uv2(light)
//                 .normal(normal, 0, 1, 0)
//                 .endVertex();

//         stack.popPose();
    }
}
