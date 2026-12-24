/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import io.github.noeppi_noeppi.mods.bongo.util.AdvancementInfo;
import io.github.noeppi_noeppi.mods.bongo.util.ItemRenderUtil;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;

@SuppressWarnings("removal")
public class AdvancementIngredientRenderer implements IIngredientRenderer<AdvancementIngredient> {
   private static final Identifier FILLED_MAP_ICON = Identifier.fromNamespaceAndPath("minecraft", "textures/item/filled_map.png");

   @Override
   public void render(GuiGraphicsExtractor graphics, AdvancementIngredient ingredient) {
      AdvancementInfo info = AdvancementClientData.info(ingredient.id());
      ItemStack icon = info != null ? info.icon() : new ItemStack(Items.BARRIER);
      if (icon.is(Items.MAP)) {
         // 26.3's empty map texture is nearly blank; use the filled map texture like the card overlay does.
         ItemRenderUtil.blit(graphics, FILLED_MAP_ICON, 0, 0, 0, 0, 16, 16, 16, 16);
      } else {
         ItemRenderUtil.renderItem(graphics, icon, false);
      }
   }

   @Override
   public List<Component> getTooltip(AdvancementIngredient ingredient, Item.TooltipContext tooltipContext, net.minecraft.world.entity.player.Player player, TooltipFlag tooltipFlag) {
      List<Component> tooltip = new ArrayList<>();
      AdvancementInfo info = AdvancementClientData.info(ingredient.id());
      if (info == null) {
         tooltip.add(Component.translatable("bongo.task.advancement.invalid"));
         return tooltip;
      }

      tooltip.add(info.title().copy().withStyle(info.type().getChatColor()));
      tooltip.add(info.description().copy().withStyle(ChatFormatting.GRAY));
      tooltip.add(AdvancementRecipeCategory.styledStatus(info.id()));
      return tooltip;
   }
}
