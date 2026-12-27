# 数据包 JSON 参考

[← Wiki 首页](Home.md) · [快速开始](Getting-Started.md) · [KubeJS 写法对照](KubeJS-Scripting.md)

这一页是 `data/ringclouddialog/dialogs/*.json` 的语法参考，包括字段类型、默认值、别名与约束。字段的运行时行为（谁在什么时候执行命令、条件如何过滤条目）见[流程、条件与命令执行](Flow-and-Conditions.md)。

## 1. 文件位置与格式

```text
<数据包根目录>/
├─ pack.mcmeta
└─ data/
   └─ ringclouddialog/
      └─ dialogs/
         ├─ test_dialog.json        ← 模组内置示例
         └─ my_story.json
```

- **命名空间必须是 `ringclouddialog`**。原版 VNDialog 的 `data/dialog/dialogs/...` 不会被加载。
- 每个 `.json` 文件包含**一个** `DialogSequence` 对象；文件可以任意命名。用 `/dialog show` 打开的是 `id` 字段，而不是文件名。
- 文件使用标准 JSON：不能写注释、尾随逗号或单引号；编码为 UTF-8。
- 对话 ID 区分大小写；加载到服务端后由 `/dialog reload` 重新读取并同步给所有在线玩家。新建或改动数据包后通常先 `/reload` 让数据包管理器载入，再 `/dialog reload` 让 RCD 读取。
- 与 KubeJS 脚本对话共用同一个 ID 空间；同名时脚本版本覆盖数据包版本。

## 2. 完整示例

下面的 `moonlight.json` 展示了所有主要字段。对话 ID 为 `moonlight`：

```json
{
  "id": "moonlight",
  "title": "月光下的访客",
  "description": "RingCloudDialog JSON 全字段示例",
  "start": "intro",
  "allowClose": true,
  "entries": [
    {
      "id": "intro",
      "speaker": "旅人",
      "text": "晚安，@i。今晚的月色真亮。",
      "portraits": [
        { "path": "tlipoca.png", "position": "LEFT", "brightness": 1.0, "animationType": "FADE_IN", "size": 1.0 }
      ],
      "background_image": {
        "path": "background.png",
        "render_option": "FILL",
        "animation_type": "FADE_IN"
      },
      "audio": "hello",
      "next": "question"
    },
    {
      "id": "question",
      "speaker": [{ "text": "旅人", "color": "gold" }],
      "text": [
        { "text": "要一起看看", "color": "gray" },
        { "text": "那件宝物", "color": "aqua", "bold": true },
        { "text": "吗？", "color": "gray" }
      ],
      "display_items": [
        { "item": "minecraft:diamond_sword", "count": 1, "nbt": "{rarity:\"legendary\"}" }
      ],
      "options": [
        {
          "text": "让我看看",
          "target": "reward",
          "commands": "say 查看宝物"
        },
        {
          "text": "只有贵宾能看",
          "target": "vip_only",
          "command": ["say vip"],
          "visibility_command": "execute if entity @s[tag=rcd_vip]"
        }
      ]
    },
    {
      "id": "reward",
      "speaker": "旅人",
      "text": "它只会在今晚出现。",
      "allowSkip": false,
      "command": "give @s minecraft:diamond 1",
      "endDialog": true
    },
    {
      "id": "vip_only",
      "speaker": "旅人",
      "text": "贵宾好，@i。",
      "endDialog": true
    }
  ]
}
```

使用内置的立绘/背景测试素材即可直接打开；要测试本地资源替换，把同名 PNG/OGG 放进 `RCDialog/` 对应文件夹即可。

## 3. 顶层对象：`DialogSequence`

| 字段 | 类型 | 必需 | 默认值 | 说明 |
| --- | --- | :---: | --- | --- |
| `id` | string | 是 | — | 对话的全局唯一 ID，`/dialog show "id"` 使用它；无 `id` 的文件不会作为可用对话加载 |
| `title` | string | 否 | — | 对话标题，用于 `/dialog list` 等位置；建议填写 |
| `description` | string | 否 | — | 对话描述文本 |
| `start` | string | 否 | `entries[0].id` | 起始条目 ID。数据包加载时不做引用校验；引用不存在会回退到第一个条目，建议保证一致 |
| `allowClose` | boolean | 否 | `false` | 是否允许玩家按 ESC 请求关闭；`true` 时会先弹出确认框 |
| `entries` | `DialogEntry[]` | 是 | — | 至少包含一个条目的数组；顺序决定未显式 `next` 时的默认流向 |

