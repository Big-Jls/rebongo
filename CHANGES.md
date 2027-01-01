# Changelog

## 26.4.1-1.0.0-port.1 — 2026-12-25

### Changed

- **Upgraded to Minecraft 26.4.1 / NeoForge 26.4.1.3-beta.**
- **LibX dependency removed.** LibX still has no 26.4.1 build, so the small LibX surface
  Bongo used is now provided by a built-in compatibility layer under
  `src/io/github/noeppi_noeppi/mods/bongo/compat/` (adapted from LibX, Apache-2.0):
  - `ModBase` replaces `ModX`; `BingoMod$` builds its codecs lazily without
    `ProcessorInterface` / `LazyMapBuilder` (`BingoMod$.codec(Class)` instead of `Codecs.get`).
  - `compat.network.NetworkBase` / `PacketHandler` replace `NetworkX` / `PacketHandler`
    (same payload registration on `RegisterPayloadHandlersEvent`, protocol version `"6"`).
  - `compat.codec.MoreCodecs` / `CodecHelper` / `MoreStreamCodecs` replace the LibX codecs
    (`extend`, `mapDispatch`, `lazy`, `optionalFieldOf`, `fixed`, `enumCodec`, `COMPOUND_TAG`).
  - `compat.datapack.DataLoader` replaces `DataLoader.loadJson` (same multi-namespace folder
    scan and soft error logging for `bingo_tasks` / `bingo_settings`).
  - `compat.command.EnumArgument` replaces `EnumArgumentIgnoreCase` (port of the LibX
    case-insensitive enum argument to 26.4.1 `SerializableArgument`).
  - `CachedValue`, `LazyValue`, `ServerMessages`, `CommandUtil`, `ComponentUtil.subSequence`,
    `ClientTickHandler` replace the remaining helpers; `ItemBase` / `BlockBase` branches in
    `TaskTypeItem` and `RenderHelper.resetColor()` were dropped (ReBongo never used them).
  - `neoforge.mods.toml` no longer declares a `libx` dependency; `build.ps1` no longer takes
    `-LibXJar` and now defaults to `26.4.1` / `26.4.1.3-beta` with FancyModLoader 13.
- **26.4.1 Minecraft / NeoForge API migration:**
  - Commands: `GameTasksArgument` and `GameSettingsArgument` are rewritten as
    `SerializableArgument.ContextFree` with `SerializableArgument.Type` (MapCodec + StreamCodec)
    registered in `Registries.COMMAND_ARGUMENT_TYPE`; `IntegerArgument` / `BooleanArgument`
    replace the Brigadier argument types; `.requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))`
    replaces `HasCommandLevel`; `Mth.clamp` usage in `SpreadCommand` replaced with `Math.min/max`.
  - HUD: `RenderOverlay` implements `HudLayer` with `render(GuiGraphicsExtractor)`;
    `BingoMod` listens to `RegisterHudLayersEvent` and uses `VanillaHudLayers.BOSS_OVERLAY`.
  - Rendering: `ItemRenderUtil` blits with `GuiPipeline.TEXTURED`.
  - `DyeColor#getTextColor()` removal: restored the 1.21 vanilla dye text-color table in
    `Util.dyeTextColor(DyeColor)` (used by team text formatting and the card overlay).
  - `SoundEvents.UI_TOAST_CHALLENGE_COMPLETE` is now a `Holder<SoundEvent>`; `.value()` is
    passed to `Util.sound`.
  - `DataLoader` Gson builder uses `setLenient()` (older Gson API present on the compile
    classpath alongside Gson 2.15).
- **Optional integrations updated:** JEI 32 (`IIngredientRenderer#getTooltip` now takes
  `Item.TooltipContext` and `Player`), Curios 18 API jars for 26.4.1.
- Added `bongo.command.argument.enum.invalid` to `en_us.json` / `zh_cn.json` for the
  invalid enum value message of `/bingo join <team>`.
