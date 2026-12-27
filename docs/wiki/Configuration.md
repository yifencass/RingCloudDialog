# 配置参考

[← Wiki 首页](Home.md) · [命令参考](Commands.md) · [操作与界面交互](Controls-and-History.md) · [资源与音频](Audio-and-Assets.md)

RingCloudDialog 沿用 NeoForge 1.21.1 基线的**单个 `COMMON` 配置**，在 `Config` 的 `ModConfigSpec` 中统一注册。上游 1.20.1 的 Forge 客户端/服务端两套配置已经合并到这里，键名尽量保持上游语义。

## 1. 文件位置与生效方式

```text
<游戏目录>/config/ringclouddialog-common.toml
```

- 单人或开发环境通常是 `.minecraft/config/ringclouddialog-common.toml` 或 `run/config/ringclouddialog-common.toml`；专用服务器是服务器根目录下的 `config/ringclouddialog-common.toml`。
- 文件首次加载时由 NeoForge 生成，包含中文注释。根表为 `[ringclouddialog]`，下面的表为 `[ringclouddialog.ui]`、`[ringclouddialog.portrait]`、`[ringclouddialog.system]`。
- 当前代码只在 `ModConfigEvent` 钩子中留空，没有运行时热重载监听；**修改文件后请重启游戏/服务器**，不要只依赖 `/reload` 或 `/dialog reload` 来让新值生效。`/dialog reload` 只负责对话 JSON。
- 这是 `COMMON` 配置：客户端和服务端各自读取自己那一份。界面、字体速度、动画、音频播放、自动播放计时使用**玩家客户端**的本地配置；`allowSkipDialog` 则两端都参与（见下文）。

## 2. 所有键一览

### `ringclouddialog.ui`

| 配置文件中的键 | 默认值 | 类型 | 实际作用 |
| --- | ---: | --- | --- |
| `dialogBoxWidth` | `320` | 整数 | 对话框底图/文本区的宽度（像素） |
| `dialogBoxHeight` | `100` | 整数 | 对话框底图/文本区的高度（像素） |
| `dialogBoxPadding` | `10` | 整数 | 文本相对对话框左上角的内边距；同时用于文本区域宽度与换行计算 |
| `dialogTextColor` | `-1` | 整数 ARGB | 对话正文的默认文字颜色；`-1` 等价于 `0xFFFFFFFF`（不透明白色）。说话者名 `[...]` 与 `[AUTO]` 标签使用固定的白色 `0xFFFFFF`，不受此项影响 |
| `dialogBackgroundColor` | `0` | 整数 RGB | 对话框底图**渲染异常时的纯色回退颜色**。`0` 为黑色；它不会在底图正常显示时额外铺一层，也不会隐藏底图 |
| `dialogBackgroundOpacity` | `200` | 整数 | 上述纯色回退颜色的不透明度，源码用 `(opacity << 24)` 与颜色组合；默认约 78% 不透明 |

### `ringclouddialog.portrait`

| 配置文件中的键 | 默认值 | 类型 | 实际作用 |
| --- | ---: | --- | --- |
| `enablePortraitAnimations` | `true` | 布尔 | 是否启用立绘入场动画（`FADE_IN`、`SLIDE_IN_FROM_BOTTOM`、`BOUNCE`）；关闭后立绘直接显示，但亮度与尺寸仍生效 |

### `ringclouddialog.system`

| 配置文件中的键 | 默认值 | 类型 | 实际作用 |
| --- | ---: | --- | --- |
| `isPauseScreen` | `false` | 布尔 | 是否把对话界面当作会暂停游戏的界面处理；仅对单人/局域网主机自身有效，专用服务器不会因玩家开界面暂停 |
| `autoAdvanceDelay` | `200` | 整数毫秒 | 自动播放时，**没有配置 `audio` 的条目**在文本完全显示后等待多久再推进；有音频的条目等音频播完就立刻推进，不会再叠加这个延迟 |
| `showSpeakerName` | `true` | 布尔 | 主对话界面是否在正文前显示 `[说话者]`；为 `false` 时说话者不显示，但不改变命令执行者 |
| `textAnimationSpeed` | `20` | 整数，`0`–`1000` | 打字机速度（字符/秒）。`0` 表示正文立即全部显示；`1000` 接近瞬时。超出范围的值在加载时会被 NeoForge 的范围校验拒绝 |
| `allowSkipDialog` | `true` | 布尔 | 全局 Ctrl 快进开关，但客户端与服务端的作用不同，见下一节 |
| `useCustomButtonTexture` | `false` | 布尔 | 选项按钮是否使用 `ringclouddialog` 命名空间自定义 sprite；`false` 用原版按钮纹理。不影响自动播放/历史小按钮 |

以上 `ui.*` 的宽高/内边距/颜色没有代码级的范围校验，请使用合理值。宽度太大、高度太大或内边距大于对话框尺寸会导致布局重叠/文本跑出框外；宽高应给按钮和历史弹窗留出屏幕空间。

### 生成文件示例

```toml
#对话系统配置
[ringclouddialog]

	#对话框UI配置
	[ringclouddialog.ui]
		dialogBoxWidth = 320
		dialogBoxHeight = 100
		dialogBoxPadding = 10
		dialogTextColor = -1
		dialogBackgroundColor = 0
		dialogBackgroundOpacity = 200

	#立绘配置
	[ringclouddialog.portrait]
		enablePortraitAnimations = true

	#对话系统配置
	[ringclouddialog.system]
		isPauseScreen = false
		autoAdvanceDelay = 200
		showSpeakerName = true
		textAnimationSpeed = 20
		allowSkipDialog = true
		useCustomButtonTexture = false
```

