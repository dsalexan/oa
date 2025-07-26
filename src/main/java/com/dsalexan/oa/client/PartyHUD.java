package com.dsalexan.oa.client;

import com.dsalexan.oa.OA;
import com.dsalexan.oa.config.CommonConfig;
import com.dsalexan.oa.modules.party.PartyEffectType;
import com.dsalexan.oa.client.ClientPartyData;
import com.dsalexan.oa.utils.DistanceUtils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = OA.MOD_ID, value = Dist.CLIENT)
public class PartyHUD {
    private record PartyMemberInfo(Player player, int distance) {}

    private static final Minecraft instance = Minecraft.getInstance();

    private static final ResourceLocation PARTY_MEMBER_ICON = ResourceLocation.fromNamespaceAndPath(OA.MOD_ID, "textures/gui/party_member_icon_8.png");
    private static final int ICON_HEIGHT = 8;
    private static final int ICON_WIDTH = 8;
    
    private static final ResourceLocation DAMAGE_ABSORPTION_ICON = ResourceLocation.fromNamespaceAndPath(OA.MOD_ID, "textures/gui/damage_absorption_icon_2.png");
    private static final int ICON_SPACING = 1;

    @SubscribeEvent
    public static void onRenderGUIOverlay(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay().id().equals(net.minecraft.client.gui.screens.inventory.InventoryScreen.INVENTORY_LOCATION)) return;

        LocalPlayer player = instance.player;
        if (player == null || instance.level == null) return;

        if (!ClientPartyData.isInAParty()) return; 

        // Collect party members and separate by distance tiers
        List<PartyMemberInfo> withinXpDistance = new ArrayList<>();
        List<PartyMemberInfo> veryDistantMembers = new ArrayList<>();
        
        for (UUID memberUUID : ClientPartyData.getMemberUUIDs()) {
            if (memberUUID.equals(player.getUUID())) continue;

            Player otherPlayer = instance.level.getPlayerByUUID(memberUUID);
            if (otherPlayer != null) {
                int distance = DistanceUtils.getDistanceBetweenPlayers(player, otherPlayer);
                if (distance >= 0) { // Only add if distance calculation was successful
                    PartyMemberInfo memberInfo = new PartyMemberInfo(otherPlayer, distance);
                    
                    if (distance > CommonConfig.partyXpShareDistanceThreshold) veryDistantMembers.add(memberInfo);
                    else withinXpDistance.add(memberInfo);
                }
            }
        }
        
        // Sort within XP distance alphabetically, very distant separately
        withinXpDistance.sort(Comparator.comparing(memberInfo -> memberInfo.player().getName().getString(), String.CASE_INSENSITIVE_ORDER));
        veryDistantMembers.sort(Comparator.comparing(memberInfo -> memberInfo.player().getName().getString(), String.CASE_INSENSITIVE_ORDER));

        int x = 10;
        int y = 10;
        int lineHeight = 12;

        // Render players within XP distance (sorted alphabetically)
        for (PartyMemberInfo memberInfo : withinXpDistance) {
            Player otherPlayer = memberInfo.player();
            String name = otherPlayer.getName().getString();
            int distance = memberInfo.distance();

            int offsetX = 0;

            // Render party member icon
            event.getGuiGraphics().blit(
                    PARTY_MEMBER_ICON,       // texture
                    x + offsetX, y,             // screen position
                    0, 0,             // texture U/V
                    ICON_WIDTH, ICON_HEIGHT,             // width/height on screen
                    ICON_WIDTH, ICON_HEIGHT              // texture size
            );
            offsetX += ICON_WIDTH + ICON_SPACING;

            // Render outgoing party effects icons
            Set<PartyEffectType> outgoingPartyEffects = ClientPartyData.getOutgoingPartyEffects(player.getUUID(), otherPlayer.getUUID());
            for (PartyEffectType effectType : outgoingPartyEffects) {
                ResourceLocation icon;
                switch (effectType) {
                    case DAMAGE_ABSORPTION:
                        icon = DAMAGE_ABSORPTION_ICON;
                        break;
                    default:
                        icon = PARTY_MEMBER_ICON;
                        break;
                }

                event.getGuiGraphics().blit(
                        icon,
                        x + offsetX, y,
                        0, 0,
                        ICON_WIDTH, ICON_HEIGHT,
                        ICON_WIDTH, ICON_HEIGHT
                );
                offsetX += ICON_WIDTH + ICON_SPACING;
            }

            offsetX += ICON_SPACING;
            
            String baseText = "";
            baseText = MessageFormat.format("{0}", name);
            event.getGuiGraphics().drawString(instance.font, Component.literal(baseText), x + offsetX, y, 0xFFFFFF);

            // Render XP notification if it exists
            int totalXP = ClientPartyData.getTotalXPFromPlayer(otherPlayer.getUUID());
            if (totalXP != 0) {
                offsetX += instance.font.width(baseText + " ");

                String xpText = (totalXP > 0 ? "↑" : "↓") + Math.abs(totalXP) + " XP";
                int color = totalXP > 0 ? 0x00FF00 : 0xFF0000;  // Green for positive, red for negative
                event.getGuiGraphics().drawString(instance.font, Component.literal(xpText), x + offsetX, y, color);
            }

            y += lineHeight;
        }
        
        // Render very distant members (dimmed name at the end)
        for (PartyMemberInfo memberInfo : veryDistantMembers) {
            Player otherPlayer = memberInfo.player();
            String name = otherPlayer.getName().getString();
            Component line = Component.literal(name);
            event.getGuiGraphics().drawString(instance.font, line, x, y, 0x666666); // Dimmed gray color
            y += lineHeight;
        }
    }
}
