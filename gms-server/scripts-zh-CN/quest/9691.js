/*
 * 任务 9691：???? 2? 14?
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
        qm.sendNext("자. 그럼 문제를 풀어볼까?");
    } else {
        qm.forceCompleteQuest();
        qm.sendOk("#e???? 2? 14?#n\r\n\r\n辛苦了。");
        qm.dispose();
    }
}