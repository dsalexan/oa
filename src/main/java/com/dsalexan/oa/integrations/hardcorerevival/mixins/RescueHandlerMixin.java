package com.dsalexan.oa.integrations.hardcorerevival.mixins;

import com.dsalexan.oa.integrations.hardcorerevival.network.S2CHardcoreRevivalRescueProcessPacket;
import com.dsalexan.oa.integrations.irons_spellbooks.spells.SpellRegistry;
import com.dsalexan.oa.network.NetworkHandler;
import net.blay09.mods.hardcorerevival.HardcoreRevival;
import net.blay09.mods.hardcorerevival.capability.HardcoreRevivalData;
import net.blay09.mods.hardcorerevival.config.HardcoreRevivalConfig;
import net.blay09.mods.hardcorerevival.handler.KnockoutSyncHandler;
import net.blay09.mods.hardcorerevival.handler.RescueHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RescueHandler.class)
public class RescueHandlerMixin {

    @Inject(method = "onPlayerTick", at = @At("HEAD"), cancellable = true, remap = false)
    private static void onPlayerTick(ServerPlayer player, CallbackInfo ci) {
        ci.cancel();

//        player.sendSystemMessage(Component.literal("[OA/DEBUG/SERVER] RescueHandle > onPlayerTick"));

        HardcoreRevivalData revivalData = HardcoreRevival.getManager().getRevivalData(player);
        Player rescueTarget = revivalData.getRescueTarget();
        if (rescueTarget == null) return;

        // Stop rescuing if the target logged out
        //      DONE at RevivifySpell

        // Stop rescuing if the player is out of range
        //      DONE at RevivifySpell

        // Update rescue time for caster
        int rescueTime = revivalData.getRescueTime() + 1;
        revivalData.setRescueTime(rescueTime);

        // Delay death while rescuing
        HardcoreRevivalData rescueTargetData = HardcoreRevival.getRevivalData(rescueTarget);
        final int knockoutTicksPassed = rescueTargetData.getKnockoutTicksPassed();
        rescueTargetData.setKnockoutTicksPassed(knockoutTicksPassed - 1);

        // TODO: Get spell level from somewhere, maybe I will have to inject in revivalData
        int spellLevel = 1;
//        int maxRescueActionTicks = HardcoreRevivalConfig.getActive().rescueActionTicks;
        int maxRescueActionTicks = SpellRegistry.REVIVIFY.get().getEffectiveCastTime(spellLevel, player);

        // if (rescueTime >= maxRescueActionTicks) HardcoreRevival.getManager().finishRescue(player);
        //      DONE at RevivifySpell

        // NOTE: This could be one in onServerCastTick at the spell. Ponder this.
        // I think this is here to update the progress every 4 ticks
        int step = maxRescueActionTicks / 4;
        if (rescueTime % step == 0) {

            // Sync rescue progress with target
            float progress = (float) rescueTime / (float) maxRescueActionTicks;
            NetworkHandler.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) rescueTarget),
                    new S2CHardcoreRevivalRescueProcessPacket(rescueTarget.getId(), progress));

            // Sync knockout with target
            KnockoutSyncHandler.sendHardcoreRevivalData(rescueTarget, rescueTarget, rescueTargetData, true);
        }
    }
}
