/*
 * 任务 6700：弓箭手之路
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
        qm.sendNext("我已经为你准备好了必需的礼物，请挑选合适的礼品。");
    } else {
        qm.forceCompleteQuest();
        qm.sendOk("#e弓箭手之路#n\r\n\r\n辛苦了。");
        qm.dispose();
    }
}