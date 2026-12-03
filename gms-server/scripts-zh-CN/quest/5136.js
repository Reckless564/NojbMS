/* 任务 5136：Trading Souls */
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
        qm.sendAcceptDecline("我已经恢复了力量、空间和现实，接下来应该是灵魂。\r\n\r\n你愿意用灵魂（经验）来交换吗？");
    } else {
        qm.forceStartQuest();
        qm.sendOk("那就请你回到我身边，看看接下来会发生什么。");
        qm.dispose();
    }
}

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
        qm.sendNext("灵魂的交换已经完成。\r\n\r\n接下来，去武陵寻找关于精神的线索吧。");
    } else {
        qm.forceCompleteQuest();
        qm.sendOk("辛苦了。");
        qm.dispose();
    }
}
