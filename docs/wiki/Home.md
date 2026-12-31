# RingCloudDialog Wiki

**RingCloudDialog（RCD）** 是面向 Minecraft **1.21.1 NeoForge** 的视觉小说风格对话模组。它继承自 [YourZi/VNDialog](https://github.com/YourZi/VNDialog) 的 `neoforge-1.21.1` 分支，并把 `forge-1.20.1` 分支的更多对话功能移植到新架构上。

> 本文档对应当前版本 **1.1.0-1.21.1**。内容以仓库中的源码、示例与已通过的构建为准；如果是原版 VNDialog，请阅读上游文档，本文档描述的命名空间和命令均为 `ringclouddialog` / `dialog`。

## 从这里开始

| 我想…… | 先读这一页 |
| --- | --- |
| 安装模组并让第一段对话跑起来 | [快速开始](Getting-Started.md) |
| 第一次用 KubeJS 写对话，想跟着例子一步一步学 | [KubeJS 新手教程](KubeJS-Beginner-Tutorial.md) |
| 用数据包 JSON 写分支剧情、条件与命令 | [数据包 JSON 参考](Dialog-JSON.md)、[流程、条件与命令执行](Flow-and-Conditions.md) |
| 在 KubeJS 服务端脚本中用 1.1.0 声明式语法创建对话 | [KubeJS 声明式语法](KubeJS-Declarative-Syntax.md) |
| 查 1.0.0 链式 Builder（仍兼容）的完整方法 | [KubeJS 脚本对话](KubeJS-Scripting.md) |
| 放立绘、背景图、本地音频 | [资源与音频](Audio-and-Assets.md)、[外观与动画](Appearance-and-Animation.md) |
| 查操作按键、历史记录、自动播放 | [操作与界面交互](Controls-and-History.md) |
| 查 `/dialog` 命令、OP 权限与实体说话者 | [命令参考](Commands.md) |
| 调整对话框、跳过、逐字显示速度等 | [配置参考](Configuration.md) |
| 对话打不开、脚本报错、资源不生效 | [常见问题与排错](FAQ-and-Troubleshooting.md) |

## 两种创作方式

|  | 数据包 JSON | KubeJS 服务端脚本 |
| --- | --- | --- |
| 是什么 | `data/ringclouddialog/dialogs/**.json` 中的静态对话定义 | `DialogEvents.registry` 回调中用 1.1.0 声明式对象（或兼容的 1.0.0 Builder）创建对话 |
| 需要什么 | 只需 RingCloudDialog；可随数据包分发 | 服务端另装 KubeJS 2101；RCD 本身仍不强制依赖 KubeJS |
| 适用场景 | 剧情固定、希望通过数据包覆盖或追加 | 需要按条件生成、循环生成对话，或希望用脚本组织内容 |
| 生效方式 | `/dialog reload` 重读数据包，或重进/重载世界 | `/reload` 重跑服务端脚本并重新注册 |
| 同一个 ID 同时存在 | 被脚本版本覆盖 | 覆盖同名数据包对话；脚本不再注册后，数据包版本恢复生效 |
| 详细规则 | [数据包 JSON 参考](Dialog-JSON.md) | [KubeJS 声明式语法](KubeJS-Declarative-Syntax.md) · [KubeJS 脚本对话](KubeJS-Scripting.md) |

两种方式最终生成同一种 `DialogSequence` 模型，共享同一套玩家可见性过滤、网络同步、命令执行和对话界面。也就是说，学会一个页面的“流程、条件、资源、外观”规则后，另一套写法可以对照迁移。

## 五分钟最小演示

### 数据包 JSON

把下面的文件放到世界数据包或服务端数据包的 `data/ringclouddialog/dialogs/hello.json`：

```json
{
  "id": "hello",
  "title": "第一段对话",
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
      "text": "准备好了吗？",
      "options": [
        { "text": "准备好了", "target": "ready", "command": "say rcd_ready" },
        { "text": "还没", "target": "later" }
      ]
    },
    { "id": "ready", "text": "那就出发吧！", "endDialog": true },
    { "id": "later", "text": "可以先四处看看。", "endDialog": true }
  ]
}
```

执行 `/reload`（或 `/dialog reload`）后，用 `/dialog show "hello"` 打开。完整步骤见[快速开始](Getting-Started.md)。

### KubeJS 服务端脚本

把脚本放进 `kubejs/server_scripts/`，然后执行 `/reload`：

```js
DialogEvents.registry(event => {
  event.create('kjs_hello', 'greet', {
    title: '第一段脚本对话',
    allowClose: true,
    entries: {
      greet: {
        speaker: '向导',
        text: '你好，@i！这段对话由 KubeJS 服务端脚本创建。',
        next: 'bye'
      },
      bye: {
        text: '下次见。',
        endDialog: true
      }
    }
  });
});
```

用 `/dialog show "kjs_hello"` 打开。这是 1.1.0 新增的声明式写法：详见 [KubeJS 声明式语法](KubeJS-Declarative-Syntax.md)；1.0.0 的链式 Builder 仍完整兼容，见 [KubeJS 脚本对话](KubeJS-Scripting.md)。

## Wiki 导航

### 入门

- [快速开始](Getting-Started.md)：安装、数据包结构、第一条 JSON 与 KubeJS 对话、资源目录。
- [KubeJS 新手教程](KubeJS-Beginner-Tutorial.md)：面向第一次写脚本的玩家，从第一段对话逐步做到选项、条件、图片、命令和循环生成。
- [数据包 JSON 参考](Dialog-JSON.md)：`DialogSequence` / `DialogEntry` / `DialogOption` / `PortraitInfo` / `BackgroundImageInfo` / `DisplayItemInfo` 完整字段表。

### 创作手册

- [流程、条件与命令执行](Flow-and-Conditions.md)：`start`、`next`、`endDialog`、选项分支、`visibility_command`、`allowClose`、`allowSkip`、命令按谁执行。
- [外观与动画](Appearance-and-Animation.md)：立绘位置/亮度/缩放/入场动画、背景渲染方式、背景淡入淡出、物品展示、打字机效果。
- [资源与音频](Audio-and-Assets.md)：`RCDialog/` 创作者目录、PNG/OGG 格式、回退优先级、音效事件、历史试听。
- [操作与界面交互](Controls-and-History.md)：空格、鼠标点击、按住 Ctrl、ESC、自动播放、对话历史与语音重播。
- [配置参考](Configuration.md)：全部配置键、默认值、作用范围与示例。
- [命令参考](Commands.md)：`/dialog` 子命令、权限等级、实体说话者命令。
- [KubeJS 声明式语法（1.1.0）](KubeJS-Declarative-Syntax.md)：推荐的剧本式对象写法、完整字段表、单复数与位置简写、旧语法混用。
- [KubeJS 脚本对话](KubeJS-Scripting.md)：`DialogEvents.registry`、1.0.0 链式 Builder 完整 API、参数默认值、重载与脚本排错。

### 排错与项目信息

- [常见问题与排错](FAQ-and-Troubleshooting.md)：先查这一页，再定位日志。
- [项目 README](../../README.md)：开源协议与上游署名、构建方式、配置示例、实现备注。
- [KubeJS 1.1.0 声明式示例脚本](../../examples/kubejs/server_scripts/ringclouddialog_dialogs.js)、[KubeJS 1.0.0 Builder 兼容示例脚本](../../examples/kubejs/server_scripts/ringclouddialog_legacy_builder.js)、[内置测试对话](../../src/main/resources/data/ringclouddialog/dialogs/test_dialog.json)。

## 约定与版本

- **命名空间**：对话、音效事件、语言键、资源包路径都使用 `ringclouddialog`；旧 VNDialog 的 `dialog` 命名空间资源不会被加载。
- **对话 ID**：`/dialog` 命令接受的 ID 是数据文件中的 `id` 字段；脚本对话则是 `event.create('id')` 的 ID。各条目的 `id` 只在所属对话内有意义，不能拿来替代对话 ID。
- **两种命令字符串**：Wiki 中给玩家输入的 Minecraft 命令写前导 `/`（如 `/dialog show "hello"`）；写进 JSON 的 `command`、`commands`、`visibility_command` 字段时**不要**写前导 `/`（如 `"say hi"`）。
- **占位符**：对话文本、说话者和选项文本中的 `@i` 会替换为当前玩家名；不是通用模板语言。
- **环境**：Minecraft 1.21.1、NeoForge 21.1 系列、Java 21。KubeJS 仅为可选脚本集成。
- **文档位置**：本目录就是 Wiki 源文件，可以按 [GitHub Wiki 的侧边栏](_Sidebar.md) 方式浏览；离线/仓库内直接打开 Markdown 也可以，链接均为相对链接。

## 开源与署名

RingCloudDialog 是 **VNDialog 的社区衍生作品，不是 VNDialog 官方发布**。继承自 VNDialog 的代码、贴图、语言文件等版权归 **YourZi** 所有，按 **MIT License** 授权；RingCloudDialog 的修改与新增内容按 **LGPL-3.0-only** 授权。详见 [NOTICE](../../NOTICE)、[LICENSE](../../LICENSE) 与 [LICENSE-VNDialog-MIT](../../LICENSE-VNDialog-MIT)。

---

[快速开始 →](Getting-Started.md)
