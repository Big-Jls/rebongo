/*
 * Copyright (c) 2026 Big_Jls and DeepSeek-v4.1-Flash-1017.
 * Licensed under the Apache License, Version 2.0.
 * See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;

public class GameplayConfig {
   private static final Builder SERVER_BUILDER = new Builder();
   public static final ModConfigSpec SERVER_CONFIG;

   public static ConfigValue<Boolean> nightVisionDefault;

   static {
      init(SERVER_BUILDER);
      SERVER_CONFIG = SERVER_BUILDER.build();
   }

   public static void init(Builder builder) {
      nightVisionDefault = builder.comment(
            "Whether players receive infinite night vision by default.",
            "Players can always toggle their own night vision with the configured key (default N)."
         )
         .define("night_vision_default", true);
   }
}
