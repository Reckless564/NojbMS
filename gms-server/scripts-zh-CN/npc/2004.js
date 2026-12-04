/*
	NPC：透德 (2004)
	地图：蘑菇村入口 (30000)
	任务：1018 透德的打猎方法

	说明：某国内极具影响力的天花板私服 的 Quest.wz 中 1018 的开始条件带有无效的物品要求（1042003 维泽特西装），
	且该任务没有任务脚本，v92 客户端任务栏只会显示“寻找NPC位置”，无法开始任务。
	这里改由 NPC 对话直接开始任务，绕开错误的任务数据。
*/
var status = -1;

function start() {
	status = -1;

	// 1042003 维泽特西装为 GM 道具；与服务端 ItemRequirement 一致，GM 穿着或背包持有均可
	if (!cm.haveItem(1042003, 1) && !(cm.getPlayer().isGM() && cm.getPlayer().getItemQuantity(1042003, true) >= 1)) {
		cm.sendOk("这是给持有特殊装备的冒险家准备的训练。");
		cm.dispose();
		return;
	}

	if (cm.getJobId() != 0) {
		cm.sendOk("这是给刚来到冒险岛世界的新手冒险家准备的训练。");
		cm.dispose();
		return;
	}

	if (cm.isQuestCompleted(1018)) {
		cm.sendOk("看来你已经掌握了打猎的方法。以后遇到强大的怪物时，也要记得善用技能哦。");
		cm.dispose();
		return;
	}

	if (cm.isQuestStarted(1018)) {
		if (cm.haveItem(4000142, 1)) {
			cm.sendOk("你已经拿到了#b#t4000142##k吧？快去东北方找#b#p2002##k吧，他会教你新的东西。");
		} else {
			cm.sendOk("先打倒东北方的那只#r小石球#k，收集#b#t4000142#1个#k，然后去找#b#p2002##k吧。");
		}
		cm.dispose();
		return;
	}

	action(1, 0, 0);
}

function action(mode, type, selection) {
	if (mode == -1) {
		cm.dispose();
		return;
	}
	if (mode == 0 && type > 0) {
		cm.dispose();
		return;
	}

	status += (mode == 1) ? 1 : -1;

	if (status == 0) {
		cm.sendNext("喔~你是新的冒险家吗？如何？你是不是想知道这世界的打怪方式啊？那里有些小石球，原本是不会出现在这个区域的高强怪物，但为了方便新手冒险家们进行训练，因此由大魔法师汉斯封印了这家伙的能力。");
	} else if (status == 1) {
		cm.sendAcceptDecline("若你还不熟悉打怪的方法，你要不要试着去击败那家伙？");
	} else if (status == 2) {
		cm.forceStartQuest(1018);
		cm.sendOk("你看~画面左侧的小地图(#bM#k)，东北方是不是有一个绿色的亮点？那里就是#b#p2002##k所在的地点。在前去见#p2002#的途中会遇到#r一只小石球#k，等你打倒它并搜集#b#t4000142#1个#k后，再去和#b#p2002##k聊聊吧！");
		cm.dispose();
	}
}
