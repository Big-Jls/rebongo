/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import net.minecraft.resources.Identifier;

/**
 * JEI recipe representing one advancement page. The advancement id doubles as
 * the recipe identifier, which JEI uses for bookmarks and deduplication.
 */
public record AdvancementRecipe(Identifier id) {
}
