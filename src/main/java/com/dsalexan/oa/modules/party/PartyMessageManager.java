package com.dsalexan.oa.modules.party;

import com.dsalexan.oa.PlayerNameCache;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.text.MessageFormat;
import java.util.UUID;

/**
 * Manages all party-related messages and notifications.
 * Centralizes message sending to ensure consistency and proper formatting.
 */
public class PartyMessageManager {
    
    // #region Party Creation Messages
    
    /**
     * Sends party creation success message to the creator.
     */
    public static void sendPartyCreatedMessage(UUID creatorUUID) {
        sendToPlayer(creatorUUID, "§aParty created! §7You are now the party leader.");
    }
    
    /**
     * Sends party creation failure message to the creator.
     */
    public static void sendPartyCreationFailedMessage(UUID creatorUUID) {
        sendToPlayer(creatorUUID, "§cFailed to create party. §7You may already be in a party.");
    }
    
    // #endregion
    
    // #region Party Join/Leave Messages
    
    /**
     * Sends party join notification to all party members.
     */
    public static void sendPlayerJoinedPartyMessage(Party party, UUID joiningPlayerUUID) {
        String cachedPlayerName = PlayerNameCache.fromUUID(joiningPlayerUUID);
        String message = MessageFormat.format("§b{0} §bhas joined your party!", cachedPlayerName != null ? cachedPlayerName : "(Unknown)");
        sendToPartyExcept(party, joiningPlayerUUID, message);
    }
    
    /**
     * Sends confirmation message to the player who joined.
     */
    public static void sendJoinedPartyMessage(UUID joiningPlayerUUID, UUID leaderUUID) {
        String cachedPlayerName = PlayerNameCache.fromUUID(leaderUUID);
        String message = MessageFormat.format("§aYou have joined §e{0}'s §aparty!", cachedPlayerName != null ? cachedPlayerName : "(Unknown)");
        sendToPlayer(joiningPlayerUUID, message);
    }
    
    /**
     * Sends party leave notification to remaining party members.
     */
    public static void sendPlayerLeftPartyMessage(Party party, UUID leavingPlayerUUID) {
        String cachedPlayerName = PlayerNameCache.fromUUID(leavingPlayerUUID);
        String message = MessageFormat.format("§6{0} §6has left the party.", cachedPlayerName != null ? cachedPlayerName : "(Unknown)");
        sendToParty(party, message, false);
    }
    
    /**
     * Sends confirmation message to the player who left.
     */
    public static void sendLeftPartyMessage(UUID leavingPlayerUUID, UUID leaderUUID) {
        String cachedPlayerName = PlayerNameCache.fromUUID(leaderUUID);
        String message = MessageFormat.format("§6You have left §e{0}'s §6party.", cachedPlayerName != null ? cachedPlayerName : "(Unknown)");
        sendToPlayer(leavingPlayerUUID, message);
    }
    
    /**
     * Sends party disbanded message to all party members.
     */
    public static void sendPartyDisbandedMessage(Party party) {
        sendToParty(party, "§cYour party has been disbanded.", false);
    }
    
    // #endregion
    
    // #region Party Invite Messages
    
    /**
     * Sends invite sent confirmation to the sender.
     */
    public static void sendInviteSentMessage(UUID senderUUID, UUID targetUUID) {
        String cachedPlayerName = PlayerNameCache.fromUUID(targetUUID);
        String message = MessageFormat.format("§aInvitation sent to §e{0}§a!", cachedPlayerName != null ? cachedPlayerName : "(Unknown)");
        sendToPlayer(senderUUID, message);
    }
    
    /**
     * Sends invite received notification to the target player.
     */
    public static void sendInviteReceivedMessage(UUID targetUUID, UUID senderUUID) {
        String cachedSenderName = PlayerNameCache.fromUUID(senderUUID);
        String message = MessageFormat.format("§bYou have been invited to join a party by §e{0}§b! §7Use §f'/party accept' §7to join.", cachedSenderName != null ? cachedSenderName : "(Unknown)");
        sendToPlayer(targetUUID, message);
    }
    
    /**
     * Sends invite expired message to the target player.
     */
    public static void sendInviteExpiredMessage(UUID targetUUID, UUID senderUUID) {
        String cachedSenderName = PlayerNameCache.fromUUID(senderUUID);
        String message = MessageFormat.format("§cYour party invite from §e{0} §chas expired.", cachedSenderName != null ? cachedSenderName : "(Unknown)");
        sendToPlayer(targetUUID, message);
    }
    
