// RingCloudDialog 新手教程：神秘商人的小店
// 配套文档：docs/wiki/KubeJS-Beginner-Tutorial.md
// 用法：复制到 <游戏目录>/kubejs/server_scripts/，执行 /reload 后：
//   /dialog show kjs_merchant
//   /tag @s add rcd_vip    （重新打开对话可看到“老朋友礼物”选项）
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