> 提示：**KubeJS 的 Builder 比数据包加载更严格**——脚本构建时会检查 `start`、`next`、选项 `target` 是否存在；JSON 中写错引用不会在加载时报同样清晰的错误，而可能表现为回退第一条、提前结束或点击选项后提示目标不存在。写 JSON 时请自行核对每个引用。

## 4. 条目对象：`DialogEntry`

| 字段 | 类型 | 必需 | 默认值 | 说明 |
| --- | --- | :---: | --- | --- |
| `id` | string | 是 | — | 条目在当前对话内的唯一 ID；`start`、`next`、选项 `target` 用它定位；不要重复或留空 |
| `text` | string / 文本组件 / 组件数组 | 否 | 空文本 | 对话正文；可含 `@i`，写法见[第 7 节](#7-文本组件与-i) |
| `speaker` | string / 文本组件 / 组件数组 | 否 | 不显示说话者 | 说话者显示名；可含 `@i` |
| `next` | string | 否 | 按 `entries` 顺序的下一条 | 推进后显式跳转的条目 ID；若该 ID 不存在，推进后直接结束对话 |
| `endDialog` | boolean | 否 | `false` | 为 `true` 时，推进离开此条目后直接结束整段对话，**优先于 `next`** |
| `allowSkip` | boolean | 否 | `true` | 此条目是否允许按住 Ctrl 快速跳过；仍受全局 `allowSkipDialog` 约束，带选项的条目不可用 Ctrl 跳过 |
| `audio` | string | 否 | — | 进入条目时播放的音频名或相对路径，如 `"hello"`、`"hello.ogg"`、`"chapter1/voice.ogg"`；详见[资源与音频](Audio-And-Assets.md) |
| `command` / `commands` | string / string[] | 否 | 无 | 普通条目推进时执行的命令；两个键名等价，可写单条字符串或字符串数组，不要带前导 `/` |
| `visibility_command` | string | 否 | 始终可见 | 条目可见性条件命令；在服务端生成玩家专属副本时以该玩家为执行者运行，只有结果**恰好为 `1`** 时保留条目 |
| `portraits` | `PortraitInfo[]` | 否 | 无立绘 | 此条目显示的立绘列表，可放多个元素；见[第 5 节](#立绘对象portraitinfo) |
| `options` | `DialogOption[]` | 否 | 无选项 | 此条目显示的选项列表；有可见选项时，推进必须由玩家点选完成，见[第 6 节](#6-选项对象dialogoption) |
| `display_items` | `DisplayItemInfo[]` | 否 | 不展示 | 文本完整显示后显示在对话框上方的物品图标；见[第 8 节](#8-展示物品对象displayiteminfo) |
| `background_image` | `BackgroundImageInfo` | 否 | 无背景图 | 此条目的全屏背景图；见[第 5 节末尾](#背景图对象backgroundimageinfo) |

说明：

- `command`/`commands` 只写**命令正文**，例如 `"say hello"`、`"give @s minecraft:bread 1"`。写进 JSON 的命令由服务端以相应权限执行；执行时机与执行者见[流程、条件与命令执行](Flow-and-Conditions.md)。
- `endDialog` 不是“文本显示完立即退出”，而是“玩家完成此条目的推进动作后结束”。如果条目有选项，点选选项会按选项的 `target` 跳转，不走该条目的顺序推进/`endDialog` 逻辑。
- 带有原始 `options` 但全部被 `visibility_command` 隐藏的条目，在玩家副本中会变成无可见选项的条目，可以按普通条目推进。
- 带前导 `/` 的 JSON 命令通常也能被底层解析器容忍，但这不是规范写法；KubeJS Builder 不接受仅空白的命令。

## 5. 立绘、背景与展示物品

### 立绘对象：`PortraitInfo`

| 字段 | 类型 | 必需 | 默认值 | 说明 |
| --- | --- | :---: | --- | --- |
| `path` | string | 是 | — | 图片相对路径；先找 `RCDialog/portraits/<path>`，本地没有时回退 `assets/ringclouddialog/textures/portraits/<path>` |
| `position` | string | 否 | `RIGHT` | `LEFT` / `CENTER` / `RIGHT` |
| `brightness` | number | 否 | `1.0` | 图片亮度，数值型；通常用 `0.0`–`1.0` 表示从暗到正常 |
| `animationType` | string | 否 | `NONE` | `NONE` / `FADE_IN` / `SLIDE_IN_FROM_BOTTOM` / `BOUNCE` |
| `size` | number | 否 | `1.0` | 缩放倍率，限制在 `0.0`–`5.0`；越界会被夹取，非有限值回退为 `1.0` |

> JSON 的字段名 `animationType` 使用驼峰，`position` 和 `size` 为全小写。JSON 里的枚举值要写枚举名（全大写）；KubeJS Builder 才额外支持不区分大小写及连字符写法。

立绘动画还受客户端配置 `ringclouddialog.portrait.enablePortraitAnimations` 控制（默认开启）。`size` 是 1.20.1 移植功能。

### 背景图对象：`BackgroundImageInfo`

| 字段 | 类型 | 必需 | 默认值 | 说明 |
| --- | --- | :---: | --- | --- |
| `path` | string | 是 | — | 图片相对路径；先找 `RCDialog/backgrounds/<path>`，本地没有时回退 `assets/ringclouddialog/textures/backgrounds/<path>` |
| `render_option` | string | 否 | `FILL` | `FILL` / `FIT` / `STRETCH` / `TILE` / `CENTER`；也接受驼峰别名 `renderOption` |
| `animation_type` | string | 否 | `NONE` | `NONE` / `FADE_IN`；`FADE_IN` 在约 0.5 秒内从透明渐显到不透明；不接受 `animationType` 别名 |

### 渲染方式与动画效果

| `render_option` | 效果 |
| --- | --- |
| `FILL` | 等比缩放铺满全屏，居中裁剪超出部分（cover） |
| `FIT` | 等比缩放，整张图完整显示并居中（contain） |
| `STRETCH` | 不保持比例，横向、纵向都拉伸至填满屏幕 |
| `TILE` | 按原尺寸重复平铺；图片大于屏幕时按原尺寸显示可见部分 |
| `CENTER` | 按图片原尺寸显示，在屏幕水平和垂直方向居中 |

| 动画类型 | 适用对象 | 效果 |
| --- | --- | --- |
| `NONE` | 立绘 / 背景 | 无入场动画 |
| `FADE_IN` | 立绘 / 背景 | 渐入；背景淡入约 0.5 秒 |
| `SLIDE_IN_FROM_BOTTOM` | 立绘 | 从下方滑入 |
| `BOUNCE` | 立绘 | 弹跳进入 |

每个条目只保留自己的一份 `background_image`；没有配置该字段的条目不会绘制背景图。更多界面绘制细节见[外观与动画](Appearance-and-Animation.md)。

## 6. 选项对象：`DialogOption`

```json
{
  "text": "当然",
  "target": "accepted",
  "command": "say rcd_choice_made",
  "visibility_command": "execute if entity @s[tag=rcd_vip]"
}
```

| 字段 | 类型 | 必需 | 默认值 | 说明 |
| --- | --- | :---: | --- | --- |
| `text` | string / 文本组件 / 组件数组 | 是 | — | 选项显示文本，可含 `@i` |
| `target` | string | 是 | — | 选中后要跳转到的条目 ID；建议确保存在。目标不存在时点击后不会离开当前对话，只显示目标不存在提示并记日志 |
| `command` / `commands` | string / string[] | 否 | 无 | 玩家点选此选项时执行的命令；两个键名等价；不要写前导 `/` |
| `visibility_command` | string | 否 | 始终可见 | 选项可见性条件；必须恰好返回 `1` 才显示；以玩家为执行者 |

**选项与 `next` 的关系**：有可见选项的条目不会因空格、点击空白、自动播放而自动推进；`endDialog` 也不会在玩家点选前触发。玩家点选选项时，先执行该选项的命令，再跳到 `target`。选项的跳转不经过条目自己的 `next`，也不会补执行该条目的 `command`。分支末端的条目若不想按添加顺序继续掉入其他分支，请加上 `"endDialog": true` 或显式 `"next"`。

当选项全部被隐藏时，该条目在玩家副本中没有可见选项，会恢复为普通条目（按普通规则推进；条目自己的 `command` 也会在执行该普通推进时运行）。

## 7. 文本组件与 `@i`

`text`、`speaker`、`options[].text` 可以使用以下形式：

1. **普通字符串**：按字面量解析为文本。
2. **文本组件对象**：如 `{ "text": "你好", "color": "gold", "bold": true }`。
3. **文本组件数组**：多个组件拼接，如 `[{ "text": "你好，", "color": "gray" }, { "text": "@i" }]`。

```json
"text": [
  { "text": "系统提示：", "color": "yellow", "bold": true },
  { "text": "欢迎，@i！\n", "color": "white" },
  { "text": "请选择你的道路。", "color": "gray", "italic": true }
]
```

组件遵循 Minecraft JSON 聊天文本组件的常见写法（`text`、`color`、`bold`、`italic`、`extra` 等）。`@i` 会被替换为当前玩家的游戏名，适用于文本、说话者和选项文本；实现上会先深拷贝组件 JSON，把其中递归遇到的字符串（包括 `extra` 等嵌套字段）里的 `@i` 替换后再解析，解析失败时还会尝试对原组件已解析的可见文本做替换。它不会在命令、音频等其他字段中展开，也不是 Minecraft 宏函数，没有 `@p`、`%player%` 之类的其他变量。

如果组件结构无效或字段类型不符合预期，该文本会回退为空文本而不应导致整个对话崩溃。KubeJS 脚本中的文本只能传字符串或 `Text.*` 组件，不要传 JavaScript 对象字面量，详情见 [KubeJS 脚本对话](KubeJS-Scripting.md#7-文本组件与-i-占位符)。

## 8. 展示物品对象：`DisplayItemInfo`

```json
"display_items": [
  { "item": "minecraft:diamond", "count": 3 },
  { "item": "minecraft:diamond_sword", "count": 1, "nbt": "{rarity:\"legendary\"}" }
]
```

| 字段 | 类型 | 必需 | 默认值 | 说明 |
| --- | --- | :---: | --- | --- |
| `item` | string | 是 | — | 物品注册名，例如 `minecraft:diamond_sword`；无效 ID 或 `minecraft:air` 会被跳过 |
| `count` | integer | 否 | `1` | 显示数量；`<= 0` 按 `1` 处理 |
| `nbt` | string | 否 | — | 可选的 SNBT 字符串，通过 `TagParser` 解析并写入物品的 `minecraft:custom_data` 组件；不是 `1.20.4` 之前的旧式物品 NBT 根标签 |

展示物品在文本完全显示后绘制在对话框上方；有物品展示时，选项按钮的起始纵坐标会减少 `31` 像素（整体上移），避免遮挡。无效 `nbt` 会记录错误日志，但该展示项仍会按原物品显示（只是不附加自定义数据），不会整项跳过。

## 9. 字段别名与常见兼容说明

| 你可能会写的字段 | 是否被接受 | 规范字段 |
| --- | :---: | --- |
| 条目 `command` 或 `commands` | 都接受 | 建议统一用 `commands`（单条也可写字符串） |
| 选项 `command` 或 `commands` | 都接受 | 建议统一用 `commands` |
| `background_image.render_option` | 接受 | `render_option`；驼峰 `renderOption` 也接受 |
| `background_image.animationType` | **不接受** | 必须写 `animation_type` |
| 条目 `visibilityCommand` | 不接受 | 必须写 `visibility_command`（与选项相同） |
| `portraits[].animation_type` | 不接受 | 必须写 `animationType`（与背景相反） |
| 旧路径 `data/dialog/...`、`assets/dialog/...` | 不加载 | 改用 `ringclouddialog` 命名空间 |
| 文本、说话者、选项用普通字符串 | 接受 | 与文本组件等价可用 |

少数不认识的顶层/对象字段会被 Gson 忽略，但这不应作为书写依据；请以上表规范字段名为准。

---

[← 快速开始](Getting-Started.md) · [Wiki 首页](Home.md) · [流程、条件与命令执行 →](Flow-and-Conditions.md)