    /**
     * Sends invite accepted notification to the party leader.
     */
    public static void sendInviteAcceptedMessage(UUID leaderUUID, UUID acceptedPlayerUUID) {
        String cachedPlayerName = PlayerNameCache.fromUUID(acceptedPlayerUUID);
        String message = MessageFormat.format("§a{0} §ahas joined your party!", cachedPlayerName != null ? cachedPlayerName : "(Unknown)");
        sendToPlayer(leaderUUID, message);
    }
    
    // #endregion
    
    // #region Error Messages
    
    /**
     * Sends "already in party" error message.
     */
    public static void sendAlreadyInPartyMessage(UUID playerUUID) {
        sendToPlayer(playerUUID, "§cYou are already in a party.");
    }
    
    /**
     * Sends "not in party" error message.
     */
    public static void sendNotInPartyMessage(UUID playerUUID) {
        sendToPlayer(playerUUID, "§cYou are not in a party.");
    }
    
    /**
     * Sends "target already in party" error message.
     */
    public static void sendTargetAlreadyInPartyMessage(UUID senderUUID, UUID targetUUID) {
        String cachedPlayerName = PlayerNameCache.fromUUID(targetUUID);
        String message = MessageFormat.format("§c§e{0} §cis already in a party.", cachedPlayerName != null ? cachedPlayerName : "(Unknown)");
        sendToPlayer(senderUUID, message);
    }
    
    /**
     * Sends "cannot invite self" error message.
     */
    public static void sendCannotInviteSelfMessage(UUID playerUUID) {
        sendToPlayer(playerUUID, "§cYou cannot invite yourself to a party.");
    }
    
    /**
     * Sends "cannot accept self" error message.
     */
    public static void sendCannotAcceptSelfMessage(UUID playerUUID) {
        sendToPlayer(playerUUID, "§cYou cannot accept an invite from yourself.");
    }
    
    /**
     * Sends "multiple invites" error message.
     */
    public static void sendMultipleInvitesMessage(UUID playerUUID) {
        sendToPlayer(playerUUID, "§eYou have multiple pending invitations. §7Please specify which one to accept: §f'/party accept <player>'§7.");
    }
    
    /**
     * Sends "no valid invite" error message.
     */
    public static void sendNoValidInviteMessage(UUID playerUUID) {
        sendToPlayer(playerUUID, "§cNo valid invitation found or invitation has expired.");
    }
    
    /**
     * Sends "no valid invite from specific player" error message.
     */
    public static void sendNoValidInviteFromPlayerMessage(UUID playerUUID, UUID fromPlayerUUID) {
        String cachedPlayerName = PlayerNameCache.fromUUID(fromPlayerUUID);
        String message = MessageFormat.format("§cNo valid invitation found from §e{0} §cor invitation has expired.", cachedPlayerName != null ? cachedPlayerName : "(Unknown)");
        sendToPlayer(playerUUID, message);
    }
    
    /**
     * Sends "invite failed" error message.
     */
    public static void sendInviteFailedMessage(UUID senderUUID) {
        sendToPlayer(senderUUID, "§cFailed to send invitation.");
    }
    
    /**
     * Sends party members list to the requesting player.
     */
    public static void sendPartyMembersList(UUID playerUUID) {
        Party party = PartyManager.getParty(playerUUID);
        if (party == null) {
            sendNotInPartyMessage(playerUUID);
            return;
        }
        
        StringBuilder message = new StringBuilder("§bParty Members: §7");
        boolean first = true;
        for (UUID memberUUID : party.getMembers()) {
            if (!first) message.append("§7, ");

            String memberName = PlayerNameCache.fromUUID(memberUUID);
            if (memberName == null) memberName = "§7§o(Offline)";
            if (memberUUID.equals(party.getLeader())) message.append("§e").append(memberName).append(" §6(Leader)");
            else message.append("§f").append(memberName);
            
            first = false;
        }
        
        sendToPlayer(playerUUID, message.toString());
    }
    
    // #endregion
    
    // #region Helper Methods
    
    /**
     * Sends a message to a specific player.
     */
    private static void sendToPlayer(UUID playerUUID, String message) {
        ServerPlayer player = ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayer(playerUUID);
        if (player != null) {
            player.sendSystemMessage(Component.literal(message));
        }
    }
    
    /**
     * Sends a message to a party.
     */
    private static void sendToParty(Party party, String message, boolean onlyToLeader) {
        if (onlyToLeader) {
            sendToPlayer(party.getLeader(), message);
        } else {
            for (UUID member : party.getMembers()) {
                sendToPlayer(member, message);
            }
        }
    }

    /**
     * Sends a message to a party except for a specific player.
     */
    private static void sendToPartyExcept(Party party, UUID playerUUID, String message) {
        for (UUID member : party.getMembers()) {
            if (member.equals(playerUUID)) continue;
            sendToPlayer(member, message);
        }
    }

    // #endregion
} 