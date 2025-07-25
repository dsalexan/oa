package com.dsalexan.oa.client;

import com.dsalexan.oa.OAMod;
import com.dsalexan.oa.capabilities.damage_absorption.DamageAbsorptionCapability;
import com.dsalexan.oa.config.CommonConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.text.MessageFormat;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = OAMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DamageAbsorptionClientOverlay {
    private static final int PORTRAIT_SIZE = 32;
    private static final int PADDING = 4;

    private static final int ICON_SIZE = 7;

    private static final ResourceLocation PORTRAIT = ResourceLocation.fromNamespaceAndPath(OAMod.MOD_ID, "textures/gui/portrait.png");
    private static final ResourceLocation DAMAGE_ABSORPTION_ICON = ResourceLocation.fromNamespaceAndPath(OAMod.MOD_ID, "textures/gui/damage_absorption_icon.png");

    public static void renderMarkedEntitiesOverlay(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null || instance.screen != null || instance.level == null) return;

        if (!DamageAbsorptionCapability.has(instance.player)) return;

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
            graphics.blit(
                    PORTRAIT,
                    x, y,
                    0, 0,
                    portraitSize, portraitSize);

            // Draw entity's name
            String name = livingEntity.getName().getString();
            graphics.drawString(
                    instance.font,
                    Component.literal(name),
                    x + portraitSize + 2,
                    y + (portraitSize - instance.font.lineHeight) / 2,
                    0xFFFFFF);

            y += portraitSize + PADDING;
        }
    }

    public static void renderArmorHUDOverlay(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null || instance.screen != null) return;

        if (instance.options.hideGui) return;
        if (!gui.shouldDrawSurvivalElements()) return;

        System.out.println("Self: " + instance.player.getUUID());
        ClientDamageAbsorptionMarkedEntities.logAllEntries();
        if (!ClientDamageAbsorptionMarkedEntities.isMarked(instance.player.getUUID())) return;

        int vanillaHeight = graphics.guiHeight() - gui.leftHeight;
        int screenWidth = graphics.guiWidth();
        int x = (screenWidth / 2) - 91;
        int y = vanillaHeight;

        graphics.blit(DAMAGE_ABSORPTION_ICON, x, y, ICON_SIZE, ICON_SIZE, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);

        // Update right/left height
        gui.leftHeight += 10;
    }
}