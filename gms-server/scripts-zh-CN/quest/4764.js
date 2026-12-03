/* 任务 4764：20级奖励 */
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
        qm.sendAcceptDecline("恭喜你达到 #b20#k 级！\r\n\r\n现在可以领取等级奖励。");
    } else {
        if (!(qm.canHold(2000003, 100))) {
            qm.sendOk("背包空间不足，请先腾出空间再领取奖励。");
            qm.dispose();
            return;
        }
        qm.gainItem(2000003, 100);
        qm.forceStartQuest();
        qm.forceCompleteQuest();
        qm.sendOk("已领取 #b20#k 级奖励：\r\n\r\n#v2000003##t2000003# x100");
        qm.dispose();
    }
}
