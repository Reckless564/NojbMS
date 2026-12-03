/*
	NPC：莎丽 (2100)
	地图：菇菇村 (10000)

	任务：
	- 1000 借来莎丽的镜子（完成，交出镜子）
	- 1001 给希娜弄来镜子（开始，把镜子交给玩家；丢失时补发）

	说明：Quest.wz 中这两个任务的开始条件被错误地加上了 1042003 维泽特西装，
	这里改为对话驱动。其他地图保持原有的训练营逻辑。
*/
var status = -1;
var completing = false;

function start() {
	status = -1;
	completing = false;
	var player = cm.getPlayer();

	if (player.getMapId() === 10000) {
		// 1042003 维泽特西装为 GM 道具；与服务端 ItemRequirement 一致，GM 穿着或背包持有均可
		if (!cm.haveItem(1042003, 1) && !(player.isGM() && player.getItemQuantity(1042003, true) >= 1)) {
			cm.sendOk("这是给持有特殊装备的冒险家准备的训练。");
			cm.dispose();
			return;
		}

		if (cm.isQuestStarted(1000)) {
			completing = true;
			action(1, 0, 0);
			return;
		}

		if (cm.isQuestStarted(1001)) {
			if (cm.haveItem(4031003, 1)) {
				cm.sendOk("镜子已经给你了，快拿去给#b#p2101##k吧。");
				cm.dispose();
			} else {
				action(1, 0, 0);   // 镜子丢失，补发
			}
			return;
		}

		if (cm.isQuestCompleted(1001)) {
			cm.sendOk("衣服终于晾完了。希娜收到镜子了吧？太好了。");
			cm.dispose();
			return;
		}

		if (cm.isQuestCompleted(1000)) {
			action(1, 0, 0);   // 1000 已完成但 1001 未开始，补发镜子并开始 1001
			return;
		}

		cm.sendOk("你是来找希娜的吧？她就在西边。");
		cm.dispose();
		return;
	}

	// 其他地图：原有训练营逻辑
	if (cm.c.getPlayer().getMapId() == 0 || cm.c.getPlayer().getMapId() == 3) {
		cm.sendYesNo("欢迎来到冒险岛的世界。这个训练营的目的是帮助新手。你想要进入这个训练营吗？有些人在开始他们的冒险之旅时并没有参加训练计划。但我强烈建议你先参加训练计划。");
	} else {
		cm.sendNext("这是您的第一个训练课程开始的图像室。在这个房间里，您将提前了解您选择的职业。");
	}
}

function action(mode, type, selection) {
	var player = cm.getPlayer();

	if (player.getMapId() === 10000) {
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
			cm.sendNext("这什么时候才能晒完啊…唉呀…啊？你是说我的镜子？ 是不是#p2101#托你来的...？");
		} else if (status == 1) {
			cm.sendNextPrev("哎呀~ 都不会亲自来拿…真的是懒到骨子里去了。这是我的镜子。");
		} else if (status == 2) {
			if (completing) {
				cm.forceCompleteQuest(1000);
			}
			cm.forceStartQuest(1001);
			if (!cm.haveItem(4031003, 1)) {
				cm.gainItem(4031003, 1);
			}
			cm.sendOk("拿去吧，别弄丢了。回去给希娜吧。");
			cm.dispose();
		}
		return;
	}

	// 其他地图：原有训练营逻辑
	status++;
	if (mode != 1) {
		if (mode == 0 && status == 0) {
			cm.sendYesNo("你真的想立刻开始你的冒险吗？");
			return;
		} else if (mode == 0 && status == 1 && type == 0) {
			status -= 2;
			start();
			return;
		} else if (mode == 0 && status == 1 && type == 1) {
			cm.sendNext("请在你最终做出决定后再和我交谈。");
		}
		cm.dispose();
		return;
	}
	if (cm.c.getPlayer().getMapId() == 0 || cm.c.getPlayer().getMapId() == 3) {
		if (status == 0) {
			cm.sendNext("好的，那么，我会让你进入训练营地。请跟着你的教练。");
		} else if (status == 1 && type == 1) {
			cm.sendNext("看起来你想要开始你的冒险之旅而不接受训练计划。那么，我会让你前往训练场地。小心~");
		} else if (status == 1) {
			cm.warp(1, 0);
			cm.dispose();
		} else {
			cm.warp(40000, 0);
			cm.dispose();
		}
	} else if (status == 0) {
		cm.sendPrev("一旦你训练得足够努力，你就有资格获得一份工作。你可以成为射手村的弓箭手，魔法密林的魔法师，勇士部落的战士，以及废弃都市的飞侠……");
	} else {
		cm.dispose();
	}
}
