/*
 * Original work: Bongo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.3 / NeoForge on 2026-12-16.
 * Changes: ported upstream JEI plugin to the JEI 31 API (Identifier + runtime
 * unavailable hook).
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.jei;

import javax.annotation.Nullable;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.Identifier;

/**
 * JEI plugin entry point, discovered by JEI via the {@link JeiPlugin} annotation.
 * Its only job is to capture the JEI runtime so bookmarks can be updated later.
 */
@JeiPlugin
public class BongoJeiPlugin implements IModPlugin {
   // Hardcoded mod id as JEI may load plugins before our own mod instance is ready.
   private static final Identifier ID = Identifier.fromNamespaceAndPath("bongo", "jeiplugin");

   @Nullable
   public static IJeiRuntime runtime = null;

   public BongoJeiPlugin() {
   }

   @Override
   public Identifier getPluginUid() {
      return ID;
   }

   @Override
   public void onRuntimeAvailable(IJeiRuntime runtime) {
      BongoJeiPlugin.runtime = runtime;
   }

   @Override
   public void onRuntimeUnavailable() {
      BongoJeiPlugin.runtime = null;
   }
}
