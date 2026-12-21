# ReBongo — Unofficial NeoForge 26.3 Port of Bongo

> **Branch note**: the `main` branch targets **Minecraft 26.3 + NeoForge 26.3.0.118+ + LibX 26.3-9.0.0**, versioned `26.3-x.y.z` (currently `26.3-1.0.0-port.7`). The 26.2 version lives on the `26.2` branch (critical fixes only) and 26.1.2 on the `26.1.2` branch.

> **Upstream projects**
> - Bongo — <https://github.com/noeppi-noeppi/Bongo>
> - BingoLobby — <https://github.com/noeppi-noeppi/BingoLobby>
> - LibX — <https://github.com/ModdingX/LibX>
>
> **Unofficial project**: this is a community-maintained port, not an official release. It is not affiliated with, endorsed by, or sponsored by the original author **noeppi_noeppi**.
>
> **License**: Apache License 2.0. Some assets/code originate from Botania and follow the [Botania License](https://botaniamod.net/license.php); see [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md).
>
> **Source**: this repository contains the complete source. Under the copyleft terms of the Botania License, this project stays open source, allows redistribution and modification, and is distributed free of charge.

## What is this?

Bongo is a multiplayer Bingo minigame: players form teams and complete tasks on a Bingo card (collect items, finish advancements, kill entities, visit biomes, ...). The first team to complete 5 tasks in a row, a column, or a diagonal wins.

This repository ports the Forge / Minecraft 1.20.1-era Bongo code base to **Minecraft 26.3 / NeoForge**, keeping the upstream mod id and namespaces:

- `modId = bongo`
- resource namespaces `assets/bongo`, `data/bongo`
- the `/bingo` command root (same as upstream)

## Requirements

| Dependency | Version |
|---|---|
| Minecraft | 26.3 |
| NeoForge | 26.3.0.118 or newer |
| Java | 25 |
| LibX | **26.3-9.0.0** (official release, required; install on both client and server) |

Use the official LibX release (CurseForge file ID 9409485). This repository does not bundle or redistribute LibX.

## Installation

1. Install NeoForge 26.3.0.118+.
2. Put `ReBongo-26.3-1.0.0-port.7.jar` and `LibX-26.3-9.0.0.jar` into `mods`.
   > Since `26.2-1.0.0-port.6` the artifact is named `ReBongo-<version>.jar`. Remove old `Bingo-*.jar` files when upgrading, otherwise the same `modId = bongo` will be loaded twice.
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

- Fully ported to Minecraft 26.3 / NeoForge 26.3.0.118; API changes are documented in [CHANGES.md](CHANGES.md).
- Added `TraderSpawnPatch` so wandering traders can spawn during short rounds.
- The upstream optional integrations **Curios** (clears equipped trinkets on game start) and **JEI bookmarks** (puts Bingo card items and advancement tasks into the JEI bookmark list as soon as the game is created with `/bingo create` and while it is running, removing them when the game stops; controlled by the client config `modify_jei_bookmarks`, default `true`) are included:
  - They only activate when the corresponding mod is installed (Curios 17.x for 26.3, JEI 31.x for 26.3); without them the mod behaves exactly as before.
  - The JEI integration only adds/removes bookmarks created by Bongo itself, so player-created bookmarks are kept.
  - Advancement tasks no longer need JEA: bookmarks show the advancement icon, and clicking one opens a JEI page with the title, the vanilla description (how to complete), the parent advancement and the player's completion state (completed / partially completed / not completed). The server syncs icon, title, description, parent and frame type with the advancement tasks, so hidden advancements work too.
- MineMention, SkyblockBuilder, Waila and `CrownRenderer` are not included in this port (MineMention has no NeoForge/1.21+ release).
- **World saves are not compatible**: the mod id and SavedData identifiers are back to `bongo`, so Bingo state from test worlds that used another id will not be read. Start a new world or run `/bingo create` again.

## Building

Requires JDK 25 and a NeoForge 26.3.0.118 client/server installation. Compiling the optional Curios / JEI integrations also requires the corresponding API jars (`CuriosJar` can be placed in `libs\`; `JeiJar` is also auto-detected from the 26.3 client `mods` folder). Example:

```powershell
.\build.ps1 -Version 26.3-1.0.0-port.7 `
  -MinecraftDir "D:\minecraft\.minecraft" `
  -NeoForgeVersion "26.3" `
  -LibXJar "D:\minecraft\.minecraft\versions\neoforge-26.3.0.118\mods\LibX-26.3-9.0.0.jar" `
  -JeiJar "D:\minecraft\.minecraft\versions\neoforge-26.3.0.118\mods\jei-26.3-neoforge-31.25.0.136.jar" `
  -CuriosJar ".\libs\curios-neoforge-17.0.2+26.3-api.jar"
```

The script compiles `src/` and packages `res/` plus `LICENSE` / `NOTICE` / `THIRD-PARTY-NOTICES.md` into `dist/ReBongo-<version>.jar`; `libs\` is git-ignored and API jars are not bundled into the output.

## License and credits

- Original work **Bongo**: author **noeppi_noeppi**, Apache License 2.0 — https://github.com/noeppi-noeppi/Bongo
- Botania assets/code: **Vazkii and the Botania authors**, Botania License; modifications are documented, and this project stays open source and free to distribute.
- Task/settings content: **CastCrafter** (bundled with the upstream project under `data/castbingo`).
- Dependency **LibX**: **ModdingX (MelanX, noeppi_noeppi)**, Apache License 2.0.
- Dependency **NeoForge**: NeoForged, LGPL-2.1 (not bundled).
- Minecraft: Mojang, all rights reserved (not bundled).

Maintained by **Big_Jls**; porting assistance by **DeepSeek-v4.1-Flash-1017**.

This project does not use the upstream icon or author avatar and does not imply any official relationship (Apache License 2.0, section 6, does not grant trademark rights).
