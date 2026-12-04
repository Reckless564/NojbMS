/*
 * 任务 28318：Olivia: "Bring My Daddy"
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
        qm.sendNext("你-你-你是谁？你想要什么？\\n\\n[别紧张，先生。我是来带你离开这里的。这是你女儿奥利维亚给你的信。]\\n");
    } else {
        if (qm.haveItem(4032443, 1)) { qm.gainItem(4032443, -1); }
        qm.forceCompleteQuest();
        qm.sendOk("#eOlivia: \"Bring My Daddy\"#n\r\n\r\n辛苦了。");
        qm.dispose();
    }
}