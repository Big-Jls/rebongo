/*
 * Original work: Bongo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.3 / NeoForge on 2026-12-16.
 * Changes: use the public JEI 31 IBookmarkManager API instead of reflecting into
 * JEI internals; only bookmarks added by Bongo are removed again, so bookmarks
 * created by the player are kept. Bookmark sync also covers the created (not yet
 * started) game state and skips work when the card did not change. JEA
 * advancement bookmarks are not available for 26.3 and are therefore not added.
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import io.github.noeppi_noeppi.mods.bongo.BingoMod;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IBookmarkManager;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiGuiRuntime;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.world.item.ItemStack;

/**
 * Writes the items of the current Bingo card into the JEI bookmark list while a
 * game is created or running and removes them again when the game stops.
 */
public final class JeiIntegration {
   // Bookmarks added by Bongo itself; only these are removed again.
   private static final Set<ITypedIngredient<?>> ADDED = new LinkedHashSet<>();
   // Normalized card items that were synced last, used to skip unchanged updates.
   private static List<ItemStack> lastRequested = List.of();

   private JeiIntegration() {
   }

   /**
    * Synchronizes the JEI bookmarks with the given card items. Must be called on the client thread.
    * An empty set removes bookmarks previously added by Bongo.
    */
   public static void syncBookmarks(Set<ItemStack> stacks) {
      List<ItemStack> desired = normalize(stacks);
      if (sameStacks(desired, lastRequested)) {
         return;
      }

      IJeiRuntime runtime = BongoJeiPlugin.runtime;
      if (runtime == null) {
         return;
      }

      try {
         IBookmarkManager bookmarks = bookmarkManager(runtime);
         if (bookmarks == null) {
            return;
         }

         removeOwnBookmarks(bookmarks);

         IIngredientManager ingredients = runtime.getIngredientManager();
         for (ItemStack stack : desired) {
            ITypedIngredient<ItemStack> ingredient = ingredients.createTypedIngredient(VanillaTypes.ITEM_STACK, stack, true).orElse(null);
            if (ingredient == null || bookmarks.contains(ingredient)) {
               continue;
            }

            if (bookmarks.add(ingredient)) {
               ADDED.add(ingredient);
            }
         }

         lastRequested = desired;
      } catch (Throwable t) {
         BingoMod.logger.warn("Could not update JEI bookmarks", t);
      }
   }

   private static List<ItemStack> normalize(Set<ItemStack> stacks) {
      List<ItemStack> result = new ArrayList<>();
      for (ItemStack stack : stacks) {
         if (stack == null || stack.isEmpty()) {
            continue;
         }

         ItemStack candidate = stack.copyWithCount(1);
         boolean duplicate = false;
         for (ItemStack existing : result) {
            if (ItemStack.matches(existing, candidate)) {
               duplicate = true;
               break;
            }
         }

         if (!duplicate) {
            result.add(candidate);
         }
      }
      return result;
   }

   private static boolean sameStacks(List<ItemStack> a, List<ItemStack> b) {
      if (a.size() != b.size()) {
         return false;
      }

      for (ItemStack stack : a) {
         boolean found = false;
         for (ItemStack other : b) {
            if (ItemStack.matches(stack, other)) {
               found = true;
               break;
            }
         }

         if (!found) {
            return false;
         }
      }
      return true;
   }

   private static IBookmarkManager bookmarkManager(IJeiRuntime runtime) {
      IJeiGuiRuntime gui = runtime.getGuiRuntime();
      return gui == null ? null : gui.getBookmarkManager();
   }

   private static void removeOwnBookmarks(IBookmarkManager bookmarks) {
      for (ITypedIngredient<?> added : ADDED) {
         bookmarks.remove(added);
      }

      ADDED.clear();
   }
}
