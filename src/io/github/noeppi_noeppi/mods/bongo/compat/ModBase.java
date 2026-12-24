/*
 * ReBongo standalone compatibility layer.
 * Replaces org.moddingx.libx.mod.ModX (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat;

import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Minimal replacement for LibX {@code ModX}: keeps the mod id, registers the setup listeners
 * on the mod event bus and provides {@link #id(String)}.
 */
public abstract class ModBase {
   public final String modid;
   public final IEventBus modBus;

   protected ModBase(String modid, IEventBus modBus) {
      this.modid = modid;
      this.modBus = modBus;
      modBus.addListener(this::setup);
      modBus.addListener(this::clientSetup);
   }

   protected abstract void setup(FMLCommonSetupEvent event);

   protected abstract void clientSetup(FMLClientSetupEvent event);

   public final Identifier id(String path) {
      return Identifier.fromNamespaceAndPath(this.modid, path);
   }
}
