/*
 * 任务 10300：制作光轮2010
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
        qm.sendNext("哦...我要的稻草拿来了吗？快交给我吧。");
    } else {
        if (qm.haveItem(4032348, 20)) { qm.gainItem(4032348, -20); }
        qm.forceCompleteQuest();
        qm.sendOk("#e制作光轮2010#n\r\n\r\n辛苦了。");
        qm.dispose();
    }
}