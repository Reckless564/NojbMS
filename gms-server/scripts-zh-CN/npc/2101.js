/*
	NPC：希娜 (2101)
	地图：菇菇村 (10000)

	任务：
	- 1000 借来莎丽的镜子（开始）
	- 1001 给希娜弄来镜子（完成）

	说明：Quest.wz 中这两个任务的开始条件被错误地加上了 1042003 维泽特西装，
	且原脚本只有新手操作说明，任务无法开始/完成。这里改为对话驱动。
	其他地图保持原有的训练营逻辑。
*/
var status = -1;

function start() {
	status = -1;
	var player = cm.getPlayer();

	if (player.getMapId() === 10000) {
		// 1042003 维泽特西装为 GM 道具；与服务端 ItemRequirement 一致，GM 穿着或背包持有均可
		if (!cm.haveItem(1042003, 1) && !(player.isGM() && player.getItemQuantity(1042003, true) >= 1)) {
			cm.sendOk("这是给持有特殊装备的冒险家准备的训练。");
			cm.dispose();
			return;
		}

		if (cm.isQuestCompleted(1001)) {
			cm.sendOk("谢谢你帮我把镜子带回来。要是想了解冒险的事情，随时来问我。");
			cm.dispose();
			return;
		}

		if (cm.isQuestStarted(1001)) {
			if (!cm.haveItem(4031003, 1)) {
				cm.sendOk("你把镜子弄丢了吗？还是还没收下镜子？按下#bI#k键确认一下道具栏，如果没有，就再去找#b#p2100##k姐姐，让她帮忙找一下吧。");
				cm.dispose();
				return;
			}
			action(1, 0, 0);
			return;
		}

		if (cm.isQuestStarted(1000)) {
			cm.sendOk("还没有去见#r#p2100#姐姐#k吗？应该就在东部小山那里啊...离这里很近，应该很容易找到的。");
			cm.dispose();
			return;
		}

		if (cm.isQuestCompleted(1000)) {
			cm.sendOk("莎丽姐姐应该把镜子交给你了吧？去东边找她拿镜子，再回来找我。");
			cm.dispose();
			return;
		}

		action(1, 0, 0);
		return;
	}

	// 其他地图：原有训练营逻辑
	cm.sendYesNo("你的训练完成了吗？如果你愿意的话，我会让你离开这个训练营。");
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

		// 任务 1001：交还镜子
		if (cm.isQuestStarted(1001)) {
			if (status == 0) {
				cm.sendNext("啊！#p2100#你带姐姐的镜子来了！非常感谢。看看…皮肤有没有被晒黑吧…？ 哦呵~");
			} else if (status == 1) {
				cm.gainItem(4031003, -1);
				cm.gainExp(1);
				cm.forceCompleteQuest(1001);
				cm.sendOk("地图上可以看到发出蓝色光芒的地点，那就是#b可以到达其它地方的传送点#k。在那地方前面站着按着键盘的#b方向键↑#k，你就能到别的地方。祝你一路顺风~");
				cm.dispose();
			}
			return;
		}

		// 任务 1000：新手说明 + 借镜子
		if (status == 0) {
			cm.sendNext("是位新的旅行者吧？还很陌生吧？我会告诉你一些，好好听着，跟我一起做。首先，如果想跟我们说话的话请用鼠标#b双击#k我们。按下#b左、右方向键#k可以移动，按下#bAlt键#k就可以跳跃。");
		} else if (status == 1) {
			cm.sendNextPrev("和方向键一同按下的话可以对角线跳跃。回头练习一下吧。想要到达目的地，有时候还需要用到绳索或梯子。按下#r方向键↑#k的话可以从绳索或梯子上去。这些都很重要，请好好记住。");
		} else if (status == 2) {
			cm.sendAcceptDecline("啊~ 太阳晒的好厉害哦。我这白玉般的皮肤都要坏掉了... 有件事情想要拜托您，可以吗...? 请去找离这里不远处正在晒衣服的#r#p2100# 姐姐#k借来#b镜子#k吧。");
		} else if (status == 3) {
			cm.forceStartQuest(1000);
			cm.sendOk("谢谢。#r#p2100# 姐姐#k应该在东部小山正努力晒衣服呢... #i4031003# 是这样的镜子。\n\n...哦对了！如果想知道刚刚接到的#b任务#k内容，可按下键盘的#b快捷键 Q#k进行确认。");
			cm.dispose();
		}
		return;
	}

	// 其他地图：原有训练营逻辑
	status++;
	if (mode != 1) {
		if (mode == 0) {
			cm.sendOk("你还没完成训练计划吗？如果你想离开这个地方，请毫不犹豫地告诉我。");
		}
		cm.dispose();
		return;
	}
	if (status == 0) {
		cm.sendNext("接下来，我会把你从这里送出去，祝您一路顺风。");
	} else {
		cm.warp(3, 0);
		cm.dispose();
	}
}
