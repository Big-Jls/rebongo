/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.render.ClientTickHandler (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.util;

import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Counts ticks on the physical client, for rendering code. */
public final class ClientTickHandler {
   private static int ticksInGame = 0;

   private ClientTickHandler() {
   }

   public static int ticksInGame() {
      return ticksInGame;
   }

   public static void tick(ClientTickEvent.Pre event) {
      ticksInGame++;
   }
}
