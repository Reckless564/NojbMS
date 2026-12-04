/*
 * 任务 10351：英雄的记忆
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;
var texts = ["怎么样？战神的痕迹全部搜集到了？好像还缺一点吧？\\r\\n#b#L0#是的，还没搜集齐12个。#l\\n#k", "你好像已经把战神的事情全忘光了...\\r\\n#b#L0#怎么会！我可记得清清楚楚！！#l\\n#k", "是吗？那么...等待英雄们从封印中醒来的少女的名字叫什么？\\r\\n#b#L0#简#l\\n#L1#小荳#l\\n#L2#利琳#l\\n#k", "是的...在里恩等待英雄醒来的少女是利琳...你还没忘记啊？"];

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
    if (status < 3) {
        qm.sendNext(texts[status]);
    } else if (status == 3) {
        qm.sendAcceptDecline(texts[status]);
    } else {
        qm.forceStartQuest();
        qm.sendOk("也许战神是因为那个少女的执着而复活的...对了，#h0#...你想要战神的痕迹吧？但是人并不总能心想事成，难道不是吗");
        qm.dispose();
    }
}