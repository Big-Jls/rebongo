/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import io.github.noeppi_noeppi.mods.bongo.util.AdvancementInfo;
import io.github.noeppi_noeppi.mods.bongo.util.ItemRenderUtil;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * JEI recipe page for one advancement. Shows the advancement icon, its title,
 * the vanilla description text (the "how to complete" hint), the parent
 * advancement and the current completion state of the local player.
 */
public class AdvancementRecipeCategory implements IRecipeCategory<AdvancementRecipe> {
   public static final int WIDTH = 150;
   public static final int HEIGHT = 126;
   private static final int SLOT_X = 8;
   private static final int SLOT_Y = 8;
   private static final int TITLE_X = 30;
   private static final int TITLE_Y = 8;
   private static final int TITLE_MAX_WIDTH = 112;
   private static final int TITLE_MAX_LINES = 2;
   private static final int DESC_X = 8;
   private static final int DESC_Y = 32;
   private static final int DESC_MAX_WIDTH = 134;
   private static final int DESC_MAX_LINES = 7;
   private static final int LINE_HEIGHT = 10;
   private static final int SEPARATOR_Y = 104;
   private static final int BOTTOM_Y = 110;
   private static final int SIDE_MARGIN = 8;
   private static final int STATUS_GAP = 4;
   private static final int COLOR_TITLE = 0xFFFFFFFF;
   // JEI's recipe page background is light gray, so the text colors need to be dark to stay readable.
   private static final int COLOR_DESC = 0xFF3F3F3F;
   private static final int COLOR_GRAY = 0xFF5A5A5A;
   private static final int COLOR_COMPLETED = 0xFF1B7F1B;
   private static final int COLOR_PARTIAL = 0xFF9A6700;
   private static final int COLOR_SEPARATOR = 0x40000000;
   private static final Identifier FILLED_MAP_ICON = Identifier.fromNamespaceAndPath("minecraft", "textures/item/filled_map.png");

   private final IDrawable icon;

   public AdvancementRecipeCategory(IGuiHelper guiHelper) {
      this.icon = guiHelper.createDrawableItemStack(new ItemStack(Items.KNOWLEDGE_BOOK));
   }

   @Override
   public IRecipeType<AdvancementRecipe> getRecipeType() {
      return BongoJeiPlugin.ADVANCEMENT_RECIPE_TYPE;
   }

   @Override
   public Component getTitle() {
      return Component.translatable("bongo.jei.advancement.category");
   }

   @Override
   public int getWidth() {
      return WIDTH;
   }

   @Override
   public int getHeight() {
      return HEIGHT;
   }

   @Override
   public IDrawable getIcon() {
      return this.icon;
   }

   @Override
   public void setRecipe(IRecipeLayoutBuilder builder, AdvancementRecipe recipe, IFocusGroup focuses) {
      builder.addSlot(RecipeIngredientRole.OUTPUT, SLOT_X, SLOT_Y)
         .setOutputSlotBackground()
         .add(BongoJeiPlugin.ADVANCEMENT_TYPE, new AdvancementIngredient(recipe.id()));
   }

   @Override
   public Identifier getIdentifier(AdvancementRecipe recipe) {
      return recipe.id();
   }

