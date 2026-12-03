/* 任务 4765：30级奖励 */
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
        qm.sendAcceptDecline("恭喜你达到 #b30#k 级！\r\n\r\n现在可以领取等级奖励。");
    } else {
        if (!(qm.canHold(2022345, 2) && qm.canHold(2000019, 50))) {
            qm.sendOk("背包空间不足，请先腾出空间再领取奖励。");
            qm.dispose();
            return;
        }
        qm.gainItem(2022345, 2);
        qm.gainItem(2000019, 50);
        qm.forceStartQuest();
        qm.forceCompleteQuest();
        qm.sendOk("已领取 #b30#k 级奖励：\r\n\r\n#v2022345##t2022345# x2\r\n#v2000019##t2000019# x50");
        qm.dispose();
    }
}