- **Difficulty data (`bingo_tasks/hard.json`) is now a superset of easy and normal.**
  Hard gained all items that were only in easy/normal (+499 → 1264 items), the 9 missing
  basic overworld biomes (+9 → 67), the 12 missing common entities (+12 → 90) and
  `husbandry/axolotl_in_a_bucket` (+1 → 122 advancements; all non-root advancements).
  Newly added simple/common entries use low hard weights (items: source weight ≥25 → 5,
  20–24 → 6, 15–19 → 8, 10–14 → 10, ≤9 → 12; simple biomes 5–8; common mobs 5–6;
  axolotl advancement 5) so trivial tasks rarely appear in hard. The 26 inherited simple
  entries that still had weights 24–30 were lowered as well: apple, brown_mushroom,
  minecart, lantern, poppy, porkchop, potato, polished_andesite, basalt, bone_block,
  coal_block, mutton, painting, peony, flower_pot, water_bucket, sugar, writable_book → 6;
  chipped_anvil, cod_bucket, fermented_spider_eye, fletching_table, furnace_minecart,
  lodestone, crossbow, piston → 8. `the_void`, `giant` and the 5 root advancements are
  still not in any set (unobtainable / removed on purpose).
- **Follow-up hard weight pass.** Hard weights were adjusted once more (easy/normal
  untouched):
  - All 521 tasks added from easy/normal in the superset step were lowered one tier
    (5 → 4, 6 → 5, 8 → 6, 10 → 8) and the 26 simple inherited entries were lowered again
    (6 → 5, 8 → 6).
  - The 997 hard-native entries (original hard data plus the three 26.4.1 hard tasks, excluding
    the 26 simple ones) gained +1 (e.g. `netherite_ingot` 19 → 20, `wither_skeleton_skull`
    30 → 31, `dappled_forest` 12 → 13, `what_goes_around_comes_around` 12 → 13,
    `nether/all_effects` 1 → 2).
  - Resulting hard distributions: items (1264, avg 11.1) 4×91, 5×120, 6×274, 8×45, 9×8,
    11×192, 12×7, 13×176, 14×14, 15×43, 16×77, 17×32, 18×2, 19×13, 20×15, 21×123, 23×19,
    24×6, 25×2, 26×4, 31×1; biomes (67, 13.9) 4×2, 5×6, 6×1, 11×2, 12×5, 13×25, 14×1, 15×3,
    16×9, 17×1, 18×1, 21×8, 23×1, 25×2; entities (90, 14.1) 4×8, 5×4, 9×1, 11×10, 13×22,
    14×3, 15×7, 16×14, 18×2, 19×2, 20×1, 21×12, 23×2, 25×1, 26×1; advancements (122, 15.7)
    2×1, 3×2, 4×1, 6×4, 9×4, 11×11, 13×46, 14×1, 16×9, 17×2, 19×1, 20×1, 21×22, 23×5, 24×1,
    26×9, 29×1, 31×1; map tag 13.

### Data adjustments (2026-12-27, no version bump)

- `castbingo:advancement_hard` now contains **all 127 visible advancements** of
  Minecraft 26.4.1 (including the 5 tab roots; previously 63 with a duplicated
  `nether/fast_travel`). Very hard challenge advancements have weight `1` while
  the other 99 advancements have weight `20`, so a 25-task card contains at most
  1–2 of them (simulated distribution: 0 → 66.8%, 1 → 27.5%, 2 → 5.1%,
  3+ → 0.65%).
  Very hard tier (28): `adventure/adventuring_time` (探索的时光),
  `adventure/kill_all_mobs` (资深怪物猎人),
  `adventure/trim_with_all_exclusive_armor_patterns` (匠心独具),
  `adventure/arbalistic`, `adventure/overoverkill`,
  `adventure/two_birds_one_arrow`, `adventure/sniper_duel`,
  `adventure/very_very_frightening`, `adventure/revaulting`,
  `husbandry/balanced_diet` (均衡饮食), `husbandry/bred_all_animals`,
  `husbandry/complete_catalogue`, `husbandry/whole_pack`,
  `husbandry/froglights`, `husbandry/leash_all_frog_variants`,
  `husbandry/obtain_sniffer_egg`, `husbandry/obtain_netherite_hoe`,
  `husbandry/allay_deliver_cake_to_note_block`, `nether/all_effects`
  (为什么会变成这样呢？), `nether/all_potions` (狂乱的鸡尾酒),
  `nether/create_beacon`, `nether/create_full_beacon` (信标工程师),
  `nether/uneasy_alliance`, `nether/netherite_armor`, `nether/summon_wither`,
  `end/respawn_dragon`, `end/levitate`, `story/cure_zombie_villager`.
