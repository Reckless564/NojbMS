/*
 * 任务 3250：作战第3阶段：可爱的小鸟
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
        qm.sendNext("好吧，看来你带来了我需要的物品来抚养这只可爱的小#o5220003#。干得好！");
    } else {
        if (qm.haveItem(4220046, 1)) { qm.gainItem(4220046, -1); }
        if (qm.haveItem(4031992, 30)) { qm.gainItem(4031992, -30); }
        qm.gainFame(11);
        qm.forceCompleteQuest();
        qm.sendOk("#e作战第3阶段：可爱的小鸟#n\r\n\r\n辛苦了。");
        qm.dispose();
    }
}