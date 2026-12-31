// RingCloudDialog 1.1.0 声明式 KubeJS 示例（推荐）。
// Copy this file into <game directory>/kubejs/server_scripts/ and run /reload.
// DialogEvents is available only to KubeJS server scripts.
DialogEvents.registry(event => {
  event.create('kjs_welcome', 'welcome', {
    title: 'KubeJS 欢迎对话',
    description: '由 1.1.0 声明式语法创建',
    allowClose: true,
    entries: {
      welcome: {
        speaker: Text.gold('RCD'),
        text: '你好，@i！这段对话由 KubeJS 服务端脚本创建。',
        next: 'choice',
        portrait: { path: 'leaf.png', position: 'LEFT', brightness: 1.0, animation: 'FADE_IN', size: 1.25 },
        background: { path: 'background.png', renderOption: 'FILL', animation: 'FADE_IN' },
        audio: 'hello',
        displayItem: ['minecraft:diamond', 2],
        command: ['say rcd_welcome_read', 'say rcd_entry_command']
      },
      choice: {
        speaker: 'RCD',
        text: '要看看脚本对话的分支吗？',
        options: [
          {
            text: Text.aqua('当然'),
            next: 'accepted',
            command: 'say rcd_option_chosen'
          },
          { text: '下次吧', next: 'declined' }
        ]
      },
      accepted: {
        text: '选项命令已执行，对话到此结束。',
        allowSkip: true,
        endDialog: true
      },
      declined: {
        speaker: 'RCD',
        text: '随时欢迎再来。',
        endDialog: true
      }
    }
  });
});
