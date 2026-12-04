/*
 * 任务 22581： 在接到秘密团体的第三个任务之前 
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;

function start(mode, type, selection) {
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
        qm.sendAcceptDecline("#e 在接到秘密团体的第三个任务之前 #n\r\n\r\n· 前往 #p1013203# 处回报\r\n\r\n愿意接受吗？");
    } else {
        qm.forceStartQuest();
        qm.sendOk("拜托你了。完成后回来找我。");
        qm.dispose();
    }
}