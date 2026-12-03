/*
 * 任务 5137：内心的宁静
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
        qm.sendAcceptDecline("#e内心的宁静#n\r\n\r\n接取任务后将补发以下任务道具：\r\n· 道具 2022145 x1\r\n· 道具 2022146 x1\r\n· 道具 2022147 x1\r\n· 道具 2022148 x1\r\n· 道具 2022150 x1\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(2022145, 1); // quest-item-fix
        qm.gainItem(2022146, 1); // quest-item-fix
        qm.gainItem(2022147, 1); // quest-item-fix
        qm.gainItem(2022148, 1); // quest-item-fix
        qm.gainItem(2022150, 1); // quest-item-fix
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
