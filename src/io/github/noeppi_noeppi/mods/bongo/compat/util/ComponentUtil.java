/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.util.game.ComponentUtil (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.util;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.util.FormattedCharSequence;

public final class ComponentUtil {
   private ComponentUtil() {
   }

   public static FormattedCharSequence subSequence(FormattedCharSequence text, int start) {
      if (start == 0) {
         return text;
      }
      return subSequence(text, start, Integer.MAX_VALUE - 1);
   }

   public static FormattedCharSequence subSequence(FormattedCharSequence text, int start, int end) {
      if (start < 0 || end < 0) {
         throw new IllegalArgumentException("Negative bounds");
      }
      if (end <= start) {
         return FormattedCharSequence.EMPTY;
      }
      return sink -> {
         AtomicInteger relOff = new AtomicInteger(0);
         AtomicInteger total = new AtomicInteger(0);
         return text.accept((relPosition, style, codePoint) -> {
            int current = total.getAndIncrement();
            if (current == start) {
               relOff.set(-relPosition);
            } else if (relPosition == 0) {
               relOff.set(0);
            }
            if (current >= start && current < end) {
               return sink.accept(relPosition + relOff.get(), style, codePoint);
            }
            return true;
         });
      };
   }
}
