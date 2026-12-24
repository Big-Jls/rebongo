/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.network.PacketHandler (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.HandlerThread;

/**
 * Describes one payload: its type, direction, codec and the thread its handler runs on.
 */
public abstract class PacketHandler<T extends CustomPacketPayload> {
   private final CustomPacketPayload.Type<T> type;
   private final PacketFlow direction;
   private final StreamCodec<? super RegistryFriendlyByteBuf, T> codec;
   private final HandlerThread thread;

   protected PacketHandler(PacketFlow direction, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, CustomPacketPayload.Type<T> type) {
      this(type, direction, codec, HandlerThread.NETWORK);
   }

   protected PacketHandler(CustomPacketPayload.Type<T> type, PacketFlow direction, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, HandlerThread thread) {
      this.type = type;
      this.direction = direction;
      this.codec = codec;
      this.thread = thread;
   }

   public CustomPacketPayload.Type<T> type() {
      return this.type;
   }

   public final PacketFlow direction() {
      return this.direction;
   }

   public final StreamCodec<? super RegistryFriendlyByteBuf, T> codec() {
      return this.codec;
   }

   public final HandlerThread target() {
      return this.thread;
   }

   public void handle(T msg, IPayloadContext ctx) {
      // Not abstract on purpose: allows handlers to be omitted on a side.
   }
}
