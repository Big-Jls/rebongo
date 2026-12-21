/*
 * Original work: Bongo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.3 / NeoForge on 2026-12-16.
 * Changes: use the public JEI 31 IBookmarkManager API instead of reflecting into
 * JEI internals; only bookmarks added by Bongo are removed again, so bookmarks
 * created by the player are kept.
 *
 * MODIFIED for Minecraft 26.3 / NeoForge on 2026-12-21.
 * Changes: also write advancement tasks of the current Bingo card into the JEI
 * bookmark list (using the built-in advancement recipes instead of JEA), remove
 * Bongo's own bookmarks when leaving a world / when the JEI runtime stops and
 * remember owned bookmarks on disk so left-overs from a previous session or an
 * old world of the same name are cleaned up on the next start.
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import io.github.noeppi_noeppi.mods.bongo.BingoMod;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IBookmarkManager;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiGuiRuntime;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Writes the highlighted elements (items and advancements) of the current Bingo
 * card into the JEI bookmark list while a game is created or running and removes
 * them again when the game stops or the world is left. Must be called on the
 * client thread.
 */
public final class JeiIntegration {
   // Bookmarks added by Bongo itself (typed ingredient -> normalized stack); only these are removed again.
   private static final Map<ITypedIngredient<?>, ItemStack> ADDED_ITEMS = new LinkedHashMap<>();
   private static final Set<Identifier> ADDED_ADVANCEMENTS = new LinkedHashSet<>();
   // Normalized elements that were synced last.
   private static List<ItemStack> desiredItems = List.of();
   private static List<Identifier> desiredAdvancements = List.of();
   // Bookmarks Bongo added in an earlier session but could not clean up (for example because the
   // client exited before JEI saved the bookmark list). They are reconciled on the next start.
   private static boolean ownershipLoaded = false;
   private static List<ItemStack> staleItems = List.of();
   private static List<Identifier> staleAdvancements = List.of();

   private JeiIntegration() {
   }

   /**
    * Synchronizes the JEI bookmarks with the given card elements. Must be called
    * on the client thread. Empty sets remove bookmarks previously added by Bongo.
    */
   public static void syncBookmarks(Set<ItemStack> stacks, Set<Identifier> advancements) {
      desiredItems = normalize(stacks);
      desiredAdvancements = advancements.stream().sorted(Comparator.comparing(Identifier::toString)).toList();
      refresh();
   }

   /**
    * Re-applies the last requested bookmarks. Called when the JEI runtime becomes
    * available or advancement entries were added to JEI at runtime.
    */
   public static void refresh() {
      IJeiRuntime runtime = BongoJeiPlugin.runtime;
      if (runtime == null) {
         return;
      }

      ensureOwnershipLoaded();
      try {
         IBookmarkManager bookmarks = bookmarkManager(runtime);
         if (bookmarks == null) {
            return;
         }

         IIngredientManager ingredients = runtime.getIngredientManager();
         reconcilePersistedBookmarks(ingredients, bookmarks);
         removeStaleBookmarks(bookmarks);
         addMissingItemBookmarks(ingredients, bookmarks);
         addMissingAdvancementBookmarks(bookmarks);
         saveOwnership();
      } catch (Throwable t) {
         BingoMod.logger.warn("Could not update JEI bookmarks", t);
      }
   }

   /**
    * Removes Bongo's own bookmarks when the player leaves the world, so JEI does
    * not persist them. The ownership file is kept until the next start to still be
    * able to clean up if the client exits before JEI flushes the bookmark list.
    */
   public static void onLogout() {
      desiredItems = List.of();
      desiredAdvancements = List.of();
      removeOwnBookmarksForShutdown();
      // Re-read the ownership file on the next world join in case JEI loaded old bookmarks again.
      ownershipLoaded = false;
      staleItems = List.of();
      staleAdvancements = List.of();
   }

   /**
    * Removes Bongo's own bookmarks when the JEI runtime stops. Pending desired
    * bookmarks are kept so a runtime refresh can add them again.
    */
   public static void onRuntimeUnavailable() {
      removeOwnBookmarksForShutdown();
   }

   private static void removeOwnBookmarksForShutdown() {
      IJeiRuntime runtime = BongoJeiPlugin.runtime;
      if (runtime == null) {
         return;
      }

      ensureOwnershipLoaded();
      try {
         IBookmarkManager bookmarks = bookmarkManager(runtime);
         if (bookmarks != null) {
            removeAllOwnBookmarks(bookmarks);
         }
      } catch (Throwable t) {
         BingoMod.logger.warn("Could not clear JEI bookmarks", t);
      }
   }

   private static void ensureOwnershipLoaded() {
      if (ownershipLoaded) {
         return;
      }

      ownershipLoaded = true;
      OwnedBookmarks.Data data = OwnedBookmarks.load();
      staleItems = new ArrayList<>(data.items());
      staleAdvancements = new ArrayList<>(data.advancements());
   }

