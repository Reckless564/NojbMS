/*
 * 任务 9100：????? : MapleStory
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
        qm.sendAcceptDecline("#e????? : MapleStory#n\r\n\r\n接取任务后将补发以下任务道具：\r\n· 道具 3994006 x1\r\n· 道具 3994007 x1\r\n· 道具 3994000 x1\r\n· 道具 3994008 x1\r\n· 道具 3994001 x1\r\n· 道具 3994010 x1\r\n· 道具 3994003 x1\r\n· 道具 3994005 x1\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(3994006, 1); // quest-item-fix
        qm.gainItem(3994007, 1); // quest-item-fix
        qm.gainItem(3994000, 1); // quest-item-fix
        qm.gainItem(3994008, 1); // quest-item-fix
        qm.gainItem(3994001, 1); // quest-item-fix
        qm.gainItem(3994010, 1); // quest-item-fix
        qm.gainItem(3994003, 1); // quest-item-fix
        qm.gainItem(3994005, 1); // quest-item-fix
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
