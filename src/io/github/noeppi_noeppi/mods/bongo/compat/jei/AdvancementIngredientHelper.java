/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import io.github.noeppi_noeppi.mods.bongo.util.AdvancementInfo;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.resources.Identifier;

public class AdvancementIngredientHelper implements IIngredientHelper<AdvancementIngredient> {
   @Override
   public IIngredientType<AdvancementIngredient> getIngredientType() {
      return BongoJeiPlugin.ADVANCEMENT_TYPE;
   }

   @Override
   public String getDisplayName(AdvancementIngredient ingredient) {
      AdvancementInfo info = AdvancementClientData.info(ingredient.id());
      return info != null ? info.title().getString() : ingredient.id().toString();
   }

   @Override
   public Object getUid(AdvancementIngredient ingredient, UidContext context) {
      return ingredient.id();
   }

   @Override
   public Identifier getIdentifier(AdvancementIngredient ingredient) {
      return ingredient.id();
   }

   @Override
   public AdvancementIngredient copyIngredient(AdvancementIngredient ingredient) {
      return ingredient;
   }

   @Override
   public String getErrorInfo(AdvancementIngredient ingredient) {
      return ingredient == null ? "null" : ingredient.id().toString();
   }
}
