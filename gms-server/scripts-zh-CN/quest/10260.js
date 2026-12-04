/*
 * 任务 10260：制作纯洁的香水1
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
        qm.sendNext("你搜集到纯洁的新芽啦~充满了纯洁的香味...\\r\\n我来为你制作#t2430009##k！");
    } else {
        if (qm.canHold(2430009, 1)) { qm.gainItem(2430009, 1); }
        if (qm.haveItem(4032271, 30)) { qm.gainItem(4032271, -30); }
        qm.forceCompleteQuest();
        qm.sendOk("#e制作纯洁的香水1#n\r\n\r\n辛苦了。\r\n\r\n#v2430009##t2430009# x1");
        qm.dispose();
    }
}