- These very hard advancements were removed from the normal/easy sets:
  `castbingo:advancement_normal` (61 → 54), `bongo:normal` (1017 → 1007),
  `bongo:easy` (1109 → 1108, removed `adventure/sniper_duel`).
  `castbingo:slightly_hard` had none. `bongo:hard` is unchanged (its weights
  already give about 0.5 such tasks per card).

### Task set & card creation adjustments (2026-12-28, no version bump)

- **Enchantment task type moved into ReBongo.** `bongo.enchantment` is now provided by
  ReBongo itself (`TaskTypeEnchantment`, registered in `BingoMod`, elements listed by
  `/bingo dump`). Completion is polled every 20 ticks in `EventListener#playerTick`
  (inventory + equipment, same rule as before), and the `bingo.task.enchantment.name`
  translation is shipped in ReBongo's `zh_cn` / `en_us`. HexBingo no longer registers or
  injects this task type.
- **`bongo:hard` gained 43 enchantment tasks** (all vanilla 26.4.1 enchantments), weighted
  by obtainability: common enchanting-table enchantments 8–15 (protection 9, efficiency 8,
  unbreaking 9, sharpness 9, power 9, …), rare/non-treasure 12–15 (silk_touch 15, fortune 14,
  infinity 14, multishot 14, lunge 13, …), trident-only 18–22 (loyalty 18, impaling 19,
  riptide 20, channeling 22), mace-only 20–28 (density 20, breach 22, wind_burst 28),
  treasure 16–24 (binding/vanishing curse 16, frost_walker 18, mending 19, soul_speed 22,
  swift_sneak 24).
- **`bongo:hard` gained 34 potion effect tasks** (`bongo.effect`), weighted by obtainability
  5–26 (hunger 5, glowing 8, weakness/nausea/absorption 9, poison/speed/regeneration 10,
  slowness/freezing/strength 11, fire_resistance/weaving/infested 12, jump_boost/oozing/
  water_breathing 13, blindness/resistance 14, bad_omen/dolphins_grace/invisibility/wither 15,
  slow_falling 16, darkness/breath_of_the_nautilus 17, mining_fatigue 18, levitation/raid_omen
  19, trial_omen/wind_charged 20, conduit_power 22, hero_of_the_village 23, haste 26).
  Survival-unobtainable `luck`, `unluck` and `health_boost` are excluded, and `night_vision`
  is excluded because ReBongo grants infinite night vision by default (N key). Icons are the
  vanilla `textures/mob_effect/<id>.png` textures (existing `PotionTextureRenderCache`).
- **`bongo:hard` item task `minecraft:enchanted_book` (weight 13) removed.**
- **Per-type card limits (`limits`) for `bongo:easy` / `bongo:normal` / `bongo:hard`.**
  Task files can declare an optional `limits` map (`{"<task type>": {"min": …, "max": …}}`)
  consumed by the local weighted draw (`GameTaskGroup#choseTasks` with `GameTasks` limits):
  the draw stays weight-proportional, types that reached their maximum are skipped, and when
  only as many slots as missing minimums remain only tasks of types below their minimum are
  drawn. `bongo:hard`: advancement / effect / enchantment / biome / entity all 1–3;
  `bongo:easy` & `bongo:normal`: advancement / biome / entity 1–3 (they have no effect or
  enchantment tasks). Item and map tag tasks stay unlimited. Task sets without `limits`
  (all `castbingo:*`) keep the previous unconstrained draw.
  Simulated with the built code (5000 hard / 3000 normal / 3000 easy cards): 0 failures,
  all cards 25 tasks and every constrained type inside its bounds — hard averages:
  advancement 2.10, biome 1.44, effect 1.14, enchantment 1.22, entity 1.70, item 17.38,
  tag 0.02; normal: 2.03 / 1.41 / — / — / 1.80 / 19.75; easy: 1.45 / 1.26 / — / — / 1.48 /
  20.81. Verified end-to-end on the 26.4.1 dedicated server (`/bingo create` cards contain
  enchantment and effect tasks and satisfy the limits; `/bingo dump` lists `bongo.enchantment`).