## 3. 颜色怎么写

- `dialogTextColor` 是 ARGB 32 位整数，NeoForge 生成时会把 `0xFFFFFFFF` 写成十进制 `-1`。要改颜色，可先在别处把 ARGB 转成有符号十进制，例如：
  - `0xFFFFFFFF` 不透明白色 → `-1`
  - `0xFFFFD54F` 不透明明黄 → `-10929`
  - `0xFF55FFFF` 不透明青色 → `-11141121`
- `dialogBackgroundColor` 是 RGB 24 位，如 `0xFFAA00` 写成 `16755200`；透明度由 `dialogBackgroundOpacity` 单独提供，取值 `0`–`255`（`255` 完全不透明）。
- 只有 `dialogTextColor` 直接作为绘制文本的默认颜色。富文本组件的样式可能与默认颜色叠加，建议在对话 JSON/KubeJS 中需要特定颜色时显式指定 Text 组件样式。

## 4. `allowSkipDialog` 的两层语义

按住 Ctrl 跳过一条对话，最终要求**条目 `allowSkip=true`** 且**客户端 `allowSkipDialog=true`** 且**服务端生成副本时没有禁用跳过的全局策略**：

| 服务端 `allowSkipDialog` | 条目自身 `allowSkip` | 客户端 `allowSkipDialog` | 结果 |
| --- | --- | --- | --- |
| `true` | `true` | `true` | 可以按住 Ctrl 跳过（默认情况） |
| `true` | `true` | `false` | 该客户端不能 Ctrl 跳过 |
| `true` | `false` | `true` 或 `false` | 不可跳过该条目 |
| `false` | `true` | `true` 或 `false` | 不可跳过：服务端在生成玩家专属对话副本时把每个条目的 `allowSkip` 强制设为 `false` |
| `false` | `false` | 任意 | 不可跳过 |

机制说明：

1. 客户端 `DialogScreen` 检测 Ctrl 时读取本地 `Config.ALLOW_SKIP_DIALOG.get()`，为 `false` 时不发起快进。
2. 服务端 `DialogManager.createPlayerSpecificSequence` 在每次 `/dialog show` 类请求时读取服务端配置；若为 `false`，就在**深拷贝副本**上遍历所有条目调用 `entry.setAllowSkip(false)`，然后才发给目标客户端。因此正常界面的 Ctrl 快进不会违反服务端这层设置；它约束的是本模组正常下发的副本和界面流程，不是反作弊或防篡改保证。
3. 这个强制只影响本次发送的副本，不会写回数据包、KubeJS 原始对话或磁盘。
4. 全局禁止只禁 Ctrl 快进；普通空格/点击推进仍然可用。要禁止玩家退出界面用序列级 `allowClose=false`（默认）。

## 5. `autoAdvanceDelay` 与音频的精确关系

自动播放代码只在一个条件块里处理无选项的已完整显示文本：

- 当前条目 `audio` **非空**：条件只看 `DialogManager.isAudioFinished()`。音频结束后立即执行条目命令并推进；`autoAdvanceDelay` 不参与。
- 当前条目 `audio` **为空**：条件为 `System.currentTimeMillis() - lastCharTime > autoAdvanceDelay`。等待满足后执行命令并推进。
- 本地/资源包音效都不存在时，`isAudioFinished` 会在音效实例很快失效或未激活时返回完成，不会因为找不到 `hello.ogg` 无限停住。
- 还有选项的条目永远不走自动推进；遇到选项时自动播放会被关闭。

手动空格/点击、Ctrl 快进都不等待 `autoAdvanceDelay`，也不等待音频播完。

## 6. 常见配置问题

| 问题 | 可能原因与处理 |
| --- | --- |
| 改了 TOML 没生效 | 先完全退出并重启；确认改的是实际游戏目录/版本隔离目录或服务器目录下的文件；客户端和服务端各有自己的配置 |
| 改了 `dialogTextColor` 但说话者名还是白色 | 说话者名固定用白色，不受此键影响 |
| `dialogBackgroundColor` 改成红色却看不到红底 | 该颜色只在对话框底图渲染抛异常时作为回退；正常显示时替换底图请用 `RCDialog/dialog_background/background.png` |
| 有音频的条目自动播放太快/没等 200ms | 有音频时等音频结束就推进；`autoAdvanceDelay` 只用于无音频条目。可给条目加音频，或改为手动/无音频+调大延迟 |
| 服务端设了 `allowSkipDialog=false` 但玩家仍可 Ctrl 跳过 | 先确认改的是服务端实际使用的配置并已重启；客户端本地配置只能进一步禁止自己快进，不能代替服务端设置。服务端设置只约束模组的正常对话副本流程，不是反作弊保证；也可在条目上显式写 `allowSkip=false` |
| `textAnimationSpeed` 填 5000 导致配置加载报错 | 范围限定 0–1000；超出会被 NeoForge 校验拒绝并记录错误，请改回合法值 |
| 期望多人服务器配置同步给客户端 | `COMMON` 配置不会自动作为同步配置下发；客户端界面使用本地值。服务端全局跳过策略由服务端在下发副本时处理，不依赖配置同步；客户端本地值仅决定自己是否响应 Ctrl |

---

[← Wiki 首页](Home.md) · [命令参考](Commands.md) · [操作与界面交互](Controls-and-History.md)
