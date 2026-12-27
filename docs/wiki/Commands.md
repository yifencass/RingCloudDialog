# 命令参考

[← Wiki 首页](Home.md) · [配置参考](Configuration.md) · [流程、条件与命令执行](Flow-and-Conditions.md) · [KubeJS 脚本语法](KubeJS-Scripting.md)

## 1. 命令树

根命令为 `/dialog`，要求执行者拥有权限等级 **2（OP）**：

```text
/dialog
/dialog help
/dialog show <dialog_id>
/dialog <entity> show <player> <dialog_id>
/dialog reload
/dialog list
```

参数说明：

- `<dialog_id>`：对话在数据包 JSON 的 `id` 字段，或 KubeJS Builder `event.create(id)` / `.addEntry(id)` 对应的对话 ID。它是地图的键，**不是**文件名，也不是条目 ID。
- `<entity>`：Minecraft 实体选择器或实体参数；在命令补全/语法层面可以是任意已加载实体。它的位置、维度、名称和选择器上下文会成为对话命令的说话者上下文。
- `<player>`：必须是一名**在线玩家**（`EntityArgument.player()`）。

## 2. `/dialog help`

```mcfunction
/dialog
/dialog help
```

显示各子命令的用法。执行者仍需拥有权限等级 2。

## 3. `/dialog show <dialog_id>`

```mcfunction
/dialog show "test_dialog"
/dialog show test_dialog
```

- 向**执行命令的玩家自己**显示对话。
- 必须由玩家执行；如果由服务器控制台、命令方块或非玩家实体执行，会返回“此命令只能由玩家执行”类的失败提示，而不会发给任何人。
- 内部路径：取得对话深拷贝 → `createPlayerSpecificSequence` 生成玩家专属副本 → 通过 `ShowDialogPacket` 只发给该玩家 → 客户端弹窗。
- 对话不存在时返回带 ID 的失败提示（`ringclouddialog.command.show.dialog_not_found`）；命令方块/控制台可查看返回消息。

## 4. `/dialog <entity> show <player> <dialog_id>`（实体说话者）

```mcfunction
# 最近的村民作为说话者，向最近的玩家展示“test_dialog”
/dialog @e[type=minecraft:villager,limit=1,sort=nearest] show @p "test_dialog"

# 服务器控制台/命令方块：用实体选择器指定说话者和目标在线玩家
dialog @e[type=minecraft:armor_stand,limit=1,sort=nearest] show Steve "test_dialog"
```

- 向**指定的在线玩家**发送对话，并记录一个说话者实体。
- 可由玩家、控制台、命令方块等任意拥有权限 2 的源执行，只要选择器能解析出目标实体与在线玩家。
- 使用 `ShowDialogWithEntityPacket`：除过滤后的对话 JSON 外，还附带说话者实体的网络实体 ID。
- 如果说话者实体之后死亡、被卸载或离开了该玩家的客户端世界，`getCurrentSpeakerEntity()` 返回 `null`，执行命令时自动回退为由玩家执行。

### 4.1 对话内命令由谁执行？

条目命令与选项命令分两步：

1. **客户端**：玩家推进文本/点击选项时，客户端 `DialogManager.executeCommands` 把每条非空命令发给服务端。
2. **服务端**：`ExecuteServerCommandPacket` 处理命令。
   - 若对话带有有效的说话者实体 ID：服务端以该实体构造命令源执行，权限等级固定为 2，并抑制命令输出广播。
   - 没有实体说话者（普通的 `/dialog show`），或实体已不存在/不在此维度：回退到玩家自己的命令源。

实体命令源大致包含：

```java
new CommandSourceStack(
    executorEntity,                    // 命令执行者实体
    executorEntity.position(),         // 位置
    executorEntity.getRotationVector(),// 朝向
    sender.serverLevel(),              // 所在维度
    Commands.LEVEL_GAMEMASTERS,        // 权限等级 2
    executorEntity.getName().getString(),
    executorEntity.getDisplayName(),
    server,
    executorEntity
).withSuppressedOutput();
```

