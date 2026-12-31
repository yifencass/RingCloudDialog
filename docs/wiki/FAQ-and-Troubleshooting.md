# 常见问题与排错

本页按“现象 → 先检查什么 → 怎么解决”的顺序整理。遇到问题时，先看游戏内聊天栏/命令反馈，再查看日志中的 `ringclouddialog`、`DialogEvents`、`KubeJS`、`RCDialog`、`LocalAudio` 关键字。

## 1. 命令与加载

### `/dialog` 提示未知或不完整命令

- 确认客户端与服务端都安装了 **RingCloudDialog 1.1.0-1.21.1**，并使用 Minecraft 1.21.1 + NeoForge 21.1 系列；在单人世界还需要开启作弊或拥有 OP。
- 所有 `/dialog` 子命令需要权限等级 2。普通玩家看到“没有权限”是正常行为。
- `/dialog show` 必须由玩家执行；从控制台或命令方块显示给别人的写法是 `/dialog <实体> show <玩家> <对话ID>`，见[命令参考](Commands.md)。

### `/dialog list` 是空的

1. 数据包路径是否为 `data/ringclouddialog/dialogs/任意子目录/任意文件.json`？命名空间必须是 `ringclouddialog`，不是旧版的 `dialog`。
2. 文件是否为合法 JSON、`id` 是否非空、`entries` 是否包含至少一个条目？加载失败通常会在日志里出现 `[RingCloudDialog]` 开头的警告。
3. 执行 `/dialog reload` 重读数据包；如果使用脚本，确认日志出现 `Loaded ... KubeJS server scripts` 与 `Registered ... KubeJS dialog(s) from DialogEvents`。
4. 仍无效时，用 `/reload` 重载全部数据包与脚本，或重启游戏。

### `/dialog reload` 后修改的 KubeJS 对话没有变化

`/dialog reload` 只重读数据包 JSON，并保留当前通过脚本事件注册的对话表。修改服务端 JS 文件后请执行 `/reload`（KubeJS 会重新运行服务端脚本并再次触发 `DialogEvents.registry`），或重启世界/服务器。详见 [KubeJS 脚本对话](KubeJS-Scripting.md)。

### `/dialog show "id"` 提示找不到对话

- `/dialog` 使用的是对话的 `id`，不是 JSON 文件名，也不是条目 `id`。例如文件叫 `test.json` 但内容是 `"id": "my_story"`，应使用 `/dialog show "my_story"`。
- ID 带空格或特殊字符时用引号包住；中文、大写与下划线都属于 ID 的一部分。
- 不确定时先看 `/dialog list` 输出的列表。KubeJS 脚本注册的 `kjs_welcome` 只有在脚本加载成功后才会出现。

### KubeJS 脚本存在，但没有任何脚本对话

请核对以下各项：

- 文件放在 `<游戏目录>/kubejs/server_scripts/`，扩展名 `.js`。
- 必须使用 `DialogEvents.registry(event => { ... });`。`DialogEvents` 只注册到**服务端脚本**作用域，不能写在 `startup_scripts` 或 `client_scripts`，也不是 `onEvent(...)` 风格的事件。
- 需要安装与 Minecraft 1.21.1 匹配的 KubeJS 2101 版本；RingCloudDialog 本体不会捆绑 KubeJS。
- 看日志里的脚本报错与行号，先修复拼写、括号、缺逗号或错误的 Builder 方法名。脚本有语法错误时 KubeJS 不会完成回调，也就不会注册新对话。
- 修改后运行 `/reload`。若还不行，检查 `/dialog list` 是否被同名数据包对话干扰。

