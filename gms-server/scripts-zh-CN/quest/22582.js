/*
 * 任务 22582： 秘密团体的第三个任务 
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
        qm.sendOk("#e 秘密团体的第三个任务 #n\r\n\r\n辛苦了。");
        qm.dispose();
}