/*
 * Original work: Bingo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.2 / NeoForge by Big_Jls (with DeepSeek-v4.1-Flash-1017) on 2026-11-08.
 * Changes: Forge 1.20.1 to NeoForge 26.2 port (registration, payloads, data loading,
 * rendering, commands, codecs); upstream ids and namespaces restored.
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.noeppi_noeppi.mods.bongo.network.NightVisionToggleMessage;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyMapping.Category;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class Keybinds {
   // 26.3 输入从 GLFW 换成 SDL，GLFW 键码 89（Y）不再有效，改用 InputConstants.KEY_Y
   public static final KeyMapping BIG_OVERLAY = new KeyMapping("bongo.big_overlay", InputConstants.KEY_Y, Category.MISC);
   // N：切换个人无限夜视（P 是原版社交屏幕默认键；HexBingo 已占用 K/V/T/R/G/O）
   public static final KeyMapping NIGHT_VISION = new KeyMapping("bongo.key.night_vision", InputConstants.KEY_N, Category.MISC);

   public static void registerKeyBinds(RegisterKeyMappingsEvent event) {
      event.register(BIG_OVERLAY);
      event.register(NIGHT_VISION);
   }

   @SubscribeEvent
   public static void clientTick(Post event) {
      while (NIGHT_VISION.consumeClick()) {
         if (Minecraft.getInstance().getConnection() != null) {
            ClientPacketDistributor.sendToServer(new NightVisionToggleMessage(), new CustomPacketPayload[0]);
         }
      }
   }
}
