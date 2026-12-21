/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import io.github.noeppi_noeppi.mods.bongo.BingoMod;
import io.github.noeppi_noeppi.mods.bongo.util.ClientAdvancementInfo;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.Identifier;

/**
 * Keeps the JEI advancement ingredients and recipes in sync with the client
 * advancement data. The data usually arrives after JEI loaded its plugins, so
 * entries are added at runtime (and retried a few times on concurrent
 * modification, like JEA does).
 */
public final class AdvancementJeiSync {
   private static final AdvancementIngredientHelper INGREDIENT_HELPER = new AdvancementIngredientHelper();
   private static final AdvancementIngredientRenderer INGREDIENT_RENDERER = new AdvancementIngredientRenderer();
   private static final Set<Identifier> REGISTERED = new LinkedHashSet<>();
   private static List<Identifier> initialIds = null;
   private static long lastSignature = Long.MIN_VALUE;
   private static int failures = 0;

   private AdvancementJeiSync() {
   }

   public static void registerIngredients(IModIngredientRegistration registration) {
      initialIds = new ArrayList<>(AdvancementClientData.knownIds());
      List<AdvancementIngredient> ingredients = initialIds.stream().map(AdvancementIngredient::new).toList();
      registration.register(BongoJeiPlugin.ADVANCEMENT_TYPE, ingredients, INGREDIENT_HELPER, INGREDIENT_RENDERER, AdvancementIngredient.CODEC);
   }

   public static void registerRecipes(IRecipeRegistration registration) {
      List<Identifier> ids = initialIds != null ? initialIds : new ArrayList<>(AdvancementClientData.knownIds());
      initialIds = null;
      REGISTERED.clear();
      REGISTERED.addAll(ids);
      if (!ids.isEmpty()) {
         registration.addRecipes(BongoJeiPlugin.ADVANCEMENT_RECIPE_TYPE, ids.stream().map(AdvancementRecipe::new).toList());
      }
      lastSignature = Long.MIN_VALUE;
      failures = 0;
   }

   public static void onRuntimeAvailable() {
      lastSignature = Long.MIN_VALUE;
      failures = 0;
   }

   public static void onRuntimeUnavailable() {
      REGISTERED.clear();
      initialIds = null;
      lastSignature = Long.MIN_VALUE;
      failures = 0;
   }

   public static void onDisconnect() {
      lastSignature = Long.MIN_VALUE;
   }

   public static boolean isRegistered(Identifier id) {
      return REGISTERED.contains(id);
   }

   public static void clientTick() {
      if (BongoJeiPlugin.runtime == null) {
         return;
      }

      Minecraft mc = Minecraft.getInstance();
      ClientPacketListener connection = mc.getConnection();
      if (connection == null) {
         return;
      }

      ClientAdvancements advancements = connection.getAdvancements();
      if (advancements == null) {
         return;
      }

      Map<AdvancementHolder, AdvancementProgress> progress = advancements.progress();
      long signature = System.identityHashCode(progress) * 31L + progress.size() + ClientAdvancementInfo.version() * 1000003L;
      if (signature == lastSignature) {
         return;
      }

      lastSignature = signature;
      sync();
   }

   private static void sync() {
      IJeiRuntime runtime = BongoJeiPlugin.runtime;
      if (runtime == null) {
         return;
      }

      Set<Identifier> desired = AdvancementClientData.knownIds();
      List<Identifier> toRemove = new ArrayList<>();
      for (Identifier id : REGISTERED) {
         if (!desired.contains(id)) {
            toRemove.add(id);
         }
      }

      List<Identifier> toAdd = new ArrayList<>();
      for (Identifier id : desired) {
         if (!REGISTERED.contains(id)) {
            toAdd.add(id);
         }
      }

      if (toRemove.isEmpty() && toAdd.isEmpty()) {
         return;
      }

      try {
         IIngredientManager ingredients = runtime.getIngredientManager();
         IRecipeManager recipes = runtime.getRecipeManager();
         if (!toRemove.isEmpty()) {
            ingredients.removeIngredientsAtRuntime(BongoJeiPlugin.ADVANCEMENT_TYPE, toRemove.stream().map(AdvancementIngredient::new).toList());
            REGISTERED.removeAll(toRemove);
         }

         if (!toAdd.isEmpty()) {
            ingredients.addIngredientsAtRuntime(BongoJeiPlugin.ADVANCEMENT_TYPE, toAdd.stream().map(AdvancementIngredient::new).toList());
            recipes.addRecipes(BongoJeiPlugin.ADVANCEMENT_RECIPE_TYPE, toAdd.stream().map(AdvancementRecipe::new).toList());
            REGISTERED.addAll(toAdd);
         }

         failures = 0;
         JeiIntegration.refresh();
      } catch (Throwable t) {
         failures++;
         if (failures <= 3) {
            BingoMod.logger.warn("Could not update JEI advancement entries (attempt {})", failures, t);
            lastSignature = Long.MIN_VALUE;
         }
      }
   }
}
