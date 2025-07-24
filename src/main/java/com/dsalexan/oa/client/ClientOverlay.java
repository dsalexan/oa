package com.dsalexan.oa.client;

import com.dsalexan.oa.OAMod;
import com.dsalexan.oa.config.CommonConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = OAMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientOverlay {
    private static final int PORTRAIT_SIZE = 32;
    private static final int PADDING = 4;

    private static final ResourceLocation PORTRAIT = ResourceLocation.fromNamespaceAndPath(OAMod.MOD_ID, "textures/gui/portrait.png");
    private static final ResourceLocation DAMAGE_ABSORPTION_ICON = ResourceLocation.fromNamespaceAndPath(OAMod.MOD_ID, "textures/gui/damage_absorption_icon.png");


    public static void renderOverlay(ForgeGui forgeGui, GuiGraphics gui, float partialTick, int width, int height) {
        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null || instance.screen != null) return;

        var marked = ClientDamageAbsorptionMarkedEntities.getValidEntries();
        if (marked.isEmpty()) return;

        int x = PADDING, y = PADDING;
        for (Integer entityID : marked.values()) {
            Entity entity = instance.level.getEntity(entityID);
            if (entity == null) return;
            if (!(entity instanceof LivingEntity livingEntity)) continue;

            double distance = instance.player.distanceToSqr(livingEntity);
            double range = CommonConfig.damageAbsorptionRange;
            if (distance > range * range) continue;

            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            float guiScale = Minecraft.getInstance().options.guiScale().get();
            // "Auto" scale; get the actual scale Minecraft is using:
            if (guiScale == 0) guiScale = Minecraft.getInstance().getWindow().calculateScale(
                    Minecraft.getInstance().options.guiScale().get(), // passed as preferred, but can be 0
                    Minecraft.ON_OSX
            );

            int portraitSize = (int)(PORTRAIT_SIZE / guiScale);

            // Draw placeholder portrait (replace with custom)
            gui.blit(
                    PORTRAIT,
                    x, y,
                    0, 0,
                    portraitSize, portraitSize);

            // Draw entity's name
            String name = livingEntity.getName().getString();
            gui.drawString(
                    instance.font,
                    Component.literal(name),
                    x + portraitSize + 2,
                    y + (portraitSize - instance.font.lineHeight) / 2,
                    0xFFFFFF);

            int iconSize = 8; // or 10 for better visibility
            int iconX = x + PORTRAIT_SIZE - iconSize - 2;
            int iconY = y + PORTRAIT_SIZE - iconSize - 2;

            gui.blit(
                    DAMAGE_ABSORPTION_ICON,
                    iconX, iconY,
                    0, 0,
                    iconSize, iconSize,
                    iconSize, iconSize
            );

            y += portraitSize + PADDING;
        }
    }
}