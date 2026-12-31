# KubeJS 声明式语法（1.1.0）

[← Wiki 首页](Home.md) · [KubeJS 脚本对话总览](KubeJS-Scripting.md) · [KubeJS 新手教程](KubeJS-Beginner-Tutorial.md) · [排错手册](FAQ-and-Troubleshooting.md)

从 RingCloudDialog（RCD）**1.1.0** 开始，`DialogEvents.registry` 增加了一种更接近剧本的写法：把一个对话的标题、起始条目和全部条目放进一个对象，交给 `event.create` 一次完成。字段名采用 JavaScript 习惯的 camelCase，短字段能省略的都不必写。

**1.0.0 的链式 Builder 仍然完整可用。** 两种写法注册进同一个对话表，可以在同一个 `DialogEvents.registry` 回调里混用，甚至可以对新写法返回的对话 Builder 继续链式补充条目。本文是 1.1.0 新语法的完整参考；旧写法的逐方法说明保留在 [KubeJS 脚本对话](KubeJS-Scripting.md)。

## 1. 最小示例

```js
DialogEvents.registry(event => {
  event.create('rcd_minimal', 'hello', {
    title: '第一段声明式对话',
    allowClose: true,
    entries: {
      hello: {
        speaker: 'RCD',
        text: '你好，@i！'
      },
      bye: {
        text: '再见。',
        endDialog: true
      }
    }
  });
});
```

`event.create(对话 ID, 起始条目 ID, 对话定义)` 的三个参数缺一不可。上面的脚本注册 ID 为 `rcd_minimal` 的对话，从 `hello` 开始；`hello` 没有写 `next`，因此按书写顺序进入下一条 `bye`，最后在 `bye` 结束。用 `/reload` 重载脚本后即可 `/dialog show rcd_minimal`。

