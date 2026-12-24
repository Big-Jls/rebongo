/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.codec.CodecHelper (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.codec;

import com.mojang.serialization.DataResult;
import java.util.concurrent.Callable;
import java.util.function.Supplier;
import javax.annotation.Nullable;

public final class CodecHelper {
   private CodecHelper() {
   }

   public static <T> DataResult<T> nonNull(@Nullable T value, String error) {
      return nonNull(value, () -> error);
   }

   public static <T> DataResult<T> nonNull(@Nullable T value, Supplier<String> error) {
      return value == null ? DataResult.error(error) : DataResult.success(value);
   }

   public static <T> DataResult<T> doesNotThrow(Callable<T> value) {
      try {
         return DataResult.success(value.call());
      } catch (Exception e) {
         return DataResult.error(() -> e.getClass().getSimpleName() + ": " + e.getMessage());
      }
   }

   @SafeVarargs
   public static <T> DataResult<T> or(Supplier<DataResult<T>>... results) {
      @SuppressWarnings("unchecked")
      Supplier<DataResult<T>>[] evaluated = new Supplier[results.length];
      for (int i = 0; i < results.length; i++) {
         DataResult<T> result = results[i].get();
         evaluated[i] = () -> result;
         if (result.result().isPresent()) {
            return result;
         }
      }
      return orPartial(evaluated);
   }

   @SafeVarargs
   public static <T> DataResult<T> orPartial(Supplier<DataResult<T>>... results) {
      DataResult<T> current = DataResult.error(() -> "Empty OR-chain.");
      for (Supplier<DataResult<T>> resultSupplier : results) {
         current = resultSupplier.get();
         if (current.resultOrPartial(err -> {}).isPresent()) {
            return current;
         }
      }
      return current;
   }
}
