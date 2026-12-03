/*
 * 任务 11003：屈原的豆粽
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
        qm.sendAcceptDecline("#e屈原的豆粽#n\r\n\r\n接取任务后将补发以下任务道具：\r\n· 道具 4032945 x10\r\n· 道具 4032951 x10\r\n· 道具 4032952 x10\r\n· 道具 4032953 x10\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(4032945, 10); // quest-item-fix
        qm.gainItem(4032951, 10); // quest-item-fix
        qm.gainItem(4032952, 10); // quest-item-fix
        qm.gainItem(4032953, 10); // quest-item-fix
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
