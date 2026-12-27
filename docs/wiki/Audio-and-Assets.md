# 资源与音频

[← Wiki 首页](Home.md) · [外观与动画](Appearance-and-Animation.md) · [操作与界面交互](Controls-and-History.md)

RingCloudDialog 提供 `RCDialog/` 创作者资源目录：图片和音频放在游戏目录里即可使用，不必为了替换一张立绘或一段语音重新打包资源包。本页说明文件放哪里、支持什么格式、如何回退以及音频如何播放。

## 1. `RCDialog` 创作者资源目录

首次启动（客户端或专用服务器）后，模组会在当前游戏目录自动创建：

```text
<游戏目录>/RCDialog/
├─ README.txt                 使用说明，仅首次创建时写入，不覆盖已有内容
├─ portraits/                 立绘 PNG
│  └─ <path>                  例如 leaf.png、chapter1/hero.png
├─ backgrounds/               全屏背景图 / CG PNG
│  └─ <path>                  例如 background.png、cg_room.png
├─ dialog_background/
│  └─ background.png          对话框底图（文件名固定）
└─ audio/                     OGG Vorbis 音频
   └─ <name or relative path> 例如 hello.ogg、chapter1/voice01.ogg
```

- “游戏目录”是 `FMLPaths.GAMEDIR`。单人游戏通常是 `.minecraft`；版本隔离时为该版本目录；专用服务器为服务器根目录；开发环境为 `run/`。
- 在多人游戏中，图片与音频从**每位玩家各自的客户端游戏目录**读取，因此资源要分别放到每位玩家那里；服务端负责同步的是对话定义 JSON。专用服务器也会创建这个文件夹，但玩家客户端看不到服务端硬盘上的本地图片/音频。
- **JSON 字段不变**：对话 JSON 仍然在数据包的 `data/ringclouddialog/dialogs/`；立绘、背景和音频的 `path`/`audio` 直接写相对于对应 `RCDialog` 子目录的路径。不需要添加 `RCDialog/` 前缀。
- 路径应使用相对路径，支持下级子目录；包含 `..` 等试图跳出固定子目录的路径会被拒绝并写日志。为避免跨平台问题，建议使用 `/` 分隔子目录。

读取详细规则：

- 本地文件**存在且有效**时优先使用本地文件。
- 本地不存在时回退到资源包/模组内置资源（同名字段基本不变，路径见第 2 节）。
- 本地图片存在但不是有效 PNG 时会记录客户端日志并回退资源包资源；如果本地、资源包均没有可用资源，界面会缺少该图但不阻断对话。
- 本地图片、立绘/背景和音频在**下一次打开该条目时**重新读取；已打开的对话界面不会实时刷新。修改本地文件不需要重启游戏。

## 2. 资源优先级与回退

| 资源 | 本地优先（相对游戏目录） | 本地缺失/无效时回退（相对 `src/main/resources` 或资源包根） | 对应 JSON 字段 |
| --- | --- | --- | --- |
| 立绘 | `RCDialog/portraits/<path>` | `assets/ringclouddialog/textures/portraits/<path>` | `entries[].portraits[].path` |
| 全屏背景图 | `RCDialog/backgrounds/<path>` | `assets/ringclouddialog/textures/backgrounds/<path>` | `entries[].background_image.path` |
| 对话框底图 | `RCDialog/dialog_background/background.png`（固定） | `assets/ringclouddialog/textures/dialog_background/background.png` | 无 JSON 字段 |
| 对话音频 | `RCDialog/audio/<audio>.ogg` | `assets/ringclouddialog/sounds.json` 注册的音效事件 | `entries[].audio` |

模组内置回退资源包括示例立绘/背景与自定义按钮精灵；它们随 jar 提供，仅作回退。想替换某个立绘，只需在 `RCDialog/portraits/` 放置**同相对路径**的 PNG，例如对话写 `"portraits": [{ "path": "leaf.png" }]`，就放 `RCDialog/portraits/leaf.png`。

> 因为命名空间已改为 `ringclouddialog`，上游 VNDialog 的 `assets/dialog/...` 路径不会被使用；从旧资源包迁移时请把目录与引用改为新命名空间。

## 3. 图片格式与文件建议

