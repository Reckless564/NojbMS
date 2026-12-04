/*
 * 任务 10241：????? ????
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
        qm.sendNext("感谢你为我带来春花的花瓣及闪耀的阳光，让我看看这是哪种春花...");
    } else {
        if (qm.haveItem(4032265, 10)) { qm.gainItem(4032265, -10); }
        if (qm.haveItem(4032270, 10)) { qm.gainItem(4032270, -10); }
        if (qm.canHold(2022526, 1)) { qm.gainItem(2022526, 1); }
        if (qm.canHold(2022527, 1)) { qm.gainItem(2022527, 1); }
        if (qm.canHold(2022528, 1)) { qm.gainItem(2022528, 1); }
        qm.forceCompleteQuest();
        qm.sendOk("#e????? ????#n\r\n\r\n辛苦了。\r\n\r\n#v2022526##t2022526# x1\r\n#v2022527##t2022527# x1\r\n#v2022528##t2022528# x1");
        qm.dispose();
    }
}