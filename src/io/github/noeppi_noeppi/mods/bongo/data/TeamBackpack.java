/*
 * Minimal in-mod replacement for NeoForge's ItemStackHandler.
 * The whole net.neoforged.neoforge.items package was removed in NeoForge 26.3;
 * the team backpack only needs a fixed-size list of item stacks with
 * extract/insert semantics, so it is implemented directly here.
 */
package io.github.noeppi_noeppi.mods.bongo.data;

import com.mojang.serialization.DynamicOps;
import io.github.noeppi_noeppi.mods.bongo.util.StackTagReader;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;

public final class TeamBackpack {
   private final NonNullList<ItemStack> stacks;

   public TeamBackpack(int size) {
      this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
   }

   public int getSlots() {
      return this.stacks.size();
   }

   public ItemStack getStackInSlot(int slot) {
      return this.stacks.get(slot);
   }

   public void setStackInSlot(int slot, ItemStack stack) {
      this.stacks.set(slot, stack == null ? ItemStack.EMPTY : stack);
   }

   // 团队背包持久化：官方 Bongo 会随世界保存背包内容，移植时曾丢失（26.2/26.1.2 同样受影响）
   public CompoundTag serializeNBT() {
      CompoundTag nbt = new CompoundTag();
      ListTag list = new ListTag();

      for (ItemStack stack : this.stacks) {
         try {
            list.add(StackTagReader.SAFE_ITEM_STACK.encodeStart(NbtOps.INSTANCE, stack).getOrThrow());
         } catch (Exception e) {
            list.add(new CompoundTag());
         }
      }

      nbt.put("items", list);
      return nbt;
   }

   public void deserializeNBT(CompoundTag nbt) {
      ListTag list = nbt.getListOrEmpty("items");

      for (int i = 0; i < this.stacks.size(); i++) {
         if (i >= list.size()) {
            this.stacks.set(i, ItemStack.EMPTY);
            continue;
         }

         try {
            this.stacks.set(i, StackTagReader.SAFE_ITEM_STACK.parse(NbtOps.INSTANCE, list.get(i)).result().orElse(ItemStack.EMPTY));
         } catch (Exception e) {
            this.stacks.set(i, ItemStack.EMPTY);
         }
      }
   }

   public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
      if (stack.isEmpty()) {
         return ItemStack.EMPTY;
      }

      ItemStack existing = this.stacks.get(slot);
      if (existing.isEmpty()) {
         if (!simulate) {
            this.stacks.set(slot, stack);
         }

         return ItemStack.EMPTY;
      }

      if (ItemStack.isSameItemSameComponents(existing, stack)) {
         int limit = Math.min(existing.getMaxStackSize(), stack.getMaxStackSize());
         int movable = Math.min(stack.getCount(), limit - existing.getCount());
         if (movable <= 0) {
            return stack;
         }

         if (!simulate) {
            existing.grow(movable);
         }

         return stack.copyWithCount(stack.getCount() - movable);
      }

      return stack;
   }

   public ItemStack extractItem(int slot, int amount, boolean simulate) {
      ItemStack stack = this.stacks.get(slot);
      if (stack.isEmpty() || amount <= 0) {
         return ItemStack.EMPTY;
      }

      int take = Math.min(amount, stack.getCount());
      ItemStack result = stack.copyWithCount(take);
      if (!simulate) {
         stack.shrink(take);
         if (stack.isEmpty()) {
            this.stacks.set(slot, ItemStack.EMPTY);
         }
      }

      return result;
   }
}
