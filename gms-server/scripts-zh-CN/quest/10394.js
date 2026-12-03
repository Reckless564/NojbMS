/*
 * 任务 10394：里恩开放纪念升级活动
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
        qm.sendOk("#e里恩开放纪念升级活动#n\r\n\r\n辛苦了。");
        qm.dispose();
}