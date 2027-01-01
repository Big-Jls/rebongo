# ReBongo — Unofficial NeoForge 26.4.1 Port of Bongo

> **Branch note**: the `26.4.1` branch targets **Minecraft 26.4.1 + NeoForge 26.4.1.3-beta+ (the whole 26.4.1 line is beta)**, versioned `26.4.1-x.y.z` (currently `26.4.1-1.0.0-port.1`); **LibX is no longer required as of 26.4.1** (the small LibX surface Bongo used is now provided by a built-in compatibility layer). The `main` branch is still 26.3 (currently `26.3-1.0.0-port.7`); 26.2 / 26.1.2 live on their own branches (critical fixes only).

> **Upstream projects**
> - Bongo — <https://github.com/noeppi-noeppi/Bongo>
> - BingoLobby — <https://github.com/noeppi-noeppi/BingoLobby>
> - LibX — <https://github.com/ModdingX/LibX> (no longer a dependency as of 26.4.1)
>
> **Unofficial project**: this is a community-maintained port, not an official release. It is not affiliated with, endorsed by, or sponsored by the original author **noeppi_noeppi**.
>
> **License**: Apache License 2.0. Some assets/code originate from Botania and follow the [Botania License](https://botaniamod.net/license.php); see [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md). Parts of the built-in compatibility layer are adapted from LibX (ModdingX, Apache License 2.0).
>
> **Source**: this repository contains the complete source. Under the copyleft terms of the Botania License, this project stays open source, allows redistribution and modification, and is distributed free of charge.

## What is this?

Bongo is a multiplayer Bingo minigame: players form teams and complete tasks on a Bingo card (collect items, finish advancements, kill entities, visit biomes, ...). The first team to complete 5 tasks in a row, a column, or a diagonal wins.

This repository ports the Forge / Minecraft 1.20.1-era Bongo code base to **Minecraft 26.4.1 / NeoForge**, keeping the upstream mod id and namespaces:

- `modId = bongo`
- resource namespaces `assets/bongo`, `data/bongo`
- the `/bingo` command root (same as upstream)

## Requirements

| Dependency | Version |
|---|---|
| Minecraft | 26.4.1 |
| NeoForge | 26.4.1.3-beta or newer (the 26.4.1 line is beta) |
| Java | 25 |

**LibX is not required anymore.** 26.3 and older still need their LibX build; the 26.4.1 version replaces the few LibX APIs it used with a built-in compatibility layer (see "Differences from upstream").

## Installation

1. Install NeoForge 26.4.1.3-beta+.
2. Put `ReBongo-26.4.1-1.0.0-port.1.jar` into `mods`.
   > Since `26.2-1.0.0-port.6` the artifact is named `ReBongo-<version>.jar`. Remove old `Bingo-*.jar` and old `ReBongo-*.jar` files when upgrading, otherwise the same `modId = bongo` will be loaded twice. **As of 26.4.1 you no longer need to install `LibX-*.jar`.**
3. Install on both client and server.
4. In game, an operator runs `/bingo create <tasks_id> <settings_id>` to create a game.

## Commands

| Command | Description |
|---|---|
| `/bingo create <tasks_id> <settings_id>` | Create a game |
| `/bingo join <team>` | Join a team (16 colors) |
| `/bingo leave` | Leave the team |
| `/bingo start` | Start the game (clears inventories and progress) |
| `/bingo stop` | Stop the game |
| `/bingo spread <teams>` | Split players into teams automatically |
| `/bingo teams` | List teams and members |
| `/bingo backpack` (`/bp`) | Open the shared team backpack |
| `/bingo teamchat` (`/tc`) | Toggle team chat |
| `/bingo teleport <player>` (`/bingo tp`) | Teleport to a teammate |
| `/bingo dump [everything]` | Dump built-in task/settings definitions |
| `/bingo emergency` | Receive emergency supplies (depends on settings) |

The default key **Y** expands the whole Bingo card; its size and position can be adjusted in the client config.

## Differences from upstream

- Fully ported to Minecraft 26.4.1 / NeoForge 26.4.1.3-beta; API changes are documented in [CHANGES.md](CHANGES.md).
- **LibX dependency removed**: ReBongo only used LibX's mod base class, network registration, a handful of codec/data-loading/utility helpers. As of 26.4.1 these are provided by the built-in compatible layer under `compat/` (`ModBase`, `NetworkBase`/`PacketHandler`, `MoreCodecs`/`CodecHelper`/`MoreStreamCodecs`, `DataLoader`, `EnumArgument`, `CachedValue`, ...). LibX no longer has to be installed, and upgrades are no longer blocked by LibX release cadence.
- 26.4.1 breaking changes adapted: command arguments moved to the `SerializableArgument` system (`/bingo tasks`, `/bingo settings` and the team color argument), HUD layers moved to `HudLayer` / `RegisterHudLayersEvent`, GUI rendering now uses `GuiPipeline.TEXTURED`.
- Added `TraderSpawnPatch` so wandering traders can spawn during short rounds.
- **Task set and card creation changes (26.4.1):** `bongo:hard` now ships 43 enchantment tasks and 34 potion effect tasks (`bongo.effect`, using the vanilla `textures/mob_effect/*.png` icons; survival-unobtainable Luck/Bad Luck/Health Boost and Night Vision — granted infinitely by default — are excluded) and no longer contains the enchanted book item task; `bongo:easy` / `bongo:normal` / `bongo:hard` apply optional per-type card limits (`limits`) during the local weighted draw — hard: 1–3 each of advancement / effect / enchantment / biome / entity; easy and normal: 1–3 each of advancement / biome / entity; item and map tag tasks stay unlimited.
- The upstream optional integrations **Curios** (clears equipped trinkets on game start) and **JEI bookmarks** (puts Bingo card items and advancement tasks into the JEI bookmark list as soon as the game is created with `/bingo create` and while it is running, removing them when the game stops; controlled by the client config `modify_jei_bookmarks`, default `true`) are included:
  - They only activate when the corresponding mod is installed (Curios 18.x for 26.4.1, JEI 32.x for 26.4.1); without them the mod behaves exactly as before.
  - The JEI integration only adds/removes bookmarks created by Bongo itself, so player-created bookmarks are kept.
  - Advancement tasks no longer need JEA: bookmarks show the advancement icon, and clicking one opens a JEI page with the title, the vanilla description (how to complete), the parent advancement and the player's completion state (completed / partially completed / not completed). The server syncs icon, title, description, parent and frame type with the advancement tasks, so hidden advancements work too.
- MineMention, SkyblockBuilder, Waila and `CrownRenderer` are not included in this port (MineMention has no NeoForge/1.21+ release).
- **World saves are not compatible**: the mod id and SavedData identifiers are back to `bongo`, so Bingo state from test worlds that used another id will not be read. Start a new world or run `/bingo create` again.

## Building

Requires JDK 25 and a NeoForge 26.4.1.3-beta client/server installation. Compiling the optional Curios / JEI integrations also requires the corresponding API jars (`CuriosJar` can be placed in `libs\`; `JeiJar` is also auto-detected from the 26.4.1 client `mods` folder). Example:

```powershell
.\build.ps1 -Version 26.4.1-1.0.0-port.1 `
  -MinecraftDir "D:\minecraft\.minecraft" `
  -NeoForgeVersion "26.4.1" `
  -NeoForgeFullVersion "26.4.1.3-beta" `
  -JeiJar ".\libs\jei-26.4.1-neoforge-32.5.0.18.jar" `
  -CuriosJar ".\libs\curios-neoforge-18.0.0-beta.2+26.4-api.jar"
```

The script compiles `src/` and packages `res/` plus `LICENSE` / `NOTICE` / `THIRD-PARTY-NOTICES.md` into `dist/ReBongo-<version>.jar`; `libs\` is git-ignored and API jars are not bundled into the output.

## License and credits

- Original work **Bongo**: author **noeppi_noeppi**, Apache License 2.0 — https://github.com/noeppi-noeppi/Bongo
- Botania assets/code: **Vazkii and the Botania authors**, Botania License; modifications are documented, and this project stays open source and free to distribute.
- Task/settings content: **CastCrafter** (bundled with the upstream project under `data/castbingo`).
- Built-in compatibility layer: parts adapted from **LibX** (**ModdingX (MelanX, noeppi_noeppi)**, Apache License 2.0), noted in source headers and NOTICE; LibX is neither bundled nor required as of 26.4.1.
- Dependency **NeoForge**: NeoForged, LGPL-2.1 (not bundled).
- Minecraft: Mojang, all rights reserved (not bundled).

Maintained by **Big_Jls**; porting assistance by **DeepSeek-v4.1-Flash-1017**.

This project does not use the upstream icon or author avatar and does not imply any official relationship (Apache License 2.0, section 6, does not grant trademark rights).
