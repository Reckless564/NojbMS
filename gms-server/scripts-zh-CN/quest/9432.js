/*
 * 任务 9432：??? ??? ??
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;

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
        qm.forceCompleteQuest();
        qm.sendOk("#e??? ??? ??#n\r\n\r\n辛苦了。");
        qm.dispose();
}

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
        qm.sendAcceptDecline("接取任务后将补发以下任务道具：\r\n· 道具 4000216 x50\r\n· 道具 4031322 x1\r\n· 道具 4031323 x1\r\n\r\n是否接受？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(4000216, 50); // quest-item-fix
        qm.gainItem(4031322, 1); // quest-item-fix
        qm.gainItem(4031323, 1); // quest-item-fix
        qm.sendOk("任务已开始，所需任务道具已放入背包。");
        qm.dispose();
    }
}
