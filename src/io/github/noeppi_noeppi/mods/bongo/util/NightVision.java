/*
 * Copyright (c) 2026 Big_Jls and DeepSeek-v4.1-Flash-1017.
 * Licensed under the Apache License, Version 2.0.
 * See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.util;

import io.github.noeppi_noeppi.mods.bongo.config.GameplayConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

/**
 * ReBongo 自带的无限夜视：玩家按 N 键可单独开关，默认值由服务端配置
 * {@code night_vision_default} 决定。个人选择保存在玩家持久化数据中。
 */
public final class NightVision {
   // 0 = 跟随配置，1 = 强制开启，2 = 强制关闭
   private static final String OVERRIDE_TAG = "bongo_night_vision_override";

   public static boolean isEnabled(ServerPlayer player) {
      int override = player.getPersistentData().getIntOr(OVERRIDE_TAG, 0);
      if (override == 1) {
         return true;
      }
      if (override == 2) {
         return false;
      }
      return GameplayConfig.nightVisionDefault.get();
   }

   public static void tick(ServerPlayer player) {
      MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
      if (isEnabled(player)) {
         if (current == null) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, true, false, false));
         }
      } else if (current != null && current.isInfiniteDuration()) {
         // 只移除我们自己发放的永久夜视，不碰玩家自己喝的限时药水
         player.removeEffect(MobEffects.NIGHT_VISION);
      }
   }

   public static boolean toggle(ServerPlayer player) {
      boolean enabled = !isEnabled(player);
      player.getPersistentData().putInt(OVERRIDE_TAG, enabled ? 1 : 2);

      if (enabled) {
         player.removeEffect(MobEffects.NIGHT_VISION);
         player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, true, false, false));
      } else {
         MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
         if (current != null && current.isInfiniteDuration()) {
            player.removeEffect(MobEffects.NIGHT_VISION);
         }
      }

      player.sendSystemMessage(Component.translatable(enabled ? "bongo.night_vision.on" : "bongo.night_vision.off"));
      return enabled;
   }

   private NightVision() {
   }
}
