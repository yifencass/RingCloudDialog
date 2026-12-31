# KubeJS 脚本对话

[← Wiki 首页](Home.md) · [数据包 JSON](Dialog-JSON.md) · [排错手册](FAQ-and-Troubleshooting.md)

本指南说明如何通过 KubeJS **服务端脚本**中的 `DialogEvents.registry` 事件创建 RingCloudDialog（RCD）对话。内容对应当前仓库中的 `DialogEvents`（RingCloudDialog `1.1.0-1.21.1`，KubeJS `2101.7.2`）。

> **1.1.0 新语法（推荐）**：`event.create(对话ID, 起始条目ID, { entries: { ... } })` 已可用，用更直观的嵌套对象描述整个对话。完整字段表、简写与示例见 **[KubeJS 声明式语法（1.1.0）](KubeJS-Declarative-Syntax.md)**。**本页第 2 节起记录的 1.0.0 链式 Builder 仍完整兼容**，可以继续使用，也可以和新语法混用。

> 第一次写脚本？建议先跟着 [KubeJS 新手教程](KubeJS-Beginner-Tutorial.md) 一步一步做，再回来查本页的完整参数。只想先跑起来？可直接查看 [README 的快速示例](../../README.md#kubejs-脚本对话可选)、1.1.0 声明式 [完整示例脚本](../../examples/kubejs/server_scripts/ringclouddialog_dialogs.js) 或 1.0.0 Builder [兼容示例脚本](../../examples/kubejs/server_scripts/ringclouddialog_legacy_builder.js)，把脚本放进 `kubejs/server_scripts/` 后执行 `/reload`。

## 1. 运行环境与脚本位置

- **KubeJS 是可选前置。** RCD 只在编译时引用 KubeJS/Rhino；不安装 KubeJS 时，普通 JSON 对话仍然可用。要运行 `DialogEvents` 脚本，服务器需要安装 KubeJS。
- `DialogEvents` **只注册在服务端脚本作用域**，不能用于启动脚本（`startup_scripts`）或客户端脚本（`client_scripts`）。
- 脚本使用 KubeJS 的 Rhino JavaScript 语法，直接使用全局对象 `DialogEvents` 与 `Text`，不需要 `import` 或 `require`。

把 `.js` 文件放入游戏目录下的服务端脚本文件夹：

```text
<游戏目录>/
└─ kubejs/
   └─ server_scripts/
      └─ ringclouddialog_legacy_builder.js
```

开发环境中的游戏目录是 `run/`，因此路径为 `run/kubejs/server_scripts/`。修改脚本后执行 `/reload` 重新运行服务端脚本；如果对话出现在 `/dialog list` 中，就可以用 `/dialog show <对话ID>` 打开。

## 2. 最小示例

```js
DialogEvents.registry(event => {
  const dialog = event.create('kjs_minimal')
    .title('最小对话');

  dialog.addEntry('hello')
    .speaker('RCD')
    .text('你好，@i。');

  dialog.addEntry('bye')
    .text('再见。')
    .endDialog();
});
```

重新加载脚本后，执行 `/dialog show kjs_minimal`。这段对话按添加顺序显示：`hello` → `bye` → 结束。

注意先把 `event.create(...)` 的返回值保存到 `dialog` 变量。`dialog.addEntry('hello')` 返回的是**条目 Builder**，条目 Builder 上没有 `addEntry` 方法，所以添加第二个条目时要再次调用 `dialog.addEntry('bye')`。

## 3. 完整示例

下面的脚本同时使用了标题、起始条目、ESC 关闭、富文本、立绘、背景、音频、展示物品、命令、显式跳转、选项和终止条目：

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

流程如下：

1. `hello` 是起始条目；推进后执行 `say rcd_welcome_read`，因为 `.next('choice')` 明确指定下一条是 `choice`。
2. `choice` 带有两个选项，玩家必须点选其中一个。选择“当然”时执行 `say rcd_option_chosen` 并跳到 `accepted`；选择“下次吧”直接跳到 `declined`。
3. `accepted` 与 `declined` 都调用了 `.endDialog()`，所以推进后立即结束。尤其是先添加的 `accepted`：如果不写 `.endDialog()` 也没有显式 `next`，它会按添加顺序落入下一条 `declined`。

## 4. Builder 结构与返回值

```text
DialogEvents.registry(event => { ... })
└─ event.create(dialogId)                 → DialogSequenceBuilder（对话 Builder）
   ├─ .title / .description / .start / .allowClose
   └─ .addEntry(entryId)                  → DialogEntryBuilder（条目 Builder）
      ├─ .text / .speaker / .next / .endDialog / ...
      └─ .option(text, targetId)          → DialogOptionBuilder（选项 Builder）
         └─ .command / .commands / .visibilityCommand
```

- **对话 Builder** 用来设置整段对话，并通过 `.addEntry(id)` 添加条目。
- **条目 Builder** 上的设置方法都返回条目 Builder，可以连续链式调用；唯独 `.option(...)` 返回**选项 Builder**。
- **选项 Builder** 只能继续设置该选项的命令和可见性。它没有 `.option()` 或 `.addEntry()`。要给同一条目添加第二个选项，或者添加下一条目，请对之前保存的条目变量 / 对话变量调用。
- `dialogId` 是脚本对话的全局 ID，同一事件中不能重复；它和 `/dialog show <id>`、数据包 JSON 的 `id` 使用同一命名空间。`entryId` 只在所属对话内要求唯一。ID 不能为空白字符串。
- `start`、`next` 和选项的 `targetId` 都必须在同一段对话中存在对应条目。

## 5. 对话 Builder（`DialogSequenceBuilder`）

| 方法 | 省略时 | 说明 |
| --- | --- | --- |
| `.title(String title)` | 未设置 | 对话标题，用于 `/dialog list` 等位置显示 |
| `.description(String description)` | 未设置 | 对话描述文本 |
| `.start(String entryId)` | 第一个添加的条目 | 指定起始条目；引用的条目必须存在 |
| `.allowClose()` / `.allowClose(boolean allow)` | `false` | 是否允许玩家按 ESC 请求关闭对话 |
| `.addEntry(String entryId)` | — | 添加一个条目，返回条目 Builder；ID 在同一对话内不可重复 |

`allowClose` 的行为：

- 为 `false`（默认）时，ESC 不会关闭对话。
- 为 `true` 时，ESC 会打开确认框。玩家确认后，服务器会先执行**当前条目以及沿 `next` 链可达的剩余条目**的命令，再关闭对话；未设置 `next` 时沿添加顺序前进，不遍历选项分支。取消确认会返回当前对话。

## 6. 条目 Builder（`DialogEntryBuilder`）

### 6.1 文本、说话者与流程

| 方法 | 省略时 | 说明 |
| --- | --- | --- |
| `.text(Object value)` | 空白文本 | 设置对话正文 |
| `.speaker(Object value)` | 不显示说话者名 | 设置说话者显示名 |
| `.next(String entryId)` | 按添加顺序的下一条 | 显式指定下一条；目标必须存在于同一对话中。`.next(null)` 可恢复默认顺序 |
| `.option(Object text, String targetId)` | 无选项 | 添加一个选项并返回选项 Builder；`targetId` 必须存在于同一对话中 |
| `.endDialog()` / `.endDialog(boolean end)` | `false` | 推进离开此条目后直接结束整段对话，优先级高于 `next` |
| `.allowSkip()` / `.allowSkip(boolean allow)` | `true` | 是否允许按住 Ctrl 跳过此条目；仍受全局配置限制 |

文本值的写法见[第 7 节](#7-文本组件与-i-占位符)。关于选项、推进与命令的执行时机见[第 8 节](#8-执行时机与流程规则)。

### 6.2 命令与可见性条件

| 方法 | 省略时 | 说明 |
| --- | --- | --- |
| `.command(String command)` | 不执行命令 | 为普通条目追加一条“推进完成”时执行的命令 |
| `.commands(String... commands)` | 不执行命令 | 一次追加多条命令，效果等同于连续调用 `.command(...)` |
| `.visibilityCommand(String command)` | 始终可见 | 条目可见性条件；命令返回值**必须恰好为 `1`** 才可见 |

命令字符串**不要写开头的 `/`**，例如写 `say hello` 而不是 `/say hello`。`.command(...)` 可以在同一条目上多次调用，命令按添加顺序执行；带选项的条目在点选选项时只执行**被选中的选项命令**，分支命令应写在选项上（见 6.3）。

### 6.3 选项 Builder（`DialogOptionBuilder`）

由 `entry.option(text, targetId)` 返回，只负责这一个选项：

| 方法 | 省略时 | 说明 |
| --- | --- | --- |
| `.command(String command)` | 不执行命令 | 追加一条“玩家选择此选项时”执行的命令，可多次调用 |
| `.commands(String... commands)` | 不执行命令 | 一次追加多条选项命令 |
| `.visibilityCommand(String command)` | 始终可见 | 选项可见性条件；命令返回值**必须恰好为 `1`** 才显示该选项 |

这些方法都返回当前选项 Builder，所以可以写成 `.visibilityCommand('...').command('say chosen')`。要添加下一个选项，请再次调用条目变量：

```js
const ask = dialog.addEntry('ask')
  .text('要领取奖励吗？');

ask.option('领取', 'reward')
  .visibilityCommand('execute if entity @s[tag=rcd_vip]')
  .command('say vip_reward');
ask.option('算了', 'cancel');
```

这里 `execute if entity @s[tag=rcd_vip]` 以当前玩家为执行者；只有带有 `rcd_vip` 标签的玩家会看到“领取”选项。不要把 `@s` 误认为说话实体：可见性条件始终在服务端准备玩家专属副本时检查。

**可见性条件的注意点：**

- 命令由服务端以该玩家为命令源执行，并关闭了命令输出；没有权限执行、语法错误或返回值不是 `1` 时，该条目/选项对该玩家隐藏（语法错误等会写入日志）。
- 条目级的 `.visibilityCommand(...)` 会把整个条目从该玩家收到的对话中移除，它**不是“隐藏但自动跳到下一条”**。如果其他条目的 `next` 或选项仍指向被隐藏的条目，这个链接就会断开。需要按玩家展示不同选项时，优先把条件写在选项上；隐藏整条分支时，请保证指向它的选项也使用相同条件。
- 选项级条件只隐藏选项，不会改动对话流程中的其他条目。

### 6.4 立绘、背景、音频与展示物品

| 方法 | 省略时 | 说明 |
| --- | --- | --- |
| `.audio(String audioPath)` | 无音频 | 进入该条目时播放的音频；路径或回退音效名的规则见 6.6 |
| `.portrait(...)` | 无立绘 | 追加一张立绘，可多次调用显示多张 |
| `.background(...)` | 该条目无全屏背景图（不会继承上一条目） | 设置该条目的背景图；同一条目重复调用时**最后一次生效** |
| `.displayItem(...)` | 不显示物品 | 在对话区域上方追加展示物品，可多次调用 |

**立绘**有 5 个重载，参数从左到右都可以省略：

```js
.portrait(path)                                              // RIGHT, 1.0, NONE, 1.0
.portrait(path, position)                                    // brightness=1.0, animation=NONE, size=1.0
.portrait(path, position, brightness)                        // animation=NONE, size=1.0
.portrait(path, position, brightness, animationType)         // size=1.0
.portrait(path, position, brightness, animationType, size)   // 完整参数
```

- `brightness` 是有限数值，默认 `1.0`，通常取 `0.0`–`1.0`。
- `size` 默认 `1.0`，模型会把尺寸限制在 `0.0`–`5.0`；示例中的浮点数写作 `1.0`、`1.25`。
- 重复调用 `.portrait(...)` 会追加立绘，而不是替换之前添加的立绘。

**背景图**有 3 个重载：

```js
.background(path)                                             // FILL, NONE
.background(path, renderOption)                               // animation=NONE
.background(path, renderOption, animationType)                // 完整参数
```

**展示物品**有 3 个重载：

```js
.displayItem(itemId)                       // count=1
.displayItem(itemId, count)                // count 必须大于 0
.displayItem(itemId, count, nbt)           // nbt 是 SNBT 字符串
```

`itemId` 使用物品注册名，例如 `minecraft:diamond`。`nbt` 字符串会作为 `minecraft:custom_data` 写入展示物品；不需要额外数据时省略即可。例如：

```js
.displayItem('minecraft:diamond_sword', 1, '{rarity:"legendary"}')
```

#### 枚举取值

| 类别 | 可用值 | 默认值 | 含义 |
| --- | --- | --- | --- |
| 立绘位置 `position` | `LEFT`、`CENTER`、`RIGHT` | `RIGHT` | 左、中、右 |
| 立绘动画 `animationType` | `NONE`、`FADE_IN`、`SLIDE_IN_FROM_BOTTOM`、`BOUNCE` | `NONE` | 无动画、淡入、自底部滑入、弹跳；动画还受客户端立绘动画开关影响 |
| 背景渲染 `renderOption` | `FILL`、`FIT`、`STRETCH`、`TILE`、`CENTER` | `FILL` | 等比裁剪铺满、等比完整显示、拉伸填满、重复平铺、原始尺寸居中 |
| 背景动画 `animationType` | `NONE`、`FADE_IN` | `NONE` | 无动画、约 0.5 秒淡入 |

枚举字符串**不区分大小写**，并且会先把连字符 `-` 和空格当作下划线处理。因此 `slide-in-from-bottom`、`slide in from bottom`、`SLIDE_IN_FROM_BOTTOM` 等价，`fade-in` 等价于 `FADE_IN`。不在列表中的值会在脚本执行时抛出错误。

### 6.5 本地图片与音频路径

图片和音频优先从游戏目录下的 `RCDialog` 文件夹读取：

```text
<游戏目录>/RCDialog/
├─ portraits/<path>                     立绘 PNG
├─ backgrounds/<path>                   背景 / CG PNG
├─ dialog_background/background.png     对话框底图（固定文件名）
└─ audio/<audioPath>                    对话音频 OGG Vorbis
```

- `.portrait('chapter1/leaf.png', ...)`：相对于 `RCDialog/portraits/`，支持下级子目录。
- `.background('chapter1/cg_01.png', ...)`：相对于 `RCDialog/backgrounds/`，支持下级子目录。
- `.audio('hello.ogg')` 或 `.audio('hello')`：本地 `.ogg` 省略扩展名时会自动补上；也支持 `chapter1/hello.ogg` 这样的相对路径。
- 本地图片仅支持 PNG，本地音频仅支持 OGG Vorbis。`..` 等跳出固定文件夹的路径会被拒绝并写入日志。
- 本地文件不存在时，立绘/背景/音频会回退到原有资源包或内置资源（音频对应 `ringclouddialog:<name>` 音效事件）。仓库没有内置示例音频，因此 `.audio('hello')` 在没有提供 `RCDialog/audio/hello.ogg` 或资源包音效时只会在日志提示找不到声音，不会阻断对话。
- 修改图片或音频文件后，下一次打开对应条目时生效。

## 7. 文本组件与 `@i` 占位符

`.text(...)`、`.speaker(...)` 和选项的 `text` 参数都可接受：

1. **普通字符串**：按字面文本显示，可包含 `@i` 占位符。
2. **`Text.*` 文本组件**：来自 KubeJS 的 `Text` API，可携带颜色和样式，例如 `Text.gold('RCD')`、`Text.aqua('当然')`。

```js
const greet = dialog.addEntry('greet')
  .speaker(Text.gold('RCD'))
  .text(Text.aqua('欢迎回来，@i！'));

greet.option(Text.aqua('继续'), 'next_entry');
```

`@i` 是玩家名占位符，在上述三处文本中都会替换为当前玩家的游戏名。它不是通用变量语法，也不要在字符串外额外拼接玩家名。

> 脚本中请统一使用普通字符串或 `Text.*` 组件。`DialogEntryBuilder` 的 Java 签名还接受 Gson `JsonElement`，但 JavaScript 对象字面量（例如 `.text({ text: 'hi' })`）不会自动转换为 `JsonElement`，不要将其当作聊天 JSON 使用。

## 8. 执行时机与流程规则

### 8.1 条目推进

- 未调用 `.start(...)` 时从第一个 `addEntry` 添加的条目开始。
- 普通条目没有选项时，玩家用空格 / 点击 / 自动播放 / 按住 Ctrl 跳过完成文本后推进。
- 推进时先执行该条目的 `.command(...)` 命令，再决定下一站：
  - 设置了 `.next(id)`：跳到 `id`；
  - 否则跳到按 `addEntry` 顺序的下一条；
  - 已经是最后一条：结束对话。
- 设置了 `.endDialog()`（或 `.endDialog(true)`）时，即使同时设置了 `.next(...)`，推进后也会直接结束整段对话；`endDialog` 为 `false` 时不生效。
- 带选项的条目会等待玩家点选，不能用空格或自动播放直接跨过。点选选项时执行**该选项**的命令，然后跳转到它的 `targetId`。分支结束条目最好显式写 `.endDialog()` 或 `.next(...)`，避免落到按添加顺序排列的其他分支。

### 8.2 命令由谁执行

- `.command(...)` / 选项 `.command(...)`：普通条目推进时执行条目命令；选择选项时执行该选项命令。命令没有前导 `/`。
- 使用 `/dialog show <id>`（或默认以玩家身份打开的对话）时，命令由玩家执行。
- 使用 `/dialog <实体> show <玩家> <id>` 打开时，命令由该实体执行；若实体之后死亡或失效，则退回由玩家执行。例如：

  ```mcfunction
  /dialog @e[type=minecraft:villager,limit=1,sort=nearest] show @p kjs_welcome
  ```

- `visibilityCommand` 命令在服务端为玩家生成开场专属副本时按该玩家预检执行（例如打开脚本对话时），不会作为玩家点击选项的副作用执行。它不是保密边界：不要把秘密写进可见性条件或对话正文。

### 8.3 `allowSkip` 与 ESC

- `.allowSkip(false)` 禁止按住 Ctrl 跳过该条目；`.allowSkip()` 等同于 `.allowSkip(true)`，也是默认行为。
- 若服务器的全局 RCD 配置关闭了跳过功能，服务端会把全部条目的 `allowSkip` 强制视为 `false`，无论脚本里怎么写。
- `.allowClose()` 允许 ESC 请求关闭，但是否确认由玩家决定；`allowClose` 默认 `false` 时按 ESC 不会退出对话。

## 9. 重载、覆盖与同步

| 操作 | 结果 |
| --- | --- |
| 服务器启动 / 世界载入 | KubeJS 载入 `server_scripts` 后触发 `DialogEvents.registry`，脚本对话注册进服务端表 |
| `/reload` | 重新运行 KubeJS 服务端脚本并重新触发 `DialogEvents.registry`；本次未再注册的旧脚本对话会被移除，新表同步给在线玩家 |
| `/dialog reload` | 只重新读取数据包对话 JSON 并同步，保留当前脚本注册的对话表 |
| 玩家登录 / 请求对话 | 登录时服务端把当前对话缓存表同步给该客户端；真正打开某段对话时，服务端再生成并发送经过 `visibilityCommand` 与跳过策略过滤的玩家专属副本 |

数据包与脚本对话的关系：

- 两者使用同一个 ID 空间。脚本注册的 ID 与数据包 JSON 的 `id` 相同时，**脚本版本覆盖数据包版本**。
- 下一次脚本重载时，如果脚本不再注册这个 ID，数据包里的同名对话会重新生效。
- 所有 `DialogEvents` 注册都只在服务端进行；生成的对话使用与 JSON 相同的模型、玩家可见性过滤、同步协议和客户端界面。脚本对话同样会随登录缓存同步发送完整定义，因此仍需把可见性条件当作界面/流程逻辑，而非保密手段。
- 查看服务端日志中的 `Registered <数量> KubeJS dialog(s) from DialogEvents.` 可以确认本轮脚本注册成功。随后可用 `/dialog list` 查看实际可用的 ID。

## 10. 常见错误与排错

### 10.1 脚本阶段错误

这类错误发生在 `DialogEvents.registry` 回调执行期间，由 KubeJS 服务端日志报告，通常会导致本次注册失败：

| 现象或日志关键词 | 原因与修正 |
| --- | --- |
| `DialogEvents is not defined` | 脚本放错位置。移到 `kubejs/server_scripts/`，不要放进启动脚本或客户端脚本 |
| `Cannot find function addEntry in object ...DialogEntryBuilder` | 在条目 Builder 上继续调用 `addEntry`。请对 `event.create(...)` 返回的 `dialog` 变量调用 |
| `Cannot find function option in object ...DialogOptionBuilder` | 在选项 Builder 上继续调用 `option`。请对保存的条目 Builder 变量再次调用 `.option(...)` |
| `already registered in this DialogEvents.registry event` | 同一轮事件里两次 `event.create` 使用了同一个对话 ID |
| `already contains an entry with ID` | 同一段对话里两个 `addEntry` 使用了同一个条目 ID |
| `Unknown ... '...'. Expected one of [...]` | 枚举字符串拼写无效。改用 6.4 节表格中的枚举值 |
| `cannot be blank` / `cannot be null` | 某个必需字符串为空、文本为 `null`，或提供了不支持的对象类型 |
| `Display item count must be greater than zero` | `.displayItem(itemId, count)` 的 `count` 小于等于 0 |

### 10.2 构建阶段被跳过的对话

这类问题在脚本执行完成、Builder 生成最终对话时检查。日志会包含 `Failed to build KubeJS dialog '<id>': ...`，该 ID 被跳过；同一脚本中其他合法对话仍会正常注册：

| 日志片段 | 修正 |
| --- | --- |
| `must contain at least one entry` | 对话至少需要一个 `.addEntry(...)` |
| `start entry '...' does not exist` | `.start('...')` 写错，或对应条目没有添加 |
| `points to unknown next entry '...'` | 某条 `.next('...')` 指向不存在的条目 ID |
| `points to unknown target entry '...'` | 某个 `.option(text, targetId)` 的 `targetId` 指向不存在的条目 ID |

### 10.3 运行时的常见疑问

- **脚本对话不在 `/dialog list` 中？** 确认 KubeJS 已安装、脚本位于 `server_scripts`，并检查 `/reload` 后的 KubeJS/RCD 日志摘要有无上述错误；再确认没有被同名数据包对话覆盖成预期之外的内容。
- **修改脚本后没有变化？** `/reload` 才会重跑脚本；`/dialog reload` 不重跑脚本。
- **点击选项提示目标不存在？** 目标条目可能被该玩家的条目级 `visibilityCommand` 过滤掉了，或条件命令返回值不是 `1`。推荐把条件写到选项本身。
- **对话突然提前结束或进入错误的条目？** 检查没有选项的条目是否遗漏了 `.next(...)` / `.endDialog()`：默认会跳到添加顺序的下一条；被过滤掉的 `next` 目标也会使链条提前结束。
- **按 ESC 没反应？** 默认 `allowClose = false`；在对话 Builder 上调用 `.allowClose()` 允许请求关闭。
- **图片或音频不显示/不播放？** 检查文件是否放在 `<游戏目录>/RCDialog/portraits/`、`backgrounds/`、`audio/`，且图片为 PNG、音频为 OGG Vorbis。路径错误通常只有客户端日志警告，不影响对话文本继续运行。

---

相关文件：

- [Wiki 首页](Home.md) · [快速开始](Getting-Started.md) · [数据包 JSON 参考](Dialog-JSON.md) · [对话流程与条件](Flow-and-Conditions.md) · [排错手册](FAQ-and-Troubleshooting.md)
- [README](../../README.md)：安装、资源目录与其他命令说明。
- [1.1.0 声明式语法](KubeJS-Declarative-Syntax.md)。
- [1.1.0 声明式示例脚本](../../examples/kubejs/server_scripts/ringclouddialog_dialogs.js) · [1.0.0 Builder 兼容示例脚本](../../examples/kubejs/server_scripts/ringclouddialog_legacy_builder.js)。
- Builder 实现：[DialogEvents.java](../../src/main/java/top/ringcloud/dialog/integration/kubejs/DialogEvents.java)、[DialogSequenceBuilder.java](../../src/main/java/top/ringcloud/dialog/integration/kubejs/DialogSequenceBuilder.java)、[DialogEntryBuilder.java](../../src/main/java/top/ringcloud/dialog/integration/kubejs/DialogEntryBuilder.java)、[DialogOptionBuilder.java](../../src/main/java/top/ringcloud/dialog/integration/kubejs/DialogOptionBuilder.java)。
