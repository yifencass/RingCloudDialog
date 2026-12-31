# 快速开始

[← Wiki 首页](Home.md) · [数据包 JSON 参考 →](Dialog-JSON.md)

这一页带你从零做出并打开第一段 RingCloudDialog 对话。完成后再按需要阅读各专题页面。

## 1. 安装与版本

| 项目 | 要求 |
| --- | --- |
| Minecraft | 1.21.1 |
| 加载器 | NeoForge 21.1 系列（仓库构建基线为 21.1.268） |
| Java | 21 |
| RingCloudDialog | 把构建得到的 `RingCloudDialog-1.1.0-1.21.1.jar` 放进客户端与服务端的 `mods/` |
| KubeJS | **可选**；只有用 `DialogEvents` 脚本创建对话时才需要安装 |

联机时客户端与服务端需要安装同版本的 RingCloudDialog。首次启动会在配置目录生成 `ringclouddialog-common.toml`，并在游戏目录下创建 `RCDialog/` 文件夹。

只想确认安装成功？进入有 OP 权限的世界（或开启作弊的单人世界），直接执行：

```mcfunction
/dialog list
/dialog show "test_dialog"
```

`test_dialog` 是模组内置的演示对话，不需要创建任何数据包。`/dialog` 命令需要权限等级 2；单人世界请在“对局域网开放”里开启作弊，或给玩家 OP。

## 2. 认清三个位置

```text
<游戏目录>/
├─ mods/                         模组 jar
├─ config/                       配置
├─ RCDialog/                     图片、音频等创作者资源（模组自动创建）
├─ kubejs/server_scripts/        KubeJS 服务端脚本（需要额外安装 KubeJS）
└─ saves/<世界名称>/datapacks/   数据包（定义对话 JSON）
```

- `<游戏目录>` 是 `FMLPaths.GAMEDIR`：通常与 `mods/`、`config/` 同级；开启版本隔离时是该版本自己的目录；开发环境的游戏目录为 `run/`。
- 对话定义属于**服务端数据**，放在数据包的 `data/ringclouddialog/dialogs/` 下。
- 立绘、背景图和音频属于**客户端资源**。多人游戏中每个玩家都要把自己的文件放进自己的 `RCDialog/`；服务端只需要对话 JSON 与模组。

## 3. 数据包路线：写第一段 JSON 对话

### 3.1 创建数据包

在单人世界目录 `saves/<世界名称>/datapacks/`（专用服务器为 `world/datapacks/`）下新建 `rcd_first_dialog/` 数据包。一个最小但合法的结构如下：

```text
rcd_first_dialog/
├─ pack.mcmeta
└─ data/
   └─ ringclouddialog/
      └─ dialogs/
         └─ hello.json
```

`pack.mcmeta`（1.21.1 数据包格式为 48）：

```json
{
  "pack": {
    "pack_format": 48,
    "description": "RingCloudDialog 第一段对话"
  }
}
```

### 3.2 写入对话 `hello.json`

```json
{
  "id": "hello",
  "title": "第一段对话",
  "description": "RingCloudDialog 快速开始示例",
  "start": "greet",
  "allowClose": true,
  "entries": [
    {
      "id": "greet",
      "speaker": "向导",
      "text": "你好，@i！欢迎来到 RingCloudDialog。",
      "next": "ask"
    },
    {
      "id": "ask",
      "text": "这是一段用 JSON 写成的分支对话。准备好了吗？",
      "options": [
        {
          "text": "准备好了",
          "target": "ready",
          "command": "say rcd_ready"
        },
        {
          "text": "还想再看看",
          "target": "later"
        }
      ]
    },
    {
      "id": "ready",
      "speaker": "向导",
      "text": "那就出发吧！",
      "endDialog": true
    },
    {
      "id": "later",
      "speaker": "向导",
      "text": "没关系，四处看看再回来。",
      "endDialog": true
    }
  ]
}
```

### 3.3 载入并打开

