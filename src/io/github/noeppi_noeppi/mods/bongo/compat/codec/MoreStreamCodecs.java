/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.codec.MoreStreamCodecs (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.codec;

import io.netty.buffer.ByteBuf;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public final class MoreStreamCodecs {
   private MoreStreamCodecs() {
   }

   /** A stream codec for NBT compound tags. */
   public static final StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = StreamCodec.of(
      FriendlyByteBuf::writeNbt,
      buf -> Objects.requireNonNull(FriendlyByteBuf.readNbt(buf), "Not a compound tag.")
   );
}
