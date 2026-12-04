/*
 * 任务 9543：Finding the Flowery Egg
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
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
        qm.sendAcceptDecline("#eFinding the Flowery Egg#n\r\n\r\n· 收集 #t4039019# x1\r\n\r\n愿意接受吗？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(4039019, 1); // quest-item-fix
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
        qm.sendOk("#eFinding the Flowery Egg#n\r\n\r\n辛苦了。");
        qm.dispose();
}