- **`/bingo dump` now writes `weight` for every task entry** (`{"type": "bongo.item",
  "weight": 16, "value": {...}}`, key order type / weight / value). The weight is taken from
  the currently loaded task sets: `bongo:hard` → `bongo:normal` → `bongo:easy` → all other
  sets by id (`castbingo:*`); the first definition found wins, and elements not used by any
  set (plus `bongo.empty`) get the default weight `10`. Verified on the 26.4.1 server: 2691
  dumped entries — 1625 match the priority-ordered set weights (e.g. acacia_boat 16, apple 5,
  nether_star 26, aqua_affinity 11, absorption 9, enchanted_book 9 from normal because it was
  removed from hard, story/root 20 from castbingo:advancement_hard), 1066 fall back to 10.
- **`weight` is mandatory in task set files.** `WeightedTask.CODEC` and `WeightedGroup.CODEC`
  no longer default a missing `weight` to 1: a `bingo_tasks/*.json` entry without a `weight`
  field fails to decode and the whole file is rejected (not loaded; logged as
  `Failed to load data entry <id>: ... No key weight ...`). Verified with a temporary data
  pack: a file with an unweighted task was rejected while a weighted one loaded fine.
  `castbingo:advancement_normal.json` (the only shipped task set without weights) got explicit
  `"weight": 1` on all 54 entries, keeping its previous effective weight. Added
  `GameTasks#allWeightedTasks()` / `GameTaskGroup#allWeightedTasks()` (flattens nested groups)
  for the dump weight lookup.

## 26.3-1.0.0-port.7 — 2026-12-21

### Added

- **Built-in JEI advancement integration (no JEA required).** JEI now gets a
  `bongo:advancement` ingredient and recipe category. Every advancement known to
  the client (vanilla visible advancements plus card advancements pushed by the
  server, including hidden ones) is listed in JEI; the page shows the icon, title,
  vanilla description ("how to complete"), parent advancement and the local
  player's completion state. The Bingo card's advancement tasks are written into
  the JEI bookmark list alongside item tasks and removed when the game stops.
  `AdvancementInfoUpdateMessage` now also carries description, parent and frame
  type (network protocol version `5` → `6`).
- **JEI card bookmarks are cleaned up across worlds.** Bongo now removes its own
  bookmarks when leaving a world / when the JEI runtime stops, and remembers the
  bookmarks it added in `config/bongo-jei-bookmarks.json` (client config folder).
  Because JEI stores bookmarks per world name, a new world reusing the name of a
  deleted world could load old bookmarks; such left-overs added by Bongo are now
  removed on the next start, while player-created bookmarks are kept.

## 26.3-1.0.0-port.6 — 2026-12-16

### Added

- **Optional Curios integration.** When Curios (`curios`) is installed, all
  equipped trinkets (including cosmetic slots) are cleared for each player when
  a round starts, matching upstream Bongo behaviour. Uses the Curios 17 API
  (`CuriosApi.getCuriosInventory` / `IDynamicStackHandler`) and is only
  registered when Curios is present.
- **Optional JEI bookmark integration.** When JEI (`jei`) is installed, the
  items of the current Bingo card are written into the JEI bookmark list as
  soon as a game is created (`/bingo create`, i.e. `active`) or running, and
  removed again when the game stops. Every Bingo update refreshes the bookmarks
  when the card changed (unchanged updates are skipped). Controlled by the
  existing client config `modify_jei_bookmarks` (default `true`). Uses the
  public JEI 31 `IBookmarkManager` API (`IJeiRuntime#getGuiRuntime`); only
  bookmarks added by Bongo are removed again, so bookmarks created by the
  player are kept. Advancement bookmarks are not added because JEA has no
  26.3 build.
