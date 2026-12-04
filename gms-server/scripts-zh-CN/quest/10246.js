/*
 * 任务 10246：??? ????2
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
        qm.sendNext("春花真的给人家很温暖的香气~呵呵~要给我那个春花吗？");
    } else {
        if (qm.haveItem(2022527, 3)) { qm.gainItem(2022527, -3); }
        if (qm.canHold(1012140, 1)) { qm.gainItem(1012140, 1); }
        qm.forceCompleteQuest();
        qm.sendOk("#e??? ????2#n\r\n\r\n辛苦了。\r\n\r\n#v1012140##t1012140# x1");
        qm.dispose();
    }
}