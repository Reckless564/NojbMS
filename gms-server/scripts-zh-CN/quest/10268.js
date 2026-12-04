/*
 * 任务 10268：佳佳的情书1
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
        qm.sendNext("“你...你是我的女人...from #p9000021#”这样写可以吗？");
    } else {
        if (qm.haveItem(4032272, 10)) { qm.gainItem(4032272, -10); }
        if (qm.haveItem(4032273, 10)) { qm.gainItem(4032273, -10); }
        qm.forceCompleteQuest();
        qm.sendOk("#e佳佳的情书1#n\r\n\r\n辛苦了。");
        qm.dispose();
    }
}