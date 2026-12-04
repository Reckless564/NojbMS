/*
 * 任务 10283： 人气怪物的肖像画：三眼章鱼 
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.sendOk("很好，随你的便。竟敢拒绝#b#p9010010##k大人我的委托，你一定会后悔的。");
        qm.dispose();
        return;
    }
    status++;
    if (status == 0) {
        qm.sendAcceptDecline("嗯，真让人担心。为了纪念冒险岛4周年，我们必须向帮助冒险岛发展的人表示感谢，但是我们缺少人手...怎么样？你能帮帮我吗？");
    } else {
        if (qm.canHold(4220149, 1)) { qm.gainItem(4220149, 1); }
        qm.forceStartQuest();
        qm.sendOk("好的，#b#h0##k，你只要在这个#t04220149:#上面画上三眼章鱼的肖像画就行。绘制肖像画的方法是搜集#t04032303:#，然后在空白图画纸上使用。这你应该已经知道了吧？\\r\\n ");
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
        qm.sendOk("#e 人气怪物的肖像画：三眼章鱼 #n\r\n\r\n辛苦了。");
        qm.dispose();
}