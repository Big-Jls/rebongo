/*
 * ReBongo standalone compatibility layer.
 * Adapted from org.moddingx.libx.datapack.DataLoader (LibX by ModdingX, Apache License 2.0).
 * Licensed under the Apache License, Version 2.0. See LICENSE and NOTICE.
 */
package io.github.noeppi_noeppi.mods.bongo.compat.datapack;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import io.github.noeppi_noeppi.mods.bongo.BingoMod;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Util;

/**
 * Loads json data from a {@link ResourceManager}. Mirrors LibX semantics: resources are scanned
 * below {@code basePath} in every namespace, the relative path (without {@code .json}) becomes the id path.
 */
public final class DataLoader {
   private static final Gson GSON = Util.make(() -> {
      GsonBuilder builder = new GsonBuilder();
      builder.disableHtmlEscaping();
      builder.setLenient();
      builder.setPrettyPrinting();
      return builder.create();
   });

   private DataLoader() {
   }

   public static <T> Map<Identifier, T> loadJson(ResourceManager rm, String basePath, Codec<T> codec) throws IOException {
      return loadJson(rm, basePath, (id, json) -> {
         DataResult<T> result = codec.decode(JsonOps.INSTANCE, json).map(Pair::getFirst);
         if (result.result().isPresent()) {
            return result.result().get();
         }
         String err = result.error().map(DataResult.Error::message).orElse("Unknown error");
         if (err.length() > 100) {
            err = err.substring(0, 100) + " ...";
         }
         BingoMod.logger.error("Failed to load data entry {}: {}", id, err);
         return null;
      });
   }

   public static <T> Map<Identifier, T> loadJson(ResourceManager rm, String basePath, ResourceFactory<JsonElement, T> factory) throws IOException {
      return collectJson(locate(rm, basePath, "json", true), factory);
   }

   public static <T> Map<Identifier, T> collectJson(List<ResourceEntry> resources, ResourceFactory<JsonElement, T> factory) throws IOException {
      Map<Identifier, T> map = new HashMap<>();
      for (ResourceEntry entry : resources) {
         T value;
         try (Reader reader = new InputStreamReader(entry.resource().open(), StandardCharsets.UTF_8)) {
            JsonElement json = GSON.fromJson(reader, JsonElement.class);
            value = factory.apply(entry.id(), json);
         }
         if (value != null) {
            map.put(entry.id(), value);
         }
      }
      return ImmutableMap.copyOf(map);
   }

   public static List<ResourceEntry> locate(ResourceManager rm, String basePath, @Nullable String suffix, boolean recursive) {
      Map<Identifier, Resource> resources = rm.listResources(basePath, file -> suffix == null || file.getPath().endsWith("." + suffix));
      ImmutableMap.Builder<Identifier, Resource> builder = ImmutableMap.builder();
      for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
         Identifier id = entry.getKey();
         if (!id.getPath().startsWith(basePath + "/")) {
            continue;
         }
         if (suffix != null && !id.getPath().endsWith("." + suffix)) {
            continue;
         }
         int end = id.getPath().length() - (suffix == null ? 0 : suffix.length() + 1);
         String realPath = id.getPath().substring(basePath.length() + 1, end);
         if (realPath.isEmpty() || (!recursive && realPath.contains("/"))) {
            continue;
         }
         builder.put(Identifier.fromNamespaceAndPath(id.getNamespace(), realPath), entry.getValue());
      }
      return builder.build().entrySet().stream().map(e -> new ResourceEntry(e.getKey(), e.getValue())).toList();
   }

   public record ResourceEntry(Identifier id, Resource resource) {
   }

   @FunctionalInterface
   public interface ResourceFactory<T, R> {
      @Nullable
      R apply(Identifier id, T value) throws IOException;
   }
}
