/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.util.lazy.LazyValue (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.util;

import java.util.function.Supplier;
import javax.annotation.Nonnull;

public class LazyValue<T> {
   private Supplier<? extends T> supplier;
   private T value;
   private Exception evaluationException;

   public LazyValue(@Nonnull Supplier<? extends T> supplier) {
      this.supplier = supplier;
   }

   public T get() {
      if (this.supplier != null) {
         try {
            this.value = this.supplier.get();
         } catch (Exception e) {
            this.value = null;
            this.evaluationException = e;
         } finally {
            this.supplier = null;
         }
      }
      if (this.evaluationException != null) {
         throw new IllegalStateException("Evaluation of LazyValue failed", this.evaluationException);
      }
      return this.value;
   }
}
