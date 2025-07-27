package com.dsalexan.oa.integrations.hardcorerevival.mixins;

import net.blay09.mods.hardcorerevival.client.GuiHelper;
import net.blay09.mods.hardcorerevival.client.KnockoutScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KnockoutScreen.class)
public class KnockoutScreenMixin extends Screen {
    @Shadow(remap = false)
    private Button buttonDie;

    @Shadow(remap = false)
    private float enableButtonTimer;

    protected KnockoutScreenMixin() { super(Component.translatable("gui.hardcorerevival.knocked_out")); }

    @Inject(method = "render", at = @At("HEAD"))
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null) buttonDie.visible = false;
        else {
            enableButtonTimer += partialTicks;
            if (enableButtonTimer >= 40) {
                buttonDie.active = true;
                buttonDie.setMessage(Component.translatable("gui.hardcorerevival.die", ""));
            } else if (enableButtonTimer >= 30)
                buttonDie.setMessage(Component.translatable("gui.hardcorerevival.die", "..."));
            else if (enableButtonTimer >= 20)
                buttonDie.setMessage(Component.translatable("gui.hardcorerevival.die", ".."));
            else if (enableButtonTimer >= 10)
                buttonDie.setMessage(Component.translatable("gui.hardcorerevival.die", "."));

            GuiHelper.renderKnockedOutTitle(guiGraphics, width);
            GuiHelper.renderDeathTimer(guiGraphics, width, height, false);
        }

        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }
}