   /**
    * Cleans up bookmarks that Bongo added in an earlier session and that JEI
    * loaded again (JEI stores bookmarks per world name, so a new world with the
    * name of a deleted world gets the old bookmark file). Bookmarks that are still
    * wanted are adopted as Bongo-owned instead.
    */
   private static void reconcilePersistedBookmarks(IIngredientManager ingredients, IBookmarkManager bookmarks) {
      if (staleItems.isEmpty() && staleAdvancements.isEmpty()) {
         return;
      }

      for (ItemStack stack : staleItems) {
         if (stack == null || stack.isEmpty()) {
            continue;
         }

         ItemStack normalized = stack.copyWithCount(1);
         ITypedIngredient<ItemStack> typed = ingredients.createTypedIngredient(VanillaTypes.ITEM_STACK, normalized, true).orElse(null);
         if (typed == null) {
            continue;
         }

         if (isDesiredItem(normalized)) {
            if (bookmarks.contains(typed)) {
               ADDED_ITEMS.putIfAbsent(typed, normalized);
            }
         } else {
            bookmarks.remove(typed);
         }
      }

      for (Identifier id : staleAdvancements) {
         AdvancementRecipe recipe = new AdvancementRecipe(id);
         if (desiredAdvancements.contains(id)) {
            if (bookmarks.contains(BongoJeiPlugin.ADVANCEMENT_RECIPE_TYPE, recipe)) {
               ADDED_ADVANCEMENTS.add(id);
            }
         } else {
            bookmarks.remove(BongoJeiPlugin.ADVANCEMENT_RECIPE_TYPE, recipe);
         }
      }

      staleItems = List.of();
      staleAdvancements = List.of();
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

   private static boolean isDesiredItem(ItemStack stack) {
      for (ItemStack candidate : desiredItems) {
         if (ItemStack.matches(candidate, stack)) {
            return true;
         }
      }
      return false;
   }

   private static void removeStaleBookmarks(IBookmarkManager bookmarks) {
      Iterator<Map.Entry<ITypedIngredient<?>, ItemStack>> items = ADDED_ITEMS.entrySet().iterator();
      while (items.hasNext()) {
         Map.Entry<ITypedIngredient<?>, ItemStack> entry = items.next();
         if (!isDesiredItem(entry.getValue())) {
            bookmarks.remove(entry.getKey());
            items.remove();
         }
      }

      Iterator<Identifier> advancements = ADDED_ADVANCEMENTS.iterator();
      while (advancements.hasNext()) {
         Identifier id = advancements.next();
         if (!desiredAdvancements.contains(id)) {
            bookmarks.remove(BongoJeiPlugin.ADVANCEMENT_RECIPE_TYPE, new AdvancementRecipe(id));
            advancements.remove();
         }
      }
   }

   private static void removeAllOwnBookmarks(IBookmarkManager bookmarks) {
      Iterator<ITypedIngredient<?>> items = ADDED_ITEMS.keySet().iterator();
      while (items.hasNext()) {
         bookmarks.remove(items.next());
         items.remove();
      }

      Iterator<Identifier> advancements = ADDED_ADVANCEMENTS.iterator();
      while (advancements.hasNext()) {
         Identifier id = advancements.next();
         bookmarks.remove(BongoJeiPlugin.ADVANCEMENT_RECIPE_TYPE, new AdvancementRecipe(id));
         advancements.remove();
      }
   }

   private static void addMissingItemBookmarks(IIngredientManager ingredients, IBookmarkManager bookmarks) {
      for (ItemStack stack : desiredItems) {
         ITypedIngredient<ItemStack> ingredient = ingredients.createTypedIngredient(VanillaTypes.ITEM_STACK, stack, true).orElse(null);
         if (ingredient == null || bookmarks.contains(ingredient)) {
            continue;
         }

         if (bookmarks.add(ingredient)) {
            ADDED_ITEMS.put(ingredient, stack.copyWithCount(1));
         }
      }
   }

   private static void addMissingAdvancementBookmarks(IBookmarkManager bookmarks) {
      for (Identifier id : desiredAdvancements) {
         if (ADDED_ADVANCEMENTS.contains(id) || !AdvancementJeiSync.isRegistered(id)) {
            continue;
         }

         AdvancementRecipe recipe = new AdvancementRecipe(id);
         if (bookmarks.contains(BongoJeiPlugin.ADVANCEMENT_RECIPE_TYPE, recipe)) {
            continue;
         }

         if (bookmarks.add(BongoJeiPlugin.ADVANCEMENT_RECIPE_TYPE, recipe)) {
            ADDED_ADVANCEMENTS.add(id);
         }
      }
   }

   private static void saveOwnership() {
      List<ItemStack> items = new ArrayList<>();
      for (ItemStack stack : ADDED_ITEMS.values()) {
         items.add(stack.copyWithCount(1));
      }
      OwnedBookmarks.save(items, new ArrayList<>(ADDED_ADVANCEMENTS));
   }

   private static IBookmarkManager bookmarkManager(IJeiRuntime runtime) {
      IJeiGuiRuntime gui = runtime.getGuiRuntime();
      return gui == null ? null : gui.getBookmarkManager();
   }
}
