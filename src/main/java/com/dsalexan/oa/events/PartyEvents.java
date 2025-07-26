package com.dsalexan.oa.events;

import com.dsalexan.oa.OA;
import com.dsalexan.oa.config.CommonConfig;
import com.dsalexan.oa.modules.party.Party;
import com.dsalexan.oa.modules.party.PartyEffectsManager;
import com.dsalexan.oa.modules.party.PartyManager;
import com.dsalexan.oa.network.NetworkHandler;
import com.dsalexan.oa.network.party.S2CPartyXPNotificationPacket;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = OA.MOD_ID)
public class PartyEvents {
    private static int partyEffectsSyncTickCounter = 0;
    private static final int PARTY_EFFECTS_SYNC_TICK_INTERVAL = 20; // 1 second

    private static int partyExpiredInvitesSyncTickCounter = 0;
    private static final int PARTY_EXPIRED_INVITES_SYNC_TICK_INTERVAL = 20; // 1 second

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        var server = event.getServer();
        
        partyExpiredInvitesSyncTickCounter++;
        if (partyExpiredInvitesSyncTickCounter >= PARTY_EXPIRED_INVITES_SYNC_TICK_INTERVAL) {
            partyExpiredInvitesSyncTickCounter = 0;
            PartyManager.syncExpiredPendingInvites(server);
        }

        partyEffectsSyncTickCounter++;
        if (partyEffectsSyncTickCounter >= PARTY_EFFECTS_SYNC_TICK_INTERVAL) {
            partyEffectsSyncTickCounter = 0;
            PartyEffectsManager.syncPartyEffectsForAllPlayers(server);
        }
    }

    /**
     * Syncs party data to a player when they log in.
     * This ensures the client has the correct party information.
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        
        // Sync party data to the newly logged-in player
        PartyManager.syncPartyToPlayer(player.getUUID());
        
        // Sync party effects for the player
        PartyEffectsManager.syncPartyEffectsForPlayer(player);
    }

    /**
     * Handles XP sharing when a player gains XP.
     * @param event The XP change event
     */
    @SubscribeEvent
    public static void onPlayerGainXP(PlayerXpEvent.XpChange event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || event.getAmount() <= 0) return;

        Party party = PartyManager.getParty(player.getUUID());
        if (party == null) return;

        double shareFactor = CommonConfig.partyXpShareFactor;
        if (shareFactor <= 0) return;

        int radius = CommonConfig.partyXpShareDistanceThreshold;

        // Get nearby party members (including self)
        Set<UUID> nearbyMembers = PartyManager.getMembersWithinDistance(player, party, radius);
        int count = nearbyMembers.size();
        if (count <= 1) return; // No one to share with

        int totalXP = event.getAmount();
        int sharedXP = (int) (totalXP * shareFactor);
        int keptXP = totalXP - sharedXP;

        // Set the amount the original player keeps
        event.setAmount(keptXP);
        
        // Give split XP to everyone within range (handle rounding)
        int share = sharedXP / count;
        int remainder = sharedXP % count;  // Distribute remainder to first few players
        int playerIndex = 0;
        for (UUID memberUUID : nearbyMembers) {
            Player member = player.level().getPlayerByUUID(memberUUID);
            if (member != null) {
                int actualShare = share + (playerIndex < remainder ? 1 : 0);  // Distribute remainder
                member.giveExperiencePoints(actualShare);
                
                NetworkHandler.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) member),
                    new S2CPartyXPNotificationPacket(player.getUUID(), actualShare));
            }
            playerIndex++;
        }
    }
}