1. 在游戏中或服务器控制台执行 `/reload`。新建整个数据包时必须先让数据包管理器发现并载入它。
2. 执行 `/dialog reload`，让 RingCloudDialog 重新读取对话并同步给在线玩家。只修改了已有 JSON 文件时，通常直接执行这一步即可。
3. 执行 `/dialog list`，应看到 `hello`。
4. 执行 `/dialog show "hello"`。

如果没看到 `hello`，先检查文件是否正好位于 `data/ringclouddialog/dialogs/hello.json`，再查看服务端日志中的 `Failed to parse dialog JSON` 等错误。排错见[常见问题与排错](FAQ-and-Troubleshooting.md)。

## 4. KubeJS 路线：用服务端脚本创建第一段对话

需要服务器（单人世界即内置服务端）已安装 KubeJS 2101。把 `hello_kjs.js` 放进 `<游戏目录>/kubejs/server_scripts/`：

```js
DialogEvents.registry(event => {
  event.create('kjs_minimal', 'hello', {
    title: '最小脚本对话',
    allowClose: true,
    entries: {
      hello: {
        speaker: 'RCD',
        text: '你好，@i。这段对话由 KubeJS 服务端脚本创建。'
      },
      bye: {
        text: '再见。',
        endDialog: true
      }
    }
  });
});
```

执行 `/reload` 重新运行服务端脚本，然后执行：

```mcfunction
/dialog list
/dialog show "kjs_minimal"
```

脚本执行成功时，服务端日志会出现 `Registered 1 KubeJS dialog(s) from DialogEvents.`。`DialogEvents` 只存在于服务端脚本作用域，放进 `startup_scripts` 或 `client_scripts` 会提示未定义。上面是 **1.1.0 新增的声明式语法**，完整字段表见 [KubeJS 声明式语法](KubeJS-Declarative-Syntax.md)；1.0.0 的链式 Builder 仍完整兼容，见 [KubeJS 脚本对话](KubeJS-Scripting.md)。

## 5. 放一张立绘或一段音频

模组已经在游戏目录创建了 `RCDialog/`。把资源放进去后不需要重新打包资源包：

```text
<游戏目录>/RCDialog/
├─ portraits/leaf.png
├─ backgrounds/background.png
├─ dialog_background/background.png
└─ audio/hello.ogg
```

例如在上面的 JSON 的 `greet` 条目中增加：

```json
{
  "id": "greet",
  "speaker": "向导",
  "text": "你好，@i！欢迎来到 RingCloudDialog。",
  "portraits": [
    {
      "path": "leaf.png",
      "position": "LEFT",
      "brightness": 1.0,
      "animationType": "FADE_IN",
      "size": 1.25
    }
  ],
  "background_image": {
    "path": "background.png",
    "render_option": "FILL",
    "animation_type": "FADE_IN"
  },
  "audio": "hello",
  "next": "ask"
}
```

把 `leaf.png` 放进 `RCDialog/portraits/`，`background.png` 放进 `RCDialog/backgrounds/`，`hello.ogg` 放进 `RCDialog/audio/`；已经打开的对话界面不会实时刷新，等条目再次打开或重新执行 `/dialog show` 即可。图片只支持 PNG，音频只支持 OGG Vorbis。详见[资源与音频](Audio-and-Assets.md)。

> 仓库没有附带可播放的 OGG 文件。示例音效名 `hello` 在 `sounds.json` 中已注册但没有内置音频；没有自行提供文件时，日志提示找不到声音是预期现象，不会阻断对话。

## 6. 接下来读什么

| 想做的事 | 页面 |
| --- | --- |
| 查看每个 JSON 字段的类型、默认值和别名 | [数据包 JSON 参考](Dialog-JSON.md) |
| 理解条目的顺延、选项、条件过滤和命令执行者 | [流程、条件与命令执行](Flow-and-Conditions.md) |
| 调整布局、缩放、动画、打字机速度 | [外观与动画](Appearance-and-Animation.md) |
| 编写或调试 `DialogEvents.registry` | [KubeJS 脚本对话](KubeJS-Scripting.md) |
| 查 `/dialog` 命令语法与权限 | [命令参考](Commands.md) |

---

[← Wiki 首页](Home.md) · [数据包 JSON 参考 →](Dialog-JSON.md)
