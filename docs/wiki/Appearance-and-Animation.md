# 外观与动画

[← Wiki 首页](Home.md) · [资源与音频](Audio-and-Assets.md) · [数据包 JSON](Dialog-JSON.md) · [配置参考](Configuration.md)

这一页说明 RingCloudDialog 在屏幕上如何呈现对话，以及每个外观字段在界面中的实际含义。字段的完整类型表在[数据包 JSON 参考](Dialog-JSON.md)；KubeJS 方法签名在 [KubeJS 脚本对话](KubeJS-Scripting.md)。

## 1. 界面构成

```text
┌──────────────────────────────────────────────────────────┐
│                    全屏背景图（可选）                     │
│                                                          │
│                    [物品图标 ×N]（有物品时）               │
│                    [选项按钮]（有选项时）                  │
│                    [选项按钮]（有选项时）                  │
│   ┌──────────── 对话框 ──────────────[自动播放][历史]┐     │
│   │ 说话者名                                          │     │
│   │ 对话正文逐字显示……                                │     │
│   │                                                   │     │
│   └───────────────────────────────────────────────────┘     │
└──────────────────────────────────────────────────────────┘
```

- 对话框默认宽 `320`、高 `100`、内边距 `10`，在屏幕底部水平居中、距底部 `20` 像素。宽度、高度、内边距和颜色均可通过[配置](Configuration.md)调整。
- 对话框右下角有两个小按钮：**自动播放**（图标在 `▶` / ⏸ 之间反映开关状态）和**查看历史**（`▲`）。
- 选项按钮在文本完全显示后才创建；文本仍在逐字显示时不会提前出现可点击的选项。
- 展示物品（`display_items`）在文本完全显示后出现在对话框上方；有物品展示时选项按钮的起始纵坐标会减少 `31` 像素（整体上移），避免压住物品。
- 立绘、全屏背景、对话框底图、对话正文和选项使用不同的绘制层，选项按钮与对话框为可交互控件。

## 2. 文本逐字显示

- 对话正文初始只显示一部分，按客户端配置 `ringclouddialog.system.textAnimationSpeed` 逐字显示，默认 `20` 字符/秒。设为 `0` 时立即显示全文；范围 `0`–`1000`。
- 文本尚未显示完整时，第一次按空格或点击对话框区域会补全当前文本，而不是直接进入下一条。补全以后，下一次推进动作才会执行条目命令并跳转。
- **选项与展示物品的出现时刻**：都在文本完全显示之后。普通条目没有单独的“推进按钮”，用空格、点击对话框、自动播放或 Ctrl 快进推进。
- 空格键、点击对话框只会推进**没有可见选项**的条目；一旦有选项，玩家必须点击其中一个选项。
- 文本颜色默认来自配置 `dialogTextColor`（ARGB，默认 `-1` 即白色不透明）；文本组件中自行指定的颜色、粗体、斜体等会按 JSON 文本组件渲染。
- 文本中的 `@i` 在传给渲染之前已替换为玩家名；不会改变换行与样式。新行可写在文本组件字符串的 `\n` 中。

实际按键、自动播放与历史操作见[操作与界面交互](Controls-and-History.md)。

## 3. 立绘

立绘配置在条目的 `portraits` 数组中，每个元素描述一张图片。KubeJS 中 `.portrait(...)` 每次调用追加一张；多次调用可显示多张。

| 属性 | 说明 |
| --- | --- |
| `path` | 图片相对路径。优先 `RCDialog/portraits/<path>`，不存在时回退资源包 `assets/ringclouddialog/textures/portraits/<path>` |
| `position` | `LEFT`（左）、`CENTER`（中）、`RIGHT`（右），默认 `RIGHT`；位置是相对于屏幕的固定锚点 |
| `brightness` | 亮度乘数，默认 `1.0`；例如用 `0.5` 压暗非发言角色。配置 `enablePortraitAnimations` 只控制动画，不影响亮度 |
| `size` | 缩放倍率，默认 `1.0`，模型把值夹取到 `0.0`–`5.0`；`1.25` 表示放大到 1.25 倍。属于 1.20.1 移植功能 |
| `animationType` | 入场效果，默认 `NONE`；可选 `FADE_IN`、`SLIDE_IN_FROM_BOTTOM`、`BOUNCE` |

立绘动画规则：

- 入场动画是否启用同时取决于客户端配置 `ringclouddialog.portrait.enablePortraitAnimations`（默认 `true`）和条目的 `animationType`。关闭配置或写 `NONE` 会直接显示静态立绘。
- 动画仅在立绘资源成功加载后开始计时；本地优先加载失败会记录日志并尝试资源包回退。
- `LEFT`/`CENTER`/`RIGHT` 只是三个锚点；同一条目放多张立绘时可以自由组合位置，但同一位置的立绘会互相重叠，请按需要在条目间增删而不是在同一位置堆叠。
- 本地图片必须是 PNG；不会因为文件是中文或带空格就拒绝。安全路径与缓存规则见[资源与音频](Audio-and-Assets.md)。

## 4. 全屏背景图

每个条目可选 `background_image`：

```json
"background_image": {
  "path": "chapter1/night_sky.png",
  "render_option": "FILL",
  "animation_type": "FADE_IN"
}
```

- 图片来源优先 `RCDialog/backgrounds/<path>`，本地不存在时回退资源包 `assets/ringclouddialog/textures/backgrounds/<path>`。
- 每个条目显示自己的背景图；未配置 `background_image` 的条目没有全屏背景图，不会自动继承上一条目的背景。
- 背景绘制覆盖整个屏幕区域，不局限于对话框矩形。

### 4.1 渲染方式 `render_option`

