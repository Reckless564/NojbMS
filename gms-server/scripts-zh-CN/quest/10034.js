/*
 * 任务 10034：???? ??? ??
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;
var texts = ["您好，#h0#！不多不少，只要跟中秋一样就好~听过这句话吧？日日夜夜盼望的中秋终于到了！迎中秋在枫叶世界正进行着各式各样的活动。", "在本次中秋，除了#b制做节庆食物#k、#b收集字母来制造单字#k以外，月妙们也准备了#b月球旅游#k。#h0#也去看看吧！", "一年只有一次，满月离大地最近的此刻才能跳上月球。月妙们为#h0#准备了#b月宫邀请券#k，您要接受吗？"];

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.sendOk("如果想与月妙度过美丽的中秋，请再跟我对话。");
        qm.dispose();
        return;
    }
    status++;
    if (status < 2) {
        qm.sendNext(texts[status]);
    } else if (status == 2) {
        qm.sendAcceptDecline(texts[status]);
    } else {
        qm.forceStartQuest();
        qm.sendOk("打开消耗栏，双击#b月宫邀请券#k就会到达能跳上月球的月妙的娱乐园地。那么，祝您中秋愉快~");
        qm.dispose();
    }
}