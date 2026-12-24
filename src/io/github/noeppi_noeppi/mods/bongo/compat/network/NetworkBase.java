/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.network.NetworkX (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.network;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nonnull;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Minimal replacement for LibX {@code NetworkX}: collects {@link PacketHandler}s in the constructor
 * and registers them on {@link RegisterPayloadHandlersEvent} with a shared protocol version.
 */
public abstract class NetworkBase {
   private final Object lock = new Object();
   private final String modid;
   private final String version;
   private HashSet<String> usedIds = new HashSet<>();
   private final List<PacketType<?>> packetTypes = new ArrayList<>();

   protected NetworkBase(String modid, IEventBus modBus) {
      this.modid = modid;
      this.version = this.getVersion();
      modBus.addListener(this::runRegistration);
   }

   protected abstract String getVersion();

   protected final <T extends CustomPacketPayload> void register(PacketHandler<T> handler) {
      this.doRegister(handler, false);
   }

   protected final <T extends CustomPacketPayload> void registerOptional(PacketHandler<T> handler) {
      this.doRegister(handler, true);
   }

   private <T extends CustomPacketPayload> void doRegister(PacketHandler<T> handler, boolean optional) {
      synchronized (this.lock) {
         CustomPacketPayload.Type<T> type = handler.type();
         if (!Objects.equals(this.modid, type.id().getNamespace())) {
            throw new IllegalArgumentException("Invalid packet namespace " + type.id().getNamespace() + ", expected " + this.modid);
         } else if (this.usedIds == null) {
            throw new IllegalStateException("Network packet handler registered too late.");
         } else if (this.usedIds.add(type.id().getPath())) {
            this.packetTypes.add(new PacketType<>(type, handler, optional));
         } else {
            throw new IllegalStateException("Duplicate packet id: " + type.id());
         }
      }
   }

   private void runRegistration(RegisterPayloadHandlersEvent event) {
      synchronized (this.lock) {
         for (PacketType<?> packetType : this.packetTypes) {
            this.registerHandler(event, packetType);
         }
         this.usedIds = null;
      }
   }

   private <T extends CustomPacketPayload> void registerHandler(RegisterPayloadHandlersEvent event, PacketType<T> packetType) {
      synchronized (this.lock) {
         PayloadRegistrar registrar = event.registrar(this.version).executesOn(packetType.handler().target());
         if (packetType.optional()) {
            registrar = registrar.optional();
         }
         switch (packetType.handler().direction()) {
            case CLIENTBOUND -> registrar.playToClient(packetType.type(), packetType.handler().codec(), new WrappedHandler<>(packetType.handler()));
            case SERVERBOUND -> registrar.playToServer(packetType.type(), packetType.handler().codec(), new WrappedHandler<>(packetType.handler()));
         }
      }
   }

   private record PacketType<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type, PacketHandler<T> handler, boolean optional) {
   }

   private record WrappedHandler<T extends CustomPacketPayload>(PacketHandler<T> handler) implements IPayloadHandler<T> {
      @Override
      public void handle(@Nonnull T payload, @Nonnull IPayloadContext context) {
         this.handler.handle(payload, context);
      }
   }
}