## 2. 完整示例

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
        allowSkip: false,
        next: 'ask',
        portrait: {
          path: 'leaf.png', position: 'LEFT', brightness: 0.9,
          animation: 'FADE_IN', size: 1.25
        },
        background: { path: 'background.png', renderOption: 'FILL', animation: 'FADE_IN' },
        audio: 'hello',
        displayItem: ['minecraft:diamond', 2],
        command: ['say rcd_intro_read', 'effect give @s minecraft:glowing 3 0']
      },

      ask: {
        text: '要看看前方的路吗？',
        options: [
          { text: '出发', next: 'accept', command: 'say rcd_accept' },
          {
            text: '先在这里休息',
            next: 'rest',
            visibilityCommand: 'execute if entity @s[tag=rcd_rest] run return 1'
          }
        ]
      },

      accept: { speaker: '向导', text: '那就走吧！', endDialog: true },
      rest: { speaker: '向导', text: '休息好了再出发。', endDialog: true }
    }
  });
});
```

这段示例覆盖了文本、富文本说话者、立绘、背景、音频、展示物品、命令、显式跳转、选项、选项条件与终止条目。只需把图片与音频放进 `RCDialog/`（或用资源包回退），不需要为脚本另外写 JSON。

## 3. 顶层结构

`event.create(dialogId, startEntryId, definition)`

| `definition` 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `title` | string | 未设置 | 对话标题，用于 `/dialog list` 等处显示 |
| `description` | string | 未设置 | 对话描述 |
| `allowClose` | boolean | `false` | 是否允许 ESC 请求关闭对话 |
| `entries` | object | 必填 | 条目表：键是条目 ID，值是该条目的定义对象 |

- 对话 ID 由第一个参数指定，写在 `definition` 里的 `id` 不会被读取。
- 起始条目由第二个参数指定，它必须与 `entries` 里的某个键一致。
- `entries` 至少包含一个条目；对象键的书写顺序就是「没有显式 `next` 时的下一条」。
- 同一条 `DialogEvents.registry` 事件里，同一对话 ID 只能注册一次；同一对话内条目 ID 也不能重复。

## 4. 条目字段

`entries` 的每个值都是一个条目对象。字段名**区分大小写**，使用下表的 camelCase 写法。

| 条目字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `text` | string / `Text.*` | 空文本 | 正文，`@i` 会替换为玩家名 |
| `speaker` | string / `Text.*` | 不显示 | 说话者显示名 |
| `next` | string | 按顺序的下一条 | 显式指定下一幕；必须是已存在的条目 ID |
| `allowSkip` | boolean | `true` | 是否允许 Ctrl 跳过此条；仍受服务器全局配置约束 |
| `endDialog`（别名 `end`） | boolean | `false` | 为 `true` 时，此条推进后直接结束，优先级高于 `next` |
| `audio` | string | 无音频 | 相对 `RCDialog/audio/` 的文件名，或回退的 `ringclouddialog:<name>` 音效名 |
| `visibilityCommand` | string | 始终可见 | 条目可见性条件；以玩家身份执行，结果**恰好为 1** 才保留该条目 |
| `command` / `commands` | string / string[] | 无 | 推进此条时执行的命令；两种键可以同时出现，命令按顺序追加 |
| `portrait` / `portraits` | 见 [第 5.2 节](#52-立绘) | 无立绘 | `portrait` 写一张；`portraits` 写多张的数组 |
| `background`（别名 `backgroundImage`） | 见 [第 5.3 节](#53-背景) | 无全屏背景 | 此条的背景图；不会继承上一条 |
| `displayItem` / `displayItems` | 见 [第 5.4 节](#54-展示物品) | 不显示 | 在对话区域上方展示的物品 |
| `options` / `option` | 见 [第 5.1 节](#51-选项) | 无选项 | 选项数组；也可以用单数形式只写一个 |

流程与旧 Builder 完全一致：有选项的条目会等待玩家点选；普通条目推进时先执行条目命令，再按 `endDialog` → `next` → 下一条的顺序决定去向。没有显式 `next` 的最后一条推进后结束。被 `visibilityCommand` 移除的条目不会被自动跳过，指向它的 `next` 或选项也无法再到达它，因此隐藏分支时请把条件写在选项上，或成组使用相同条件。

字段值的 `null` 与 JavaScript `undefined` 等同于没有设置该项。

## 5. 嵌套对象与简写

### 5.1 选项

`options` 是选项对象数组；只写一个选项时可以用 `option: { ... }`。选项对象没有位置简写，必须包含 `text` 和指向条目的 `next`。

| 字段 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `text` | string / `Text.*` | 必填 | 选项文字，`@i` 会替换为玩家名 |
| `next`（别名 `target`） | string | 必填 | 选中后跳转到的条目 ID |
| `command` / `commands` | string / string[] | 无 | 玩家选中该选项时执行的命令；按顺序追加 |
| `visibilityCommand` | string | 始终可见 | 选项可见性条件；以玩家身份执行，结果**恰好为 1** 才显示 |

选中选项时只执行**被选中那个选项**的命令，不会执行条目本身的命令。命令不带开头的 `/`。

### 5.2 立绘

`portrait` 设置一张立绘，`portraits` 设置多张（数组的每一项都是下面任意一种形式）。条目里写单数即可；要展示多张时建议使用复数数组。

```js
portrait: 'leaf.png'
portrait: { path: 'leaf.png', position: 'LEFT', brightness: 0.9, animation: 'FADE_IN', size: 1.25 }
portrait: ['leaf.png', 'LEFT', 0.9, 'FADE_IN', 1.25]
portraits: ['leaf.png', ['tlipoca.png', 'RIGHT', 1.0, 'BOUNCE', 1.5]]
```

命名对象的字段：

| 字段 | 默认值 | 说明 |
| --- | --- | --- |
| `path`（别名 `file`） | 必填 | 相对 `RCDialog/portraits/` 的 PNG 路径 |
| `position` | `RIGHT` | `LEFT` / `CENTER` / `RIGHT` |
| `brightness` | `1.0` | 亮度，有限数值，通常取 `0.0`–`1.0` |
| `animation`（别名 `animationType`） | `NONE` | `NONE` / `FADE_IN` / `SLIDE_IN_FROM_BOTTOM` / `BOUNCE` |
| `size` | `1.0` | 缩放倍率，模型会限制在 `0.0`–`5.0` |

位置简写完全对应旧 Builder 的五个重载：`[path]`、`[path, position]`、`[path, position, brightness]`、`[path, position, brightness, animation]`、`[path, position, brightness, animation, size]`，从左到右可以省略。

### 5.3 背景

键名是 `background`（也接受旧模型名 `backgroundImage`），值为单个背景定义，支持字符串、命名对象或位置数组：

```js
background: 'background.png'
background: { path: 'background.png', renderOption: 'FIT', animation: 'FADE_IN' }
background: ['background.png', 'FILL', 'FADE_IN']
```

| 字段 | 默认值 | 说明 |
| --- | --- | --- |
| `path`（别名 `file`） | 必填 | 相对 `RCDialog/backgrounds/` 的 PNG 路径 |
| `renderOption`（别名 `render`、`fit`） | `FILL` | `FILL` / `FIT` / `STRETCH` / `TILE` / `CENTER` |
| `animation`（别名 `animationType`） | `NONE` | `NONE` / `FADE_IN`（约 0.5 秒淡入） |

位置简写为 `[path]`、`[path, renderOption]`、`[path, renderOption, animation]`。背景不会从上一个条目继承；想每一条都有背景，就在每条中写。所有条目都不写时使用模组默认对话框底图。

### 5.4 展示物品

`displayItem` 设置一个展示物品，`displayItems` 设置多个（数组的每一项都是下面任意一种形式）：

```js
displayItem: 'minecraft:diamond'
displayItem: { item: 'minecraft:diamond_sword', count: 1, nbt: '{rarity:"legendary"}' }
displayItem: ['minecraft:diamond', 2]
displayItems: ['minecraft:apple', { item: 'minecraft:emerald', count: 3 }, ['minecraft:stone', 16]]
```

| 字段 | 默认值 | 说明 |
| --- | --- | --- |
| `item`（别名 `id`） | 必填 | 物品注册名，例如 `minecraft:diamond` |
| `count` | `1` | 正整数；小于等于 0 会报错 |
| `nbt` | 不设置 | 可选 SNBT 字符串，写入物品的 `minecraft:custom_data` 组件 |

位置简写为 `[item]`、`[item, count]`、`[item, count, nbt]`。注意：单数 `displayItem: ['minecraft:diamond', 2]` 是一个物品的**位置参数**；要展示多个物品请使用复数 `displayItems: [...]`。

## 6. 文本、枚举与命名习惯

- `text`、`speaker`、选项的 `text` 都可写普通字符串或 `Text.*` 组件，例如 `Text.gold('向导')`、`Text.aqua('出发')`；字符串中的 `@i` 会替换为当前玩家名。
- 在声明式脚本里请用字符串或 `Text.*` 组件写文本。**不要**写 `{ text: '你好' }` 这类普通 JavaScript 对象充当聊天 JSON——它不会被当作文本组件；需要样式时用 `Text.*`（底层 Builder 也接受聊天 JSON 元素，但它不等于普通 JS 对象字面量）。
- 枚举名不区分大小写，连字符和空格会先被当作下划线，所以 `fade-in`、`fade_in`、`FADE_IN` 等价。
- `allowClose`、`allowSkip`、`endDialog` 必须是 JavaScript 布尔值 `true` / `false`，不要写字符串 `'true'`。
- `brightness`、`size`、`count` 等必须是数字；`count` 必须是整数。字符串数字不会被自动转换。
- 目录、标题、正文等自然语言文本保持原样，不需要额外处理引号或中文。

## 7. 和 1.0.0 语法混用

`event.create(id, start, definition)` 的返回值仍然是 1.0.0 的 `DialogSequenceBuilder`。已经用对象写完的条目会先加入，之后可以继续链式设置元数据或追加条目：

```js
DialogEvents.registry(event => {
  const dialog = event.create('rcd_mixed', 'opening', {
    entries: {
      opening: { text: '声明式写法也可以和旧写法混用。', next: 'bonus' }
    }
  });

  // 返回值仍是熟悉的 DialogSequenceBuilder
  dialog.title('两种写法，同一套模型').allowClose();
  dialog.addEntry('bonus')
    .speaker(Text.gold('RCD'))
    .text('这一段来自 1.0.0 的链式 Builder。')
    .endDialog();
});
```

旧的写法一行未变：

```js
const old = event.create('rcd_old_syntax').title('1.0.0 旧语法').allowClose();
old.addEntry('hello').speaker('RCD').text('旧语法仍然有效！').next('bye');
old.addEntry('bye').text('再见。').endDialog();
```

规则提醒：

- 两种写法在同一个 `DialogEvents.registry` 回调中创建对话时，对话 ID 仍然共享同一个命名空间，不能重复。
- 新语法内部最终调用同一组 `DialogSequenceBuilder` / `DialogEntryBuilder` / `DialogOptionBuilder`，因此模型、默认值、可见性过滤、同步和界面行为与旧写法完全相同。
- 同一对话里不要混用两种写法添加**同一个**条目 ID；新对象中的条目已经占用了那些 ID。
- `entry.next(null)` 在旧 Builder 中可恢复顺序推进；声明式对象里不写 `next` 即可，写 `null` / `undefined` 也会被当作未设置。

## 8. 校验与排错

新语法会尽早报错，并沿用旧 Builder 的提示：

| 阶段 | 典型问题 | 表现 |
| --- | --- | --- |
| `event.create(...)` 执行时 | `definition` 或 `entries` 不是对象、`entries` 为空、字段类型错误、枚举拼错、位置数组长度不对、选项缺少 `text` / `next`、展示物品数量非正数 | 立即抛出 `IllegalArgumentException`，KubeJS 服务端日志会给出具体字段路径，例如 `Entry 'hello'.allowSkip must be true or false` |
| 构建全部对话时 | `start` / `next` / 选项 `next` 指向不存在的条目 ID、对话没有任何条目 | 日志 `Failed to build KubeJS dialog '<id>': ...`，该对话被跳过，其他合法对话仍会注册 |

遇到 `Failed to build KubeJS dialog` 时，按日志里的条目 ID 检查引用即可。修改脚本后执行 `/reload`（不是 `/dialog reload`），再用 `/dialog list` 确认 ID 已出现。更完整的运行时排错见 [KubeJS 脚本对话：常见错误与排错](KubeJS-Scripting.md#10-常见错误与排错)。

**拼写提示：** 解析器只读取本文列出的字段；未列出的字段名（例如把 `allowClose` 写成 `allow_close`）不会生效。建议先照抄示例再逐项修改。`command` 与 `commands`、`option` 与 `options`、`portrait` 与 `portraits`、`displayItem` 与 `displayItems` 是按功能成对设计的单复数或别名，不是拼写替代。

---

相关阅读：[KubeJS 脚本对话（1.0.0 Builder 完整参考与运行规则）](KubeJS-Scripting.md) · [KubeJS 新手教程](KubeJS-Beginner-Tutorial.md) · [完整示例脚本](../../examples/kubejs/server_scripts/ringclouddialog_dialogs.js) · [数据包 JSON 参考](Dialog-JSON.md)
