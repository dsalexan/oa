package com.dsalexan.oa.integrations.hardcorerevival.mixins;

import com.dsalexan.oa.OA;
import net.blay09.mods.hardcorerevival.HardcoreRevivalManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HardcoreRevivalManager.class, remap = false)
public class HardcoreRevivalManagerMixin {
    
    // Try different possible method signatures
    @Inject(method = "startRescue", at = @At("HEAD"), cancellable = true)
    private void startRescue(Player player, Player target, CallbackInfo ci) {
//        ci.cancel();

//        player.sendSystemMessage(Component.literal("[OA/DEBUG/SERVER] Starting rescue through HardcoreRevival (player)"));
    }
}
