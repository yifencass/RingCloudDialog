# RingCloudDialog

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-62B47A)](#环境与安装)
[![Loader](https://img.shields.io/badge/Loader-NeoForge-FF8C00)](https://neoforged.net/)
[![License](https://img.shields.io/badge/License-LGPL--3.0--only-3776AB)](LICENSE)

**RingCloudDialog** 是一个面向 Minecraft **1.21.1 NeoForge** 的视觉小说风格对话框模组。  
它**不是**从零开始的独立实现，而是以 [YourZi/VNDialog](https://github.com/YourZi/VNDialog) 的 **`neoforge-1.21.1`** 分支为代码基础，再将 **`forge-1.20.1`** 分支中更丰富的功能移植回来的衍生作品。

- 上游项目：[https://github.com/YourZi/VNDialog](https://github.com/YourZi/VNDialog)
- 上游作者：**YourZi**
- 1.21.1 基线：`neoforge-1.21.1`，提交 [`5b615204be6bda52b2429b551af66cd8de05a789`](https://github.com/YourZi/VNDialog/commit/5b615204be6bda52b2429b551af66cd8de05a789)
- 功能移植来源：`forge-1.20.1`，提交 [`9253774d7ff0dd0df757bb2579a68f661102e982`](https://github.com/YourZi/VNDialog/commit/9253774d7ff0dd0df757bb2579a68f661102e982)
- 当前版本：**1.1.0-1.21.1**（`mod_id` 为 `ringclouddialog`）

> 本项目是社区衍生分支，并非 VNDialog 官方发布。原作者的署名与 MIT 许可声明已完整保留。

> **文档入口**：[Wiki 首页](docs/wiki/Home.md) · [快速开始](docs/wiki/Getting-Started.md) · [数据包 JSON 参考](docs/wiki/Dialog-JSON.md) · [KubeJS 新手教程](docs/wiki/KubeJS-Beginner-Tutorial.md) · [KubeJS 1.1.0 声明式语法](docs/wiki/KubeJS-Declarative-Syntax.md) · [KubeJS 脚本对话](docs/wiki/KubeJS-Scripting.md) · [配置](docs/wiki/Configuration.md) · [命令](docs/wiki/Commands.md) · [常见问题与排错](docs/wiki/FAQ-and-Troubleshooting.md)

---

## 开源协议与署名

RingCloudDialog 是一个“MIT 原作品 + LGPL-3.0 修改与新增内容”的衍生作品：

| 部分 | 权利人与许可 |
| --- | --- |
| 继承自 VNDialog 的代码、贴图、语言文件等 | Copyright © 2025 **YourZi**，**MIT License** |
| RingCloudDialog 的修改与新增内容 | Copyright © 2026 **RingCloudDialog contributors**，**LGPL-3.0-only** |
| 整个衍生作品的发布 | **LGPL-3.0-only** |

- [NOTICE](NOTICE)：上游来源、分支/提交、署名与双重许可说明。
- [LICENSE-VNDialog-MIT](LICENSE-VNDialog-MIT)：上游 MIT 许可证原文（保留原版权行）。
- [LICENSE](LICENSE)：LGPL-3.0-only 文本（其中包含所引用的 GPL-3.0 条款）。
- 构建产物内同时附带 `META-INF/licenses/VNDialog-MIT.txt`、`META-INF/licenses/RingCloudDialog-LGPL-3.0.txt` 与 `META-INF/licenses/NOTICE.txt`。

Java 包名已从上游的 `top.yourzi.dialog` 迁移为 `top.ringcloud.dialog`，以明确这是独立的非官方衍生分支；模组 ID、显示名、资源命名空间与配置路径也已改为 RingCloudDialog 对应的名称。上游作者 YourZi 的署名与 MIT 许可声明保持不变。模组信息页的 **鸣谢（Credits）** 字段将 VNDialog 原作者 **YourZi** 列在首位，作者字段则仅标示 RingCloudDialog 的贡献者。

---

## 环境与安装

- **Minecraft**：1.21.1（模组元数据声明范围为 `[1.21.1,1.22)`）
- **加载器**：NeoForge 21.1 系列（本仓库使用 `21.1.268` 与 ModDevGradle `2.0.150` 构建）
- **Java**：21
- **安装**：将构建得到的 `RingCloudDialog-1.1.0-1.21.1.jar` 放入客户端与服务端的 `mods/` 目录（联机时双方都需要安装同版本模组）。
- **可选脚本集成**：KubeJS（1.21.1 NeoForge；开发时编译基线为 `2101.7.2-build.382` 与 Rhino `2101.2.7-build.81`）。只有使用脚本创建对话时才需要安装 KubeJS，模组本体不强制依赖它。

首次启动后会在 `config/ringclouddialog-common.toml` 生成配置，并在游戏目录下创建 `RCDialog` 创作者资源文件夹（见下一节）。

---

## 创作者资源目录（RCDialog）

为了让创作者不必为了几张立绘或一段语音去打包资源包，模组在启动时会于**当前游戏目录**自动创建 `RCDialog/` 文件夹。这里的“游戏目录”是 `FMLPaths.GAMEDIR`：通常就是与 `mods/`、`config/`、`saves/` 同级的目录；如果启动器开启了版本隔离，则是该版本自己的游戏目录；开发环境中为 `run/`。

```text
<游戏目录>/
├─ mods/
├─ config/
└─ RCDialog/                  ← 模组自动创建
   ├─ README.txt              ← 首次创建时写入的使用说明（不会覆盖已有内容）
   ├─ portraits/              ← 立绘 PNG
   ├─ backgrounds/            ← 对话背景图 / CG PNG
   ├─ dialog_background/
   │  └─ background.png       ← 对话框底图（可选，文件名固定）
   └─ audio/                  ← 对话音频 OGG Vorbis
```

把文件放进对应的固定子文件夹后，**对话 JSON 的字段与数据包位置保持不变**，`path` / `audio` 直接写相对于该子文件夹的文件名（支持下级子目录）：

| 资源 | 本地文件（优先） | JSON 示例 | 本地不存在时的回退（资源包 / 内置） |
| --- | --- | --- | --- |
| 立绘 | `RCDialog/portraits/<path>` | `"portraits": [{ "path": "leaf.png", ... }]` | `assets/ringclouddialog/textures/portraits/<path>` |
| 背景图 | `RCDialog/backgrounds/<path>` | `"background_image": { "path": "cg_01.png", ... }` | `assets/ringclouddialog/textures/backgrounds/<path>` |
| 对话框底图 | `RCDialog/dialog_background/background.png` | 无需字段 | `assets/ringclouddialog/textures/dialog_background/background.png` |
| 音频 | `RCDialog/audio/<name>.ogg` | `"audio": "hello.ogg"` 或 `"audio": "hello"` | `sounds.json` 注册的 `ringclouddialog:<name>` 事件（例如 `assets/ringclouddialog/sounds/hello.ogg`） |

规则与注意事项：

- **本地优先、缺失回退**：每个资源单独判断。`RCDialog` 中对应文件存在时优先使用本地文件；本地文件不存在时继续走原有的资源包/内置资源查找，因此旧对话包和资源包仍然兼容，JSON 不需要迁移。本地文件存在但读取失败（例如不是有效 PNG）时会记录错误日志并回退到资源包资源。
- **格式**：本地图片只支持 PNG；本地音频只支持 OGG Vorbis（扩展名 `.ogg`，JSON 中可以省略扩展名）。本地图片不受资源路径命名限制，可以用中文、空格或大写文件名（内部使用动态注册的合成纹理 ID）；请使用相对路径，模组会拒绝 `../` 等越出固定文件夹的路径。
- **客户端资源**：立绘、背景、对话框底图和音频都在客户端加载。多人游戏中每位玩家需要各自在自己的游戏目录放入这些文件；对话 JSON 仍由服务端通过数据包同步。
- **生效时机**：修改本地文件后无需重启客户端，下次打开对话条目时会重新读取并使用新的图片/音频（同一路径的图片在文件修改时间或大小变化时会重新注册）。打开中的对话界面不会实时刷新；修改对话 JSON 后仍使用 `/dialog reload` 重新载入对话定义。
- `RCDialog` 是图片/音频的简化创作者入口，不替代数据包：对话定义仍在 `data/ringclouddialog/dialogs/*.json`。

## 从源码构建

需要 JDK 21。仓库包含 Gradle Wrapper（Gradle 8.14.3）：

```powershell
# Windows
.\gradlew.bat build

# Linux / macOS
./gradlew build
```

若本机已经缓存了全部依赖，也可以离线构建：

```powershell
.\gradlew.bat build --offline --no-daemon
```

构建产物位于 `build/libs/RingCloudDialog-1.1.0-1.21.1.jar`。`build.gradle` 中声明的仓库包括 NeoForged CDN、BMCLAPI、Maven Central、`mavenLocal()`，以及仅用于 `dev.latvian.mods` / `dev.latvian.apps`（KubeJS 与 Rhino）的 Latvian Maven 专属源，以便在不同网络环境下解析依赖。

---

## 功能一览

### 对话与剧情
- 数据驱动的对话序列（JSON），支持 `next` 单链跳转、`start` 指定起始条目、`endDialog` 结束对话。
- 选项分支、选项命令、条目命令与说话者实体命令；命令既可以用字符串，也可以用字符串数组。
- 选项显示条件、条目显示条件：通过 Minecraft 命令（`visibility_command`）按玩家筛选；隐藏选项/条目在服务端生成开场玩家专属副本时被移除。
- 文本、说话者名称与选项文本支持完整 JSON 文本组件，也支持纯字符串，并使用 `@i` 占位符替换为玩家名。
- `allowClose` 控制是否允许 ESC 关闭；`allowSkip` 与全局配置共同决定能否按住 Ctrl 跳过条目。
- 打字机式逐字显示，可配置速度；自动播放模式会在音频播放完毕后继续推进。

### 视觉表现（含 1.20.1 移植）
- 立绘：位置（左/中/右）、亮度、**尺寸缩放（`size`，0–5）**，以及渐入、自底滑入、弹跳入场动画。
- 背景图片：`FILL` / `FIT` / `STRETCH` / `TILE` / `CENTER` 五种渲染方式，支持 `FADE_IN` 背景淡入。
- 对话框上方显示物品图标与数量（`display_items`，支持 `nbt` 解析为 `CUSTOM_DATA`）。
- 对话历史界面：记录已读条目，可回看说话者与文本，并重播该条目的语音。
- 保留 1.21.1 已有的自定义选项按钮纹理、对话框背景淡入淡出/关闭转场等表现。

### 音频（1.20.1 移植，并支持本地 OGG）
- 每个条目可通过 `audio` 指定音频：优先播放 `RCDialog/audio/` 下的本地 `.ogg` 文件；本地不存在时回退到 `ringclouddialog` 命名空间下的 `sounds.json` 音效事件。同一时间只播放一个对话音频。
- 自动播放会等待音频结束；快进/跳过时停止当前音频。
- 历史界面会为带有 `audio` 的条目显示播放按钮；历史回放会先停止对话音频，避免重叠。

### 多人游戏与数据包
- 打开对话时，服务端按玩家计算可见条目/选项，把过滤后的专属副本发给客户端显示。
- 服务端在生成玩家专属副本时执行全局 `allowSkipDialog=false` 策略，旧式请求包也走同一套过滤流程。
- 注意：玩家登录、重载时的对话同步仍会发送完整 JSON 缓存，`visibility_command` 是界面与流程控制，不是保密手段；不要在其中写入秘密。
- `/dialog reload` 会重新载入服务端对话数据并同步给所有在线玩家；`/dialog list` 在客户端弹窗或控制台列出对话。
- 对话从服务端资源管理器加载：`data/ringclouddialog/dialogs/*.json`，因此资源包/数据包也可以覆盖或追加（ID 不重复时）。
- 立绘、背景图、对话框底图与对话音频可从游戏目录的 `RCDialog/` 固定子文件夹读取，找不到时回退到资源包/内置资源；对话 JSON 无需改动。

### KubeJS 服务端脚本（可选）
- 提供 KubeJS 服务端脚本事件 `DialogEvents.registry`，在脚本中创建完整对话（文本、立绘、背景、展示物品、音频、选项、命令、可见性条件等）。
- **1.1.0 新增声明式语法**：`event.create(对话ID, 起始条目ID, { title, description, allowClose, entries: { ... } })`，像写剧本一样用嵌套对象和单复数简写描述整个对话；**1.0.0 的链式 Builder 仍完整兼容**，两种写法可混用。
- 事件只注册到 KubeJS 的**服务端脚本**作用域；脚本对话与数据包 JSON 使用同一套模型、校验、同步和客户端界面。
- KubeJS 与 Rhino 仅作为 `compileOnly` 编译依赖，不打包进模组 jar；不使用脚本时无需安装 KubeJS。

### 从 VNDialog 1.20.1 移植、并适配到 1.21.1 的内容
- `DialogSequence.allowClose`，`DialogEntry.allowSkip` / `endDialog` / `audio`，`DialogOption` 的命令数组，`PortraitInfo.size`。
- `BackgroundAnimationType`、背景图 `animation_type` 与淡入；`render_option` 字段别名。
- 带说话者实体的对话显示包 `ShowDialogWithEntityPacket`；命令 `/dialog <entity> show <player> <dialog_id>`，让条目/选项命令以该实体为执行者（世界位置、维度、选择器上下文等来自该实体），实体缺失或失效时回退到玩家。
- `ExecuteServerCommandPacket` 的实体执行者字段与 Fallback 逻辑。
- 历史界面、历史语音回放按钮、向上滚轮打开历史、历史中 ESC 优先返回对话。
- 文本换行/显示与物品显示时选项按钮的避让位置、背景入场动画等 UI 行为均按 1.21.1 API 重写，而不是直接粘贴 1.20.1 的 Forge 代码。

---

## 配置

配置文件：`config/ringclouddialog-common.toml`（NeoForge `COMMON` 配置）。完整键名带 `ringclouddialog.` 前缀：

| 键 | 默认值 | 说明 |
| --- | ---: | --- |
| `ringclouddialog.ui.dialogBoxWidth` | `320` | 对话框宽度 |
| `ringclouddialog.ui.dialogBoxHeight` | `100` | 对话框高度 |
| `ringclouddialog.ui.dialogBoxPadding` | `10` | 对话框内边距 |
| `ringclouddialog.ui.dialogTextColor` | `-1`（`0xFFFFFFFF`） | 文本默认颜色，ARGB |
| `ringclouddialog.ui.dialogBackgroundColor` | `0`（`0x000000`） | 对话框底图渲染异常时的纯色回退，RGB |
| `ringclouddialog.ui.dialogBackgroundOpacity` | `200` | 纯色回退的不透明度（0–255） |
| `ringclouddialog.portrait.enablePortraitAnimations` | `true` | 启用立绘入场动画 |
| `ringclouddialog.system.useCustomButtonTexture` | `false` | 使用自定义选项按钮纹理（`textures/gui/sprites/widget/...`） |
| `ringclouddialog.system.isPauseScreen` | `false` | 对话时暂停游戏（仅单人有效） |
| `ringclouddialog.system.autoAdvanceDelay` | `200` | 无音频条目在文本显示完后的自动推进延迟（毫秒） |
| `ringclouddialog.system.showSpeakerName` | `true` | 显示说话者名称 |
| `ringclouddialog.system.textAnimationSpeed` | `20` | 逐字速度（字符/秒，`0` 为立即全部显示，范围 0–1000） |
| `ringclouddialog.system.allowSkipDialog` | `true` | 全局允许 Ctrl 跳过；设为 `false` 时服务端会将玩家专属对话中的所有条目 `allowSkip` 置为 `false` |

> 说明：上游 1.20.1 将配置拆分为 Forge 的 ClientConfig / ServerConfig；本项目沿用 1.21.1 基线的配置结构，将两者合并为单个 NeoForge `COMMON` 配置，键名和默认值尽量保持上游语义（`autoAdvanceDelay` 保留 1.21.1 基线的 200 ms）。

---

## 命令

所有 `/dialog` 子命令都需要权限等级 2（OP）。

| 命令 | 说明 |
| --- | --- |
| `/dialog` 或 `/dialog help` | 显示帮助 |
| `/dialog show <dialog_id>` | 向执行命令的玩家自己显示对话（必须由玩家执行；ID 建议用引号） |
| `/dialog <entity> show <player> <dialog_id>` | 以指定实体为说话者，向指定玩家显示对话；对话内命令会以该实体为命令执行者（1.20.1 移植） |
| `/dialog reload` | 从服务端数据包重新载入对话并同步给全部在线玩家 |
| `/dialog list` | 列出已载入的对话 ID 与标题（玩家执行时以界面显示，控制台执行时打印） |

示例：

```mcfunction
/dialog show "test_dialog"
/dialog @e[type=minecraft:villager,limit=1,sort=nearest] show @p "test_dialog"
/dialog reload
```

对话 ID 为数据文件中的 `"id"` 字段。

---

## KubeJS 脚本对话（可选）

RingCloudDialog 为 KubeJS 2101 提供**仅限服务器脚本**的事件组 `DialogEvents`。它不会注册到启动脚本或客户端脚本作用域，因此对话定义始终在服务端生成并同步给玩家。

> KubeJS 是可选前置。构建时仅 `compileOnly` 引用 KubeJS 与 Rhino，发布的模组 jar 不包含它们，也不会在模组元数据中声明对 KubeJS 的必需依赖；不安装 KubeJS 时，普通 JSON 对话照常工作。

> 本节是快速示例与速查。第一次写 KubeJS 脚本可以先看 **[KubeJS 新手教程](docs/wiki/KubeJS-Beginner-Tutorial.md)**，它配套了可直接复制的 [商人示例脚本](examples/kubejs/server_scripts/beginner_merchant.js)。1.1.0 起推荐 **[KubeJS 声明式语法](docs/wiki/KubeJS-Declarative-Syntax.md)**：用一个剧本式对象描述整个对话；1.0.0 的链式 Builder 仍完整兼容，完整参考保留在 **[KubeJS 脚本语法指南](docs/wiki/KubeJS-Scripting.md)**。全部文档入口见 [Wiki 首页](docs/wiki/Home.md)。

### 1.1.0 声明式语法（推荐）

新写法把对话元数据、起始条目和所有条目交给 `event.create(对话ID, 起始条目ID, 定义对象)`。下面的脚本注册 ID 为 `rcd_intro` 的对话：

```js
DialogEvents.registry(event => {
  event.create('rcd_intro', 'welcome', {
    title: '新的开始',
    description: '使用 RingCloudDialog 1.1.0 声明式语法',
    allowClose: true,
    entries: {
      welcome: {
        speaker: Text.gold('向导'),
        text: '你好，@i！准备好出发了吗？',
        next: 'ask',
        portrait: { path: 'leaf.png', position: 'LEFT', brightness: 0.9, animation: 'FADE_IN', size: 1.25 },
        background: { path: 'background.png', renderOption: 'FILL', animation: 'FADE_IN' },
        audio: 'hello',
        displayItem: ['minecraft:diamond', 2],
        command: 'say rcd_intro_read'
      },
      ask: {
        text: '要看看前方的路吗？',
        options: [
          { text: '出发', next: 'accept', command: 'say rcd_accept' },
          { text: '先休息', next: 'rest', visibilityCommand: 'execute if entity @s[tag=rcd_rest] run return 1' }
        ]
      },
      accept: { speaker: '向导', text: '那就走吧！', endDialog: true },
      rest: { speaker: '向导', text: '休息好了再出发。', endDialog: true }
    }
  });
});
```

常用字段与 1.0.0 Builder 方法一一对应，但写法更紧凑：

| 1.0.0 Builder | 1.1.0 声明式字段 | 说明 |
| --- | --- | --- |
| `.title(...)` / `.description(...)` / `.allowClose(...)` | `title` / `description` / `allowClose` | 对话元数据；`allowClose` 默认 `false` |
| `.addEntry(id)` 后的 `.text(...)` / `.speaker(...)` | `entries.<id>.text` / `speaker` | 支持普通字符串或 `Text.*` 组件；`@i` 替换为玩家名 |
| `.next(id)` / `.endDialog()` / `.allowSkip()` | `next` / `endDialog`（别名 `end`） / `allowSkip` | `endDialog` 默认 `false`；`allowSkip` 默认 `true` |
| `.audio(...)` / `.visibilityCommand(...)` / `.command(...)` | `audio` / `visibilityCommand` / `command`（或 `commands` 数组） | 命令不要写开头的 `/` |
| `.option(text, targetId)` | `options: [{ text, next, command, visibilityCommand }]` | 支持 `target` 作为 `next` 的别名；单个选项可写 `option` |
| `.portrait(path, position, brightness, animation, size)` | `portrait` / `portraits: [{ path, position, brightness, animation, size }]` | 也支持字符串或位置数组，如 `['leaf.png', 'LEFT', 0.9, 'FADE_IN', 1.25]` |
| `.background(path, renderOption, animation)` | `background`（或 `backgroundImage`） | 对象字段 `path` / `renderOption` / `animation`，也支持 `['background.png', 'FILL', 'FADE_IN']` |
| `.displayItem(itemId, count, nbt)` | `displayItem` / `displayItems: [{ item, count, nbt }]` | 也支持 `'minecraft:diamond'`、`['minecraft:diamond', 2]` |

字段名区分大小写；默认值、枚举（大小写不敏感）、文本占位符与命令执行规则都与 1.0.0 Builder 相同。`event.create(...)` 返回的仍是 `DialogSequenceBuilder`，可以在后面继续调用 `.title()`、`.addEntry()` 等旧方法混合补充。完整字段表、别名与排错示例见 **[KubeJS 声明式语法（1.1.0）](docs/wiki/KubeJS-Declarative-Syntax.md)**，可复制的示例脚本见 [ringclouddialog_dialogs.js](examples/kubejs/server_scripts/ringclouddialog_dialogs.js)。

### 1.0.0 链式 Builder（旧语法，仍兼容）

把脚本放入 `kubejs/server_scripts/`（例如 `ringclouddialog_legacy_builder.js`），重启服务器或执行 `/reload`。仓库中也附有一份可直接复制的 1.0.0 语法示例：[examples/kubejs/server_scripts/ringclouddialog_legacy_builder.js](examples/kubejs/server_scripts/ringclouddialog_legacy_builder.js)。

```js
DialogEvents.registry(event => {
  const welcome = event.create('kjs_welcome')
    .title('KubeJS 欢迎对话')
    .description('由服务端脚本注册')
    .start('hello')
    .allowClose();

  welcome.addEntry('hello')
    .speaker(Text.gold('RCD'))
    .text('你好，@i！这段对话由 KubeJS 服务端脚本创建。')
    .portrait('leaf.png', 'LEFT', 1.0, 'FADE_IN', 1.25)
    .background('background.png', 'FILL', 'FADE_IN')
    .audio('hello')
    .displayItem('minecraft:diamond', 2)
    .command('say rcd_welcome_read')
    .next('choice');

  const choice = welcome.addEntry('choice')
    .speaker('RCD')
    .text('要看看脚本对话的分支吗？');
  choice.option(Text.aqua('当然'), 'accepted')
    .command('say rcd_option_chosen');
  choice.option('下次吧', 'declined');

  welcome.addEntry('accepted')
    .text('选项命令已执行，对话到此结束。')
    .allowSkip()
    .endDialog();

  welcome.addEntry('declined')
    .speaker('RCD')
    .text('随时欢迎再来。')
    .endDialog();
});
```

注册后，可用 `/dialog show kjs_welcome` 展示（需要 OP 权限等级 2），`/dialog list` 中也会出现该 ID。脚本对话会自动同步给在线玩家；新加入的玩家通过登录同步获得。

### 1.0.0 Builder 速查（仍兼容）

`event.create(id)` 返回对话 Builder，`addEntry(id)` 返回条目 Builder；后两者都支持链式调用。

| 对象 | 方法 | 说明 |
| --- | --- | --- |
| `DialogEvents.registry` | `event.create(id)` | 创建并注册一个对话；同一事件中 ID 不能重复 |
| 对话 Builder | `.title(String)` / `.description(String)` | 标题与说明 |
| 对话 Builder | `.start(id)` | 起始条目；省略时使用第一个 `addEntry` 的条目 |
| 对话 Builder | `.allowClose()` / `.allowClose(bool)` | 是否允许 ESC 关闭；默认 `false` |
| 对话 Builder | `.addEntry(id)` | 添加条目并返回条目 Builder；ID 在对话内唯一 |
| 条目 Builder | `.text(值)` / `.speaker(值)` | 文本与说话者；支持普通字符串或 `Text.*` 组件，文本中的 `@i` 会替换为玩家名 |
| 条目 Builder | `.next(id)` | 下一条目；省略时按添加顺序进入下一条，最后一条之后结束 |
| 条目 Builder | `.allowSkip()` / `.allowSkip(bool)` | 是否允许 Ctrl 跳过；仍受全局配置约束 |
| 条目 Builder | `.endDialog()` / `.endDialog(bool)` | 该条目结束后结束整段对话 |
| 条目 Builder | `.audio(path)` | `RCDialog/audio/` 相对路径或回退音效名，可省略 `.ogg` |
| 条目 Builder | `.visibilityCommand(cmd)` | 条目可见性条件命令 |
| 条目 Builder | `.command(cmd)` / `.commands(...cmds)` | 条目完成时执行的命令（可多次添加） |
| 条目 Builder | `.option(text, targetId)` | 添加选项并返回选项 Builder |
| 选项 Builder | `.command(cmd)` / `.commands(...cmds)` | 选择该选项时执行的命令 |
| 选项 Builder | `.visibilityCommand(cmd)` | 选项可见性条件命令 |
| 条目 Builder | `.portrait(path)` / `.portrait(path, position)` / `.portrait(path, position, brightness)` / `.portrait(path, position, brightness, animation)` / `.portrait(path, position, brightness, animation, size)` | 添加立绘；默认 `RIGHT`、亮度 `1.0`、动画 `NONE`、尺寸 `1.0` |
| 条目 Builder | `.background(path)` / `.background(path, renderOption)` / `.background(path, renderOption, animation)` | 设置背景图；默认 `FILL`、`NONE`，动画还支持 `FADE_IN` |
| 条目 Builder | `.displayItem(itemId)` / `.displayItem(itemId, count)` / `.displayItem(itemId, count, nbt)` | 在对话框上方显示物品；`nbt` 为 SNBT 字符串，写入 `minecraft:custom_data` |

注意事项：

- **枚举值**不区分大小写，也接受连字符（如 `slide-in-from-bottom`、`fade-in`）。立绘位置为 `LEFT` / `CENTER` / `RIGHT`；立绘动画为 `NONE` / `FADE_IN` / `SLIDE_IN_FROM_BOTTOM` / `BOUNCE`；背景渲染为 `FILL` / `FIT` / `STRETCH` / `TILE` / `CENTER`；背景动画为 `NONE` / `FADE_IN`。
- `option(...)` 返回的是**选项 Builder**，因此示例中先用变量保存对话/条目 Builder。若要继续给同一条目加第二个选项或下一条目，请对原来的条目/对话变量调用 `.option(...)` / `.addEntry(...)`。
- 构建对话时会检查 `start`、`next`、选项 `targetId` 是否指向存在的条目；引用无效或没有条目的对话会报错并被跳过。请查看 KubeJS 服务端日志定位脚本问题。
- 脚本对话与 JSON 对话拥有相同行为：隐藏条目/选项会在服务端按玩家过滤，对话命令由说话者实体执行（没有实体说话者时由玩家执行），`visibility_command` 以玩家为执行者；`/dialog @e[...] show <player> <id>` 的实体执行者规则同样适用。
- **热重载**：在服务端控制台/游戏内执行 `/reload` 会重新运行 KubeJS 服务端脚本并发布新的 `DialogEvents` 注册结果。`/dialog reload` 只重读数据包 JSON 并同步，保留当前脚本注册表；修改脚本后请使用 `/reload`。如果脚本对话与数据包对话使用同一个 ID，脚本注册会覆盖该 ID；脚本不再注册该 ID 后，下一次脚本重载会恢复数据包中的版本。

---

## 对话 JSON 指南

### 路径约定（注意资源命名空间已更改）

| 资源 | 资源包路径（相对 `src/main/resources` 或数据包/资源包根） |
| --- | --- |
| 对话定义 | `data/ringclouddialog/dialogs/<name>.json` |
| 立绘（回退） | `assets/ringclouddialog/textures/portraits/<path>`；更推荐直接放到 `RCDialog/portraits/<path>` |
| 背景图（回退） | `assets/ringclouddialog/textures/backgrounds/<path>`；更推荐直接放到 `RCDialog/backgrounds/<path>` |
| 对话音频（回退） | `assets/ringclouddialog/sounds/<name>.ogg` 并在 `assets/ringclouddialog/sounds.json` 注册事件；更推荐直接放到 `RCDialog/audio/<name>.ogg` |
| 语言文件 | `assets/ringclouddialog/lang/zh_cn.json`、`en_us.json` |
| 自定义按钮精灵 | `assets/ringclouddialog/textures/gui/sprites/widget/...` |

> 与原版 VNDialog 相比，命名空间由 `dialog` 改为 `ringclouddialog`。旧的 `data/dialog/...`、`assets/dialog/...` 不会被加载；移植对话包时需要同步修改路径与音频事件命名空间。

### 最小示例

```json
{
  "id": "example",
  "title": "示例对话",
  "start": "hello",
  "allowClose": true,
  "entries": [
    {
      "id": "hello",
      "speaker": "向导",
      "text": "你好，@i！欢迎来到 RingCloudDialog。",
      "next": "choice",
      "portraits": [
        { "path": "tlipoca.png", "position": "RIGHT", "animationType": "FADE_IN", "size": 1.0 }
      ]
    },
    {
      "id": "choice",
      "speaker": "向导",
      "text": "你想做些什么？",
      "options": [
        { "text": "让天气下雨", "target": "done", "command": ["weather rain"] },
        { "text": "只在生存模式出现", "target": "done", "visibility_command": "execute if entity @s[gamemode=survival]" }
      ],
      "display_items": [
        { "item": "minecraft:apple", "count": 16 }
      ]
    },
    {
      "id": "done",
      "speaker": "向导",
      "text": [{ "text": "下次再会。", "color": "gold" }],
      "endDialog": true
    }
  ]
}
```

内置演示：`data/ringclouddialog/dialogs/test_dialog.json` 与 `assets/ringclouddialog/lang/zh_cn.json` 中的 `ringclouddialog.test_dialog.*`，进入游戏后可执行 `/dialog show "test_dialog"` 查看。

### 字段说明

#### 顶层 `DialogSequence`

| 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `id` | string | — | 对话唯一 ID（必需，重复会以最后一次加载者为准） |
| `title` | string | — | 标题，用于列表展示 |
| `description` | string | — | 描述 |
| `start` | string | 首个条目 | 起始条目 ID |
| `allowClose` | boolean | `false` | 是否允许 ESC 关闭对话（`false` 时必须通过选项/结束逻辑离开） |
| `entries` | array | — | 条目列表 |

#### 条目 `DialogEntry`

| 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `id` | string | — | 条目 ID（必需） |
| `text` | string / 文本组件 JSON / 组件数组 | — | 对话文本，支持 `@i` 占位符 |
| `speaker` | string / 文本组件 JSON | — | 说话者文本，支持 `@i` |
| `next` | string | — | 下一幕条目 ID；`endDialog` 为真或没有 `next` 时对话结束 |
| `endDialog` | boolean | `false` | 显示完后直接结束对话 |
| `allowSkip` | boolean | `true` | 此条目是否允许 Ctrl 快进 |
| `audio` | string | — | 音频名（可带或不带 `.ogg`）。优先加载 `RCDialog/audio/<name>.ogg`；本地没有时解析为 `ringclouddialog:<name>` 音效事件 |
| `command` / `commands` | string / string[] | — | 显示该条目时执行的命令（需通过 `visibility_command` 的权限筛选），可为单条或多条 |
| `visibility_command` | string | — | 条目可见性判定命令，以该玩家身份在服务端执行；无匹配结果（或命令失败）时该条目对该玩家隐藏 |
| `portraits` | `PortraitInfo[]` | — | 本条目显示的立绘 |
| `options` | `DialogOption[]` | — | 本条目显示的选项（与 `next` 二选一，通常用于分支） |
| `display_items` | `DisplayItemInfo[]` | — | 文本完全显示后显示在对话框上方的物品 |
| `background_image` | `BackgroundImageInfo` | — | 本条目背景图 |

#### 选项 `DialogOption`

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `text` | string / 文本组件 JSON | 选项文本，支持 `@i` |
| `target` | string | 选中后跳转到的条目 ID |
| `command` / `commands` | string / string[] | 选中后执行的命令；使用 `<entity> show` 时以说话者实体为执行者 |
| `visibility_command` | string | 该选项的可见性判定命令（玩家身份） |

#### 立绘 `PortraitInfo`

| 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `path` | string | — | 相对 `RCDialog/portraits/` 的本地路径（优先）；本地不存在时为相对资源包 `textures/portraits/` 的路径 |
| `position` | `LEFT` / `CENTER` / `RIGHT` | `RIGHT` | 位置 |
| `brightness` | number | `1.0` | 亮度（被压暗的角色可设 `0.5` 等） |
| `animationType` | `NONE` / `FADE_IN` / `SLIDE_IN_FROM_BOTTOM` / `BOUNCE` | `NONE` | 入场动画（1.20.1 移植） |
| `size` | number | `1.0` | 缩放倍率，自动限制到 `[0, 5]`（1.20.1 移植） |

#### 背景图 `BackgroundImageInfo`

| 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `path` | string | — | 相对 `RCDialog/backgrounds/` 的本地路径（优先）；本地不存在时为相对资源包 `textures/backgrounds/` 的路径 |
| `render_option`（也接受 `renderOption`） | `FILL` / `FIT` / `STRETCH` / `TILE` / `CENTER` | `FILL` | 渲染方式 |
| `animation_type` | `NONE` / `FADE_IN` | `NONE` | 入场淡入动画（1.20.1 移植，约 0.5 秒） |

#### 展示物品 `DisplayItemInfo`

| 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `item` | string | — | 物品注册名（如 `minecraft:diamond_sword`）；无效或空气会被跳过 |
| `count` | integer | `1` | 显示数量；`<= 0` 按 `1` 处理 |
| `nbt` | string | — | 可选的 SNBT 字符串，使用 `TagParser` 解析并写入物品的 `CUSTOM_DATA` 组件；解析失败会记录日志，但物品仍显示 |

---

## 音频资源说明

最简单的做法是直接把音频放进 `RCDialog/audio/`：

1. 将 `hello.ogg` 放到 `<游戏目录>/RCDialog/audio/hello.ogg`。
2. 在条目里写 `"audio": "hello"` 或 `"audio": "hello.ogg"`。
3. 本地音频以 OGG Vorbis 流式播放，同一时间只播放一个对话音频；历史记录试听也使用同一份本地文件，主对话与历史试听不会重叠。

本地没有对应文件时，`DialogManager` 会把 `audio` 转为 `SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("ringclouddialog", name))`，沿用原有资源包音效事件（以前台 UI 音效播放）：

1. 在 `assets/ringclouddialog/sounds.json` 中注册事件，例如：

   ```json
   {
     "hello": {
       "subtitle": "ringclouddialog.subtitle.hello",
       "sounds": ["ringclouddialog:hello"],
       "stream": true
     }
   }
   ```

2. 将对应的 `hello.ogg` 放到 `assets/ringclouddialog/sounds/hello.ogg`（也可以由其他资源包提供）。
3. 确保 `RCDialog/audio/` 下没有同名 `.ogg` 文件（否则本地文件优先）。

仓库内置的 `sounds.json` 只注册了示例事件 `hello`，**没有附带音频文件**（音频版权/体积原因）；既没有本地 `RCDialog/audio/hello.ogg` 也没有资源包音效文件时该事件静音但不影响对话流程。请自行放入拥有合法授权的音频，本地文件与资源包事件两种方式二选一即可。

---

## 数据包与热重载

- `/dialog reload` 始终读取服务端 `ResourceManager`，支持从数据包加载（包括世界数据包目录），无需重启游戏。
- 客户端收到重载同步后更新对应缓存（当前实现按 `ringclouddialog:dialogs/*.json` 加载模组与数据包中的对话）。
- `/dialog reload`、`/dialog list` 等命令在单人/多人游戏与控制台中均可使用（`show` 需要玩家执行者或通过 `<entity> show <player>` 指定目标）。
- 使用 KubeJS 脚本定义对话时，执行 `/reload` 会重跑服务端脚本并刷新 `DialogEvents` 注册的对话；详情见“KubeJS 脚本对话”。

## 实现备注与已知边界

- 本项目以 1.21.1 分支为架构基线，因此 Forge 专用的 1.20.1 API（`SimpleChannel`、ForgeConfigSpec、Forge 事件总线等）没有直接搬入；仅移植功能并在 NeoForge 1.21.1 上重新实现。
- 1.20.1 的数据生成器（`DataGenerators`、`DialogGenerator` 等）未移植：它们是作者生成 1.20.1 示例数据的开发工具，不是运行时功能；对话 JSON 可直接手工编写或由数据包提供。
- KubeJS 集成仅使用 `compileOnly` 依赖实现；KubeJS/Rhino 不会被重定位或打包，未安装 KubeJS 的服务器/客户端不加载插件入口。
- 上游 1.20.1 的 `LICENSE` 原为 MIT；本仓库的 `LICENSE` 是 **LGPL-3.0-only**，MIT 原文保留在 `LICENSE-VNDialog-MIT` 并随 jar 分发。
- 原项目 1.21.1 分支的 `build_log.txt` 是构建日志残留，不属于功能代码，已在整理仓库时移除。
- 自定义按钮纹理依赖 1.21.1 的 sprite 路径约定；开启 `useCustomButtonTexture` 前，请确保启用的资源包提供了 `widget/button`、`widget/button_highlighted` 与 `widget/button_disabled` 三个精灵，否则会显示缺失纹理。

---

## 致谢

- 感谢 **YourZi** 创作 [VNDialog](https://github.com/YourZi/VNDialog) 并以 MIT 协议开源，本项目的对话模型、界面美术、演示文本与大部分实现基础都来自上游。
- 感谢 NeoForged、Minecraft 与 Gradle 社区提供的工具链。
