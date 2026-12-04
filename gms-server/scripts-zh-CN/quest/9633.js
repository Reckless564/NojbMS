/*
 * 任务 9633：??? ?? ?? ?? II
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.sendOk("你可能还没有充分的自信吧？如果你想向我证明自己的强大，可以随时来找我。");
        qm.dispose();
        return;
    }
    status++;
    if (status == 0) {
        qm.sendAcceptDecline("#b#h0#！#k好久不见。这段时间的冒险生活愉快吗？看到你又成长了很多，我感到非常欣慰。我想看看你到底变强了多少，你想试试看吗？");
    } else {
        qm.forceStartQuest();
        qm.sendOk("好的。你去搜集80个#b#t04000024##k和#b100个#t04000020##k，然后再来找我。那样的话，我就认可你真的变强了。");
        qm.dispose();
    }
}