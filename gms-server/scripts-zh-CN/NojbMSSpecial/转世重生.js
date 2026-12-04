var status;
var chosenIndex = -1;

// 冒险家系：新手 + 全部四转职业
var jobNames = [
    "新手",
    "英雄", "圣骑士", "黑骑士",
    "火毒魔导师", "冰雷魔导师", "主教",
    "神射手", "箭神",
    "隐士", "侠盗",
    "冲锋队长", "船长"
];
var jobIds = [0, 112, 122, 132, 212, 222, 232, 312, 322, 412, 422, 512, 522];

function start() {
    status = -1;
    action(1, 0, 0);
}

function action(mode, type, selection) {
    if (mode === 1) {
        status++;
    } else {
        cm.dispose();
        return;
    }

    if (status === 0) {
        cm.sendNext("当你想要再次重生时，来找我吧。你目前总共有 #r" + cm.getChar().getReborns() + "#k 次重生。");
    } else if (status === 1) {
        cm.sendSimple("你今天想让我做什么呢：\r\n\r\n#L0##b我想转生！#l\r\n#L1##b现在什么都不想做...#k#l");
    } else if (status === 2) {
        if (selection === 0) {
            if (cm.getChar().getLevel() >= 120) {
                var text = "我明白了…… 你想选择哪条路？\r\n\r\n";
                for (var i = 0; i < jobNames.length; i++) {
                    text += "#L" + i + "##b" + jobNames[i] + "#l\r\n";
                }
                cm.sendSimple(text);
            } else {
                cm.sendOk("看起来你的冒险之旅还没有结束……当你达到等级 120 时再回来吧。");
                cm.dispose();
            }
        } else {
            cm.sendOk("See you soon!");
            cm.dispose();
        }
    } else if (status === 3) {
        if (selection < 0 || selection >= jobIds.length) {
            cm.sendOk("选择无效，请重新和我对话。");
            cm.dispose();
            return;
        }
        chosenIndex = selection;
        cm.sendYesNo("你确定要转生为 #b" + jobNames[chosenIndex] + "#k 吗？\r\n转生后等级将归零，并重新获得 1 级。");
    } else if (status === 4 && type === 1) {
        cm.getChar().executeRebornAsId(jobIds[chosenIndex]);
        cm.dropMessage(0, "恭喜 " + cm.getPlayer().getName() + " 进行了第 " + cm.getChar().getReborns() + " 次重生");
        cm.dispose();
    }
}
