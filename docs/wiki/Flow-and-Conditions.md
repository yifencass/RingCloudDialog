# 流程、条件与命令执行

[← Wiki 首页](Home.md) · [数据包 JSON](Dialog-JSON.md) · [KubeJS Builder](KubeJS-Scripting.md#8-执行时机与流程规则) · [命令参考](Commands.md)

数据包与 KubeJS 最终都生成同样的对话对象，因此这一页的规则对两种写法都适用。JSON 与 Builder 方法名不同的地方会单独标注。

## 1. 一次对话从请求到屏幕

```text
/dialog show "id"（或 /dialog <实体> show <玩家> "id"）
        │
        ▼
服务端读取对话，复制玩家专属副本并应用全局跳过策略与 visibility_command 过滤
        │
        ▼
只把该玩家可见的条目和选项发给其客户端
        │
        ▼
客户端显示起始条目
        ├─ 文本逐字出现（可点击/空格先补全）
        ├─ 进入时播放 audio（若有）
        ├─ 有可见选项 → 等待点选；选项命令先执行，再跳到 target
        └─ 无选项 → 空格 / 点击对话框 / 自动播放 / Ctrl 快进推进
                          │
                          ▼
                执行条目命令 → endDialog？ → next？ → 顺序下一条 → 没有则结束
```

玩家执行 `/dialog show` 类命令时，服务端会先 `createPlayerSpecificSequence`：复制一份玩家专属副本，在副本上应用全局跳过策略与 `visibility_command` 过滤，再把这份副本发给客户端显示。旧式 `RequestDialogPacket` 同样调用这一过滤流程，因此普通界面流程中隐藏的条目/选项不会显示，全局跳过策略也会生效。

> **不是保密边界**：玩家登录、`/dialog reload` 等同步流程仍会把完整对话定义发给客户端用于缓存和列表；服务端只在生成“开场专属副本”时过滤。请不要把真正的秘密或敏感信息放进对话文本/条件中；可见性条件用于游戏内分支与界面控制，不能阻止修改过客户端的玩家读取原始数据。

## 2. 查找起始条目

- 显式写 `start`（KubeJS：`.start('id')`）且能找到该条目：从它开始。
- 没有写 `start`（KubeJS：未调用 `.start`）：从 `entries` 数组的第一项 / 第一个 `addEntry` 开始。
- **JSON 警告**：`start` 指向不存在的条目时会静默回退到第一个条目。KubeJS Builder 则在注册时直接报 `start entry '...' does not exist`，该对话被跳过。JSON 作者需要自己核对 ID。

## 3. 推进与跳转规则

适用于**没有可见选项**的当前条目。玩家完成推进动作后：

1. 执行当前条目的 `command` / `commands`（如果有）。
2. 检查 `endDialog`：
   - 为 `true` → 立即结束整段对话，不再检查 `next`。
   - 为 `false` 或省略 → 继续第 3 步。
3. 检查显式 `next`（KubeJS：`.next('id')`）：
   - 指定了存在的条目 → 跳到该条目。
   - 指定的条目不存在 → 推进后直接结束当前对话（JSON 加载时不校验）。
   - 没有指定（或 KubeJS 中 `.next(null)` 清除） → 按 `entries` 数组/添加顺序找到当前条目的下一项。
4. 已经没有下一项 → 结束对话。

因此：

- **未写 `next` 不代表结束**；只有最后一条、`endDialog=true`、显式 `next` 指向不存在的条目，或流程无法继续时才结束。
- **`endDialog=true` 优先于 `next`**。两者同时写时，推进后仍直接结束。
- 要让分支末尾不再顺序落入下一个分支，请在该分支末条写 `endDialog: true` 或合适的 `next`。
- 如果某条被玩家的 `visibility_command` 过滤掉，它就不在该玩家的副本里。其他条目仍指向它时，`next`/`target` 不会自动改道：`next` 找不到会提前结束，选项点击找不到会给玩家提示并留在当前对话。

## 4. 选项分支

`options` 非空且至少一项对玩家可见时：

- 文本完全显示后出现选项按钮；出现顺序与 `options` 顺序一致（隐藏的选项不占位）。
- 玩家必须点选选项。空格、点击对话框、自动播放都不会替你选择分支。
- 点选时先执行**被选中选项的** `command` / `commands`，然后跳到该选项的 `target`。
- 选项跳转不经过当前条目的 `next`，也不会执行当前条目自己的 `command`。分支命令应写在选项上。
- 到达 `target` 后，该目标条目自己的 `command`、`endDialog`、`next` 在它后续推进时按正常规则生效。
- 如果 `target` 不存在（仅可能出现在 JSON）：客户端提示目标不存在并记录服务端日志，当前界面不变。

```json
{
  "id": "ask",
  "text": "要现在出发吗？",
  "options": [
    { "text": "出发", "target": "go", "command": "say 出发" },
    { "text": "再等等", "target": "wait" }
  ]
}
```

若原始 `options` 中的所有选项都因 `visibility_command` 被隐藏，该条目在玩家副本中变成普通条目：可以正常用空格/点击/自动播放推进，此时条目自己的 `command` 会在推进时执行。这不是“自动选择第一个选项”。设计条件选项时建议保证至少一个选项对目标玩家可见，或把条件写到整条路径上。

## 5. 命令：什么时候、由谁执行

### 5.1 执行时机

| 命令所在位置 | 执行时机 |
| --- | --- |
| 条目 `command` / `commands` | 无选项条目被推进离开时（空格、点击对话框、自动播放、Ctrl 快进，或 ESC 确认关闭时按剩余链执行） |
| 选项 `command` / `commands` | 玩家点选该选项时；多个可见选项只执行被点选那个 |
| 条目 `visibility_command` | 服务器为某玩家生成开场专属副本时（`/dialog show`、`/dialog <entity> show` 或旧式请求打开对话时），用于决定整个条目是否进入这份副本 |
| 选项 `visibility_command` | 同一条目过滤流程中，只决定该选项是否进入副本 |

普通条目的命令在**推进之后**执行（准确说在离开该条目、切换屏幕之前），不是在文本开始显示时执行；一次对话的每一轮推进最多执行当前这一层的命令。命令字符串不要写开头的 `/`。

### 5.2 执行者与权限

- **普通 `/dialog show "id"`**：没有实体说话者，条目/选项命令由当前玩家执行。
- **`/dialog <entity> show <player> "id"`**：条目/选项命令优先由指定的 `<entity>` 执行；命令源位置、维度、朝向等取自该实体。若该实体之后死亡、被移除或找不到，会自动回退到玩家执行。
- 服务端发送给客户端的命令包在**主线程**执行；命令解析器以等级 2（`LEVEL_GAMEMASTERS`）权限执行，且抑制命令输出。也就是说，普通玩家无需自行拥有 OP 即可触发对话中预设的命令，但该权限属于对话作者预设的受信内容，不是让玩家任意输入命令。
- `visibility_command` **始终以被检查的玩家为执行者**，并使用服务器 OP 权限等级与抑制输出。它不会以说话者实体执行；想判断“当前玩家是否在某队伍/有某标签/某计分板条件”，请用 `@s` 指代该玩家。
- `@s`、`@p`、`~ ~ ~` 等选择器/坐标由上面的命令源决定。使用实体说话者时，`say @s` 之类的命令会以实体上下文执行；需要指定玩家时请使用 `@p`/`@a` 等或把命令设计成不依赖 `@s`。如果命令必须对玩家本人执行（例如 `give @s`），请用普通 `/dialog show`，或在验证过的合适上下文里显式选择玩家。

示例：

```mcfunction
/dialog @e[type=minecraft:villager,limit=1,sort=nearest] show @p "hello"
```

上面的对话中普通条目/选项的命令以最近的村民为执行者；把同样的对话用 `/dialog show "hello"` 打开则由执行打开命令的玩家执行。

## 6. `visibility_command` 可见性过滤

### 6.1 判定规则

- 在服务端为某玩家构建玩家专属副本时，按条目在数组中的顺序检查每个条目的 `visibility_command`：
  - 空/未设置：条目可见。
  - 非空：以该玩家为命令源解析并执行；命令执行结果**恰好等于 `1`** 时条目保留，其它结果（`0`、`2`、失败、语法错误、抛出异常等）或执行失败时条目被移除。
- 只有保留下来的条目才继续检查它的 `options`；每个选项独立遵循同样规则（空条件直接保留，非空必须结果等于 `1`）。
- 命令输出被抑制；命令失败/语法错误会记录到服务端日志，玩家看到的只是该条目或选项被隐藏。
- 界面实际显示的是过滤后的专属副本；被隐藏的条目/选项不会出现在这份副本及对话流程中。再次提醒：这不是保密边界，登录/重载同步仍含完整 JSON，见第 1 节说明。

常用写法：

```json
"visibility_command": "execute if entity @s[tag=rcd_vip]"
```

```json
"visibility_command": "execute if score @s rcd_stage matches 2.."
```

```json
"visibility_command": "execute if predicate ringclouddialog:is_night"
```

> 条件命令必须返回成功计数 `1`。`execute if ...` 成功时返回 1、失败时返回 0；如果一条命令成功但返回了多个结果（如 `execute as @a if ...` 同时命中多人并返回 2），仍然按“不等于 1”处理。若结果可能是多值，请加 `limit=1` 或改写为 `execute if ... run return 1` 等方式确保结果恰好为 1。

### 6.2 条目级条件的断链问题

条目级 `visibility_command` 会**把整个条目从副本中删除**，不是“进入时跳过并自动去下一条”。因此：

- 其他条目里 `"next": "hidden_entry"` 会指向不存在的条目 → 推进时提前结束。
- 其他条目里选项 `"target": "hidden_entry"` 会指向不存在条目 → 点选后报目标不存在。
- 若想“隐藏整个分支”，请在通往该分支的选项/前置条目上写配套条件，或为每个分支设计各自可达的路径。

优先把条件写到**选项**上（只隐藏该选项，不影响条目其他流程）。例如：

```json
{
  "id": "ask",
  "text": "要领取奖励吗？",
  "options": [
    {
      "text": "领取奖励",
      "target": "reward",
      "visibility_command": "execute if entity @s[tag=rcd_vip]"
    },
    { "text": "算了", "target": "bye" }
  ]
}
```

## 7. `allowSkip`、Ctrl 快进与全局策略

- 每个条目默认 `allowSkip = true`（KubeJS `.allowSkip()` 也是默认行为，`.allowSkip(false)` 禁用）。将某条设为 `false` 可避免玩家按住 Ctrl 直接跳过它。
- 按住 Ctrl（左或右 Ctrl）时，如果当前条目**没有可见选项**、条目允许跳过且全局 `ringclouddialog.system.allowSkipDialog=true`，界面会走快进：停止自动播放/当前音频，执行该条目命令并进入下一条。
- 带选项的条目无法用 Ctrl 跳过：玩家必须点选。打开的条目若带选项，自动播放也会停止。
- **服务端全局关闭**：当服务端 `allowSkipDialog = false` 时，服务器生成玩家专属副本时会把副本中每个条目的 `allowSkip` 都设为 `false`；即使脚本或 JSON 里写 `true`，本模组正常下发的这份副本也不会允许 Ctrl 快进。客户端界面还会读本地的 `allowSkipDialog` 配置，因此本地关闭同样不会快进。这属于正常流程的服务端约束，不是反作弊保证。
- 快进仅适用于普通文本条目，不会自动执行选项或代替选项命令。

## 8. `allowClose` 与 ESC

- 对话 Builder / JSON 的 `allowClose` 默认是 `false`：主对话界面按 ESC 不会关闭或跳过对话（按键被消费）。
- `allowClose=true`（KubeJS：`.allowClose()` / `.allowClose(true)`）：按 ESC 打开确认界面。
  - 选择“否”返回对话，不改变当前条目。
  - 选择“是”：先执行**当前条目**的 `command`/`commands`；再沿当前条目的 `next` 关系（没有显式 `next` 时按顺序）遍历后续可达条目的命令并执行；然后关闭对话。它**不会遍历并执行选项分支上的选项命令**，也不等于“选择任意选项”。
- 在历史界面按 ESC 不会关闭对话，而是返回当前对话；见[操作与界面交互](Controls-and-History.md)。
- 普通文本推进到 `endDialog` 或最后一条时，对话由流程正常关闭；这与 ESC 确认关闭是两条不同的路径，后者才会额外执行剩余链命令。

## 9. 对话 ID 与条目 ID

- `/dialog show`、`/dialog <entity> show`、`/dialog list` 使用的 ID 是 `DialogSequence.id`（KubeJS `event.create('id')`）。
- 条目 `id` 只在所属对话内部有意义，用来填写 `start`、`next`、选项 `target`。
- 数据文件可以复制改名，但若没有改 `id` 仍会被认作同一个对话（后载入者覆盖，顺序不应依赖）。对话很多时建议文件名称与 `id` 一致便于排查。

---

[← 数据包 JSON](Dialog-JSON.md) · [Wiki 首页](Home.md) · [外观与动画 →](Appearance-and-Animation.md)
