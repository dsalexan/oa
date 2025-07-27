package com.dsalexan.oa.integrations.hardcorerevival.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;

public class HardcoreRevivalOverlay {
    public static void renderOverlay(ForgeGui gui, GuiGraphics graphics, float partialTicks, int width, int height) {
        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null || instance.level == null) return;

        // Draw text at specific coordinates
        graphics.drawString(
            instance.font, 
            Component.literal("Your text here"), 
            10,  // x position
            10,  // y position
            0xFFFFFF  // color (white)
        );

    }
}
