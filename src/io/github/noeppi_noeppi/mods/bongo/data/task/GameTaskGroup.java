/*
 * Original work: Bingo - Copyright (c) noeppi_noeppi.
 * Licensed under the Apache License, Version 2.0.
 *
 * MODIFIED for Minecraft 26.2 / NeoForge by Big_Jls (with DeepSeek-v4.1-Flash-1017) on 2026-11-08.
 * Changes: Forge 1.20.1 to NeoForge 26.2 port (registration, payloads, data loading,
 * rendering, commands, codecs); upstream ids and namespaces restored.
 *
 * MODIFIED for Minecraft 26.4 / NeoForge on 2026-12-28.
 * Changes: optional per-type task count limits (min/max) for the weighted card
 * creation; the draw stays weight based, types that reached their maximum are
 * skipped and when only as many slots as missing minimums are left, only tasks
 * of types still below their minimum are drawn.
 * See LICENSE, NOTICE and THIRD-PARTY-NOTICES.md.
 */
package io.github.noeppi_noeppi.mods.bongo.data.task;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.noeppi_noeppi.mods.bongo.task.Task;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.server.MinecraftServer;

public class GameTaskGroup {
   public static final String PSEUDO_TYPE = "bongo.group";
   public static final Codec<GameTaskGroup> CODEC = RecordCodecBuilder.<Pair<String, GameTaskGroup>>create(
         instance -> instance.group(
               Codec.STRING.fieldOf("type").forGetter(Pair::getFirst),
               WeightedTaskProvider.CODEC.listOf().fieldOf("tasks").forGetter(pair -> pair.getSecond().tasks())
            )
            .apply(instance, (type, tasks) -> Pair.of(type, new GameTaskGroup(tasks)))
      )
      .flatXmap(
         pair -> "bongo.group".equals(pair.getFirst()) ? DataResult.success(pair.getSecond()) : DataResult.error(() -> "Not a task group"),
         group -> DataResult.success(Pair.of("bongo.group", group))
      );
   private final List<WeightedTaskProvider> tasks;
   private final List<Pair<Either<Task, GameTaskGroup>, Integer>> builtTasks;
   private final int totalWeight;

   public GameTaskGroup(List<WeightedTaskProvider> tasks) {
      this.tasks = List.copyOf(tasks);
      this.builtTasks = this.tasks.stream().flatMap(WeightedTaskProvider::elements).toList();
      this.totalWeight = this.tasks.stream().map(WeightedTaskProvider::totalWeight).reduce(0, Integer::sum);
   }

   public int totalWeight() {
      return this.totalWeight;
   }

   public int availableTasks() {
      return this.builtTasks.size();
   }

   public List<WeightedTaskProvider> tasks() {
      return this.tasks;
   }

   /**
    * Flattens this group (including nested groups) into all weighted tasks it contains.
    */
   public java.util.stream.Stream<WeightedTask> allWeightedTasks() {
      return this.tasks.stream().flatMap(provider -> {
         Either<WeightedTask, WeightedGroup> either = provider.decompose();
         if (either.left().isPresent()) {
            return java.util.stream.Stream.of(either.left().get());
         } else if (either.right().isPresent()) {
            return either.right().get().group().allWeightedTasks();
         } else {
            return java.util.stream.Stream.empty();
         }
      });
   }

   public Either<List<Task>, String> choseTasks(Random random, int taskAmount) {
      return this.choseTasks(random, taskAmount, Map.of());
   }

   public Either<List<Task>, String> choseTasks(Random random, int taskAmount, Map<String, TaskLimit> limits) {
      if (this.builtTasks.size() < taskAmount) {
         return Either.right("bongo.cmd.create.less.subgroup");
      }

      Map<String, TaskLimit> active = this.activeLimits(limits);
      if (active.isEmpty() || !this.canSatisfyLimits(taskAmount, active)) {
         return this.choseWeightedTasks(random, taskAmount);
      }

      int collectedTasks = 0;
      List<Task> theTasks = new ArrayList<>();
      Map<GameTaskGroup, Integer> theGroups = new HashMap<>();
      Map<String, Integer> typeCounts = new HashMap<>();
      boolean[] used = new boolean[this.builtTasks.size()];

      while (collectedTasks < taskAmount) {
         int remaining = taskAmount - collectedTasks;
         int deficit = 0;

         for (Entry<String, TaskLimit> entry : active.entrySet()) {
            int missing = entry.getValue().min() - typeCounts.getOrDefault(entry.getKey(), 0);
            if (missing > 0) {
               deficit += missing;
            }
         }

         boolean fillMinimums = remaining <= deficit;
         int eligibleWeight = 0;

         for (int i = 0; i < this.builtTasks.size(); i++) {
            if (!used[i] && this.isEligible(this.builtTasks.get(i), active, typeCounts, fillMinimums)) {
               eligibleWeight += this.builtTasks.get(i).getSecond();
            }
         }

         if (eligibleWeight <= 0) {
            return Either.right("bongo.cmd.create.less.subgroup");
         }

         int rand = random.nextInt(eligibleWeight);
         int weightCounted = 0;

         for (int i = 0; i < this.builtTasks.size(); i++) {
            if (used[i] || !this.isEligible(this.builtTasks.get(i), active, typeCounts, fillMinimums)) {
               continue;
            }

            Pair<Either<Task, GameTaskGroup>, Integer> pair = this.builtTasks.get(i);
            weightCounted += pair.getSecond();
            if (weightCounted > rand) {
               Either<Task, GameTaskGroup> taskDef = pair.getFirst();
               if (taskDef.left().isPresent()) {
                  Task task = taskDef.left().get();
                  theTasks.add(task.withWeight(pair.getSecond()));
                  typeCounts.merge(task.getType().id(), 1, Integer::sum);
               } else if (taskDef.right().isPresent()) {
                  theGroups.merge(taskDef.right().get(), 1, Integer::sum);
               }

               used[i] = true;
               collectedTasks++;
               break;
            }
         }
      }

      return this.expandGroups(random, theTasks, theGroups);
   }

