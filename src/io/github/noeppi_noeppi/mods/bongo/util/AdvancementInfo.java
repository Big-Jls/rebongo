/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.util;

import java.util.Optional;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Client-side snapshot of the information needed to show an advancement as a
 * JEI entry: its icon, title, description ("how to complete") and parent.
 */
public record AdvancementInfo(Identifier id, ItemStack icon, Component title, Component description, Optional<Identifier> parent, AdvancementType type) {
   public AdvancementInfo {
      icon = icon.copy();
   }
}
