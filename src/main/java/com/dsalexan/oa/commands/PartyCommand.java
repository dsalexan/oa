package com.dsalexan.oa.commands;

import java.util.UUID;

import com.dsalexan.oa.modules.party.PartyManager;
import com.dsalexan.oa.modules.party.PartyMessageManager;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Handles party-related commands for players.
 * This class provides the "/party" command with subcommands for creating, leaving, inviting, and accepting party invites.
 * The command allows players to manage their party membership through chat commands.
 */
public class PartyCommand {
    /** Suggestion provider for party command subcommands */
    private static final SuggestionProvider<CommandSourceStack> SUBCOMANDS = (ctx, builder) ->
            SharedSuggestionProvider.suggest(new String[]{"create", "leave", "invite", "accept", "list"}, builder);

    /**
     * Registers the party command with the command dispatcher.
     * Creates a literal command "party" with various subcommands:
     * - "create" and "leave" (no additional arguments)
     * - "invite" (requires a player argument)
     * - "accept" (player argument is optional)
     * 
     * @return A LiteralArgumentBuilder configured for the party command
     */
    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        return Commands.literal("party")
                .then(Commands.argument("action", StringArgumentType.word())
                        .suggests(SUBCOMANDS)
                        .executes(PartyCommand::handleCommand)
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(PartyCommand::handleCommandWithPlayer)));
    }
    
    /**
     * Handles the execution of party commands that don't require a player argument.
     * Processes the action argument and performs the corresponding party operation.
     * 
     * @param context The command context containing the source and arguments
     * @return 1 if the command executed successfully, 0 if it failed
     * @throws CommandSyntaxException if the command source is not a player
     */
    private static int handleCommand(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        UUID playerUUID = player.getUUID();
        String action = StringArgumentType.getString(context, "action");

        switch (action.toLowerCase()) {
            case "create" -> {
                if (PartyManager.isInAParty(playerUUID)) {
                    PartyMessageManager.sendAlreadyInPartyMessage(playerUUID);
                    return 0;
                }
                if (PartyManager.createParty(playerUUID)) {
                    PartyMessageManager.sendPartyCreatedMessage(playerUUID);
                    return 1;
                } else {
                    PartyMessageManager.sendPartyCreationFailedMessage(playerUUID);
                    return 0;
                }
            }
            case "leave" -> {
                if (!PartyManager.isInAParty(playerUUID)) {
                    PartyMessageManager.sendNotInPartyMessage(playerUUID);
                    return 0;
                }
                PartyManager.leaveParty(playerUUID);
                return 1;
            }
            case "invite" -> {
                context.getSource().sendFailure(Component.literal("This action requires a player argument. Use '/party invite <player>'."));
                return 0;
            }
            case "accept" -> {
                if (PartyManager.isInAParty(playerUUID)) {
                    PartyMessageManager.sendAlreadyInPartyMessage(playerUUID);
                    return 0;
                }
                if (PartyManager.acceptInvite(playerUUID)) {
                    return 1;
                } else {
                    // Check if there are multiple invites
                    long inviteCount = PartyManager.getPendingInviteCount(playerUUID);
                    if (inviteCount > 1) {
                        PartyMessageManager.sendMultipleInvitesMessage(playerUUID);
                    } else {
                        PartyMessageManager.sendNoValidInviteMessage(playerUUID);
                    }
                    return 0;
                }
            }
            case "list" -> {
                if (!PartyManager.isInAParty(playerUUID)) {
                    PartyMessageManager.sendNotInPartyMessage(playerUUID);
                    return 0;
                }
                PartyMessageManager.sendPartyMembersList(playerUUID);
                return 1;
            }
            default -> {
                context.getSource().sendFailure(Component.literal("Unknown action. Use 'create', 'leave', 'invite <player>', 'accept [player]', or 'list'."));
                return 0;
            }
        }
    }

    /**
     * Handles the execution of party commands that require a player argument.
     * Processes the action and player arguments and performs the corresponding party operation.
     * 
     * @param context The command context containing the source and arguments
     * @return 1 if the command executed successfully, 0 if it failed
     * @throws CommandSyntaxException if the command source is not a player or the target player is invalid
     */
    private static int handleCommandWithPlayer(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        UUID playerUUID = player.getUUID();
        String action = StringArgumentType.getString(context, "action");
        ServerPlayer targetPlayer = EntityArgument.getPlayer(context, "player");
        UUID targetUUID = targetPlayer.getUUID();

        switch (action.toLowerCase()) {
            case "invite" -> {
                if (!PartyManager.isInAParty(playerUUID)) {
                    PartyMessageManager.sendNotInPartyMessage(playerUUID);
                    return 0;
                }
                if (playerUUID.equals(targetUUID)) {
                    PartyMessageManager.sendCannotInviteSelfMessage(playerUUID);
                    return 0;
                }
                if (PartyManager.isInAParty(targetUUID)) {
                    PartyMessageManager.sendTargetAlreadyInPartyMessage(playerUUID, targetUUID);
                    return 0;
                }
                if (PartyManager.sendInvite(playerUUID, targetUUID)) {
                    PartyMessageManager.sendInviteSentMessage(playerUUID, targetUUID);
                    PartyMessageManager.sendInviteReceivedMessage(targetUUID, playerUUID);
                    return 1;
                } else {
                    PartyMessageManager.sendInviteFailedMessage(playerUUID);
                    return 0;
                }
            }
            case "accept" -> {
                if (PartyManager.isInAParty(playerUUID)) {
                    PartyMessageManager.sendAlreadyInPartyMessage(playerUUID);
                    return 0;
                }
                if (playerUUID.equals(targetUUID)) {
                    PartyMessageManager.sendCannotAcceptSelfMessage(playerUUID);
                    return 0;
                }
                if (PartyManager.acceptInviteFromPlayer(playerUUID, targetUUID)) {
                    return 1;
                } else {
                    PartyMessageManager.sendNoValidInviteFromPlayerMessage(playerUUID, targetUUID);
                    return 0;
                }
            }
            default -> {
                context.getSource().sendFailure(Component.literal("Unknown action. Use 'invite <player>' or 'accept [player]'."));
                return 0;
            }
        }
    }
}
