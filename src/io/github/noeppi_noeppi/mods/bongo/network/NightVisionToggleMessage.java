/*
 * Copyright (c) 2026 Big_Jls and DeepSeek-v4.1-Flash-1017.
 * Licensed under the Apache License, Version 2.0.
 * See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.network;

import io.github.noeppi_noeppi.mods.bongo.util.NightVision;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.HandlerThread;
import io.github.noeppi_noeppi.mods.bongo.compat.network.PacketHandler;

public record NightVisionToggleMessage() implements CustomPacketPayload {
   public static final Type<NightVisionToggleMessage> TYPE = new Type(Identifier.fromNamespaceAndPath("bongo", "night_vision_toggle"));
   public static final StreamCodec<RegistryFriendlyByteBuf, NightVisionToggleMessage> CODEC = StreamCodec.unit(new NightVisionToggleMessage());

   public Type<NightVisionToggleMessage> type() {
      return TYPE;
   }

   public static class Handler extends PacketHandler<NightVisionToggleMessage> {
      public Handler() {
         // 直接改玩家状态，必须在主线程处理
         super(NightVisionToggleMessage.TYPE, PacketFlow.SERVERBOUND, NightVisionToggleMessage.CODEC, HandlerThread.MAIN);
      }

      public void handle(NightVisionToggleMessage msg, IPayloadContext ctx) {
         if (ctx.player() instanceof ServerPlayer player) {
            NightVision.toggle(player);
         }
      }
   }
}
