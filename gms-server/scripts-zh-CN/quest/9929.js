/*
 * 任务 9929：玩偶匠人乔纳斯
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;
var texts = ["...谁啊？...有什么事吗...？找我有什么事情吗...？\\r\\n#L0# #b听说正在举行万圣节舞会，您不去参加吗？", "...我得制作娃娃...所以不能去。因为还没能制作出完美的娃娃...还...还没...\\r\\n#L0# #b要是您很忙的话，需要我帮忙吗？", "...试一试也没什么坏处...我已经把娃娃的骨架做好了...那你现在就开始#b制作娃娃#k吧。"];

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.sendOk("如果你想做的话，请再来找我。");
        qm.dispose();
        return;
    }
    status++;
    if (status < 2) {
        qm.sendNext(texts[status]);
    } else if (status == 2) {
        qm.sendAcceptDecline(texts[status]);
    } else {
        if (qm.canHold(4220021, 1)) { qm.gainItem(4220021, 1); }
        qm.forceStartQuest();
        qm.sendOk("给你...这是做好了骨架的娃娃。只要在上面贴上#b#t4031838##k，做成人的模样就行了。不停地往上贴#t4031838#的话，就可以逐渐把形状做出来。请你去旁边坏了的#r娃娃#k身上找到#t4031838#，然后把娃娃完成。");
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
        qm.sendOk("#e玩偶匠人乔纳斯#n\r\n\r\n辛苦了。");
        qm.dispose();
}