- `build.ps1` accepts optional `-JeiJar` / `-CuriosJar` paths and otherwise
  looks for them in `libs\` and the 26.3 client `mods` folder (`libs/` is
  git-ignored). Both are only compile-time API dependencies and are not
  bundled.

### Notes

- Soft dependencies only: without Curios or JEI the mod loads and behaves as
  before. Smoke-tested on a 26.3 dedicated server both without Curios and with
  Curios 17.0.2+26.3 installed.

## 26.3-1.0.0-port.5 — 2026-12-06

### Added

- **Infinite night vision can now be toggled per player.** ReBongo still grants
  infinite night vision by default, but every player can press **N** (rebindable
  in Controls) to enable or disable it for themselves. The choice is stored in
  player data and survives relogging.
  (P is the vanilla Social Interactions key, so N is used instead.)
- **New server config `night_vision_default`** (default `true`) controls the
  default state for players who never toggled it.

### Changed

- Night vision now respects the per-player preference: when disabled, the
  infinite effect is removed and no longer re-applied. Timed night vision
  potions are left untouched.

## 26.3-1.0.0-port.3 — 2026-12-05

### Fixed

- **Locked task icons are visible again.** Minecraft 26.x removed the beacon
  GUI button sprites from `beacon.png`, so the completed/locked overlays
  rendered from that texture were fully transparent. The mod now ships its own
  `completed.png` / `locked.png` overlay icons extracted from the old texture.
- **`castbingo:pvp` / `bongo:pvp` starting equipment restored.** The upstream
  `bongo:pvp` settings ship a leather armour set plus a stone sword. The port
  had dropped the `equipment` section when splitting the settings, and
  `bongo:pvp` also had a broken `inventory` shape. Both settings now match the
  original 26.x item format again.
- **Team backpacks are persisted again.** The upstream mod saves the 54-slot
  team backpack with the world data; the port never serialised it, so contents
  were lost on server restarts. `TeamBackpack` now serialises/deserialises all
  slots via the item stack codec.
- **`/bingo start` and `/bingo spread` now require permission level 2**,
  matching upstream behaviour.

## 26.3-1.0.0-port.2 — 2026-12-03

### Fixed

- **Team respawn points no longer fall back to the world spawn**. In 26.3,
  when the forced respawn position is considered invalid, vanilla respawns the
  player at the world spawn instead. `EventListener.playerRespawn` now runs at
  `EventPriority.LOWEST` during an active game, reads the player's
  `RespawnConfig`, searches up to 4 blocks vertically and 3 blocks
  horizontally for a safe position with `Util.validSpawn`, then teleports the
  player back to the team respawn point and rewrites the respawn position.
- Known limitation: sleeping in a bed mid-game still overwrites the team
  respawn point for that player.

## 26.3-1.0.0-port.1 — 2026-12-01

### Added

- **Minecraft 26.3 content tasks**. Comparing the 26.2 and 26.3 registries
  found 121 new items, no new mobs and one new biome; none of them were
  present in the task sets.
  - `easy` (105 items): the poplar wood set (logs, wood, stripped variants,
    planks, slab, stairs, fence, fence gate, door, trapdoor, button, pressure
    plate, sign, hanging sign, sapling, shelf, boat, chest boat; weight 18-30),
    the three poplar leaf colours, red shrub and shelf mushroom (20), all 16
    cushion colours, all 16 concrete and 16 wool slab/stair variants, and the
    straw bed (15).
  - **Maps are one category**: the 16 new structure maps are not added as
    separate item tasks. A new `bongo:maps` item tag contains `minecraft:map`,
    `minecraft:filled_map` and all new structure maps, and each task set has a
    single `bongo.tag` task for it (easy weight 6, normal 9, hard 12). The task
    is displayed as **地图** in Chinese and **Maps** in English.
  - `dappled_forest` biome in all three sets (easy 18, normal 12, hard 12),
    with a dedicated 16x16 icon (`assets/minecraft/textures/icon/biome/
    dappled_forest.png`) matching the autumn colours of the biome.
- Removed the root advancement tasks from every set: `minecraft:adventure/root`,
  `minecraft:husbandry/root`, `minecraft:story/root` and, in hard,
  `minecraft:end/root`. Bingo no longer asks players to complete the advancement
  tab roots themselves. (`minecraft:nether/root` was never included.)
- Task sets now contain 1079 (easy), 1014 (normal) and 1020 (hard) entries.
- Advancement diff: 26.3 only adds 178 auto-generated recipe advancements; there
  are no new gameplay advancements and none were removed, so the remaining
  advancement tasks are unchanged.
- Survival audit: every new item has a recipe, loot table, villager trade or
  block-loot source, so no newly added item is creative-only. Scenario-only
  items already present in the sets (buckets, elytra, music discs, pottery
  sherds, filled map) are known survival mechanics and were kept.

### Fixed

- Advancement tasks whose display icon is `minecraft:map` (for example
  **Subspace Bubble** / 曲速泡) now draw the filled-map icon on the Bingo
  card. 26.3 changed the empty-map item texture to an almost blank parchment,
  which made those tasks look like they had no icon at all.

### Port

- Upgraded from Minecraft 26.2 / NeoForge 26.2.0.93 to **Minecraft 26.3 /
  NeoForge 26.3.0.118** with LibX **26.3-9.0.0**.
- **`net.neoforged.neoforge.items` removed**: NeoForge 26.3 dropped the
  capability item-handler API (`IItemHandler`, `ItemStackHandler`). The team
  backpack now uses a small in-mod `TeamBackpack` implementation with the same
  slot / extract / insert semantics.
- `ServerPlayer.drop(ItemStack, boolean)` now takes a third `Prediction`
  argument; emergency-item drops use `Prediction.SERVER_ONLY`.
- `DisplayInfo` is a record again in 26.3: `getIcon()` / `getTitle()` are now
  `icon()` (an `ItemStackTemplate`) / `title()`.
- `DataComponentPatch.entrySet()` is gone; iteration now uses `keySet()` plus
  `getPatch(type)` (a null patch value marks component removal).
- `AddServerReloadListenersEvent.getRegistryAccess()` is gone; the component
  initializers are built from
  `event.getServerResources().getRegistryLookup()`.
- Build script now uses the 26.3 vanilla jar + `NeoForgeFullVersion` and
  excludes foreign NeoForge / patched jars from the compile classpath.
- Smoke-tested on a dedicated 26.3 test server: ReBongo and LibX load,
  `GameTasksArgument` / `GameSettingsArgument` register, and the server
  reaches `Done (...)`.
- Fixed the Y-key big-overlay keybind: 26.3 moved input from GLFW to SDL and
  renumbered all key codes, so the hardcoded GLFW code `89` stopped matching
  Y. The keybind now uses `InputConstants.KEY_Y` (SDL scancode 28).

## 26.2-1.0.0-port.14 — 2026-11-30

### Fixed

- Entity task icons are rotated another 180° so they face the player instead
  of showing their back.
- Removed 43 HexBingo-only `bongo.enchantment` tasks from each of `normal`
  and `hard`, so ReBongo loads both task sets standalone. Upstream Bongo
  1.20.1 has no such tasks; previously the whole file failed to decode without
  HexBingo installed.

## 26.2-1.0.0-port.13 — 2026-11-18

### Fixed

- **Item tasks now match every component state**: 26.2 keeps most item state in
  data components — durability (`DAMAGE` / `REPAIR_COST`), enchantments, potion
  contents, fireworks, banner patterns, shield colors, bees in bee nests,
  shulker box / bundle contents, armor trims, goat horn instruments, map ids,
  charged crossbows, written/writable book contents, enchanted books, mob
  bucket variants, block-entity data and more. Task definitions only specify the
  item id, so `isSameItemSameComponents` could never match these items. Plain
  item tasks now compare the item type only; tasks that do specify components
  compare just the specified ones, so "specific potion / specific enchantment"
  style tasks still work.
- Named, lored, `custom_data`-marked or unbreakable items (hex-granted quest
  items such as the fisherman rod or sea god trident) still do not count for
  plain tasks, so skill items cannot light up the board by themselves.
- This supersedes the per-component special cases from port.9–port.12 (buckets
  and books) with one general rule.

## 26.2-1.0.0-port.12 — 2026-11-18

### Fixed

- **Written Book / Enchanted Book item tasks**: task definitions only specify
  the item id, but real books always carry `WRITTEN_BOOK_CONTENT` or
  `STORED_ENCHANTMENTS`, so `isSameItemSameComponents` never matched. Item
  matching now ignores those components when only one side has them, which
  makes the 成书 / 附魔书 tasks completable; if both sides specify content, it
  is still compared exactly.

## 26.2-1.0.0-port.11 — 2026-11-14

### Fixed

- **Bucket item tasks**: tropical fish buckets store their variant in the
  separate `TROPICAL_FISH_PATTERN`, `TROPICAL_FISH_BASE_COLOR` and
  `TROPICAL_FISH_PATTERN_COLOR` components rather than `BUCKET_ENTITY_DATA`,
  so `tropical_fish_bucket` tasks still never matched. Item task matching now
  also strips `SALMON_SIZE` (salmon bucket) and `AXOLOTL_VARIANT` (axolotl
  bucket) alongside the previously handled bucket components.

## 26.2-1.0.0-port.10 — 2026-11-14

### Fixed

- **Sulfur cube bucket tasks**: a sulfur cube bucket that has absorbed a block
  also carries a `SULFUR_CUBE_CONTENT` component, so `sulfur_cube_bucket` tasks
  still never matched (the port.9 fix only ignored `BUCKET_ENTITY_DATA`). Item
  task matching now ignores both bucket variant components, covering every mob
  bucket (tadpole included) as well as sulfur cube buckets.

## 26.2-1.0.0-port.9 — 2026-11-13

### Fixed

- **Mob bucket item tasks**: salmon/cod/pufferfish/tropical fish/axolotl/tadpole
  buckets carry per-fish entity data, so a plain `salmon_bucket` task could
  never match the item in a player's inventory. Item task matching now ignores
  `BUCKET_ENTITY_DATA` when either side has it, both when counting inventory
  items and when consuming.
- **Tab list team colors**: the dye-to-TeamColor table mapped two pairs of
  distinct team colors to the same tab color (orange+brown -> gold,
  magenta+pink -> light purple), so different teams looked identical in the
  tab list. All 16 dye colors now map to 16 distinct TeamColors (pink -> dark
  red, brown -> dark blue).

## 26.2-1.0.0-port.8 — 2026-11-12

### Fixed

- **Tab list team colors**: MC 26.2 no longer fires `TabListNameFormat`, so tab
  names were never colored. Bingo now maintains a vanilla scoreboard team per
  Bingo team (`bingo_<color>`) and syncs membership every second; empty teams
  are removed after the game stops.
- **Music disc task names**: all disc items share the name "Music Disc", so
  task cards and messages were indistinguishable. Item task names now append
  the disc id, e.g. `Music Disc (13)` / `音乐唱片 (13)`.

## 26.2-1.0.0-port.7 — 2026-11-12

### Fixed

- Win condition names in the Bingo overlay no longer show raw translation keys
  such as `bongo.wc.bongo.row_and_column`. After the port renamed win condition
  ids from `bingo.*` to `bongo.*`, the overlay composed `bongo.wc.` + id while
  the language files still used `bongo.wc.bingo.*`. All five bundled languages
  now use `bongo.wc.bongo.*`.

## 26.2-1.0.0-port.6 — 2026-11-11

### Packaging

- Build artifact renamed from `Bingo-<version>.jar` to
  `ReBongo-<version>.jar`, matching the project and in-game display name.
- The mod id is still `bongo`. Remove any old `Bingo-*.jar` before installing
  this version so the same mod id is not loaded from two jars.

## 26.2-1.0.0-port.5 — 2026-11-10

### Fixed

- Entity task icons no longer turn into a spawner (or vanish) when the world
  difficulty is peaceful: render entities are now created with
  `EntitySpawnRequest(..., ignoreChecks = true)`, so the difficulty check in
  `EntityType#create` can no longer return `null` for hostile mobs.
