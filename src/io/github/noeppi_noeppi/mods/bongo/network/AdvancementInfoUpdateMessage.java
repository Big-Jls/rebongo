/*
 * Original work: Bingo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.2 / NeoForge by Big_Jls (with DeepSeek-v4.1-Flash-1017) on 2026-11-08.
 * Changes: Forge 1.20.1 to NeoForge 26.2 port (registration, payloads, data loading,
 * rendering, commands, codecs); upstream ids and namespaces restored.
 *
 * MODIFIED for Minecraft 26.3 / NeoForge on 2026-12-21.
 * Changes: also send description, parent advancement and frame type so the optional
 * JEI advancement pages can show how to complete an advancement and its parent.
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.network;

import io.github.noeppi_noeppi.mods.bongo.util.ClientAdvancementInfo;
import java.util.Optional;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.github.noeppi_noeppi.mods.bongo.compat.network.PacketHandler;

public record AdvancementInfoUpdateMessage(
      Identifier id,
      ItemStack display,
      Component translation,
      Component description,
      Optional<Identifier> parent,
      AdvancementType frame
) implements CustomPacketPayload {
   public static final Type<AdvancementInfoUpdateMessage> TYPE = new Type(Identifier.fromNamespaceAndPath("bongo", "advancement_info"));
   public static final StreamCodec<RegistryFriendlyByteBuf, AdvancementInfoUpdateMessage> CODEC = StreamCodec.composite(
      Identifier.STREAM_CODEC,
      AdvancementInfoUpdateMessage::id,
      ItemStack.STREAM_CODEC,
      AdvancementInfoUpdateMessage::display,
      ComponentSerialization.STREAM_CODEC,
      AdvancementInfoUpdateMessage::translation,
      ComponentSerialization.STREAM_CODEC,
      AdvancementInfoUpdateMessage::description,
      ByteBufCodecs.optional(Identifier.STREAM_CODEC),
      AdvancementInfoUpdateMessage::parent,
      AdvancementType.STREAM_CODEC,
      AdvancementInfoUpdateMessage::frame,
      AdvancementInfoUpdateMessage::new
   );

   public Type<AdvancementInfoUpdateMessage> type() {
      return TYPE;
   }

   public static class Handler extends PacketHandler<AdvancementInfoUpdateMessage> {
      public Handler() {
         super(PacketFlow.CLIENTBOUND, AdvancementInfoUpdateMessage.CODEC, AdvancementInfoUpdateMessage.TYPE);
      }

      public void handle(AdvancementInfoUpdateMessage msg, IPayloadContext ctx) {
         ClientAdvancementInfo.updateAdvancementInfo(msg.id(), msg.display(), msg.translation(), msg.description(), msg.parent(), msg.frame());
      }
   }
}
