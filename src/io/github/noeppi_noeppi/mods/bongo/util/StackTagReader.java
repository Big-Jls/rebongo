/*
 * Original work: Bingo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.2 / NeoForge by Big_Jls (with DeepSeek-v4.1-Flash-1017) on 2026-11-08.
 * Changes: Forge 1.20.1 to NeoForge 26.2 port (registration, payloads, data loading,
 * rendering, commands, codecs); upstream ids and namespaces restored.
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.util;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class StackTagReader {

   /**
    * 26.1.2 的 {@link ItemStack#CODEC} 走 {@link Item#CODEC_WITH_BOUND_COMPONENTS}，
    * 在 JSON（非 RegistryOps）下会拿到未绑定组件的 Holder.Direct 并拒绝所有物品。
    * 任务定义只使用 id（可能带 count），这里直接查物品注册表拿 Holder.Reference 构造。
    */
   private static final Codec<Holder.Reference<Item>> ITEM_HOLDER_CODEC = Identifier.CODEC.flatXmap(
      id -> {
         var holder = BuiltInRegistries.ITEM.get(id);
         if (holder.isEmpty()) {
            io.github.noeppi_noeppi.mods.bongo.BingoMod.logger.error("Unknown item id in bingo task: {}", id);
         }
         return holder.<DataResult<Holder.Reference<Item>>>map(DataResult::success)
            .orElseGet(() -> DataResult.error(() -> "Unknown item: " + id));
      },
      holder -> DataResult.success(BuiltInRegistries.ITEM.getKey(holder.value()))
   );

   private static ItemStack createStack(Holder.Reference<Item> holder, int count) {
      try {
         return new ItemStack(holder, count);
      } catch (RuntimeException e) {
         io.github.noeppi_noeppi.mods.bongo.BingoMod.logger.error("Failed to create item stack {} x{}: {}",
            BuiltInRegistries.ITEM.getKey(holder.value()), count, e.toString());
         throw e;
      }
   }

   public static final Codec<ItemStack> DIRECT_STACK_CODEC = RecordCodecBuilder.create(instance -> instance.group(
      ITEM_HOLDER_CODEC.fieldOf("id").forGetter(stack -> stack.getItem().builtInRegistryHolder()),
      ExtraCodecs.intRange(1, 99).optionalFieldOf("count", 1).forGetter(ItemStack::getCount)
   ).apply(instance, StackTagReader::createStack));

   public static final Codec<ItemStack> SAFE_ITEM_STACK = ExtraCodecs.optionalEmptyMap(DIRECT_STACK_CODEC)
      .xmap(opt -> opt.orElse(ItemStack.EMPTY), stack -> stack.isEmpty() ? Optional.empty() : Optional.of(stack));

   public static ItemStack fromNBT(CompoundTag nbt) {
      return ItemStack.CODEC.parse(NbtOps.INSTANCE, nbt).result().orElse(ItemStack.EMPTY);
   }

   public static ItemStack fromJson(JsonObject json) {
      return ItemStack.CODEC.parse(JsonOps.INSTANCE, json).result().orElse(ItemStack.EMPTY);
   }
}