- When an entity really cannot be created or rendered, the icon now falls back
  to the matching spawn egg instead of a generic spawner, and a warning with
  the entity type (and stack trace, if rendering threw) is written to the log
  once per type.

## 26.2-1.0.0-port.4 — 2026-11-10

### Fixed

- Registered `GameTasksArgument` and `GameSettingsArgument` with
  `ArgumentTypeInfos.registerByClass`. Without this the command tree could not
  be serialised for players, so joining a world/server failed with
  `IllegalArgumentException: Unrecognized argument type` and the player was
  disconnected with "Invalid player data".

## 26.2-1.0.0-port.3 — 2026-11-09

### Changed

- Team backpacks now have 54 slots instead of 27 (`/bingo bp` renders a
  six-row chest). Existing backpacks keep their items; the extra slots start
  empty.

## 26.2-1.0.0-port.2 — 2026-11-09

### Added

- Bingo cards now keep the task weight they were drawn with. `Task` exposes
  `weight()` / `withWeight(int)` and serialises it as the optional
  `card_weight` field (default `1`), so addons can identify the hardest task
  on a running card without re-reading the task set definition.

## 26.2-1.0.0-port.1 — 2026-11-08

First public source release of the unofficial NeoForge 26.2 port.

### Port

- Ported the Forge 1.20.1 code base to Minecraft 26.2 / NeoForge 26.2.0.93.
- Restored the upstream mod id `bongo`, resource namespaces `assets/bongo` and
  `data/bongo`, translation keys `bongo.*`, task/teleporter ids `bongo.*`, and
  network payload ids under the `bongo` namespace.