因此，在村民/盔甲架上下文里，`execute positioned as @s run ...`、`loot spawn ~ ~ ~ ...`、`tellraw @a ...` 等命令会以该实体为中心/以它为执行者；但 `say` 等使用执行者名称的命令会显示实体名。**权限等级固定为 2**意味着对话命令能执行 OP 级操作，无论说话者实体本身是什么；请只让可信数据包/脚本定义对话命令。

### 4.2 与 `visibility_command` 的区别

`visibility_command` 是服务端在生成玩家专属对话副本时的筛选条件，始终使用**目标玩家**的命令源和服务器 OP 权限等级执行，输出被抑制；不会因为对话通过实体展示而改为在实体处执行。详见[流程、条件与命令执行](Flow-and-Conditions.md#6-visibility_command-可见性过滤)。

## 5. `/dialog reload`

```mcfunction
/dialog reload
```

- 让服务端从资源管理器重新加载所有 `data/ringclouddialog/dialogs/*.json`。
- 保留由 KubeJS `DialogEvents.registry` 注册的脚本对话；JSON 重载与脚本注册表合并的方式见下文。
- 将重载后的**全部**对话 JSON（数据包 + 当前脚本注册表）同步给所有在线玩家。
- 若当前没有任何对话：仍发送空同步包，并给出“没有可同步对话”的提示。
- 成功消息会广播给管理员（`broadcastToAdmins=true`）。
- **不会**重新执行 KubeJS 脚本。修改 JS 后请使用原版 `/reload`（或重启服务器）；只用 `/dialog reload` 时脚本注册表仍是上一次脚本加载的结果。

## 6. `/dialog list`

```mcfunction
/dialog list
```

- 列出当前服务端已加载的每个对话 ID 与标题。
- 由玩家执行时：服务端通过 `ListDialogsPacket` 发送 ID/标题列表，客户端弹出列表界面（对话阅读中应先用 `/dialog` 命令提示查看）。
- 由控制台/其他非玩家源执行时：直接向命令源发送聊天文本，每行 `- <id> (<title>)`。
- 权限不足时无输出并返回失败。

## 7. 权限与自动化示例

- 没有权限等级 2 的玩家不能执行任何 `/dialog` 子命令，但**可以正常观看**由 OP、命令方块或脚本发给他们的对话。
- 命令方块可用：`dialog @e[type=minecraft:villager,sort=nearest,limit=1] show @p[limit=1] "test_dialog"`。
- 数据包函数中可写多行 `/dialog ...`；请确保选择器在该函数执行时能选到目标实体/玩家。
- 控制台直接输入命令时不需要前导 `/`（游戏内聊天栏需要 `/`）。

## 8. 命令执行时序提醒

- 条目命令通常在**离开该条目**时执行（空格推进、点击推进、自动播放到点、Ctrl 跳过、确认退出时剩余命令）。
- 选项命令在**点击该选项**时执行，然后跳转到选项的 `target`。
- 命令字符串里**不要写开头的 `/`**。网络包发送原字符串，服务端用 `performPrefixedCommand` 执行（它负责补上 `/`）；写了 `//say ...` 会被当成无效/不同命令。
- 超时/被服务端拒绝的连接自然无法执行命令；多人环境中不要把“客户端确认退出后执行剩余命令”当作防作弊保证，见[操作与界面交互](Controls-and-History.md#5-esc-与关闭确认allowclose)。

## 9. 相关命令：原版 `/reload` 与 KubeJS

| 目标 | 使用 |
| --- | --- |
| 只重读数据包对话 JSON 并同步 | `/dialog reload` |
| 重新加载 KubeJS 服务端脚本并触发 `DialogEvents.registry` | 原版 `/reload`（或重启） |
| 同时需要两者最新内容 | 先 `/reload`，必要时再 `/dialog reload` |
| 查看当前有哪些对话 | `/dialog list` |

---

[← Wiki 首页](Home.md) · [配置参考 →](Configuration.md) · [流程、条件与命令执行](Flow-and-Conditions.md) · [KubeJS 脚本语法](KubeJS-Scripting.md)
