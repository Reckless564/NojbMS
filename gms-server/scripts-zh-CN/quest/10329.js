/*
 * 任务 10329：遗物大会开始
 * 依据 某国内极具影响力的天花板私服 v92 客户端 Quest.wz 数据补写（NPC/等级/需求/奖励与客户端一致）。
 */

var status = -1;
var texts = ["咦？我都没和你说，你就已经开始啦~你还真是干劲十足啊！#b#L0#你在说什么啊？#l\\n#k", "咦？你真的什么都不知道，只是偶然发现的吗？这可真是神奇。哈哈！我说的是遗物大会。我最近被古代的遗物给迷住了。#b#L0#遗物？你是说发光的石头吗？#l\\n#k", "啊，也可以那么说~谁都不知道里面装的是什么东西~捕捉怪物，搜集怪物体内的发光的石头，我就会给你点数。根据点数，还可以获得很不错的礼物~#b#L0#是什么礼物呢？#l\\n#k", "嗯，超过5000点的话，就可以在#v01022088:#和#v01002981:#中任选一样。如果能在周末发奖时进入Top10，我就能帮你把#v01022089:和#v01002981:#的期限改成#r无限期#k~"];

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
        qm.sendOk("拜托你了。完成后回来找我。");
        qm.dispose();
    }
}