/*
 * Original work: Bingo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.2 / NeoForge by Big_Jls (with DeepSeek-v4.1-Flash-1017) on 2026-11-08.
 * Changes: Forge 1.20.1 to NeoForge 26.2 port (registration, payloads, data loading,
 * rendering, commands, codecs); upstream ids and namespaces restored.
 *
 * MODIFIED for Minecraft 26.4 / NeoForge on 2026-12-25: uses the 26.4 command arguments
 * (IntegerArgument / BooleanArgument), Commands.hasPermission and the built-in EnumArgument.
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import io.github.noeppi_noeppi.mods.bongo.command.arg.GameSettingsArgument;
import io.github.noeppi_noeppi.mods.bongo.command.arg.GameTasksArgument;
import io.github.noeppi_noeppi.mods.bongo.compat.command.EnumArgument;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class BingoCommands {
   public static void register(RegisterCommandsEvent var0) {
      var0.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("bp").executes(new BackPackCommand()));
      var0.getDispatcher().register((LiteralArgumentBuilder)Commands.literal("tc").executes(new TeamChatCommand()));
      var0.getDispatcher()
         .register(
            (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal(
                                                      "bingo"
                                                   )
                                                   .then(Commands.literal("backpack").executes(new BackPackCommand())))
                                                .then(
                                                   Commands.literal("join")
                                                      .then(
                                                         Commands.argument("team", EnumArgument.enumArgument(DyeColor.class).toBrigadier())
                                                            .executes(new JoinCommand())
                                                      )
                                                ))
                                             .then(Commands.literal("leave").executes(new LeaveCommand())))
                                          .then(
                                             ((LiteralArgumentBuilder)Commands.literal("create")
                                                   .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)))
                                                .then(
                                                   ((RequiredArgumentBuilder)Commands.argument("tasks", GameTasksArgument.gameTasks().toBrigadier())
                                                         .executes(new CreateCommand()))
                                                      .then(Commands.argument("settings", GameSettingsArgument.gameSettings().toBrigadier()).executes(new CreateCommand()))
                                                )
                                          ))
                                       .then(((LiteralArgumentBuilder)Commands.literal("start")
                                                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)))
                                             .executes(new StartCommand())))
                                    .then(
                                       ((LiteralArgumentBuilder)Commands.literal("stop")
                                             .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)))
                                          .executes(new StopCommand())
                                    ))
                                 .then(
                                    ((LiteralArgumentBuilder)Commands.literal("spread")
                                          .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)))
                                       .then(Commands.argument("amount", IntegerArgument.integer(1, 16)).executes(new SpreadCommand()))
                                 ))
                              .then(Commands.literal("teams").executes(new TeamsCommand())))
                           .then(Commands.literal("teamchat").executes(new TeamChatCommand())))
                        .then(
                           ((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("dump")
                                    .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)))
                                 .executes(new DumpCommand()))
                              .then(Commands.argument("everything", BooleanArgument.bool()).executes(new DumpCommand()))
                        ))
                     .then(Commands.literal("teleport").then(Commands.argument("target", EntityArgument.player()).executes(new TeleportCommand()))))
                  .then(Commands.literal("tp").then(Commands.argument("target", EntityArgument.player()).executes(new TeleportCommand()))))
               .then(Commands.literal("emergency").executes(new EmergencyCommand()))
         );
   }
}
