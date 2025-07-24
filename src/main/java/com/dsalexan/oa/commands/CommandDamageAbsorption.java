package com.dsalexan.oa.commands;

import com.dsalexan.oa.capabilities.damage_absorption.DamageAbsorptionCapability;
import com.dsalexan.oa.capabilities.damage_absorption.DamageAbsorptionData;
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
import net.minecraftforge.common.util.LazyOptional;

public class CommandDamageAbsorption {
    private static final SuggestionProvider<CommandSourceStack> ACTION_SUGGESTIONS = (ctx, builder) ->
            SharedSuggestionProvider.suggest(new String[]{"mark", "unmark"}, builder);

    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        return Commands.literal("damage_absorption")
                .then(Commands.argument("action", StringArgumentType.word())
                        .suggests(ACTION_SUGGESTIONS)
                        .then(Commands.argument("entity", EntityArgument.player())
                                .executes(CommandDamageAbsorption::handleCommand)));
    }

    private static int handleCommand(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer source = ctx.getSource().getPlayerOrException();

        String action = StringArgumentType.getString(ctx, "action").toLowerCase();
        ServerPlayer target = EntityArgument.getPlayer(ctx, "entity");

        if (source == target) {
            ctx.getSource().sendFailure(Component.literal("You cannot apply damage absorption to yourself."));
            return 0;
        }

        DamageAbsorptionData damageAbsorptionData = DamageAbsorptionCapability.get(source);
        if (damageAbsorptionData == null) {
            ctx.getSource().sendFailure(Component.literal("Damabe absorption capability not found in source."));
            return 0;
        }

        switch (action) {
            case "mark" -> {
                if (damageAbsorptionData.isMarked(target.getUUID())) {
                    ctx.getSource().sendFailure(Component.literal(target.getName().getString() + " is already marked."));
                    return 0;
                }

                damageAbsorptionData.mark(target.getUUID());
                ctx.getSource().sendSuccess(() -> Component.literal("✅ Marked " + target.getName().getString() + " for damage absorption."), true);
                return 1;
            }
            case "unmark" -> {
                if (!damageAbsorptionData.isMarked(target.getUUID())) {
                    ctx.getSource().sendFailure(Component.literal(target.getName().getString() + " is not marked."));
                    return 0;
                }

                damageAbsorptionData.unmark(target.getUUID());
                ctx.getSource().sendSuccess(() -> Component.literal("❌ Unmarked " + target.getName().getString() + " from damage absorption."), true);
                return 1;
            }
            default -> {
                ctx.getSource().sendFailure(Component.literal("Unknown action: " + action));
                return 0;
            }
        }
    }
}
