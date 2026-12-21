/*
 * Original work: Bongo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.3 / NeoForge on 2026-12-16.
 * Changes: ported upstream JEI plugin to the JEI 31 API (Identifier + runtime
 * unavailable hook).
 *
 * MODIFIED for Minecraft 26.3 / NeoForge on 2026-12-21.
 * Changes: register the built-in advancement ingredient, recipe category and
 * recipes and drive runtime updates, so Bongo no longer needs JEA for
 * advancement bookmarks and advancement pages in JEI.
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import javax.annotation.Nullable;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;

/**
 * JEI plugin entry point, discovered by JEI via the {@link JeiPlugin} annotation.
 * Captures the JEI runtime for bookmark updates and provides the built-in
 * advancement category (icon, title, description and completion state).
 */
@JeiPlugin
public class BongoJeiPlugin implements IModPlugin {
   // Hardcoded mod id as JEI may load plugins before our own mod instance is ready.
   private static final Identifier ID = Identifier.fromNamespaceAndPath("bongo", "jeiplugin");
   public static final IIngredientType<AdvancementIngredient> ADVANCEMENT_TYPE = new IIngredientType<>() {
      @Override
      public Class<? extends AdvancementIngredient> getIngredientClass() {
         return AdvancementIngredient.class;
      }

      @Override
      public String getUid() {
         return "bongo:advancement";
      }
   };
   public static final IRecipeType<AdvancementRecipe> ADVANCEMENT_RECIPE_TYPE = IRecipeType.create("bongo", "advancement", AdvancementRecipe.class);
   @Nullable
   public static IJeiRuntime runtime = null;

   public BongoJeiPlugin() {
   }

   @Override
   public Identifier getPluginUid() {
      return ID;
   }

   @Override
   public void registerIngredients(IModIngredientRegistration registration) {
      AdvancementJeiSync.registerIngredients(registration);
   }

   @Override
   public void registerCategories(IRecipeCategoryRegistration registration) {
      registration.addRecipeCategories(new AdvancementRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
   }

   @Override
   public void registerRecipes(IRecipeRegistration registration) {
      AdvancementJeiSync.registerRecipes(registration);
   }

   @Override
   public void onRuntimeAvailable(IJeiRuntime runtime) {
      BongoJeiPlugin.runtime = runtime;
      AdvancementJeiSync.onRuntimeAvailable();
      JeiIntegration.refresh();
   }

   @Override
   public void onRuntimeRefreshed() {
      AdvancementJeiSync.onRuntimeAvailable();
      JeiIntegration.refresh();
   }

   @Override
   public void onRuntimeUnavailable() {
      JeiIntegration.onRuntimeUnavailable();
      BongoJeiPlugin.runtime = null;
      AdvancementJeiSync.onRuntimeUnavailable();
   }
}
