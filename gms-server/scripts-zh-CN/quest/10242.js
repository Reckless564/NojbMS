/*
 * 任务 10242：??? ????1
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
    if (status == 0) {
        qm.sendNext("希望在冒险岛开更多春花~所以需要可以研究的许多花。有带来要给我的春花吗？");
    } else {
        if (qm.haveItem(2022526, 3)) { qm.gainItem(2022526, -3); }
        if (qm.canHold(1012139, 1)) { qm.gainItem(1012139, 1); }
        qm.forceCompleteQuest();
        qm.sendOk("#e??? ????1#n\r\n\r\n辛苦了。\r\n\r\n#v1012139##t1012139# x1");
        qm.dispose();
    }
}