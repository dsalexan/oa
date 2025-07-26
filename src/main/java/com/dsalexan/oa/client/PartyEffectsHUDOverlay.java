package com.dsalexan.oa.client;

import com.dsalexan.oa.OA;
import com.dsalexan.oa.modules.party.PartyEffectType;
import com.dsalexan.oa.modules.party.PartyManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

/**
 * HUD overlay for displaying incoming party effects.
 */
@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = OA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PartyEffectsHUDOverlay {
    private static final ResourceLocation DAMAGE_ABSORPTION_ICON = ResourceLocation.fromNamespaceAndPath(OA.MOD_ID, "textures/gui/damage_absorption_icon_2.png");
    private static final int ICON_WIDTH = 8;
    private static final int ICON_HEIGHT = 8;
    private static final int ICON_SPACING = 1;

    public static void renderOverlay(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null || instance.level == null || instance.screen != null) return;

        if (instance.options.hideGui) return;
        if (!gui.shouldDrawSurvivalElements()) return;
        if (!ClientPartyData.isInAParty()) return;

        // Get all incoming party effects
        Set<PartyEffectType> incomingPartyEffects = ClientPartyData.getIncomingPartyEffects();
        if (incomingPartyEffects.isEmpty()) return;

        int vanillaHeight = graphics.guiHeight() - gui.leftHeight;
        int screenWidth = graphics.guiWidth();
        int x = (screenWidth / 2) - 91;
        int y = vanillaHeight;

        // Render each incoming party effect horizontally
        int offsetX = 0;
        for (PartyEffectType effectType : incomingPartyEffects) {
            // Render icon
            graphics.blit(DAMAGE_ABSORPTION_ICON, x + offsetX, y, ICON_WIDTH, ICON_HEIGHT, 0, 0, ICON_WIDTH, ICON_HEIGHT, ICON_WIDTH, ICON_HEIGHT);
            
            // Move to next position
            offsetX += ICON_WIDTH + ICON_SPACING;
        }

        // Update right/left height
        gui.leftHeight += 10;
    }
}