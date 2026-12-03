/* 任务 29905：高级职业 */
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
        qm.sendAcceptDecline("完成另一条小女王的问候后，可以领取骑士团初心者称号。");
    } else {
        if (!qm.haveItem(1142065, 1)) {
            qm.gainItem(1142065, 1);
        }
        qm.forceStartQuest();
        qm.forceCompleteQuest();
        qm.sendOk("你已经证明了自己是皇家骑士团的一员。");
        qm.dispose();
    }
}
