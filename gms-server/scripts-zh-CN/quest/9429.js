/*
 * 任务 9429：北极熊兄弟的冰屋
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
        qm.sendAcceptDecline("#e北极熊兄弟的冰屋#n\r\n\r\n接取任务后将补发以下任务道具：\r\n· 道具 4000220 x40\r\n· 道具 4000218 x100\r\n· 道具 4000219 x50\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(4000220, 40); // quest-item-fix
        qm.gainItem(4000218, 100); // quest-item-fix
        qm.gainItem(4000219, 50); // quest-item-fix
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
