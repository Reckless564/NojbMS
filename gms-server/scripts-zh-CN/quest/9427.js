/*
 * 任务 9427：为北极熊鲍企制作雪橇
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
        qm.sendAcceptDecline("#e为北极熊鲍企制作雪橇#n\r\n\r\n接取任务后将补发以下任务道具：\r\n· 道具 4000216 x30\r\n· 道具 4000209 x10\r\n· 道具 4000217 x30\r\n· 道具 4000210 x10\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(4000216, 30); // quest-item-fix
        qm.gainItem(4000209, 10); // quest-item-fix
        qm.gainItem(4000217, 30); // quest-item-fix
        qm.gainItem(4000210, 10); // quest-item-fix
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
