/*
 * 任务 10451：彩虹周：红色魔法
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.sendOk("如果错过今天，你会后悔的哦~");
        qm.dispose();
        return;
    }
    status++;
    if (status == 0) {
        qm.sendAcceptDecline("红色的星期一是#b狩猎指定怪物的日子。#k做好打猎的准备了吗？");
    } else {
        qm.forceStartQuest();
        qm.sendOk("拜托你了。完成后回来找我。");
        qm.dispose();
    }
}