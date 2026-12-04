/*
 * 任务 10066：过去的记忆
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
        if (qm.haveItem(2022256, 20)) { qm.gainItem(2022256, -20); }
        qm.forceCompleteQuest();
        qm.sendOk("#e过去的记忆#n\r\n\r\n辛苦了。");
        qm.dispose();
}