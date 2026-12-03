/*
 * 任务 12044：特安可的戒指升级-第14阶段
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
        qm.sendAcceptDecline("#e特安可的戒指升级-第14阶段#n\r\n\r\n接取任务后将补发以下任务道具：\r\n· 道具 1119015 x1\r\n· 道具 4030113 x1\r\n· 道具 4034885 x2\r\n· 道具 4009903 x1\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(1119015, 1); // quest-item-fix
        qm.gainItem(4030113, 1); // quest-item-fix
        qm.gainItem(4034885, 2); // quest-item-fix
        qm.gainItem(4009903, 1); // quest-item-fix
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