更多内容见 [KubeJS：常见错误与排错](KubeJS-Scripting.md#10-常见错误与排错) 与 [KubeJS：最小示例](KubeJS-Scripting.md#2-最小示例)。

### `/dialog reload` 后对话全部消失

- 是否安装了覆盖或替换 `ringclouddialog` 数据包资源的资源包，导致对话文件缺失或损坏？
- 是否在重载后把服务端/客户端的数据包目录改错？旧版 `data/dialog/dialogs` 不会被读取。
- 检查日志中每个失败文件的报错；格式正确的对话仍会保留。
- 重载同步会更新在线客户端缓存；若连接中途断开重连后再试。

## 2. 对话打开了，但显示不符合预期

### 对话打开了却立刻关闭

- 当前条目或选项的 `target` 不存在、`next` 指向不存在的条目时会结束对话；请对照 [JSON：条目](Dialog-JSON.md#4-条目对象dialogentry) 检查 ID。
- `endDialog` 为 `true` 会在该条目命令执行后直接结束，不再走 `next`。
- 选项的 `target` 指向当前条目本身或形成无出口循环时不会自动关闭，但可能让剧情绕圈。
- `visibility_command` 把所有条目过滤掉时，开场可能没有可显示条目。

### ESC 关不掉对话

这是上游设计：`allowClose` 默认 `false`，要允许 ESC 关闭请设置 `"allowClose": true` 或调用 `.allowClose()`。历史界面中的 ESC 只是返回主对话；见[操作：ESC 与关闭确认](Controls-and-History.md)。

### Ctrl 快进无效

逐项检查：

- 当前条目是否有选项？有选项的条目不能通过 Ctrl 跳过。
- 当前条目 `allowSkip` 是否被设置为 `false`？
- 客户端配置 `ringclouddialog.system.allowSkipDialog` 是否为 `true`？
- 服务端生成副本时，如果其 `ringclouddialog.system.allowSkipDialog` 为 `false`，会把副本中所有条目的 `allowSkip` 强制设为 `false`。服务端和客户端配置不一致时，以服务端对副本的强制结果为准。

该机制是“防止跳过”的流程策略，不是安全边界。详见[配置：allowSkipDialog 的两层语义](Configuration.md#4-allowskipdialog-的两层语义)。

### 自动播放卡住或不推进

- 带 `audio` 的条目在自动播放中要等音频播放完毕；确认音频能正常播放，见下一节。
- 有选项的条目不会自动替你选择答案，需要手动点击选项。
- 文本仍在逐字显示时不会推进；将 `ringclouddialog.system.textAnimationSpeed` 调高或设为 `0` 可立即显示。
- 点击界面、按空格、按住 Ctrl 都会关闭自动播放；需要重新点击自动播放按钮。
- 无音频条目的自动推进等待 `ringclouddialog.system.autoAdvanceDelay` 毫秒，其中有每帧约 50 ms 的轮询粒度。

详见[操作：自动播放](Controls-and-History.md)。

### 看不到历史或历史界面空白

- 只有已经显示过的条目才会记录历史；开场第一幕尚未推进时历史可能为空。
- 在对话主界面把鼠标停在对话区域并**向上滚动**，或点击右下角历史按钮（`▲`）。
- 历史区域用滚轮上下滚动；在历史中按 ESC 只返回对话。
- 历史中只有带 `audio` 的条目会出现语音播放按钮。

## 3. 文本、颜色与占位符

### 文本组件没有上色，或出现奇怪的字符串

- JSON 中的 `color` 是文本组件字段，值应为 `"gold"`、`"#FFAA00"` 之类的颜色，不要写成数字 `16766720` 或 `"0xFFAA00"`。
- 对话配置项中的 `dialogTextColor` 则是 ARGB 整数，例如不透明青色用 `-11141121`。
- KubeJS 中推荐使用普通字符串或 `Text.*` 组件；不要把 JavaScript 对象字面量直接当作 Minecraft JSON 文本组件传给 Builder。
- 颜色被样式覆盖时，检查是否在外层/父组件写了 `color`、`bold` 或 `extra` 的样式。

### `@i` 没有变成玩家名

- `@i` 只替换对话正文、说话者名和选项文本；**不会**替换命令、`audio`、路径、可见性条件等字段。
- 它在条目显示/开场副本发送时按接收玩家的游戏名替换；历史记录也记录替换后的内容。
- 它不是通用模板语言：`@p`、`%player%`、`${player}` 都不会展开。需要玩家名参与命令时，让命令在游戏内执行并使用 `@s` 等原版选择器（实体说话者模式下注意执行实体，见[命令参考](Commands.md)）。
- JSON 文本组件中，替换会深入组件字符串字段（包括 `extra`）；如遇解析异常，只会对可见文本再做一次替换，避免把特殊 JSON 字符串替换坏。

### 文本溢出、换行奇怪或按钮压住文字

- 文本按对话框宽度自动换行；长段对话建议手动拆成多个条目，避免一次塞入过长文本。
- 调大 `ringclouddialog.ui.dialogBoxWidth` / `dialogBoxHeight` 后重开对话。
- 有 `display_items` 时选项按钮整体上移 31 像素；若同时添加了大量物品，可能挤压上方空间，建议减少展示物品数量或选择更小图标。
- 缩小窗口/更改 GUI 缩放后仍异常时，用默认 `320×100` 与默认字体测试是否是资源包字体或 GUI 缩放引起。

## 4. 立绘、背景与对话框底图

### 立绘不显示

1. 把 PNG 放进 `<游戏目录>/RCDialog/portraits/`，JSON 里写相对该目录的路径（例如 `leaf.png` 或 `chars/hero.png`）。**不要**写 `RCDialog/portraits/leaf.png` 或 `textures/portraits/leaf.png`，否则会重复拼前缀。
2. 确认是合法 PNG、文件未损坏且服务器/客户端可读。开发环境中游戏目录是 `run/`，正式启动器开启版本隔离时是版本自己的目录。
3. 多玩家时，每个客户端都需要自己的 `RCDialog/portraits/` 文件；它们不会被服务端自动下发。找不到本地文件时才回退到资源包命名空间 `ringclouddialog:textures/portraits/<相对路径>`。
4. `visible` 默认 `true`；`position` 只接受 `LEFT` / `CENTER` / `RIGHT`；`size` 在 `[0,5]` 内，设为 `0` 会看不见。
5. 检查 `animationType` / `animation_type` 拼写与枚举大小写；`FADE_IN` 动画需要 `ringclouddialog.portrait.enablePortraitAnimations=true`。

### 背景图或底图不显示

- 条目全屏背景：文件放 `RCDialog/backgrounds/`，`background_image.path` 写相对路径，如 `"background.png"` 或 `"chapter1/cg.png"`；本地缺失时回退 `ringclouddialog:textures/backgrounds/<相对路径>`。
- 对话框底图是固定资源：本地 `RCDialog/dialog_background/background.png`，回退资源包 `assets/ringclouddialog/textures/dialog_background/background.png`。它不是 `background_image` 字段，也不是任意路径。
- 配置里的 `dialogBackgroundColor` / `dialogBackgroundOpacity` **只是底图渲染异常时的纯色回退**，不会在普通“文件缺失”时自动替代底图。
- `render_option` 接受 `FILL` / `FIT` / `STRETCH` / `TILE` / `CENTER`（大小写敏感）；本地文件缺失/损坏的警告看日志。
- 图片路径不要以 `/` 开头，也不要用 `..` 跳出 `RCDialog` 根目录（安全路径校验会拒绝）。

更详细的目录、格式与回退规则见[资源与音频](Audio-and-Assets.md)与[外观与动画](Appearance-and-Animation.md)。

### 自定义选项按钮纹理变成紫黑块

- 该功能默认关闭。若开启 `ringclouddialog.system.useCustomButtonTexture=true`，请由启用的资源包提供 1.21.1 的 GUI sprite：`widget/button`、`widget/button_highlighted`、`widget/button_disabled`（命名空间为 `ringclouddialog`；也可同时提供 `widget/button_disabled.png.mcmeta`）。
- 缺少相应精灵时把开关恢复为 `false`，即使用原版按钮外观。

## 5. 音频

### 对话没有声音，或控制台提示 `hello.ogg` 不存在

- 本地音频放 `<游戏目录>/RCDialog/audio/`，JSON `audio` 写 `"hello"` 或 `"hello.ogg"`。只支持 **OGG Vorbis**，不要只改后缀把 MP3/WAV 冒充 OGG。
- 仓库 `sounds.json` 仅定义了示例事件 `hello`，但**没有附带 OGG 文件**，因此出现 `No local audio file found ...` / `Sound event ... not found` 之类的警告是预期情况。
- 想让 `audio: "hello"` 生效，二选一：
  1. 把有播放授权的 `hello.ogg` 放到 `<游戏目录>/RCDialog/audio/hello.ogg`；
  2. 安装提供 `assets/ringclouddialog/sounds.json` 与对应声音文件的资源包。
- 多玩家时，本地音频文件由各客户端自己的游戏目录提供，服务端不需要放音频；资源包方式则要确保每个客户端都启用资源包。
- 检查客户端“主音量”（MASTER）不为 0 或静音；本地播放使用流式解码，仍需短暂加载。

### 音频与历史试听重叠或无法重播

- 同一时间只播放一个对话音频：进入下一条、关闭界面、快进会停止当前音频；打开历史会停止主对话音频。
- 历史试听只出现在带 `audio` 的条目上，点击历史行右侧的播放按钮；再次点击同一按钮或关闭历史会停止。
- 文件缺失或事件不存在时不会崩溃，只是静音。

## 6. `visibility_command`、命令与玩家专属副本

### 条目或选项被意外隐藏

- `visibility_command` 不是“输出文字”的条件。它在服务端执行，以被过滤的玩家为命令源、权限等级为该玩家的 OP 权限、并**抑制命令输出**；只有命令返回结果**恰好为 1** 才保留，返回 0、失败或其他值都会隐藏。
- 命令字符串开头不要写 `/`。不同条目的条件都会按顺序执行，注意条件命令自身的副作用（它们不只是只读判断）。
- 在服务端用相同的命令源测试条件；数据包未加载/目标未找到时返回 0，条目就会被过滤。命令语法错误会记录日志并隐藏对应条目/选项。
- 若所有选项都被过滤，条目会被视为无可用选项；检查条件是否过严。

### 动态打开对话时条件没执行，或登录/重载时执行了条件

`visibility_command` 只在**服务端为玩家生成开场专属副本**时执行：`/dialog show "id"`、`/dialog <实体> show <玩家> "id"`、旧式 `RequestDialogPacket`，或 KubeJS 对话打开流程。它不是每次客户端渲染、每次点击选项或每次读取历史时重新执行。

玩家登录时同步的是完整对话缓存，`/dialog reload` 也会把重载后的 JSON 同步给在线玩家；这些同步不会为每个人单独执行 `visibility_command`。因此不应在 `visibility_command` 中放置“每生成一次就应当执行的奖励”等副作用。

### 可见性条件能否保护秘密？

**不能。** 登录/重载同步会把完整对话 JSON 发给客户端用于缓存和列出对话；服务端只在生成开场专属副本时过滤，过滤结果决定界面显示和后续流程。修改过客户端的玩家仍可能读取完整定义。请不要在对话、条件、变量或命令中放入真正的秘密、令牌等敏感数据；这里没有加密或权限保密。

### 条目命令/选项命令没有执行，或执行者不对

- JSON 的 `command` / `commands` 字符串**不要写前导 `/`**（写了通常无法解析）。`command` 可以是一个字符串或字符串数组；同时存在时以 `commands` 为准。
- 条目命令在玩家通过空格/点击/Ctrl 推进时执行；选项命令在点击该选项时执行；`visibility_command` 只是预检，不应当作按钮命令。
- 普通 `/dialog show` 下命令执行者是玩家本人，位置在玩家那里，权限等级 2，输出被抑制；需要更高权限的命令可能失败。
- 用 `/dialog <实体> show <玩家> "id"` 打开时，条目与选项命令优先以该实体为命令执行者（使用该实体的位置、世界、朝向与名称，权限仍为等级 2）。若实体已死亡、已离开对应服务端世界或找不到，则回退为玩家执行。目标选择器会以该实体为基准，例如 `@e[type=...]`、`~ ~ ~` 不再以玩家为中心。
- 对实体说话者使用命令时，玩家名占位 `@i` 仍替换为**接收对话的玩家名**，但命令执行者 `@s` 是该实体；需要玩家时显式写玩家名或目标选择器。
- 命令反馈被抑制不代表命令没有执行。用 `say`、计分板或放置方块等可见副作用验证；查看服务端日志与命令执行者权限。

具体时机见[流程、条件与命令执行](Flow-and-Conditions.md)与[命令参考](Commands.md)。

## 7. 配置与多人同步

### 改完配置需要重启吗？多人以谁的配置为准？

- 配置文件是 `<游戏目录>/config/ringclouddialog-common.toml`，为 NeoForge `COMMON` 配置；首次启动生成。键名有 `ringclouddialog.` 前缀，例如 `ringclouddialog.ui.dialogBoxWidth`。
- 这是本模组自己的 COMMON 配置，不要期待它会像原版服务端规则那样自动下发给客户端。
- 服务端在生成玩家专属副本时读取服务端的 `ringclouddialog.system.allowSkipDialog` 来强制设置副本条目。客户端也读取本地的同名键决定是否响应 Ctrl。两者语义不同，见[配置参考](Configuration.md)。
- 服务端多人玩法中，把服务端的 `allowSkipDialog` 视为防跳过开关；玩家可修改本地配置，因此不能把它当作反作弊保证。不要通过隐藏 UI 元素保护秘密。

### 客户端看到的对话与服务器不一致

- 修改数据包后先 `/dialog reload`；修改 KubeJS 脚本后 `/reload` 或重启。已在客户端打开的历史界面不会自动重绘为新的 JSON，关闭并重开对话。
- 登录时同步完整缓存，重载时更新；若网络中断导致未同步，重连服务器。
- 多人要确保各客户端与服务器使用同一模组版本。对话逻辑/命令在服务端，立绘/背景/音频文件由各客户端本地读取。

完整配置键、默认值与作用域见[配置参考](Configuration.md)。

## 8. 构建、资源目录与已知边界

### 开发环境资源改了没效果

- 开发客户端游戏目录是仓库的 `run/`：例如 `run/RCDialog/portraits/`、`run/kubejs/server_scripts/`、`run/config/ringclouddialog-common.toml`。
- 改 Java 代码/资源包需要重新构建并重启；改数据包 JSON 可 `/dialog reload`；改 KubeJS 服务端脚本用 `/reload`；改本地 PNG/OGG 文件后重新打开对话或界面触发重新加载。
- 运行 `runServer` / `runClient` 需要相应依赖。仓库已把 KubeJS 与 Rhino 声明为 `compileOnly`，只影响编译，不会打进 RingCloudDialog 的 jar。

### 构建时卡在 `Calculating task graph` 或依赖下载失败

- 仓库的仓库清单包含主机的镜像配置；离线构建前确认本机 Gradle 缓存包含所需依赖。
- 仅编译/运行 JSON 对话不需要 KubeJS 运行时，但 `build.gradle` 仍会解析其 `compileOnly` 依赖。
- 当前开发基线：Minecraft 1.21.1、NeoForge `21.1.268`、ModDevGradle `2.0.150`、Gradle 8.14.3、JDK 21。

### 哪些上游内容没有移植？

- 上游 1.20.1 的开发期数据生成器（`DataGenerators`、`DialogGenerator` 等）没有移植，不是运行时功能；对话 JSON 可直接编写或放入数据包。
- Forge 专用 API 没有直接搬入，而是在 NeoForge 1.21.1 / 1.21.1 资源与网络 API 上重新实现。
- 原 1.21.1 基线的基础外观与资源仍保留；具体移植项见 [README 功能一览](../../README.md#功能一览) 与 [Git 仓库说明](../../README.md)。

---

[← 配置参考](Configuration.md) · [Wiki 首页](Home.md)
