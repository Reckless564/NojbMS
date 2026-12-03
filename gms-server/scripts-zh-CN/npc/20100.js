/*
	NPC：尤娜 (20100)
	地图：南港 (60000)

	任务：8020-8025「尤娜的商城小测试」系列

	说明：8020-8025 的 1042003（维泽特西装）是客户端正确的 GM 道具前置；8020 的
	Check 1 还要求 4031180 封印文书。持有 1042003 时才进入测试流程，完成 8020 时
	必须持有 4031180；8021-8025 逐题问答，答对后完成并开始下一题。
*/
var status = -1;
var askQuest = 0;
var asked = false;
var intro = false;

function start() {
	status = -1;
	askQuest = 0;
	asked = false;
	intro = false;

	var player = cm.getPlayer();
	if (player.getJobId() != 0) {
		cm.sendOk("这个测试是给刚来到冒险岛的新手冒险家准备的。");
		cm.dispose();
		return;
	}

	// 1042003 维泽特西装为 GM 道具；与服务端 ItemRequirement 一致，GM 穿着或背包持有均可
	if (!cm.haveItem(1042003, 1) && !(player.isGM() && player.getItemQuantity(1042003, true) >= 1)) {
		cm.sendOk("这是给持有特殊装备的冒险家准备的测试。");
		cm.dispose();
		return;
	}

	var order = [8020, 8021, 8022, 8023, 8024, 8025];
	var next = 0;
	for (var i = 0; i < order.length; i++) {
		if (!cm.isQuestCompleted(order[i])) {
			next = order[i];
			break;
		}
	}

	if (next == 0) {
		cm.sendOk("你已经完成了所有商城测试，真是了不起！以后也要好好利用现金商城哦。");
		cm.dispose();
		return;
	}

	if (next == 8020) {
		if (cm.isQuestStarted(8020)) {
			if (!cm.haveItem(4031180, 1)) {
				cm.sendOk("你身上还没有#b#t4031180##k。请先去取得封印文书，再回来完成商城测试吧。");
				cm.dispose();
				return;
			}
			cm.gainItem(4031180, -1);
			cm.forceCompleteQuest(8020);
			cm.forceStartQuest(8021);
			cm.sendOk("哇噢，这也太快了，我觉得你已经掌握了商城购物的方方面面，你现在非常有资格参加商城小测试并且一定能通过的！\r\n\r\n准备好回答问题了吗？再来和我说话吧。");
			cm.dispose();
			return;
		}
		intro = true;
		cm.sendAcceptDecline("你好呀，你一定是初次来这儿吧，有没有兴趣参加一个关于商城的小测试呢？");
		return;
	}

	if (!cm.isQuestStarted(next)) {
		cm.forceStartQuest(next);
	}
	askQuestion(next);
}

function askQuestion(qid) {
	askQuest = qid;
	asked = true;

	if (qid == 8021) {
		cm.sendSimple("来吧，让我们开始第一个问题，准备好了吗？\r\n\r\n你能够通过商城扩展物品栏的格子吗？\r\n\r\n#L0##b是的，当然可以。#l\r\n#L1#不可以吧。#k#l");
	} else if (qid == 8022) {
		cm.sendSimple("现在让我们开始第二个问题，准备好了吗？\r\n\r\n你能够同时装备打怪获得的帽子和衣服以及点券购买的帽子和衣服吗？\r\n\r\n#L0##b可以！#l\r\n#L1#不可以！#k#l");
	} else if (qid == 8023) {
		cm.sendSimple("接下来是第三个问题！\r\n\r\n商城中购买的快乐百宝券有效期是多久？\r\n#L0##b10天#l \r\n#L1#20天#l \r\n#L2#30天#k#l");
	} else if (qid == 8024) {
		cm.sendSimple("接下来是第四个问题！\r\n\r\n喇叭 #v05090000# 能够根据数量购买，下面哪一个不是能一次购买的喇叭数量？\r\n\r\n#L0##b1个#l\r\n#L1#11个#l\r\n#L2#35个#k#l");
	} else if (qid == 8025) {
		cm.sendSimple("最好一个问题，我知道你肯定能答对的！\r\n\r\n冒险岛有许多不同种类的武器，下面哪一种武器不能和蓝色大抱枕 #v01702019#一同装备？\r\n\r\n#L0##b单手剑#l\r\n#L1#单手斧#l\r\n#L2#单手钝器#l\r\n#L3#短剑#k#l");
	}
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

	// 8020 接受测试
	if (intro && !asked) {
		if (mode == 1) {
			cm.forceStartQuest(8020);
			cm.sendOk("首先，在你开始回答问题前，先熟悉一下现金商城吧。现金商城就在你屏幕的右下角，去看看吧，看完了再回来找我。");
		}
		cm.dispose();
		return;
	}

	if (!asked || askQuest <= 0) {
		cm.dispose();
		return;
	}

	var correct = -1;
	if (askQuest == 8021) {
		correct = 0;
	} else if (askQuest == 8022) {
		correct = 0;
	} else if (askQuest == 8023) {
		correct = 2;
	} else if (askQuest == 8024) {
		correct = 2;
	} else if (askQuest == 8025) {
		correct = 3;
	}

	if (selection != correct) {
		var wrongText;
		if (askQuest == 8021) {
			wrongText = "哎呀，请你再去商城里面看看。";
		} else if (askQuest == 8022) {
			wrongText = "答错了！如果不可以同时穿戴的话，冒险岛的体验会大打折扣的！";
		} else if (askQuest == 8023) {
			wrongText = "答错了，请你再去商城里面看看。";
		} else if (askQuest == 8024) {
			wrongText = "也许你把它和其它物品搞错了，请你再去商城看看。";
		} else {
			wrongText = "好像不对噢，请再检查一下蓝色大抱枕的信息。";
		}
		cm.sendOk(wrongText);
		cm.dispose();
		return;
	}

	// 最后一题：先检查背包，再发奖励
	if (askQuest == 8025) {
		if (!cm.canHold(2000003, 30) || !cm.canHold(1092003, 1)) {
			cm.sendOk("你的背包空间不足，请整理好道具栏后再来找我领取奖励吧。");
			cm.dispose();
			return;
		}
		cm.forceCompleteQuest(8025);
		cm.gainItem(2000003, 30);
		cm.gainItem(1092003, 1);
		cm.sendOk("不可思议！你毫不犹豫地就答出来了！根据你令人瞩目的回答，你应该对商城购物没有任何问题了。这是你答对所有问题的奖励，请收下！\r\n\r\n#v2000003# 30个\r\n#v1092003# 1个");
		cm.dispose();
		return;
	}

	// 答对，完成当前题并开始下一题
	cm.forceCompleteQuest(askQuest);
	var nextQuest = askQuest + 1;
	cm.forceStartQuest(nextQuest);

	var praise;
	if (askQuest == 8021) {
		praise = "答对了，你可以通过商城来扩展物品栏，这样你就能够一次存储许多物品了。";
	} else if (askQuest == 8022) {
		praise = "干得不错！你能够同时穿上游戏中的装备以及点券购买的装备，这样既能获得装备效果，也能打扮得漂亮。";
	} else if (askQuest == 8023) {
		praise = "哇噢，答得不错！百宝券会让你的冒险之旅更加轻松的。";
	} else {
		praise = "非常棒，太令我惊讶了！";
	}
	cm.sendOk(praise + "\r\n\r\n下一题已经准备好了，再来和我说话吧。");
	cm.dispose();
}
