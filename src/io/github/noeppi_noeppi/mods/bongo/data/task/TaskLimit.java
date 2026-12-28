/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.data.task;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Minimum / maximum amount of tasks of one task type that a created card must
 * (or may) contain. Declared per task set as the optional {@code limits} map
 * of a bingo task file.
 */
public record TaskLimit(int min, int max) {
   public static final Codec<TaskLimit> CODEC = RecordCodecBuilder.create(instance -> instance.group(
         Codec.INT.optionalFieldOf("min", 0).forGetter(TaskLimit::min),
         Codec.INT.optionalFieldOf("max", Integer.MAX_VALUE).forGetter(TaskLimit::max)
      )
      .apply(instance, TaskLimit::new)
   );
}