- Kept the upstream command tree: the root command is still `/bingo` (plus the
  `/bp` and `/tc` aliases).
- `libx` dependency raised to `[26.2-8.0.0,)`; verified against the official
  LibX 26.2-8.0.0 build.

### API / behaviour fixes required by 26.2

- `SavedDataType` now receives a `DataFixTypes` argument.
- Advancement reset rewritten to iterate `AdvancementHolder`s and revoke
  criteria through `PlayerAdvancements` (the old
  `AdvancementCommands.Action.REVOKE` helper is no longer public).
- Command argument types are registered only through `RegisterEvent`
  (`ArgumentTypeInfos.registerByClass` is gone).
- `PendingComponents` are built from `AddServerReloadListenersEvent`'s
  `RegistryAccess`.
- Statistic enumeration rewritten around `StatType` iteration.
- Player display-name refresh calls removed (the 26.2 API no longer exposes
  them); team names still update through the Bingo payloads.
- Codec builders in the generated `BongoMod$` class given explicit generic
  types, and `TagWithCount` / `DynamicUtil` / `Task` / `TaskTypeEntity`
  adjusted for stricter generics.
- `DumpCommand` now passes a `Supplier<Component>` to `sendSuccess`.

### Added

- `TraderSpawnPatch`: resets the wandering trader spawn delay at game start and
  once per minute while a round is running, so short rounds can see traders.

### Removed / not ported

- Optional integrations (Curios, MineMention, SkyblockBuilder, Waila, JEI
  bookmark plugin) and `CrownRenderer` are not part of this source tree.
- The Forge-era `accesstransformer.cfg` is dropped; the remaining reflection
  (`StatsCounter.stats`) uses `setAccessible(true)`.

### Compatibility

- Saved data is keyed on the `bongo` id again. Saves created while the mod used
  another id will not be read; start a new world or run `/bingo create` again.
