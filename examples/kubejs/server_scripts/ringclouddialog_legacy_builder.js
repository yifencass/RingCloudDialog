// RingCloudDialog 1.0.0 链式 Builder 示例（1.1.0 仍完整兼容）。
// Copy this file into <game directory>/kubejs/server_scripts/ and run /reload.
// DialogEvents is available only to KubeJS server scripts.
DialogEvents.registry(event => {
  const welcome = event.create('kjs_welcome_legacy')
    .title('KubeJS 欢迎对话（1.0.0 语法）')
    .description('由服务端脚本注册的兼容示例')
    .start('hello')
    .allowClose();

  welcome.addEntry('hello')
    .speaker(Text.gold('RCD'))
    .text('你好，@i！这段对话由 KubeJS 服务端脚本创建。')
    .portrait('leaf.png', 'LEFT', 1.0, 'FADE_IN', 1.25)
    .background('background.png', 'FILL', 'FADE_IN')
    .audio('hello')
    .displayItem('minecraft:diamond', 2)
    .command('say rcd_welcome_read')
    .next('choice');

  const choice = welcome.addEntry('choice')
    .speaker('RCD')
    .text('要看看脚本对话的分支吗？');
  choice.option(Text.aqua('当然'), 'accepted')
    .command('say rcd_option_chosen');
  choice.option('下次吧', 'declined');

  welcome.addEntry('accepted')
    .text('选项命令已执行，对话到此结束。')
    .allowSkip()
    .endDialog();

  welcome.addEntry('declined')
    .speaker('RCD')
    .text('随时欢迎再来。')
    .endDialog();
});
