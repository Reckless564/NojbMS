/*
	NPC：彼特 (2002)
	地图：蘑菇村入口 (30000)
	任务：1018 透德的打猎方法（结束 NPC）

	说明：1018 是持有 1042003（GM 道具）才能进行的任务。完成后按 Check 1 全量校验：
	4000142、4000301 各 1 个，并确认已击杀 9300018、9409001 各 1 只。
*/
var status = -1;

function start() {
	status = -1;

	if (cm.isQuestCompleted(1018)) {
		cm.sendOk("你已经完成了打猎训练。想前往下一张地图的话，就到右边的传点上按下方向键#b↑#k吧。");
		cm.dispose();
		return;
	}

	if (!cm.isQuestStarted(1018)) {
		cm.sendOk("如果你想学习打猎的方法，先去和#b#p2004##k聊聊吧。");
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
		cm.sendNext("你就是#p2004#说的正在学习打怪方法的冒险家啊？听说你有相当潜力可以成为非常伟大的冒险家耶！让我来看看打怪训练的成效吧！");
	} else if (status == 1) {
		if (!cm.haveItem(4000142, 1) || !cm.haveItem(4000301, 1)) {
			cm.sendOk("嗯？你好像还没有集齐#b#t4000142#1个#k和#b#t4000301#1个#k耶！要不要再确认一下？");
			cm.dispose();
			return;
		}
		if (cm.getQuestProgressInt(1018, 9300018) < 1 || cm.getQuestProgressInt(1018, 9409001) < 1) {
			cm.sendOk("打猎训练还没完成哦，还需要各打倒 1 只#b特殊小石球#k和#b打鼓兔子#k，再回来找我吧。");
			cm.dispose();
			return;
		}
		cm.sendAcceptDecline("把#b#t4000142#1个#k和#b#t4000301#1个#k交给我吧？");
	} else if (status == 2) {
		cm.gainItem(4000142, -1);
		cm.gainItem(4000301, -1);
		cm.gainExp(10);
		cm.forceCompleteQuest(1018);
		cm.sendOk("等你日后更加茁壮强大，到时候就需要对付能力未被封印的小石球吧…真是让人期待啊！还有…以后每当等级提升时，记得使用#b快捷键S#k来确认能力值。\n\n若想要前往下一张地图，就到右边的传点上按下方向键#b↑#k。");
		cm.dispose();
	}
}
