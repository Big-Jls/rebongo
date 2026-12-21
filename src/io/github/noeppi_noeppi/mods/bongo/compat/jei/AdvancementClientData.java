/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import io.github.noeppi_noeppi.mods.bongo.util.AdvancementInfo;
import io.github.noeppi_noeppi.mods.bongo.util.ClientAdvancementInfo;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.resources.Identifier;

/**
 * Read-only view on advancement data available on the client: advancements the
 * vanilla client knows about plus advancements pushed by the Bongo server for
 * card tasks (which covers hidden advancements).
 */
public final class AdvancementClientData {
   public enum State {
      COMPLETED,
      PARTIAL,
      NOT_STARTED
   }

   private AdvancementClientData() {
   }

   @Nullable
   public static AdvancementInfo info(Identifier id) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.getConnection() != null) {
         ClientAdvancements advancements = mc.getConnection().getAdvancements();
         AdvancementInfo info = fromHolder(advancements == null ? null : advancements.get(id));
         if (info != null) {
            return info;
         }
      }
      return ClientAdvancementInfo.getInfo(id);
   }

   @Nullable
   private static AdvancementInfo fromHolder(@Nullable AdvancementHolder holder) {
      if (holder == null) {
         return null;
      }

      Optional<DisplayInfo> display = holder.value().display();
      if (display.isEmpty()) {
         return null;
      }

      DisplayInfo info = display.get();
      return new AdvancementInfo(holder.id(), info.icon().create(), info.title(), info.description(), holder.value().parent(), info.type());
   }

   public static Set<Identifier> knownIds() {
      Set<Identifier> result = new TreeSet<>(Comparator.comparing(Identifier::toString));
      Minecraft mc = Minecraft.getInstance();
      if (mc.getConnection() != null) {
         ClientAdvancements advancements = mc.getConnection().getAdvancements();
         if (advancements != null) {
            for (AdvancementHolder holder : advancements.progress().keySet()) {
               if (holder.value().display().isPresent()) {
                  result.add(holder.id());
               }
            }
         }
      }
      result.addAll(ClientAdvancementInfo.ids());
      return result;
   }

   @Nullable
   public static AdvancementProgress progress(Identifier id) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.getConnection() == null) {
         return null;
      }

      ClientAdvancements advancements = mc.getConnection().getAdvancements();
      if (advancements == null) {
         return null;
      }

      for (Map.Entry<AdvancementHolder, AdvancementProgress> entry : advancements.progress().entrySet()) {
         if (entry.getKey().id().equals(id)) {
            return entry.getValue();
         }
      }
      return null;
   }

   public static State state(Identifier id) {
      AdvancementProgress progress = progress(id);
      if (progress == null) {
         return State.NOT_STARTED;
      } else if (progress.isDone()) {
         return State.COMPLETED;
      } else if (progress.hasProgress()) {
         return State.PARTIAL;
      } else {
         return State.NOT_STARTED;
      }
   }
}
