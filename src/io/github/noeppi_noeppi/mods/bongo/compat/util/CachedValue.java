/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.util.lazy.CachedValue (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.util;

import java.util.function.Supplier;
import javax.annotation.Nonnull;

public class CachedValue<T> {
   private final Supplier<? extends T> supplier;
   private T value;
   private boolean valid;

   public CachedValue(@Nonnull Supplier<? extends T> supplier) {
      this.supplier = supplier;
   }

   public T get() {
      if (!this.valid) {
         this.value = this.supplier.get();
         this.valid = true;
      }
      return this.value;
   }

   public CachedValue<T> copy() {
      CachedValue<T> copy = new CachedValue<>(this.supplier);
      if (this.valid) {
         copy.value = this.value;
         copy.valid = true;
      }
      return copy;
   }

   public void invalidate() {
      this.valid = false;
   }
}