   @Override
   public void draw(AdvancementRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
      Minecraft mc = Minecraft.getInstance();
      Font font = mc.font;
      AdvancementInfo info = AdvancementClientData.info(recipe.id());
      if (info == null) {
         graphics.text(font, Component.translatable("bongo.task.advancement.invalid"), DESC_X, DESC_Y, COLOR_GRAY, false);
         return;
      }

      List<FormattedCharSequence> titleLines = font.split(info.title().copy().withStyle(info.type().getChatColor()), TITLE_MAX_WIDTH);
      int lineY = TITLE_Y;
      for (int i = 0; i < titleLines.size() && i < TITLE_MAX_LINES; i++) {
         graphics.text(font, titleLines.get(i), TITLE_X, lineY, COLOR_TITLE, true);
         lineY += LINE_HEIGHT;
      }

      List<FormattedCharSequence> descLines = font.split(info.description(), DESC_MAX_WIDTH);
      lineY = DESC_Y;
      for (int i = 0; i < descLines.size() && i < DESC_MAX_LINES; i++) {
         graphics.text(font, descLines.get(i), DESC_X, lineY, COLOR_DESC, false);
         lineY += LINE_HEIGHT;
      }

      graphics.fill(DESC_X, SEPARATOR_Y, WIDTH - SIDE_MARGIN, SEPARATOR_Y + 1, COLOR_SEPARATOR);

      Component status = statusText(recipe.id());
      int statusWidth = font.width(status);

      Optional<Identifier> parentId = info.parent();
      if (parentId.isPresent()) {
         AdvancementInfo parent = AdvancementClientData.info(parentId.get());
         if (parent != null) {
            int maxTextWidth = Math.max(12, WIDTH - 20 - SIDE_MARGIN - statusWidth - STATUS_GAP);
            String parentLabel = Component.translatable("bongo.jei.advancement.parent", parent.title()).getString();
            if (font.width(parentLabel) > maxTextWidth) {
               parentLabel = font.plainSubstrByWidth(parentLabel, Math.max(1, maxTextWidth - font.width("…"))) + "…";
            }
            graphics.text(font, parentLabel, 20, BOTTOM_Y, COLOR_GRAY, false);

            graphics.pose().pushMatrix();
            graphics.pose().translate(8.0F, BOTTOM_Y + 0.5F);
            graphics.pose().scale(0.5F, 0.5F);
            if (parent.icon().is(Items.MAP)) {
               ItemRenderUtil.blit(graphics, FILLED_MAP_ICON, 0, 0, 0, 0, 16, 16, 16, 16);
            } else {
               ItemRenderUtil.renderItem(graphics, parent.icon(), false);
            }
            graphics.pose().popMatrix();
         }
      }

      graphics.text(font, status, WIDTH - SIDE_MARGIN - statusWidth, BOTTOM_Y, statusColor(recipe.id()), false);
   }

   @Override
   public void getTooltip(ITooltipBuilder tooltip, AdvancementRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
      if (mouseY < BOTTOM_Y - 3 || mouseY > BOTTOM_Y + 11) {
         return;
      }

      Minecraft mc = Minecraft.getInstance();
      Font font = mc.font;
      Component status = styledStatus(recipe.id());
      int statusWidth = font.width(statusText(recipe.id()));
      int statusLeft = WIDTH - SIDE_MARGIN - statusWidth - 2;
      if (mouseX >= statusLeft && mouseX <= WIDTH - SIDE_MARGIN + 2) {
         tooltip.add(status);
         AdvancementProgress progress = AdvancementClientData.progress(recipe.id());
         if (progress != null && !progress.isDone() && progress.hasProgress()) {
            tooltip.add(Component.translatable("bongo.jei.advancement.progress", progress.getProgressText()).withStyle(ChatFormatting.GRAY));
         }
         return;
      }

      AdvancementInfo info = AdvancementClientData.info(recipe.id());
      if (info != null && info.parent().isPresent() && mouseX >= 8 && mouseX < statusLeft) {
         AdvancementInfo parent = AdvancementClientData.info(info.parent().get());
         if (parent != null) {
            tooltip.add(Component.translatable("bongo.jei.advancement.parent", parent.title()).withStyle(ChatFormatting.GRAY));
            tooltip.add(parent.description().copy().withStyle(ChatFormatting.DARK_GRAY));
         }
      }
   }

   public static Component statusText(Identifier id) {
      return switch (AdvancementClientData.state(id)) {
         case COMPLETED -> Component.translatable("bongo.jei.advancement.completed");
         case PARTIAL -> Component.translatable("bongo.jei.advancement.partial");
         case NOT_STARTED -> Component.translatable("bongo.jei.advancement.incomplete");
      };
   }

   public static Component styledStatus(Identifier id) {
      ChatFormatting color = switch (AdvancementClientData.state(id)) {
         case COMPLETED -> ChatFormatting.GREEN;
         case PARTIAL -> ChatFormatting.YELLOW;
         case NOT_STARTED -> ChatFormatting.GRAY;
      };
      return statusText(id).copy().withStyle(color);
   }

   public static int statusColor(Identifier id) {
      return switch (AdvancementClientData.state(id)) {
         case COMPLETED -> COLOR_COMPLETED;
         case PARTIAL -> COLOR_PARTIAL;
         case NOT_STARTED -> COLOR_GRAY;
      };
   }
}
