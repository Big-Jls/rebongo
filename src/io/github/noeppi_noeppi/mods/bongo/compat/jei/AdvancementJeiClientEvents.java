/*
 * Part of ReBongo (unofficial NeoForge port of Bingo, Copyright (c) noeppi_noeppi).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import io.github.noeppi_noeppi.mods.bongo.util.ClientAdvancementInfo;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * Client-side driver for the JEI advancement integration. Only registered when
 * JEI is installed.
 */
public class AdvancementJeiClientEvents {
   @SubscribeEvent
   public void clientTick(ClientTickEvent.Post event) {
      AdvancementJeiSync.clientTick();
   }

   @SubscribeEvent
   public void loggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
      ClientAdvancementInfo.clear();
      AdvancementJeiSync.onDisconnect();
      JeiIntegration.onLogout();
   }
}
