/* 任务 22109： 龙神第10次转职  */
var status = -1;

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
    if (status == 0) {
        qm.sendAcceptDecline("你已经满足了龙神第10次转职的条件。\r\n\r\n接受转职吗？");
    } else {
        var quest = qm.getQuest();
        var jobId = (quest == 22100) ? 2200 : (2209 + (quest - 22100));
        qm.changeJobById(jobId);
        qm.forceStartQuest();
        qm.forceCompleteQuest();
        qm.sendOk("从今天起，你就是#b" + qm.getPlayer().getJob().getName() + "#k了。\r\n\r\n继续和玛瑙龙一起成长吧。");
        qm.dispose();
    }
}
