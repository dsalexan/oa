package com.dsalexan.oa.client;

import com.dsalexan.oa.OA;
import com.dsalexan.oa.config.CommonConfig;
import com.dsalexan.oa.modules.party.PartyManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

@Mod.EventBusSubscriber(modid = OA.MOD_ID, value = Dist.CLIENT)
public class PartyProtectionOverlay {
    public static void renderPartyProtectionOverlay(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft instance = Minecraft.getInstance();
        if (instance.player == null || instance.level == null) return;
        
        // Check if party-based damage absorption is enabled
        if (!CommonConfig.damageAbsorptionInPartyEnabled) return;
        
        Player player = instance.player;
        
        // Check if player is in a party
        if (!PartyManager.isInAParty(player.getUUID())) return;
        
        // Find nearby party members that can protect
        List<Player> nearbyProtectors = player.level().getEntitiesOfClass(Player.class,
                player.getBoundingBox().inflate(CommonConfig.damageAbsorptionRange),
                protector -> {
                    // Must be a different player
                    if (protector == player) return false;
                    
                    // Must be in the same party
                    if (!PartyManager.isInAParty(protector.getUUID())) return false;
                    
                    // Must have damage absorption attribute
                    double damageAbsorptionValue = protector.getAttributeValue(com.dsalexan.oa.ModAttributes.DAMAGE_ABSORPTION.get());
                    if (damageAbsorptionValue <= 0) return false;
                    
                    // Check if they're in the same party
                    return PartyManager.getParty(player.getUUID()) == PartyManager.getParty(protector.getUUID());
                });
        
        if (nearbyProtectors.isEmpty()) return;
        
        // Render protection indicator
        int x = screenWidth / 2 - 50;
        int y = screenHeight - 60;
        
        // Background
        guiGraphics.fill(x - 2, y - 2, x + 102, y + 12, 0x80000000);
        
        // Text
        String protectionText = "§a🛡️ " + Component.translatable("oa.party.protection.active").getString();
        guiGraphics.drawString(instance.font, protectionText, x, y, 0xFFFFFFFF);
        
        // Show number of protectors
        String protectorText = "§7" + Component.translatable("oa.party.protection.protectors", nearbyProtectors.size()).getString();
        guiGraphics.drawString(instance.font, protectorText, x, y + 10, 0xFFFFFFFF);
    }
} 