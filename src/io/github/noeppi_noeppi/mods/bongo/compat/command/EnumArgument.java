/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.command.EnumArgumentIgnoreCase (LibX by ModdingX, Apache License 2.0)
 * and ported to the Minecraft 26.4 SerializableArgument system.
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.command;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Case-insensitive enum argument for the 26.4 command system.
 */
public final class EnumArgument<T extends Enum<T>> implements SerializableArgument.ContextFree<T> {
   private static final MapCodec<EnumArgument<?>> MAP_CODEC = Codec.STRING.fieldOf("enum")
      .xmap(EnumArgument::fromClassName, arg -> arg.enumClass.getName());
   private static final StreamCodec<io.netty.buffer.ByteBuf, EnumArgument<?>> STREAM_CODEC = ByteBufCodecs.STRING_UTF8
      .map(EnumArgument::fromClassName, arg -> arg.enumClass.getName());

   public static final SerializableArgument.Type<EnumArgument<?>> TYPE = new SerializableArgument.Type<>(MAP_CODEC, STREAM_CODEC);

   public static <R extends Enum<R>> EnumArgument<R> enumArgument(Class<R> enumClass) {
      return new EnumArgument<>(enumClass);
   }

   private final Class<T> enumClass;
   private final DynamicCommandExceptionType invalidValue;

   private EnumArgument(Class<T> enumClass) {
      if (!enumClass.isEnum()) {
         throw new IllegalArgumentException("Can't create enum argument for non-enum class.");
      }
      this.enumClass = enumClass;
      this.invalidValue = new DynamicCommandExceptionType(
         name -> Component.translatable("bongo.command.argument.enum.invalid", name, enumClass.getSimpleName())
      );
   }

   private static EnumArgument<?> fromClassName(String name) {
      try {
         Class<?> cls = Class.forName(name);
         if (!cls.isEnum()) {
            throw new IllegalArgumentException("Not an enum class: " + name);
         }
         return createUnchecked(cls);
      } catch (ClassNotFoundException e) {
         throw new IllegalArgumentException("Unknown enum class: " + name, e);
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static EnumArgument<?> createUnchecked(Class<?> cls) {
      return new EnumArgument((Class) cls);
   }

   @Override
   public T parse(StringReader reader) throws CommandSyntaxException {
      String str = reader.readUnquotedString().toLowerCase(Locale.ROOT);
      for (T t : this.enumClass.getEnumConstants()) {
         if (t.name().toLowerCase(Locale.ROOT).equals(str)) {
            return t;
         }
      }
      throw this.invalidValue.createWithContext(reader, str);
   }

   @Override
   public java.util.concurrent.CompletableFuture<Suggestions> listSuggestions(CommandContext<? extends SuggestionContext> context, SuggestionsBuilder builder) {
      String remaining = builder.getRemainingLowerCase();
      for (T t : this.enumClass.getEnumConstants()) {
         String name = t.name().toLowerCase(Locale.ROOT);
         if (name.startsWith(remaining)) {
            builder.suggest(name);
         }
      }
      return CompletableFuture.completedFuture(builder.build());
   }

   @Override
   public Collection<String> getExamples() {
      return Stream.of(this.enumClass.getEnumConstants()).map(Enum::name).map(str -> str.toLowerCase(Locale.ROOT)).collect(Collectors.toList());
   }

   @Override
   @SuppressWarnings({"unchecked", "rawtypes"})
   public SerializableArgument.Type<? extends SerializableArgument.ContextFree<T>> type() {
      return (SerializableArgument.Type) TYPE;
   }
}
