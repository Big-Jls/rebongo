/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.command.CommandUtil (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.command;

import com.mojang.brigadier.context.CommandContext;

public final class CommandUtil {
   private CommandUtil() {
   }

   public static <T> T getArgumentOrDefault(CommandContext<?> ctx, String name, Class<T> clazz, T defaultValue) {
      try {
         return ctx.getArgument(name, clazz);
      } catch (IllegalArgumentException e) {
         return defaultValue;
      }
   }
}
