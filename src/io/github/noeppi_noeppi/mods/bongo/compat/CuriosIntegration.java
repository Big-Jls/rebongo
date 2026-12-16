/*
 * Original work: Bongo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.3 / NeoForge on 2026-12-16.
 * Changes: ported upstream optional Curios integration to the Curios 17 API
 * (getCuriosInventory / IDynamicStackHandler).
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.compat;

import io.github.noeppi_noeppi.mods.bongo.event.BingoStartEvent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * Optional integration with Curios: clears all equipped trinkets (and cosmetic
 * trinkets) when a round starts so players cannot bring Curios items into a game.
 */
public class CuriosIntegration {
   @SubscribeEvent
   public void clearTrinkets(BingoStartEvent.Player event) {
      CuriosApi.getCuriosInventory(event.getPlayer()).ifPresent(handler ->
         handler.getCurios().values().forEach(stacks -> {
            clear(stacks.getStacks());
            clear(stacks.getCosmeticStacks());
         })
      );
   }

   private static void clear(IDynamicStackHandler stacks) {
      for (int i = 0; i < stacks.getSlots(); i++) {
         stacks.setStackInSlot(i, ItemStack.EMPTY);
      }
   }
}