   private Map<String, TaskLimit> activeLimits(Map<String, TaskLimit> limits) {
      Map<String, Integer> available = new HashMap<>();
      for (Pair<Either<Task, GameTaskGroup>, Integer> pair : this.builtTasks) {
         if (pair.getFirst().left().isPresent()) {
            available.merge(pair.getFirst().left().get().getType().id(), 1, Integer::sum);
         }
      }

      Map<String, TaskLimit> active = new HashMap<>();
      for (Entry<String, TaskLimit> entry : limits.entrySet()) {
         int count = available.getOrDefault(entry.getKey(), 0);
         TaskLimit limit = entry.getValue();
         if (count > 0 && limit.max() > 0) {
            int min = Math.min(Math.max(0, limit.min()), count);
            int max = Math.max(min, Math.min(limit.max(), count));
            active.put(entry.getKey(), new TaskLimit(min, max));
         }
      }
      return active;
   }

   private boolean canSatisfyLimits(int taskAmount, Map<String, TaskLimit> active) {
      Map<String, Integer> available = new HashMap<>();
      int unrestricted = 0;
      for (Pair<Either<Task, GameTaskGroup>, Integer> pair : this.builtTasks) {
         if (pair.getFirst().left().isPresent()) {
            String type = pair.getFirst().left().get().getType().id();
            available.merge(type, 1, Integer::sum);
            if (!active.containsKey(type)) {
               unrestricted++;
            }
         } else {
            unrestricted++;
         }
      }

      int minSum = 0;
      int maxSum = unrestricted;
      for (Entry<String, TaskLimit> entry : active.entrySet()) {
         minSum += entry.getValue().min();
         maxSum += Math.min(entry.getValue().max(), available.getOrDefault(entry.getKey(), 0));
      }
      return minSum <= taskAmount && maxSum >= taskAmount;
   }

   private boolean isEligible(
      Pair<Either<Task, GameTaskGroup>, Integer> pair,
      Map<String, TaskLimit> active,
      Map<String, Integer> typeCounts,
      boolean fillMinimums
   ) {
      String type = null;
      if (pair.getFirst().left().isPresent()) {
         type = pair.getFirst().left().get().getType().id();
      }

      TaskLimit limit = type == null ? null : active.get(type);
      if (limit == null) {
         return !fillMinimums;
      }

      int count = typeCounts.getOrDefault(type, 0);
      if (count >= limit.max()) {
         return false;
      }
      return !fillMinimums || count < limit.min();
   }

   private Either<List<Task>, String> choseWeightedTasks(Random random, int taskAmount) {
      int weightLeft = this.totalWeight;
      int collectedTasks = 0;
      List<Task> theTasks = new ArrayList<>();
      Map<GameTaskGroup, Integer> theGroups = new HashMap<>();
      List<Integer> theTasksIndices = new ArrayList<>();

      while (collectedTasks < taskAmount) {
         int rand = random.nextInt(weightLeft);
         int weightCounted = 0;

         for (int i = 0; i < this.builtTasks.size(); i++) {
            if (!theTasksIndices.contains(i)) {
               Pair<Either<Task, GameTaskGroup>, Integer> pair = this.builtTasks.get(i);
               weightCounted += pair.getSecond();
               if (weightCounted > rand) {
                  Either<Task, GameTaskGroup> taskDef = (Either<Task, GameTaskGroup>)pair.getFirst();
                  if (taskDef.left().isPresent()) {
                     theTasks.add(((Task)taskDef.left().get()).withWeight(pair.getSecond()));
                  } else if (taskDef.right().isPresent()) {
                     GameTaskGroup group = (GameTaskGroup)taskDef.right().get();
                     if (!theGroups.containsKey(group)) {
                        theGroups.put(group, 0);
                     }

                     theGroups.put(group, theGroups.get(group) + 1);
                  }

                  theTasksIndices.add(i);
                  collectedTasks++;
                  weightLeft -= pair.getSecond();
                  break;
               }
            }
         }
      }

      return this.expandGroups(random, theTasks, theGroups);
   }

   private Either<List<Task>, String> expandGroups(Random random, List<Task> theTasks, Map<GameTaskGroup, Integer> theGroups) {
      for (Entry<GameTaskGroup, Integer> entry : theGroups.entrySet()) {
         if (entry.getValue() > 0) {
            Either<List<Task>, String> result = entry.getKey().choseTasks(random, entry.getValue());
            if (result.right().isPresent() || result.left().isEmpty()) {
               return Either.right(result.right().isPresent() ? (String)result.right().get() : "Unknown Error");
            }

            theTasks.addAll((Collection<? extends Task>)result.left().get());
         }
      }

      Collections.shuffle(theTasks);
      return Either.left(theTasks);
   }

   public void validateTasks(MinecraftServer server) {
      for (WeightedTaskProvider entry : this.tasks) {
         Either<Task, GameTaskGroup> task = entry.decompose().mapLeft(WeightedTask::task).mapRight(WeightedGroup::group);
         task.left().ifPresent(t -> t.validate(server));
         task.right().ifPresent(t -> t.validateTasks(server));
      }
   }
}
