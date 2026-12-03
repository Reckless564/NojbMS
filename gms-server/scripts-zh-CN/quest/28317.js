/*
 * 任务 28317：Olivia: "Find My Daddy"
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
        qm.sendAcceptDecline("#eOlivia: \"Find My Daddy\"#n\r\n\r\n接取任务后将补发以下任务道具：\r\n· 道具 4000518 x25\r\n· 道具 4000519 x25\r\n· 道具 4000520 x25\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(4000518, 25); // quest-item-fix
        qm.gainItem(4000519, 25); // quest-item-fix
        qm.gainItem(4000520, 25); // quest-item-fix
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
