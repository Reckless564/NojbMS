/*
 * 任务 12046：特安可的戒指升级-第16阶段
 * 自动生成：该任务需要的道具在服务端数据中无其他来源，接取时补发。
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
        qm.sendAcceptDecline("#e特安可的戒指升级-第16阶段#n\r\n\r\n接取任务后将补发以下任务道具：\r\n· 道具 1119017 x1\r\n· 道具 4001197 x2\r\n· 道具 4030115 x1\r\n· 道具 4034885 x4\r\n· 道具 4009904 x3\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(1119017, 1); // quest-item-fix
        qm.gainItem(4001197, 2); // quest-item-fix
        qm.gainItem(4030115, 1); // quest-item-fix
        qm.gainItem(4034885, 4); // quest-item-fix
        qm.gainItem(4009904, 3); // quest-item-fix
        qm.sendOk("任务已开始，所需任务道具已放入背包。");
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
    qm.forceCompleteQuest();
    qm.sendOk("任务完成。");
    qm.dispose();
}
