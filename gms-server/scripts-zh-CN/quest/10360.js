/*
 * 任务 10360：战神发布纪念100%中奖每日任务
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
        if (qm.haveItem(3994139, 1)) { qm.gainItem(3994139, -1); }
        qm.forceCompleteQuest();
        qm.sendOk("#e战神发布纪念100%中奖每日任务#n\r\n\r\n辛苦了。");
        qm.dispose();
}