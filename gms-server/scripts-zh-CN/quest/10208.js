/*
 * 任务 10208：黑魔法师的痕迹
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.sendOk("你是害怕了吧？没办法，看来只能找别人了。");
        qm.dispose();
        return;
    }
    status++;
    if (status == 0) {
        qm.sendAcceptDecline("小女皇在冒险岛世界出现后，黑魔法师的气息好像变得更强了。听说已经出现了因为黑魔法师的气息而变质的物质。吃了变质的物质之后，怪物也许会变的更强。必须尽快对变质的物质进行分析才行...你能帮我吗？");
    } else {
        qm.forceStartQuest();
        qm.gainItem(4001239, 20); // quest-item-fix
        qm.sendOk("谢谢。变质的物质上的黑暗气息，有可能会对你产生影响。你...去搜集#b#t4001239# #k应该会好一点。搜集到变质的物质之后，可以交给我，也可以交给佳佳或卡珊德拉。每个人都在进行不同的研究，所以报酬也会有所不同。那就拜托你了。");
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
        qm.sendOk("#e黑魔法师的痕迹#n\r\n\r\n辛苦了。");
        qm.dispose();
}