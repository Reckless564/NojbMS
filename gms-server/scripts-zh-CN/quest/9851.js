/*
 * 任务 9851：Snake Pit in the Swamp
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.sendOk("뭐야！너도 그 이상한 소문을 믿고 진실은 안 믿는 거야？！진짜라니까！");
        qm.dispose();
        return;
    }
    status++;
    if (status == 0) {
        qm.sendAcceptDecline("#eSnake Pit in the Swamp#n\r\n\r\n· 消灭 #o2130103# x50\r\n\r\n愿意接受吗？");
    } else {
        qm.forceStartQuest();
        qm.sendOk("拜托你了。完成后回来找我。");
        qm.dispose();
    }
}