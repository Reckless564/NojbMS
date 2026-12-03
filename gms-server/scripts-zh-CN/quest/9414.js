/*
 * 任务 9414：屹立在高原上的灰渣剑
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
        qm.sendAcceptDecline("#e屹立在高原上的灰渣剑#n\r\n\r\n接取任务后将补发以下任务道具：\r\n· 道具 4001038 x1\r\n· 道具 4001039 x1\r\n· 道具 4001040 x1\r\n· 道具 4001041 x1\r\n· 道具 4001042 x1\r\n· 道具 4001043 x1\r\n· 道具 4001115 x1\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(4001038, 1); // quest-item-fix
        qm.gainItem(4001039, 1); // quest-item-fix
        qm.gainItem(4001040, 1); // quest-item-fix
        qm.gainItem(4001041, 1); // quest-item-fix
        qm.gainItem(4001042, 1); // quest-item-fix
        qm.gainItem(4001043, 1); // quest-item-fix
        qm.gainItem(4001115, 1); // quest-item-fix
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
