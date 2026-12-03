/*
 * 任务 28157：Spirit Week Event - September 28th
 * 依据 WingsMS v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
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
        qm.forceCompleteQuest();
        qm.sendOk("#eSpirit Week Event - September 28th#n\r\n\r\n辛苦了。");
        qm.dispose();
}