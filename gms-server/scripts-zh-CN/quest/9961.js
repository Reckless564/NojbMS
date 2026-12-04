/*
 * 任务 9961：?? ????
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.sendOk("看来你对今年的运势不感兴趣啊。");
        qm.dispose();
        return;
    }
    status++;
    if (status == 0) {
        qm.sendAcceptDecline("哦！#b#h0#！#k你已经听到传闻了吗？是啊，没错。迎接新年，让我给你看看今年的运势。");
    } else {
        qm.forceStartQuest();
        qm.gainItem(4220023, 1); // quest-item-fix
        qm.sendOk("拜托你了。完成后回来找我。");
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
    status++;
        qm.forceCompleteQuest();
        qm.sendOk("#e?? ????#n\r\n\r\n辛苦了。");
        qm.dispose();
}