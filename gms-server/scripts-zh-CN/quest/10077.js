/*
 * 任务 10077：露迪米拉的悔悟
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
        if (qm.haveItem(4032088, 1)) { qm.gainItem(4032088, -1); }
        qm.forceCompleteQuest();
        qm.sendOk("#e露迪米拉的悔悟#n\r\n\r\n辛苦了。");
        qm.dispose();
}