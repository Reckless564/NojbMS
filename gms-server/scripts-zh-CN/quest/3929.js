/*
 * 任务 3929：携詹的考验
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
        qm.sendNext("好。果然把所有粮食都送到了。很好。你肯定不是王妃的奸细。");
    } else {
        qm.gainExp(2000);
        qm.forceCompleteQuest();
        qm.sendOk("#e携詹的考验#n\r\n\r\n辛苦了。\r\n\r\n#b经验 +2000#k");
        qm.dispose();
    }
}