/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import com.mojang.serialization.Codec;
import net.minecraft.resources.Identifier;

/**
 * JEI ingredient representing an advancement (by id). The display data is looked
 * up from the client advancement data / the server-synced Bongo cache.
 */
public record AdvancementIngredient(Identifier id) {
   public static final Codec<AdvancementIngredient> CODEC = Identifier.CODEC.xmap(AdvancementIngredient::new, AdvancementIngredient::id);
}
