/*
 * Original work: Bingo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.2 / NeoForge by Big_Jls (with DeepSeek-v4.1-Flash-1017) on 2026-11-08.
 * Changes: Forge 1.20.1 to NeoForge 26.2 port (registration, payloads, data loading,
 * rendering, commands, codecs); upstream ids and namespaces restored.
 *
 * MODIFIED for Minecraft 26.4 / NeoForge on 2026-12-25: rewritten from ArgumentType +
 * ArgumentTypeInfo to the 26.4 SerializableArgument / SerializableArgument.Type system.
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.command.arg;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.MapCodec;
import io.github.noeppi_noeppi.mods.bongo.data.settings.GameSettings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public class GameSettingsArgument implements SerializableArgument.ContextFree<List<Identifier>> {
   private static final MapCodec<GameSettingsArgument> MAP_CODEC = Identifier.CODEC.listOf().fieldOf("games")
      .xmap(list -> new GameSettingsArgument(new HashSet<>(list)), arg -> List.copyOf(arg.games()));
   private static final StreamCodec<RegistryFriendlyByteBuf, GameSettingsArgument> STREAM_CODEC = StreamCodec.of(
      (buf, arg) -> {
         Set<Identifier> ids = arg.games();
         buf.writeVarInt(ids.size());
         for (Identifier id : ids) {
            buf.writeIdentifier(id);
         }
      },
      buf -> {
         int amount = buf.readVarInt();
         Set<Identifier> ids = new HashSet<>();
         for (int i = 0; i < amount; i++) {
            ids.add(buf.readIdentifier());
         }
         return new GameSettingsArgument(ids);
      }
   );
   public static final SerializableArgument.Type<GameSettingsArgument> TYPE = new SerializableArgument.Type<>(MAP_CODEC, STREAM_CODEC);

   @Nullable
   private final Set<Identifier> games;
   private final IdentifierArgument rla = IdentifierArgument.INSTANCE;

   public GameSettingsArgument(@Nullable Set<Identifier> games) {
      this.games = games;
   }

   public static GameSettingsArgument gameSettings() {
      return new GameSettingsArgument(null);
   }

   @Override
   public List<Identifier> parse(StringReader reader) throws CommandSyntaxException {
      List<Identifier> list = new ArrayList<>();

      while (true) {
         reader.skipWhitespace();
         if (!reader.canRead()) {
            return List.copyOf(list);
         }

         Identifier rl = this.rla.parse(reader);
         list.add(rl);
      }
   }

   @Override
   public CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
      StringReader reader = new StringReader(context.getInput());
      reader.setCursor(builder.getStart());
      String theString = reader.getRemaining().toLowerCase();
      String start;
      String current;
      if (theString.contains(" ")) {
         start = theString.substring(0, theString.lastIndexOf(32) + 1);
         current = theString.substring(theString.lastIndexOf(32) + 1);
      } else {
         start = "";
         current = theString;
      }

      for (Identifier rl : this.games()) {
         if (rl.toString().toLowerCase().startsWith(current)) {
            builder.suggest(start + rl);
         }
      }

      return CompletableFuture.completedFuture(builder.build());
   }

   @Override
   public Collection<String> getExamples() {
      List<String> examples = new ArrayList<>();
      for (Identifier rl : this.games()) {
         examples.add(rl.toString());
      }
      return examples;
   }

   private Set<Identifier> games() {
      return this.games == null ? GameSettings.gameSettings() : this.games;
   }

   @Nonnull
   @Override
   public SerializableArgument.Type<? extends SerializableArgument.ContextFree<List<Identifier>>> type() {
      return TYPE;
   }
}
