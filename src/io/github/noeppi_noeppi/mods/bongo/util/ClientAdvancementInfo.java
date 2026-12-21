/*
 * Original work: Bingo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.2 / NeoForge by Big_Jls (with DeepSeek-v4.1-Flash-1017) on 2026-11-08.
 * Changes: Forge 1.20.1 to NeoForge 26.2 port (registration, payloads, data loading,
 * rendering, commands, codecs); upstream ids and namespaces restored.
 *
 * MODIFIED for Minecraft 26.3 / NeoForge on 2026-12-21.
 * Changes: cache full advancement info (description, parent, frame type) for the
 * optional JEI advancement integration.
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.util;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ClientAdvancementInfo {
   private static final Map<Identifier, AdvancementInfo> CACHE = new ConcurrentHashMap<>();
   private static volatile int version = 0;

   public static ItemStack getDisplay(Identifier id) {
      AdvancementInfo info = CACHE.get(id);
      return info != null ? info.icon() : new ItemStack(Items.BARRIER);
   }

   public static Component getTranslation(Identifier id) {
      AdvancementInfo info = CACHE.get(id);
      return info != null ? info.title() : Component.translatable("bongo.task.advancement.invalid");
   }

   @Nullable
   public static AdvancementInfo getInfo(Identifier id) {
      return CACHE.get(id);
   }

   public static Set<Identifier> ids() {
      return new LinkedHashSet<>(CACHE.keySet());
   }

   public static int version() {
      return version;
   }

   public static void updateAdvancementInfo(Identifier id, ItemStack display, Component translation, Component description, Optional<Identifier> parent, AdvancementType type) {
      CACHE.put(id, new AdvancementInfo(id, display, translation, description, parent, type));
      version++;
   }

   public static void clear() {
      CACHE.clear();
      version++;
   }
}
