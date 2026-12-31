# KubeJS 新手教程：写出你的第一段对话

[← Wiki 首页](Home.md) · [快速开始](Getting-Started.md) · [KubeJS 完整参考](KubeJS-Scripting.md) · [常见问题与排错](FAQ-and-Troubleshooting.md)

**写在最前面**：这篇教程面向**第一次接触 KubeJS 脚本、也第一次接触 RingCloudDialog（RCD）对话脚本**的玩家。你不需要会 Java，也不需要先学会写数据包；只要认识 `{ }`、圆括号、单引号，照着例子一步一步改，就能做出带分支、条件、奖励和图片的对话。

本教程的写法参考了 MC百科上的 [《KubeJS6 面向新手的配方魔改教程》](https://www.mcmod.cn/post/3160.html)：先说“要做什么”，再给出能直接复制的代码，最后解释每一行。那篇教程讲的是 KubeJS 本体和配方修改，**本页讲的是 RCD 的 `DialogEvents`**。如果你已经看过那篇教程，可以把这里的脚本看成同一个思路换了一个事件名。需要速查完整参数或查报错时，再翻 [KubeJS 脚本对话参考](KubeJS-Scripting.md)。

本文对应当前版本 **RingCloudDialog 1.1.0-1.21.1**，使用 KubeJS `2101.7.2`。

> **1.1.0 更新提示：** 本教程正文沿用 1.0.0 引入的链式 Builder 写法，它在 1.1.0 中**仍然完整可用**，所以教程中的代码不需要修改。1.1.0 还新增了更简洁的**声明式语法**（`event.create(对话ID, 起始条目ID, { entries: { ... } })`），适合像写剧本一样一次描述整个对话；想直接学新写法请看 [KubeJS 声明式语法](KubeJS-Declarative-Syntax.md)。两种语法可以在同一个 `DialogEvents.registry` 中混用。

---

## 1. 先弄明白：我们在用什么

### 1.1 KubeJS 是什么

KubeJS 是 Minecraft 常用的魔改模组，可以用 JavaScript 添加、修改或删除配方、物品、事件等。KubeJS 会读取游戏目录里的脚本，并在合适的时机运行它们。

这里我们会用到它的两个部分：

- **服务端脚本**：放在 `kubejs/server_scripts/` 里的 `.js` 文件，只在服务端执行。
- **Rhino JavaScript**：KubeJS 使用的脚本语言。语法和常见教程里的 JavaScript 很像，例如变量、函数、数组和 `forEach` 都可以使用。

### 1.2 RCD 提供了什么

RCD 给 KubeJS 的服务端脚本增加了一个事件组：`DialogEvents`。

你可以把它理解成 KubeJS 自带事件之外的一个新“钩子”：

```js
DialogEvents.registry(event => {
  // 在这里创建对话
});
```

每当服务端脚本被加载时，KubeJS 都会执行这个大括号里的内容。你在这里面写好“谁、在什么时候、说什么、让玩家选什么”，世界里的玩家就可以用 `/dialog show <对话ID>` 打开它。

> **注意：`DialogEvents` 只存在于服务端脚本。** 不要把它放进 `startup_scripts` 或 `client_scripts`，那里会提示 `DialogEvents is not defined`。

### 1.3 不装 KubeJS 可以吗

可以。RCD 只是在**编译时**引用了 KubeJS 的 API，并没有把它设成必需前置：

- 只用数据包 JSON 对话：只需要安装 RingCloudDialog。
- 想用 `DialogEvents` 写对话：在整合包或服务器里额外安装 KubeJS。

这篇教程默认你已经装好了两者。

---

## 2. 动手前的准备

### 2.1 准备清单

- Minecraft **1.21.1**、**NeoForge**。
- **RingCloudDialog** 和 **KubeJS** 都已安装。
- 单人游戏已经开启命令权限，或者你是服务器的 OP：后面要使用 `/reload`、`/dialog`、`/tag`、`give` 等命令。
- 一个好用的文本编辑器，例如 VS Code 或记事本；保存为 **UTF-8 编码**，文件名以 `.js` 结尾。新手的第一个文件建议用英文名，例如 `first_dialog.js`。

不需要为了本教程额外安装 ProbeJS。它可以帮助你补全 KubeJS 自身的 API，但不是运行 RCD 对话脚本的前置条件。

### 2.2 找到脚本文件夹

在**游戏目录**（如果你要发给服务器，就是服务器的根目录）里找 `kubejs` 文件夹，再进入 `server_scripts`：

```text
<游戏目录>/
└─ kubejs/
   └─ server_scripts/
      └─ first_dialog.js   ← 脚本放在这里
```

不同启动器里 `<游戏目录>` 的位置不一样：

- 官方启动器通常是 `.minecraft`，版本隔离时位于 `versions/<版本名>/` 下。
- 整合包通常就是整合包实例目录。
- 本仓库的开发环境是 `run/`，所以开发时路径是 `run/kubejs/server_scripts/`。

如果 `kubejs/server_scripts/` 不存在，先启动一次装好 KubeJS 的游戏，它通常会自动生成这些目录；也可以自己新建，注意文件夹名字不要拼错。

### 2.3 改完脚本以后怎么重载

写进文件之后还不算生效。回到游戏或服务器控制台，执行：

```mcfunction
/reload
```

它会让服务端重新载入数据包，也会让 KubeJS **重新运行服务端脚本**，于是你的 `DialogEvents.registry` 会再次执行。

> `/dialog reload` 和 `/reload` 不一样：前者只重读数据包里的 JSON 对话，**不会重跑 KubeJS 脚本**。改脚本以后请用 `/reload`。

---

## 3. 第一步：让第一段对话出现

在 `server_scripts/` 里新建 `first_dialog.js`，把下面整段放进去并保存：

```js
DialogEvents.registry(event => {
  const dialog = event.create('first_dialog')
    .title('我的第一段对话');

  dialog.addEntry('hello')
    .speaker('向导')
    .text('你好，@i！欢迎来到我的世界。');

  dialog.addEntry('goodbye')
    .speaker('向导')
    .text('今天就先聊到这里吧，下次见。');
});
```

然后按顺序做：

1. 在游戏里输入 `/reload`，等重载结束。
2. 输入 `/dialog list`，列表里应该能看到 `first_dialog (我的第一段对话)`。
3. 输入 `/dialog show first_dialog`，对话框就出现了。
4. 按空格或点击推进文字，看完 `hello` 会自动进入 `goodbye`；最后一条看完再推进就结束了。

### 3.1 这几行分别在做什么

```js
DialogEvents.registry(event => {
  // ...
});
```

这是最外层的基本框架。`event => { ... }` 是一个函数，KubeJS 在准备注册服务端对话时调用它。以后每一段新脚本，最先写的都是这一行；对话内容全部放在它的大括号里面。

```js
const dialog = event.create('first_dialog')
  .title('我的第一段对话');
```

`event.create('first_dialog')` 创建一段新对话，括号里的 `first_dialog` 是**对话 ID**。把它存进 `dialog` 这个变量，后面还要反复用它。`.title(...)` 给这段对话起一个给人看的标题，会显示在 `/dialog list` 里。

```js
dialog.addEntry('hello')
  .speaker('向导')
  .text('你好，@i！欢迎来到我的世界。');
```

`dialog.addEntry('hello')` 添加一个**条目**，可以理解为剧本里的一“句”或一“幕”。括号里的 `hello` 是条目 ID，只在当前这段对话里使用。

- `.speaker('向导')`：左上角的说话者名字。
- `.text('...')`：对话正文。
- `@i` 是一个简单的占位符，会替换成当前玩家的名字。它不是通用模板语法。

接着又调用了一次 `dialog.addEntry('goodbye')`。这里**必须再写一次 `dialog.addEntry`**，因为上一行链式调用返回的是条目 Builder，而不是对话 Builder；条目 Builder 上没有 `addEntry` 方法。

### 3.2 为什么看完第一句会进入第二句

上面的代码没有写跳转，但对话仍然从 `hello` 走到了 `goodbye`。原因是：

- 没有用 `.start(...)` 指定起点时，默认从**最先添加的条目**开始。
- 没有用 `.next(...)` 指定下一站时，默认走到**按添加顺序的下一条**。
- 已经是最后一条时，推进后结束对话。

初学者最常见的两个错误都和这个默认规则有关：**在条目 Builder 上继续调用 `.addEntry`**，以及**在分支末尾忘记结束，结果顺着顺序跑到别的分支**。后面的例子都会避开它们。

---

## 4. 第二步：让对话有选择、有跳转

光是一路按空格还不够像视觉小说。下面给向导加一个问题，让玩家选择“准备好了”或“再等等”。

把下面的脚本保存成 `server_scripts/first_branch.js`（也可以直接替换上一节文件的内容）：

```js
DialogEvents.registry(event => {
  const dialog = event.create('first_branch')
    .title('第一次做选择')
    .start('start')
    .allowClose();

  dialog.addEntry('start')
    .speaker('向导')
    .text('前面的路有点长，你准备好了吗？')
    .next('question');

  const question = dialog.addEntry('question')
    .speaker('向导')
    .text('告诉我你的答案。');

  question.option('准备好了', 'ready')
    .command('say rcd_ready');
  question.option('再等等', 'wait');

  dialog.addEntry('ready')
    .speaker('向导')
    .text('很好，那就出发吧！')
    .endDialog();

  dialog.addEntry('wait')
    .speaker('向导')
    .text('没关系，我先在这里等你。')
    .endDialog();
});
```

输入 `/reload`，再输入 `/dialog show first_branch` 试一试。

### 4.1 `.start(...)`、`.next(...)` 和 `.allowClose()`

这三个方法都写在**对话 Builder**或**条目 Builder**上：

- `.start('start')`：明确指定从 `start` 条目开始。这里其实不写也会从第一条开始，但条目多了以后显式写出来更清楚，也不怕以后调整顺序。
- `.next('question')`：看完 `start` 后明确跳到 `question`。不写时默认找按顺序添加的下一条。
- `.allowClose()`：允许玩家按 ESC 请求关闭对话。不写时默认不允许 ESC 关闭。确认关闭的行为见[操作与界面交互](Controls-and-History.md)。

起点、下一站和选项目标必须是**同一段对话里真实存在的条目 ID**。把 `'question'` 拼成 `'questoin'`，脚本构建这段对话时就会失败，这个对话不会出现在列表里。

### 4.2 给条目加选项

```js
const question = dialog.addEntry('question')
  .speaker('向导')
  .text('告诉我你的答案。');

question.option('准备好了', 'ready')
  .command('say rcd_ready');
question.option('再等等', 'wait');
```

`const question = dialog.addEntry('question')...;` 把选择条目的 Builder 存进变量 `question`。

- `question.option('准备好了', 'ready')` 添加一个显示为“准备好了”的选项，点击后前往 `ready` 条目。
- `.option(...)` 返回的是**选项 Builder**，可以在后面接 `.command(...)`、`.visibilityCommand(...)` 等。
- 添加第二个选项时，要再次对 `question` 调用 `question.option('再等等', 'wait')`，而不是在第一个选项 Builder 后面继续 `.option(...)`。

带选项的条目会停下来等玩家点选，不能用按空格或自动播放直接跳过。点击“准备好了”时，会先执行选项上的 `say rcd_ready`，再进入 `ready` 条目。

### 4.3 命令：可以做什么，什么时候执行

RCD 的命令字段里要写**不带前导斜杠 `/` 的命令**，例如：

```js
.command('say rcd_ready')
.command('give @s minecraft:bread 3')
```

如果写成 `'/say rcd_ready'`，命令执行会出错，所以只写 `say ...` 即可。

命令主要有几种触发时机：

| 写在哪里 | 什么时候执行 |
| --- | --- |
| 普通条目的 `.command(...)` | 玩家推进这个条目、要前往下一站之前 |
| 选项的 `.command(...)` | 玩家点击这个选项时，在进入目标条目之前 |
| `.visibilityCommand(...)` | 服务端给玩家准备“专属对话副本”时，用来判断显示不显示 |

`@s` 是 Minecraft 命令里的“命令执行者”。用 `/dialog show first_branch` 打开对话时，命令由玩家执行，所以 `give @s minecraft:bread 3` 会把面包发给玩家。`@i` 只是显示文本里的玩家名占位符，不要把它写进命令里当选择器。

### 4.4 为什么每个结局都写了 `.endDialog()`

最后的 `ready` 和 `wait` 都是分支的结尾。如果只写 `.text(...)` 不写 `.endDialog()`，那么看完 `ready` 后，对话会继续按添加顺序落到 `wait`，结果两个分支的台词都看了。

`.endDialog()` 的意思是：**离开这个条目后直接结束整段对话**，它的优先级比 `.next(...)` 高。给每个结局都加上 `.endDialog()` 是最省心的写法。

---

## 5. 第三步：完整的小例子——神秘商人的小店

现在把前面学过的东西拼起来，写一个可以直接玩的脚本：商人卖面包；只有带指定标签的玩家才能看到“老朋友礼物”选项；每个选择都会给对应的东西或结束对话。

在 `server_scripts/` 下新建 `merchant.js`，放入下面的内容：

```js
DialogEvents.registry(event => {
  const merchant = event.create('kjs_merchant')
    .title('神秘商人的小店')
    .description('新手教程：选项、条件与命令')
    .start('greet')
    .allowClose();

  merchant.addEntry('greet')
    .speaker(Text.gold('神秘商人'))
    .text('欢迎光临，@i！今天有刚烤好的面包，还有一份给老朋友的礼物。')
    .next('shop');

  const shop = merchant.addEntry('shop')
    .speaker(Text.gold('神秘商人'))
    .text('你想带走什么？');

  shop.option(Text.green('买 3 个面包'), 'bought_bread')
    .command('give @s minecraft:bread 3');

  shop.option(Text.aqua('领取老朋友礼物'), 'vip_gift')
    .visibilityCommand('execute if entity @s[tag=rcd_vip]')
    .command('give @s minecraft:diamond 1');

  shop.option('下次再说', 'leave');

  merchant.addEntry('bought_bread')
    .speaker(Text.gold('神秘商人'))
    .text('面包拿好，@i。祝你一路顺风！')
    .endDialog();

  merchant.addEntry('vip_gift')
    .speaker(Text.gold('神秘商人'))
    .text('原来是老朋友！这颗钻石收下吧。')
    .endDialog();

  merchant.addEntry('leave')
    .speaker(Text.gold('神秘商人'))
    .text('没关系，欢迎下次再来。')
    .endDialog();
});
```

仓库里也放了一份内容相同的可直接复制脚本：[beginner_merchant.js](../../examples/kubejs/server_scripts/beginner_merchant.js)。

### 5.1 先做普通测试

1. 输入 `/reload`。
2. 输入 `/dialog show kjs_merchant`。
3. 阅读欢迎语，按空格或点击进入商店。
4. 这时应该能看到两个或三个选项：
   - `买 3 个面包`：点击后收到 3 个面包，商人道别，对话结束。
   - `下次再说`：点击后直接道别，对话结束。
   - `领取老朋友礼物`：**现在还没看到？这是正常的**，下一小节就让它会显示。

### 5.2 用标签解锁“隐藏选项”

在聊天栏里先给自己加一个标签：

```mcfunction
/tag @s add rcd_vip
```

然后重新用 `/dialog show kjs_merchant` 打开对话，进入商店条目。此时应该能多看到一个蓝色的“领取老朋友礼物”选项，点击后会获得一颗钻石。

想把条件关掉，可以执行：

```mcfunction
/tag @s remove rcd_vip
```

再次打开对话，这个选项就消失了。

对应代码是：

```js
shop.option(Text.aqua('领取老朋友礼物'), 'vip_gift')
  .visibilityCommand('execute if entity @s[tag=rcd_vip]')
  .command('give @s minecraft:diamond 1');
```

`visibilityCommand` 并不是什么神秘开关，它只是一条服务端命令。RCD 在把对话发给玩家之前会执行它：**返回值恰好等于 `1`，选项才显示；返回 `0`、命令失败或返回别的数字，选项就不显示。**

`execute if entity @s[tag=rcd_vip]` 查询“执行命令的玩家有没有 `rcd_vip` 标签”：有标签时成功（结果 1），没有时条件不成立（结果 0）。所以这行代码把“有没有标签”变成了“选项显示不显示”。

在点击选项之前，标签条件已经决定了你要收到哪些选项。刚加完或刚删完标签，需要**重新打开对话**才能看到新的结果。

### 5.3 给新手的几个条件使用提醒

- 条件始终是**服务端以玩家为命令源**检查的，不是让玩家在聊天栏输入一遍。上面这条命令使用的是 `@s`，它指当前这名玩家。
- 命令必须能成功解析，并且返回值必须是 1。拼错了或者没有权限，都会让对应选项被隐藏，同时可能只在日志里留下警告。
- **给玩家留一个永远可见的选项。** 如果一个带选项的条目里所有选项都被隐藏了，它就会变成没有选项的普通条目，按空格或点击会继续按 `.next(...)` 或条目顺序往下走。像例子里“下次再说”这样不加条件的选项，就是安全出口。
- `visibilityCommand` 只是显示与流程控制，**不是保密手段**。不要把秘密口令、不该让客户端知道的信息写进条件命令或对话正文里。
- 按条件隐藏**整个条目**时，如果别的 `.next(...)` 或选项还指向它，那个链接就会断开。新手建议先只用“选项级条件”，把不满足条件的玩家引导到普通分支。

### 5.4 `Text.gold(...)`、`Text.green(...)`、`Text.aqua(...)` 是什么

它们是 KubeJS 提供的文本组件 API，不是 RCD 新增的语法。你可以：

- 全部用普通字符串，例如 `.speaker('神秘商人')`、`.text('...')`，这是最简单的写法。
- 在 `.speaker(...)`、`.text(...)`、`.option(...)` 的文本位置放 `Text.gold('...')`、`Text.green('...')`、`Text.aqua('...')` 之类带颜色的文本组件。

同一段对话里，说话者、正文和选项都可以用普通字符串，也可以混用 `Text.*`。`@i` 在这些文本里同样会替换成玩家名。

---

## 6. 第四步：给对话放图片和展示物品

纯文字已经能用了。接下来让画面更像视觉小说。

下面的脚本会使用 RCD **自带资源里已有的**示例立绘、背景和原版物品，不要求你先准备图片。把代码放进 `server_scripts/showcase.js`：

```js
DialogEvents.registry(event => {
  const showcase = event.create('kjs_showcase')
    .title('外观演示')
    .allowClose();

  showcase.addEntry('scene')
    .speaker(Text.gold('向导'))
    .text(Text.aqua('立绘、背景和物品展示可以一起出现。'))
    .portrait('leaf.png', 'LEFT', 1.0, 'FADE_IN', 1.25)
    .background('background.png', 'FILL', 'FADE_IN')
    .displayItem('minecraft:diamond', 1)
    .endDialog();
});
```

保存后 `/reload`，再用 `/dialog show kjs_showcase` 打开。你会发现左侧出现了立绘，背后有背景，对话框上方展示了一颗钻石，文字还是彩色的。

### 6.1 把示例图片换成自己的图片

RCD 为创作者准备了游戏目录下的 `RCDialog` 文件夹：

```text
<游戏目录>/RCDialog/
├─ portraits/              放立绘 PNG
├─ backgrounds/            放背景图片 PNG
├─ dialog_background/      放对话框底图，固定命名为 background.png
└─ audio/                  放对话音频 OGG Vorbis
```

例如你要换一张自己的立绘：

1. 准备一张 PNG 图片，命名为 `guide.png`。
2. 把它放到 `<游戏目录>/RCDialog/portraits/guide.png`。
3. 把代码里的 `.portrait('leaf.png', ...)` 改成 `.portrait('guide.png', ...)`。
4. `/reload` 后重新打开对话。

同理，`.background('my_cg.png', ...)` 会先找 `<游戏目录>/RCDialog/backgrounds/my_cg.png`；找不到时才会回退到资源包或内置图片。子文件夹也可以，例如 `.portrait('chapter1/guide.png', ...)` 对应 `RCDialog/portraits/chapter1/guide.png`。图片只支持 PNG；本地音频只支持 OGG Vorbis，而且路径里不能使用 `..` 跳出固定文件夹。

### 6.2 `.portrait(...)` 的参数怎么读

例子里的写法是：

```js
.portrait('leaf.png', 'LEFT', 1.0, 'FADE_IN', 1.25)
```

从左到右依次是：

| 参数 | 例子里 | 含义 |
| --- | --- | --- |
| 图片路径 | `'leaf.png'` | 相对 `RCDialog/portraits/` 的名称 |
| 位置 | `'LEFT'` | `LEFT`、`CENTER` 或 `RIGHT` |
| 亮度 | `1.0` | 通常 `0.0` 到 `1.0`，`1.0` 为正常亮度 |
| 入场动画 | `'FADE_IN'` | 淡入；也可以写 `NONE`、`SLIDE_IN_FROM_BOTTOM`、`BOUNCE` |
| 大小 | `1.25` | 默认 `1.0`，模型限制在 `0.0` 到 `5.0` |

这些参数从左到右都可以省略。例如 `.portrait('guide.png')` 表示右侧、正常亮度、无动画、大小 1.0；`.portrait('guide.png', 'CENTER')` 只指定位置。完整重载见 [KubeJS 参考的立绘部分](KubeJS-Scripting.md)。

### 6.3 背景和展示物品

```js
.background('background.png', 'FILL', 'FADE_IN')
```

依次是图片路径（相对 `RCDialog/backgrounds/`）、渲染方式、入场动画。渲染方式可选 `FILL`（等比铺满并裁剪）、`FIT`（完整显示）、`STRETCH`（拉伸）、`TILE`（平铺）、`CENTER`（原始大小居中）；动画可选 `NONE`、`FADE_IN`。想换自己的背景，把 `my_cg.png` 放进 `RCDialog/backgrounds/`，然后把路径改成 `'my_cg.png'`。

```js
.displayItem('minecraft:diamond', 1)
```

在对话中展示一个物品图标，第一个参数是物品注册名，第二个是数量。还可以加第三个参数写 SNBT 自定义数据，不过新手先用两参数版本就够了。

**立绘、背景和展示物品都是按条目设置的。** 上一条画的图不会自动带到下一条；如果连续几句都想看到同一张立绘或同一个背景，就要在每个需要它们的条目上分别调用 `.portrait(...)` / `.background(...)`。重复调用 `.portrait(...)` 是追加多张立绘；同一条目重复调用 `.background(...)` 则是最后一次生效。

### 6.4 想放声音？

可以给条目加：

```js
.audio('hello')
```

它会优先寻找 `<游戏目录>/RCDialog/audio/hello.ogg`（省略 `.ogg` 时自动补上），找不到再回退到资源包或内置音效事件。仓库默认**没有**内置 `hello.ogg`，所以不加音频文件时只会在客户端日志里看到找不到声音的提示，不会影响对话继续运行。你要测试声音，就自己准备一个 `.ogg` 文件放进 `RCDialog/audio/`。

图片和音频的完整目录、回退规则和更多动画说明，可以继续读 [资源与音频](Audio-and-Assets.md) 和 [外观与动画](Appearance-and-Animation.md)。

---

## 7. 第五步：用循环少写重复代码

前面每个结局都是手写一遍。如果十个礼物就有十个几乎一样的条目，既累又容易拼错。这时可以用 JavaScript 的**数组**和 `forEach` 循环。

下面的脚本会让玩家从三种礼物里选一份，每一种礼物都有一个选项和一个结局，但结局只需要写一次：

```js
DialogEvents.registry(event => {
  const picker = event.create('kjs_gift_picker')
    .title('挑一份礼物')
    .allowClose();

  const choose = picker.addEntry('choose')
    .speaker('礼盒')
    .text('只能选一份哦。');

  const gifts = [
    { label: '钻石', id: 'diamond', item: 'minecraft:diamond' },
    { label: '面包', id: 'bread', item: 'minecraft:bread' },
    { label: '火把', id: 'torch', item: 'minecraft:torch' }
  ];

  gifts.forEach(gift => {
    choose.option(gift.label, gift.id);

    picker.addEntry(gift.id)
      .speaker('礼盒')
      .text('你选择了' + gift.label + '，收下吧！')
      .command('give @s ' + gift.item + ' 1')
      .endDialog();
  });
});
```

保存为 `gift_picker.js`，`/reload`，再用 `/dialog show kjs_gift_picker` 打开。点哪一项，就会得到对应的礼物。

### 7.1 这段代码为什么能工作

```js
const gifts = [
  { label: '钻石', id: 'diamond', item: 'minecraft:diamond' },
  { label: '面包', id: 'bread', item: 'minecraft:bread' },
  { label: '火把', id: 'torch', item: 'minecraft:torch' }
];
```

这里定义了一个名为 `gifts` 的数组，里面有三个“礼包对象”。每个对象都有三个属性：

- `gift.label`：给玩家看的选项文字。
- `gift.id`：这个礼物结局的条目 ID。
- `gift.item`：要发给玩家的物品 ID。

`gifts.forEach(gift => { ... });` 的意思是：**对数组里的每个礼包，各执行一次大括号里的代码**，当前这个礼包就叫做 `gift`。所以循环一共走了三遍：

| 第几遍 | `gift.label` | `gift.id` | `gift.item` | 实际添加的结局条目 |
| --- | --- | --- | --- | --- |
| 1 | 钻石 | diamond | minecraft:diamond | `diamond` |
| 2 | 面包 | bread | minecraft:bread | `bread` |
| 3 | 火把 | torch | minecraft:torch | `torch` |

每一遍都做两件事：

1. `choose.option(gift.label, gift.id)`：给一开始保存的 `choose` 条目添加一个选项，目标指向当前礼物的结局条目 ID。
2. `picker.addEntry(gift.id)...`：通过对话 Builder `picker` 添加结局条目，设置文字、命令和 `.endDialog()`。

三个字符串用 `+` 拼在一起，就会得到例如 `give @s minecraft:diamond 1` 这样的完整命令。`choose` 是在循环前就保存好的条目 Builder，所以每一轮都能继续给它加选项；而 `picker` 是对话 Builder，每一轮都能添加新条目。

### 7.2 想加第四种礼物怎么办

只需要在 `gifts` 数组里加一行：

```js
{ label: '苹果', id: 'apple', item: 'minecraft:apple' },
```

保存、`/reload`，选项和结局就会自动多出一个。只要每个礼包的 `id` 不重复，并且不要用已经存在的条目 ID，就不会互相覆盖。数组里对象的 `item` 必须是真实存在的物品注册名。

---

## 8. 写更长脚本时的几个好习惯

### 8.1 对话 Builder、条目 Builder、选项 Builder 别拿混

这是新手最容易卡住的地方。记住分工：

```text
DialogEvents.registry(event => { ... })
└─ event.create('对话ID')                 → 对话 Builder，保存成 dialog / merchant / picker
   ├─ .title / .description / .start / .allowClose
   └─ .addEntry('条目ID')                  → 条目 Builder，保存成 question / choose
      ├─ .speaker / .text / .next / .endDialog / ...
      └─ .option(文字, '目标条目ID')        → 选项 Builder
         └─ .command / .commands / .visibilityCommand
```

- 要**添加新条目**：调用保存好的**对话变量**，例如 `dialog.addEntry('new_entry')`。
- 要给**同一条目再加一个选项**：调用保存好的**条目变量**，例如 `question.option('第二个选项', 'other')`。
- 选项后面只能继续写这条选项的命令或条件；它的方法都返回选项自己，不会变成条目或对话。
- `.text(...)`、`.speaker(...)` 等条目设置方法都返回条目自己，所以可以一路链式调用，直到最后接 `.option(...)` 才会换成选项 Builder。

### 8.2 ID 起得清楚一点

对话 ID 和条目 ID 都很重要。建议用英文小写、下划线或短横线，并带上场景前缀：

```js
event.create('merchant_intro')       // 对话 ID
dialog.addEntry('merchant_greeting') // 条目 ID
```

`/dialog show` 后面跟的是**对话 ID**，不是条目 ID。比如本教程里要写 `/dialog show kjs_merchant`，而不是 `/dialog show greet`。

### 8.3 分支结尾要收好

- 普通连续叙述：可以不写 `.next`，让它顺着添加顺序走。
- 有分支或条目顺序比较绕：显式写 `.next('目标ID')`。
- 每个结局分支：写 `.endDialog()`，或者明确写 `.next('想去的条目')`。
- 不想让玩家按 ESC 逃跑，就不要写 `.allowClose()`；需要允许就写在对话 Builder 上。

### 8.4 不同的故事可以放在不同文件

`server_scripts/` 里可以放多个 `.js` 文件，比如 `merchant.js`、`gift_picker.js`。它们会在 `/reload` 时一起执行。对话 ID 和条目 ID 只在各自的对话内需要唯一；不同对话用同一个条目名字（比如 `start`）不冲突。

如果两段脚本真正用了相同的**对话 ID**，后注册的会覆盖先注册的；数据包 JSON 和脚本也用同一套对话 ID。新手建议给自己的脚本 ID 加上个人前缀，避免和别的数据包撞名。

---

## 9. 出问题了？先看这张表

| 现象 / 日志里看到 | 多半是什么原因 | 怎么改 |
| --- | --- | --- |
| `DialogEvents is not defined` | 脚本放进了启动脚本、客户端脚本，或者 KubeJS 没装 | 把文件移到 `kubejs/server_scripts/`，确认 KubeJS 已安装，再 `/reload` |
| `Cannot find function addEntry in object ...DialogEntryBuilder` | 在条目 Builder 后面继续调用了 `.addEntry(...)` | 换成调用保存好的对话变量：`dialog.addEntry('下一个ID')` |
| `Cannot find function option in object ...DialogOptionBuilder` | 在选项 Builder 后面继续调用了 `.option(...)` | 换成调用保存好的条目变量：`question.option('下一个选项', '目标ID')` |
| `already registered in this DialogEvents.registry event` | 同一次注册里有两个 `event.create('同一个ID')` | 给每段对话换不同的对话 ID |
| `already contains an entry with ID` | 同一段对话里两个 `addEntry` 写了同一个条目 ID | 给条目换一个 ID，并同步修改所有指向它的 `.next` / `.option` |
| `/dialog show xxx` 说找不到对话，或 `/dialog list` 里没有它 | 脚本没重载、对话 ID 拼错、构建失败被跳过，或被数据包同名对话覆盖 | 先 `/reload`，再用 `/dialog list` 看准确 ID；检查日志中 `Failed to build KubeJS dialog` 或 KubeJS 脚本报错 |
| 日志提示 `must contain at least one entry`、`start entry ... does not exist`、`points to unknown next entry`、`points to unknown target entry` | 对话没添加条目，或 `.start` / `.next` / `.option` 的目标 ID 不存在 | 对照条目 ID 逐个修正拼写；目标条目必须已经在同一段对话里添加 |
| 改了脚本但游戏里没变化 | 用了 `/dialog reload`，它不重跑脚本 | 用 `/reload` 重跑服务端脚本 |
| 按 ESC 没反应 | 对话没有允许关闭 | 在对话 Builder 上调用 `.allowClose()`；没有这个需求就保持默认 |
| 点选后去了错误的条目或对话提前结束 | 某个分支结尾没写 `.endDialog()`，沿用默认顺序走到了别的条目；或者 `.next` 目标被条件隐藏了 | 给每个结局加 `.endDialog()`；检查 `.next` 目标是否存在且没有被该玩家隐藏 |
| 条件选项不显示 | `visibilityCommand` 返回值不是 1、命令写错，或标签还没加上 | 确认命令不带前导 `/`；检查 `/tag @s add rcd_vip` 这样的前置条件；重新打开对话测试 |
| 对话里的命令没执行 | 命令写了开头的 `/`，或参数写错 | 去掉开头 `/`；先在聊天栏确认命令本身可用（聊天栏要加 `/`） |
| 图片不显示、没有声音 | 文件没放到 `RCDialog/` 对应文件夹，文件名或扩展名不对，或图片不是 PNG / 音频不是 OGG | 检查 `RCDialog/portraits/`、`RCDialog/backgrounds/`、`RCDialog/audio/`；看客户端日志的具体提示 |
| 所有选项突然不见了，按空格却继续了 | 所有选项都被条件隐藏，条目当成普通条目继续了 | 至少留一个不带条件的选项；不要只靠条件选项当唯一出口 |

脚本错误会出现在服务端日志或 KubeJS 的聊天提示里。`.visibilityCommand` 和资源加载的问题往往只在日志里有警告，游戏界面不一定弹出红字，所以测试失败时也要看看日志。

更完整的报错表在 [KubeJS 脚本对话参考 §10](KubeJS-Scripting.md) 和 [常见问题与排错](FAQ-and-Troubleshooting.md)。

---

## 10. 留三个小练习

学编程最快的办法是马上改点东西。下面的练习都能在本文的例子上完成：

1. **改台词**：打开 `first_dialog.js`，把向导的欢迎语改成你自己的话，把 `@i` 放在句子里不同位置，`/reload` 看看效果。
2. **加一个商品**：在神秘商人的 `shop` 条目里加一个“买一个苹果”的选项，点击后给玩家一个 `minecraft:apple`，并添加一个属于它的结局条目。记得在最后写 `.endDialog()`，并让选项的 `targetId` 等于新条目的 ID。
3. **改条件**：把“老朋友礼物”的条件标签从 `rcd_vip` 改成 `merchant_vip`，同时修改游戏里的 `/tag` 命令。验证一下：没有标签时看不到它，有标签后重新打开对话就能看到。
4. **用循环换一批礼物**：把 `kjs_gift_picker` 的 `gifts` 数组改成三种你喜欢的物品，不要改下面的 `forEach`，看看 `/dialog show kjs_gift_picker` 是否自动长出新的选项。

如果你能独立完成前三个练习，就已经掌握了使用 `DialogEvents` 写对话最基本的思路：**创建对话 → 添加条目 → 用选项分支 → 用命令和条件做反馈 → 用 `.endDialog()` 收尾**。剩下的外观参数、文本组件、重载规则和更多 Builder 方法，都可以在参考页里按需查阅。

---

## 11. 接下来读什么

- [KubeJS 脚本对话参考](KubeJS-Scripting.md)：全部 Builder 方法、默认值、重载顺序、同步规则和详细报错。
- [数据包 JSON 参考](Dialog-JSON.md)：不写脚本时，用 JSON 数据包写同样的对话。
- [流程、条件与命令执行](Flow-and-Conditions.md)：`.next`、`endDialog`、可见性命令和“命令由谁执行”的完整规则。
- [外观与动画](Appearance-and-Animation.md) · [资源与音频](Audio-and-Assets.md)：立绘、背景、图片和音频的全部细节。
- [操作与界面交互](Controls-and-History.md)：空格、点击、Ctrl 跳过、ESC、自动播放与历史记录。
- [本教程同款 1.0.0 Builder 示例](../../examples/kubejs/server_scripts/ringclouddialog_legacy_builder.js) · [1.1.0 声明式示例](../../examples/kubejs/server_scripts/ringclouddialog_dialogs.js) · [本教程商人示例](../../examples/kubejs/server_scripts/beginner_merchant.js)
- [Wiki 首页](Home.md) · [常见问题与排错](FAQ-and-Troubleshooting.md)

> 写作参考说明：本教程的行文顺序（先讲概念与准备，再从最小示例逐步扩展到分支、循环和排错）参考了 aeddddd 发表在 MC百科的 [《KubeJS6 面向新手的配方魔改教程》](https://www.mcmod.cn/post/3160.html)。该文是 KubeJS 本体与配方修改教程；本页所有 API、代码和示例均为 RingCloudDialog 的 `DialogEvents` 对话脚本而写。

---

[← Wiki 首页](Home.md) · [快速开始](Getting-Started.md) · [KubeJS 完整参考 →](KubeJS-Scripting.md)
