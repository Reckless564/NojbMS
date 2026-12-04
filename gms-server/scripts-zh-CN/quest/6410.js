/*
 * 任务 6410：解放怪兽大作战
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
        qm.sendNext("很谢谢你又找了一次。不知该如何报道这份恩情。不管是秀林茨大人还是你都非常的亲切。以和现在一样的心情去靠近怪兽的话，也许能成为朋友。不论什么时候都请不要忘记那份心情。");
    } else {
        qm.gainExp(1200000);
        if (qm.getPlayer().getJobId() == 522) {
            qm.teachSkill(5221009, 0, 10, -1);
        }
        qm.forceCompleteQuest();
        qm.sendOk("#e解放怪兽大作战#n\r\n\r\n辛苦了。\r\n\r\n#b经验 +1200000#k");
        qm.dispose();
    }
}