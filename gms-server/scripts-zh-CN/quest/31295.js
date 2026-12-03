/* 任务 31295：班·雷昂的皇家勋章 */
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
        qm.sendAcceptDecline("想净化班·雷昂的皇家勋章，需要 #t4009905# x1、#t4000630# x100 和 #b10,000,000#k 金币。\r\n\r\n你准备好了吗？");
    } else {
        qm.forceStartQuest();
        qm.sendOk("准备好材料后再来找我。");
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
        qm.sendNext("把材料交给我吧。净化仪式需要一些时间……");
    } else {
        if (qm.haveItem(4009905, 1)) {
            qm.gainItem(4009905, -1);
        }
        if (qm.haveItem(4000630, 100)) {
            qm.gainItem(4000630, -100);
        }
        qm.gainMeso(-10000000);
        qm.forceCompleteQuest();
        qm.sendOk("仪式完成了。班·雷昂的力量已经被封印进这枚皇家勋章中。");
        qm.dispose();
    }
}
