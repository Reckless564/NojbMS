/*
 * 任务 3926：教训红蝎子团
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
        qm.sendNext("呵呵。看你的表情，你已经把红蝎子团的宝物分给#m260000000#村子里的人们了？这下心里舒坦多了吧？");
    } else {
        qm.gainExp(6500);
        qm.forceCompleteQuest();
        qm.sendOk("#e教训红蝎子团#n\r\n\r\n辛苦了。\r\n\r\n#b经验 +6500#k");
        qm.dispose();
    }
}