- **本地图片只支持 PNG**（PNG 文件头校验）。不要用 JPG、WebP 或只改扩展名的伪 PNG。
- 本地文件名允许大写、空格、中文等字符；它们在客户端内部由合成纹理 ID 注册，不会作为原版资源路径强制小写。对话里写的 `path` 必须与实际文件名大小写、空格完全一致（Windows 下资源包回退路径的大小写规则可能更严格）。
- 建议立绘使用带透明通道的 PNG；全屏背景按屏幕 16:9/16:10 等比例准备，或选择合适的[渲染方式](Appearance-and-Animation.md#41-渲染方式-render_option)。
- 替换同一路径的文件后，如果文件大小或修改时间发生变化，下次打开条目会重新读取；如果系统把文件修改时间与大小都保持不变，客户端可能沿用旧纹理，此时可改文件名或重启。
- 资源包回退路径遵循原版资源路径约定（如 `leaf.png` 位于 `textures/portraits/` 下），通常使用小写文件名。

## 4. 音频：本地文件与音效回退

### 4.1 本地音频（推荐）

1. 把合法获取的 OGG Vorbis 文件放到 `<游戏目录>/RCDialog/audio/`，例如 `hello.ogg`。
2. 在条目中写 `"audio": "hello"` 或 `"audio": "hello.ogg"`。KubeJS 用 `.audio('hello')`。
3. 正常进入该条目时开始播放；本地存在同名 `.ogg` 时优先于资源包音效。

规则：

- 本地文件只支持 **OGG Vorbis**（`.ogg`）；MP3、WAV 或改扩展名不行。JSON / Builder 中扩展名可省略，本地读取时按需补 `.ogg`。
- 也支持子目录：`.audio('chapter1/hello.ogg')` 对应 `RCDialog/audio/chapter1/hello.ogg`。
- 本地音频以流式方式播放。同一时间只有一个对话音频；进入有音频的新条目会先停止上一个音频；快进/跳过/离开对话会停止当前音频。
- `audio` 写的是**普通字符串路径**，不会解析 `@i` 或文本组件。

### 4.2 资源包音效回退

本地没有对应文件时，`audio` 会转为 `ringclouddialog` 命名空间下的音效事件。例如 `"audio": "hello"`（或 `hello.ogg`）对应 `assets/ringclouddialog/sounds.json` 里的 `hello` 事件，最终播放 `ringclouddialog:hello`：

```json
{
  "hello": {
    "subtitle": "ringclouddialog.subtitle.hello",
    "sounds": ["ringclouddialog:hello"],
    "stream": true
  }
}
```

把音频放到 `assets/ringclouddialog/sounds/hello.ogg`，或由资源包提供同名文件。

> **重要：仓库内置的 `sounds.json` 只注册了示例事件 `hello`，没有附带任何 `.ogg` 文件。** 如果既没有 `RCDialog/audio/hello.ogg` 也没有资源包提供该声音，日志会提示找不到 `hello.ogg`，对话仍然正常进行，只是该条音频静音。测试前请自行放入拥有合法授权的 OGG 文件。

### 4.3 播放与流程

- 正常打开条目时开始播放该条目的音频（进入历史、快进冷却中的特殊情况除外）；如果条目本身同时有音频和选项，音频会先播放，但不会阻止玩家直接点选项。
- **自动播放**：只有自动播放开启、文本已完全显示且条目没有选项时才会自动推进。有音频的条目在 `isAudioFinished()` 为真（音频播完）时立即推进，**不会**再叠加 `autoAdvanceDelay`；只有没有 `audio` 的条目才等待 `autoAdvanceDelay`。如果本地/资源包都没有可播放音频，会被视为已完成，不会卡住。手动空格/点击不受音频是否播完限制。
- **Ctrl 快进**：按住 Ctrl 时停止当前音频并立即推进（仅适用于无选项且允许跳过的条目）；由快进进入的下一条目会短暂冷却，避免一连串条目同时起音。
- 对话历史界面会为带有 `audio` 字段的已读条目显示音符试听按钮；点选时可重播该条目音频。试听与主对话音频不会重叠：试听开始前停止主对话音频，离开历史/再次切换时停止试听。
- 音效事件和本地音频的音量/音高固定为默认值（1.0），声音源分类为 `SoundSource.MASTER`；跟随客户端“主音量”设置，而不是“界面”音量。

## 5. 对话框底图与按钮精灵

### 对话框底图

固定文件名，不需要任何 JSON 字段：

```text
<游戏目录>/RCDialog/dialog_background/background.png
```

存在则优先读取；否则回退到资源包 `assets/ringclouddialog/textures/dialog_background/background.png`。配置中的 `dialogBackgroundColor` / `dialogBackgroundOpacity` 只在底图渲染抛出异常时作为纯色回退，**不是**资源缺失时的自动替代。与每个条目的全屏 `background_image` 是两张不同的图。

### 自定义选项按钮纹理

在配置中把 `ringclouddialog.system.useCustomButtonTexture` 设为 `true` 后，选项按钮使用 `ringclouddialog` 命名空间的 GUI sprite：

```text
assets/ringclouddialog/textures/gui/sprites/widget/button.png
assets/ringclouddialog/textures/gui/sprites/widget/button_highlighted.png
assets/ringclouddialog/textures/gui/sprites/widget/button_disabled.png
```

这些精灵必须由资源包提供（模组 jar 参考原版 1.21.1 的自定义按钮构建）；缺少时可能显示缺失纹理，此时把开关改回 `false` 可恢复原版按钮。

## 6. 资源排错清单

| 现象 | 检查 |
| --- | --- |
| 本地立绘没有替换成功 | 确认 `<游戏目录>/RCDialog/portraits/<path>` 真实存在、是有效 PNG、相对路径大小写与 JSON 完全一致；查看 `logs/latest.log` 或 `logs/client-run.log` 的 `Failed to load local portrait` 等消息 |
| 背景没有显示 | 检查 `background_image` 字段名与 `path`、图片是否有效；未配置该字段的条目不会自动继承上一条背景 |
| 音频静音 / 日志提示找不到 `hello.ogg` | 仓库不附 OGG。把文件放到 `RCDialog/audio/hello.ogg` 或补全 `sounds.json` 对应的声音文件；检查是否为 OGG Vorbis |
| 修改图片后仍是旧图 | 关闭并重新打开对话；若没变化可改文件名后更新 JSON；确认改的是启动器当前使用的游戏目录（版本隔离时容易放错） |
| 多人服务器自己能看到图片、别人看不到 | 图片/音频是每个客户端本地资源；请把文件分发给每位玩家。对话 JSON 才是由服务端同步 |
| 旧对话包的立绘全失效 | 旧路径用 `dialog` 命名空间；迁移到 `assets/ringclouddialog/...` 或放入 `RCDialog/` 并保持字段路径 |

更多排错见[常见问题与排错](FAQ-and-Troubleshooting.md)。

---

[← 外观与动画](Appearance-and-Animation.md) · [Wiki 首页](Home.md) · [操作与界面交互 →](Controls-and-History.md)
