/*
 * 任务 10262：制作纯洁的香水3
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;

function end(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.dispose();
        return;
    }
    status++;
    if (status == 0) {
        qm.sendNext("你搜集到#t4032276#啦~充满了纯洁的香味...\\r\\n我来为你制作#t2430009##k！");
    } else {
        if (qm.haveItem(4032276, 30)) { qm.gainItem(4032276, -30); }
        if (qm.canHold(2430009, 1)) { qm.gainItem(2430009, 1); }
        qm.forceCompleteQuest();
        qm.sendOk("#e制作纯洁的香水3#n\r\n\r\n辛苦了。\r\n\r\n#v2430009##t2430009# x1");
        qm.dispose();
    }
}