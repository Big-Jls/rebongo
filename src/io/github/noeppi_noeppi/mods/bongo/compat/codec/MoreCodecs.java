/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.codec.MoreCodecs and org.moddingx.libx.impl.codec.*
 * (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.codec;

import com.google.gson.JsonPrimitive;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import io.github.noeppi_noeppi.mods.bongo.compat.util.LazyValue;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.util.Unit;

/**
 * The subset of LibX {@code MoreCodecs} used by ReBongo, with the same semantics.
 */
public final class MoreCodecs {
   private MoreCodecs() {
   }

   public static <M, E> Codec<Pair<M, E>> extend(Codec<M> codec, MapCodec<E> extension) {
      return extend(codec, extension, Function.identity(), Pair::of);
   }

   public static <A, M, E> Codec<A> extend(Codec<M> codec, MapCodec<E> extension, Function<A, Pair<M, E>> decompose, BiFunction<M, E, A> construct) {
      return mapDispatch(
         extension,
         key -> DataResult.success(codec),
         decompose.andThen(Pair::swap),
         (e, m) -> DataResult.success(construct.apply(m, e))
      );
   }

   public static <A, K, V> Codec<A> mapDispatch(
         MapCodec<K> keyCodec,
         Function<K, DataResult<Codec<? extends V>>> valueCodecs,
         Function<A, Pair<K, V>> decompose,
         BiFunction<K, V, DataResult<A>> construct) {
      return new MapDispatchedCodec<>(keyCodec, valueCodecs, decompose, construct);
   }

   public static <T> Codec<T> lazy(Supplier<Codec<T>> codec) {
      return new LazyCodec<>(codec);
   }

   public static <T> MapCodec<Optional<T>> optionalFieldOf(Codec<T> codec, String name) {
      return new TrueOptionalMapCodec<>(codec, name);
   }

   public static <T> MapCodec<T> optionalFieldOf(Codec<T> codec, String name, T defaultValue) {
      return optionalFieldOf(codec, name).xmap(
         value -> value.orElse(defaultValue),
         value -> Objects.equals(value, defaultValue) ? Optional.empty() : Optional.of(value)
      );
   }

   public static Codec<Unit> fixed(String value) {
      return new FixedCodec(new Dynamic<>(JsonOps.INSTANCE, new JsonPrimitive(value)));
   }

   public static <T extends Enum<T>> Codec<T> enumCodec(Class<T> clazz) {
      return new EnumCodec<>(clazz);
   }

   private static final class MapDispatchedCodec<A, K, V> implements Codec<A> {
      private final MapCodec<K> keyCodec;
      private final Function<K, DataResult<Codec<? extends V>>> valueCodecs;
      private final Function<A, Pair<K, V>> decompose;
      private final BiFunction<K, V, DataResult<A>> construct;

      private MapDispatchedCodec(MapCodec<K> keyCodec, Function<K, DataResult<Codec<? extends V>>> valueCodecs, Function<A, Pair<K, V>> decompose, BiFunction<K, V, DataResult<A>> construct) {
         this.keyCodec = keyCodec;
         this.valueCodecs = valueCodecs;
         this.decompose = decompose;
         this.construct = construct;
      }

      @Override
      public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
         Pair<K, V> pair = this.decompose.apply(input);
         @SuppressWarnings("unchecked")
         DataResult<Codec<V>> valueCodec = (DataResult<Codec<V>>)(DataResult<?>)this.valueCodecs.apply(pair.getFirst());
         return valueCodec
            .mapError(err -> "No value codec available for " + pair.getFirst() + ": " + err)
            .flatMap(codec -> codec.encode(pair.getSecond(), ops, prefix)
               .mapError(err -> "Could not encode base element for key " + pair.getFirst() + ": " + err))
            .flatMap(encoded -> ops.getMap(encoded)
               .mapError(err -> "Map dispatched base codec encoded a value which is not a MapLike for key " + pair.getFirst()))
            .flatMap(base -> this.keyCodec.keys(ops)
               .filter(key -> base.get(key) != null).findFirst()
               .map(dupKey -> DataResult.<MapLike<T>>error(() -> "Key was encoded by base codec: " + dupKey + " (for " + pair.getFirst() + ")"))
               .orElseGet(() -> DataResult.success(base)))
            .flatMap(base -> {
               RecordBuilder<T> keys = this.keyCodec.encode(pair.getFirst(), ops, ops.mapBuilder());
               return keys.build(ops.empty())
                  .mapError(err -> "Failed to build key map in map dispatched codec for key " + pair.getFirst() + ": " + err)
                  .flatMap(keyMap -> ops.mergeToMap(keyMap, base)
                     .mapError(err -> "Failed to merge base and key in map dispatched codec for key " + pair.getFirst() + ": " + err));
            });
      }

      @Override
      public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
         return ops.getMap(input)
            .mapError(err -> "Input is not a MapLike")
            .flatMap(map -> this.keyCodec.decode(ops, map)
               .mapError(err -> "Failed to decode key: " + err)
               .map(key -> Pair.of(key, map)))
            .flatMap(pair -> this.valueCodecs.apply(pair.getFirst())
               .mapError(err -> "No value codec available for " + pair.getFirst() + ": " + err)
               .flatMap(codec -> ops.mergeToMap(ops.emptyMap(), pair.getSecond())
                  .flatMap(merged -> codec.decode(ops, merged))
                  .mapError(err -> "Failed to decode dispatched value for key " + pair.getFirst() + ": " + err))
               .flatMap(result -> this.construct.apply(pair.getFirst(), result.getFirst())
                  .mapError(err -> "Failed to construct result for key " + pair.getFirst() + ": " + err)
                  .map(constructed -> Pair.of(constructed, result.getSecond()))));
      }

      @Override
      public String toString() {
         return "MapDispatchedCodec[key=" + this.keyCodec + "]";
      }
   }

   private static final class TrueOptionalMapCodec<A> extends MapCodec<Optional<A>> {
      private final Codec<A> codec;
      private final String name;

      private TrueOptionalMapCodec(Codec<A> codec, String name) {
         this.codec = codec;
         this.name = name;
      }

      @Override
      public <T> Stream<T> keys(DynamicOps<T> ops) {
         return Stream.of(ops.createString(this.name));
      }

      @Override
      public <T> DataResult<Optional<A>> decode(DynamicOps<T> ops, MapLike<T> input) {
         T value = input.get(this.name);
         return value == null ? DataResult.success(Optional.empty()) : this.codec.parse(ops, value).map(Optional::of);
      }

      @Override
      public <T> RecordBuilder<T> encode(Optional<A> input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
         return input.isPresent() ? prefix.add(this.name, this.codec.encodeStart(ops, input.get())) : prefix;
      }

      @Override
      public String toString() {
         return "TrueOptionalMapCodec[" + this.name + ": " + this.codec + "]";
      }
   }

   private static final class FixedCodec implements Codec<Unit> {
      private final Dynamic<?> serializedValue;

      private FixedCodec(Dynamic<?> serializedValue) {
         this.serializedValue = serializedValue;
      }

      @Override
      public <T> DataResult<T> encode(Unit unit, DynamicOps<T> ops, T prefix) {
         return ops.mergeToPrimitive(prefix, this.serializedValue.convert(ops).getValue());
      }

      @Override
      public <T> DataResult<Pair<Unit, T>> decode(DynamicOps<T> ops, T input) {
         Dynamic<?> dynamic = new Dynamic<>(ops, input).convert(this.serializedValue.getOps());
         return Objects.equals(this.serializedValue, dynamic)
            ? DataResult.success(Pair.of(Unit.INSTANCE, ops.empty()))
            : DataResult.error(() -> "Wrong value in fixed codec.");
      }

      @Override
      public String toString() {
         return "FixedCodec[" + this.serializedValue + "]";
      }
   }

   private static final class EnumCodec<A extends Enum<A>> implements Codec<A> {
      private final Class<A> clazz;

      private EnumCodec(Class<A> clazz) {
         if (!clazz.isEnum()) {
            throw new IllegalArgumentException("Can't create enum codec for non-enum class: " + clazz);
         }
         this.clazz = clazz;
      }

      @Override
      public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
         if (ops.compressMaps()) {
            return ops.mergeToPrimitive(prefix, ops.createInt(input.ordinal()));
         }
         return ops.mergeToPrimitive(prefix, ops.createString(input.name()));
      }

      @Override
      public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
         return ops.compressMaps()
            ? CodecHelper.or(() -> this.decodeById(ops, input), () -> this.decodeByName(ops, input))
            : CodecHelper.or(() -> this.decodeByName(ops, input), () -> this.decodeById(ops, input));
      }

      private <T> DataResult<Pair<A, T>> decodeById(DynamicOps<T> ops, T input) {
         return ops.getNumberValue(input)
            .flatMap(number -> CodecHelper.doesNotThrow(() -> {
               A[] elems = this.clazz.getEnumConstants();
               try {
                  return elems[number.intValue()];
               } catch (ArrayIndexOutOfBoundsException e) {
                  throw new IllegalStateException("Invalid enum constant id: " + number + " (" + number.intValue() + ")");
               }
            }))
            .map(r -> Pair.of(r, ops.empty()));
      }

      private <T> DataResult<Pair<A, T>> decodeByName(DynamicOps<T> ops, T input) {
         return ops.getStringValue(input)
            .flatMap(str -> CodecHelper.doesNotThrow(() -> Enum.valueOf(this.clazz, str)))
            .map(r -> Pair.of(r, ops.empty()));
      }

      @Override
      public String toString() {
         return "EnumCodec[" + this.clazz.getName() + "]";
      }
   }

   private static final class LazyCodec<A> implements Codec<A> {
      private final LazyValue<Codec<A>> codec;

      private LazyCodec(Supplier<Codec<A>> codec) {
         this.codec = new LazyValue<>(codec);
      }

      @Override
      public <T> DataResult<T> encode(A input, DynamicOps<T> ops, T prefix) {
         return this.codec.get().encode(input, ops, prefix);
      }

      @Override
      public <T> DataResult<Pair<A, T>> decode(DynamicOps<T> ops, T input) {
         return this.codec.get().decode(ops, input);
      }

      @Override
      public String toString() {
         return "LazyCodec[...]";
      }
   }
}
