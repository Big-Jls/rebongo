# ReBongo — Bongo 的非官方 NeoForge 26.4.1 移植

> English: [README.en.md](README.en.md)

> **分支说明**：`26.4.1` 分支面向 **Minecraft 26.4.1 + NeoForge 26.4.1.3-beta+（26.4.1 全系 beta）**，版本号 `26.4.1-x.y.z`（当前 `26.4.1-1.0.0-port.1`）；**26.4.1 起不再需要 LibX**（原 LibX 依赖面由内置兼容层接管）。`main` 分支仍为 26.3（当前 `26.3-1.0.0-port.7`），更早的 26.2 / 26.1.2 版本在对应分支（仅严重 BUG 维护）。

> **原项目（上游）**
> - Bongo — <https://github.com/noeppi-noeppi/Bongo>
> - BingoLobby — <https://github.com/noeppi-noeppi/BingoLobby>
> - LibX — <https://github.com/ModdingX/LibX>（26.4.1 起不再作为依赖）
>
> **非官方项目**：这是社区维护的移植版，不是官方发布，与原作者 **noeppi_noeppi** 没有隶属关系，也未获其背书或赞助。原项目为 **Bongo**（mcmod 分类「宾果游戏」）。
>
> **许可**：Apache License 2.0。部分素材/代码来自 Botania，遵循 [Botania License](https://botaniamod.net/license.php)，详见 [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md)。内置兼容层部分代码改写自 LibX（ModdingX，Apache License 2.0）。
>
> **源码**：本仓库即完整源码。按 Botania License 的 Copyleft 条款，本项目保持开源、允许再分发与修改，并且免费分发。

## 这是什么

Bongo 是一个多人宾果小游戏：玩家组队，在 Bingo Card 上完成任务（收集物品、完成进度、击杀实体、前往群系等），率先完成一行、一列或对角线的 5 个任务即获胜。

本仓库把 Forge / Minecraft 1.20.1 时代的 Bongo 代码移植到 **Minecraft 26.4.1 / NeoForge**，并保留上游的 mod id 与命名空间：

- `modId = bongo`
- 资源命名空间 `assets/bongo`、`data/bongo`
- 命令根节点仍是 `/bingo`（与上游一致）

## 环境要求

| 依赖 | 版本 |
|---|---|
| Minecraft | 26.4.1 |
| NeoForge | 26.4.1.3-beta 或更高（26.4.1 全系 beta） |
| Java | 25 |

**不再需要 LibX**。26.3 及更早版本仍需要各自的 LibX；26.4.1 版本已把用到的少量 LibX 接口替换为内置兼容层（见「与上游的差异」）。

## 安装

1. 安装 NeoForge 26.4.1.3-beta+。
2. 把 `ReBongo-26.4.1-1.0.0-port.1.jar` 放入 `mods`。
   > 从 `26.2-1.0.0-port.6` 起构建产物改名为 `ReBongo-<version>.jar`。升级时请先删除旧的 `Bingo-*.jar` 与旧版本 `ReBongo-*.jar`，避免同一个 `modId = bongo` 出现两个 jar；**26.4.1 起无需再安装 `LibX-*.jar`**。
3. 客户端与服务端都需要安装。
4. 进入游戏后由 OP 执行 `/bingo create <tasks_id> <settings_id>` 创建对局。

## 命令

| 命令 | 说明 |
|---|---|
| `/bingo create <tasks_id> <settings_id>` | 创建对局 |
| `/bingo join <team>` | 加入队伍（16 种颜色） |
| `/bingo leave` | 离开队伍 |
| `/bingo start` | 开始对局（会清空背包与进度） |
| `/bingo stop` | 停止对局 |
| `/bingo spread <teams>` | 自动均分队伍 |
| `/bingo teams` | 列出队伍与成员 |
| `/bingo backpack`（`/bp`） | 打开队伍共享背包 |
| `/bingo teamchat`（`/tc`） | 切换队伍聊天 |
| `/bingo teleport <player>`（`/bingo tp`） | 传送到队友 |
| `/bingo dump [everything]` | 导出内置任务/设置定义 |
| `/bingo emergency` | 领取紧急物资（按设置） |

默认按键 **Y** 展开整张 Bingo Card；地图大小与位置可在客户端配置中调整。

## 与上游的差异

- 完整移植到 Minecraft 26.4.1 / NeoForge 26.4.1.3-beta，API 重写见 [CHANGES.md](CHANGES.md)。
- **不再依赖 LibX**：ReBongo 只用到 LibX 的入口基类、网络注册、少量 Codec/数据加载/工具方法，26.4.1 起由 `compat/` 下的内置兼容层提供（`ModBase`、`NetworkBase`/`PacketHandler`、`MoreCodecs`/`CodecHelper`/`MoreStreamCodecs`、`DataLoader`、`EnumArgument`、`CachedValue` 等）；不再需要安装 LibX 前置，升级也不再受 LibX 发布节奏阻塞。
- 适配 26.4.1 破坏性变更：命令参数改为 `SerializableArgument` 体系（`/bingo tasks`、`/bingo settings` 两个参数与队伍颜色参数），HUD 层改为 `HudLayer` / `RegisterHudLayersEvent`，GUI 渲染管线改为 `GuiPipeline.TEXTURED`。
- 新增 `TraderSpawnPatch`：短局中让流浪商人有机会刷新。
- **任务集与发牌调整（26.4.1）**：`bongo:hard` 内置 43 个附魔任务与 34 个药水效果任务（`bongo.effect`，图标用原版 `textures/mob_effect/*.png`；排除生存无法获取的幸运/霉运/生命提升以及默认无限夜视的夜视），并移除了附魔书物品任务；`bongo:easy` / `bongo:normal` / `bongo:hard` 在本地权重抽卡时附加每类型数量限制（`limits`：hard 进度/药水/附魔/群系/击杀各 1–3 个，easy/normal 进度/群系/击杀各 1–3 个，物品与地图标签不限）。
- 已包含上游的可选联动 **Curios**（开局清空饰品栏）与 **JEI 联动**（创建/进行期间即 `/bingo create` 后就把 Bingo 卡上的物品与进度任务写入 JEI 书签，停止对局后移除；客户端配置 `modify_jei_bookmarks`，默认开启）：
  - 仅在装有对应 mod 时生效（Curios 需 26.4.1 的 18.x，JEI 需 26.4.1 的 32.x），未安装时行为与原版一致；
  - JEI 书签只增删 Bongo 自己添加的条目，不会清掉玩家已有书签；
  - 进度任务不再依赖 JEA：书签栏显示进度图标，点击即可在 JEI 打开进度页查看标题、原版描述（完成方式）、前置进度与当前完成状态（已完成 / 部分完成 / 未完成）；服务端随进度任务同步图标、标题、描述、前置与框类型，隐藏进度同样可用。
- MineMention、SkyblockBuilder、Waila 以及 `CrownRenderer` 未包含在本移植源码中（MineMention 没有 NeoForge/1.21+ 版本）。
- **存档不兼容**：mod id 与 SavedData 标识已回到 `bongo`，此前使用其它 id 的测试存档中的 Bingo 状态不会被读取，请开新世界或重新 `/bingo create`。

## 构建

需要 JDK 25 与一份 NeoForge 26.4.1.3-beta 客户端/服务端安装。编译 Curios / JEI 软联动还需要对应的 API jar（`CuriosJar` 可放 `libs\`，`JeiJar` 也可从 26.4.1 客户端 `mods` 自动探测）。示例：

```powershell
.\build.ps1 -Version 26.4.1-1.0.0-port.1 `
  -MinecraftDir "D:\minecraft\.minecraft" `
  -NeoForgeVersion "26.4.1" `
  -NeoForgeFullVersion "26.4.1.3-beta" `
  -JeiJar ".\libs\jei-26.4.1-neoforge-32.5.0.18.jar" `
  -CuriosJar ".\libs\curios-neoforge-18.0.0-beta.2+26.4-api.jar"
```

脚本会编译 `src/`、把 `res/` 与 `LICENSE` / `NOTICE` / `THIRD-PARTY-NOTICES.md` 打进 `dist/ReBongo-<version>.jar`；`libs\` 已在 `.gitignore` 中忽略，API jar 不会打包进产物。

## 许可与致谢

- 原作品 **Bongo**：作者 **noeppi_noeppi**，Apache License 2.0 — https://github.com/noeppi-noeppi/Bongo
- Botania 素材/代码：**Vazkii 与 Botania 作者**，Botania License；本项目已注明修改，保持开源与免费分发
- 任务/设置内容：**CastCrafter**（随上游项目提供，位于 `data/castbingo`）
- 内置兼容层：部分改写自 **LibX**（**ModdingX（MelanX、noeppi_noeppi）**，Apache License 2.0），已在源码文件头与 NOTICE 中注明；26.4.1 起不再分发或依赖 LibX

本移植版维护：**Big_Jls**；移植协助：**DeepSeek-v4.1-Flash-1017**。

本项目不使用上游的图标/作者头像，也不暗示任何官方关系（Apache License 2.0 第 6 条不授予商标权）。
