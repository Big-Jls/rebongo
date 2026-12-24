/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.util.game.ServerMessages (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.util;

import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public final class ServerMessages {
   private ServerMessages() {
   }

   public static void broadcast(Level level, Component message) {
      broadcastTo(level, p -> true, message);
   }

   public static void broadcastTo(Level level, Predicate<? super ServerPlayer> condition, Component message) {
      MinecraftServer server = level.getServer();
      if (server != null) {
         server.getPlayerList().getPlayers().forEach(player -> {
            if (condition.test(player)) {
               player.sendSystemMessage(message);
            }
         });
      }
   }
}
