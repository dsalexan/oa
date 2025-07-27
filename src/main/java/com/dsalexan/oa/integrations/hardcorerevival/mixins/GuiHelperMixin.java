package com.dsalexan.oa.integrations.hardcorerevival.mixins;

import net.blay09.mods.hardcorerevival.HardcoreRevival;
import net.blay09.mods.hardcorerevival.client.GuiHelper;
import net.blay09.mods.hardcorerevival.config.HardcoreRevivalConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiHelper.class)
public class GuiHelperMixin {

    @Inject(method = "renderDeathTimer", at = @At("HEAD"), cancellable = true, remap = false)
    private static void renderDeathTimer(GuiGraphics guiGraphics, int width, int height, boolean beingRescued, CallbackInfo ci) {
        if (beingRescued) {
            ci.cancel();
            GuiHelper.renderDeathTimer(guiGraphics, width, height, false);
        }
    }
}