| 值 | 行为 | 适用例子 |
| --- | --- | --- |
| `FILL`（默认） | 保持比例缩放铺满屏幕，居中裁剪溢出的部分（cover）。不会拉伸变形，但可能看不到边缘 | 16:9 CG 显示在 16:10 等其他比例屏幕上 |
| `FIT` | 保持比例完整显示整张图并居中（contain）；屏幕比例与图片不同时会出现未被图片覆盖的空白区域 | 不裁剪人物或文字的海报式 CG |
| `STRETCH` | 横向和纵向分别拉伸填满整个屏幕，不保持比例 | 纯色/抽象纹理、可接受轻微变形的背景 |
| `TILE` | 按原始像素尺寸重复平铺；图片比屏幕大时按原尺寸显示可见部分，不缩小 | 无缝砖纹、墙面 |
| `CENTER` | 不缩放、不平铺，按原图尺寸居中；四周多出的区域留空，小图只占中央 | 低分辨率像素画背景 |

`render_option` 是规范字段名，也可以写驼峰别名 `renderOption`（兼容 1.21.1 原始字段）。

### 4.2 入场与退场动画

- `animation_type`（规范字段名，**不能写 `animationType`**）可取 `NONE`（默认，立即出现）或 `FADE_IN`。
- `FADE_IN`：背景在约 **0.5 秒（500 ms）** 内透明度从 0 渐增到完全不透明。
- 背景透明度会与 `FILL`/`FIT` 等布局组合；任何渲染方式都可使用淡入。
- 关闭已加载背景图的对话界面（例如离开对话或确认 ESC 关闭）时，界面会先播放背景淡出，等待淡出完成后再真正关闭屏幕；没有已加载背景图时立即关闭。
- 切换到下一条目/新对话界面时，背景显示数据属于新界面，按新条目的背景配置与动画重新加载。

## 5. 对话框底图与选项按钮

### 对话框底图

对话框底图不使用 JSON 字段，可单独替换：

1. 优先读取 `<游戏目录>/RCDialog/dialog_background/background.png`（文件名固定）。
2. 本地不存在时回退到 `assets/ringclouddialog/textures/dialog_background/background.png`（资源包可覆盖）。
3. 如果底图渲染过程抛出异常，异常处理会用配置的 `dialogBackgroundColor` / `dialogBackgroundOpacity` 铺一块纯色作为回退。单纯找不到纹理资源并不会触发这个纯色回退；请保证底图存在。

底图是对话框暖色/装饰框，不同于每个条目各自的全屏 `background_image`。调整见[资源与音频](Audio-and-Assets.md)。

### 选项按钮纹理

- 默认（`useCustomButtonTexture = false`）使用 Minecraft 原版 `widget/button`、`widget/button_highlighted`、`widget/button_disabled` 精灵。
- 设为 `true` 时改用 `ringclouddialog` 命名空间下的同名精灵：
  - `assets/ringclouddialog/textures/gui/sprites/widget/button.png`
  - `assets/ringclouddialog/textures/gui/sprites/widget/button_highlighted.png`
  - `assets/ringclouddialog/textures/gui/sprites/widget/button_disabled.png`
  这些路径需要资源包按 1.21.1 GUI sprite 规范提供；缺少对应精灵时可能出现缺失纹理。两个按钮（自动播放/历史）沿用 Minecraft 的 Button，不受这个选项影响。

## 6. 展示物品

- 数据写法：见 [JSON：展示物品对象](Dialog-JSON.md#8-展示物品对象displayiteminfo)。
- 出现时机：文本未完全显示时不会出现；显示后按横向排列的图标与数量绘制在对话框上方。
- `item` 无效或为 `minecraft:air` 时跳过并写警告日志。
- `count <= 0` 时按 `1` 显示。
- `nbt` 为 SNBT 字符串，解析成功后写入该物品的 `minecraft:custom_data` 组件；解析失败会记录错误日志，展示物品仍按原物品图标显示（不附加该自定义数据）。这不是修改物品属性、附魔或外观的完整 NBT 编辑接口。

## 7. 视觉相关配置速查

| 配置键 | 默认值 | 对界面的影响 |
| --- | ---: | --- |
| `ringclouddialog.ui.dialogBoxWidth` | `320` | 对话框宽度 |
| `ringclouddialog.ui.dialogBoxHeight` | `100` | 对话框高度 |
| `ringclouddialog.ui.dialogBoxPadding` | `10` | 正文与边缘的内边距，同时影响内部布局 |
| `ringclouddialog.ui.dialogTextColor` | `-1` | 默认文本 ARGB 颜色（`-1` = `0xFFFFFFFF`） |
| `ringclouddialog.ui.dialogBackgroundColor` | `0` | 底图渲染异常时的纯色回退 RGB（`0` = 黑色） |
| `ringclouddialog.ui.dialogBackgroundOpacity` | `200` | 纯色回退的不透明度 `0`–`255` |
| `ringclouddialog.portrait.enablePortraitAnimations` | `true` | 是否播放入场立绘动画 |
| `ringclouddialog.system.useCustomButtonTexture` | `false` | 选项按钮是否使用 `ringclouddialog` 自定义精灵 |
| `ringclouddialog.system.textAnimationSpeed` | `20` | 逐字显示速度；`0` 为立即全部显示 |
| `ringclouddialog.system.showSpeakerName` | `true` | 是否显示说话者名 |

所有配置的完整解释和重载注意事项见[配置参考](Configuration.md)。

---

[← 流程、条件与命令执行](Flow-and-Conditions.md) · [Wiki 首页](Home.md) · [资源与音频 →](Audio-and-Assets.md)
