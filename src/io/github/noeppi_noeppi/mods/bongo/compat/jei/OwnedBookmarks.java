/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.noeppi_noeppi.mods.bongo.BingoMod;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Persists which JEI bookmarks were added by Bongo. JEI stores bookmarks per
 * world name (config/jei/world/...); if a world is deleted and a new world with
 * the same name is created before JEI flushed the cleanup, Bongo would have no
 * in-memory record of its own bookmarks any more. This file lets Bongo remove
 * those left-overs on the next start without touching player-created bookmarks.
 */
final class OwnedBookmarks {
   record Data(List<ItemStack> items, List<Identifier> advancements) {
      private static final Codec<Data> CODEC = RecordCodecBuilder.create(instance -> instance.group(
         ItemStack.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(Data::items),
         Identifier.CODEC.listOf().optionalFieldOf("advancements", List.of()).forGetter(Data::advancements)
      ).apply(instance, Data::new));
   }

   private OwnedBookmarks() {
   }

   private static Path path() {
      return FMLPaths.CONFIGDIR.get().resolve("bongo-jei-bookmarks.json");
   }

   static Data load() {
      Path path = path();
      if (!Files.isRegularFile(path)) {
         return new Data(List.of(), List.of());
      }

      try {
         String text = Files.readString(path, StandardCharsets.UTF_8);
         JsonElement json = JsonParser.parseString(text);
         return Data.CODEC.parse(JsonOps.INSTANCE, json).result().orElse(new Data(List.of(), List.of()));
      } catch (Throwable t) {
         BingoMod.logger.warn("Could not read JEI bookmark ownership file", t);
         return new Data(List.of(), List.of());
      }
   }

   static void save(List<ItemStack> items, List<Identifier> advancements) {
      Path path = path();
      try {
         // Encode item stacks one by one so a single exotic stack cannot drop the whole list.
         List<ItemStack> encodable = new ArrayList<>();
         for (ItemStack stack : items) {
            if (stack == null || stack.isEmpty()) {
               continue;
            }

            ItemStack single = stack.copyWithCount(1);
            if (ItemStack.CODEC.encodeStart(JsonOps.INSTANCE, single).result().isPresent()) {
               encodable.add(single);
            }
         }

         if (encodable.isEmpty() && advancements.isEmpty()) {
            Files.deleteIfExists(path);
            return;
         }

         JsonElement json = Data.CODEC.encodeStart(JsonOps.INSTANCE, new Data(encodable, advancements)).result().orElse(null);
         if (json != null) {
            Files.createDirectories(path.getParent());
            Files.writeString(path, BingoMod.GSON.toJson(json), StandardCharsets.UTF_8);
         }
      } catch (Throwable t) {
         BingoMod.logger.warn("Could not write JEI bookmark ownership file", t);
      }
   }
}
