/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 *
 * MODIFIED for Minecraft 26.4 / NeoForge on 2026-12-28.
 * Changes: moved the HexBingo "bongo.enchantment" task type into ReBongo so
 * bongo:hard can ship enchantment tasks without HexBingo.
 */
package io.github.noeppi_noeppi.mods.bongo.task;

import com.mojang.serialization.MapCodec;
import io.github.noeppi_noeppi.mods.bongo.render.RenderOverlay;
import io.github.noeppi_noeppi.mods.bongo.util.ItemRenderUtil;
import java.util.Comparator;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Task type for enchantments: the task is completed as soon as the player owns
 * any item (inventory or equipment) with at least one level of the enchantment.
 */
public final class TaskTypeEnchantment implements TaskType<Identifier> {
   public static final TaskTypeEnchantment INSTANCE = new TaskTypeEnchantment();
   // The compare value is ignored by shouldComplete(); a fixed dummy id is used for polling.
   public static final Identifier DUMMY = Identifier.fromNamespaceAndPath("minecraft", "sharpness");

   private TaskTypeEnchantment() {
   }

   @Override
   public String id() {
      return "bongo.enchantment";
   }

   @Override
   public Class<Identifier> taskClass() {
      return Identifier.class;
   }

   @Override
   public MapCodec<Identifier> codec() {
      return Identifier.CODEC.fieldOf("value");
   }

   @Override
   public Component name() {
      return Component.translatable("bingo.task.enchantment.name");
   }

   @Override
   public Component contentName(Identifier id, @Nullable MinecraftServer server) {
      return Component.translatable("enchantment." + id.getNamespace() + "." + id.getPath());
   }

   @Override
   public Comparator<Identifier> order() {
      return Comparator.comparing(Identifier::toString);
   }

   @Override
   public void validate(Identifier id, MinecraftServer server) {
      if (server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getValue(id) == null) {
         throw new IllegalStateException("Unknown enchantment: " + id);
      }
   }

   @Override
   public Stream<Identifier> listElements(MinecraftServer server, @Nullable ServerPlayer player) {
      return server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).keySet().stream();
   }

   @Override
   public boolean shouldComplete(ServerPlayer player, Identifier element, Identifier compare) {
      Registry<Enchantment> registry = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
      Enchantment enchantment = registry.getValue(element);
      if (enchantment == null) {
         return false;
      }

      Holder<Enchantment> holder = registry.wrapAsHolder(enchantment);
      for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
         if (!stack.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(holder, stack) > 0) {
            return true;
         }
      }

      for (EquipmentSlot slot : EquipmentSlot.values()) {
         ItemStack stack = player.getItemBySlot(slot);
         if (!stack.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(holder, stack) > 0) {
            return true;
         }
      }

      return false;
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public void renderSlot(Minecraft mc, GuiGraphicsExtractor graphics) {
      ItemRenderUtil.blit(graphics, RenderOverlay.BINGO_SLOTS_TEXTURE, 0, 0, 0, 0, 18, 18, 256, 256);
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public void renderSlotContent(Minecraft mc, GuiGraphicsExtractor graphics, Identifier element, boolean bigBongo) {
      ItemRenderUtil.renderItem(graphics, new ItemStack(Items.ENCHANTED_BOOK), !bigBongo);
   }
}
