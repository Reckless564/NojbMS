/*
 * 任务 10266：击退隐藏的怪物
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;

function start(mode, type, selection) {
    if (mode == -1) {
        qm.dispose();
        return;
    }
    if (mode == 0) {
        qm.sendOk("你真的不能帮我吗？真让人失望...有的时候，谎言也是必需的！");
        qm.dispose();
        return;
    }
    status++;
    if (status == 0) {
        qm.sendAcceptDecline("呵呵~你好像已经做好欺骗怪物的准备了。香水很难制作，请一定要洒在人们看到怪物的地方！");
    } else {
        qm.forceStartQuest();
        qm.sendOk("有孩子在村子东面的某个地方看到了怪物。是什么地方来着？啊~看我的记性...你去村子东边洒香水试试。如果有怪物和你说话，一定要装成是小孩子！！");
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
    if (status == 0) {
        qm.sendNext("你找到并赶走隐藏的怪物了吗？");
    } else {
        if (qm.canHold(1012146, 1)) { qm.gainItem(1012146, 1); }
        if (qm.haveItem(4032286, 1)) { qm.gainItem(4032286, -1); }
        qm.forceCompleteQuest();
        qm.sendOk("#e击退隐藏的怪物#n\r\n\r\n辛苦了。\r\n\r\n#v1012146##t1012146# x1");
        qm.dispose();
    }
}