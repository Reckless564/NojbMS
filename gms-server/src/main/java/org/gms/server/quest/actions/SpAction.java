package org.gms.server.quest.actions;

import org.gms.client.Character;
import org.gms.client.Job;
import org.gms.constants.game.GameConstants;
import org.gms.provider.Data;
import org.gms.provider.DataTool;
import org.gms.server.quest.Quest;
import org.gms.server.quest.QuestActionType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 任务奖励技能点（Quest.wz/Act.img 中的 sp 节点）。
 * v92 龙神任务（如 22300/22500/22506）通过该节点发放 SP，
 * 结构为 sp/{0}/sp_value + sp/{0}/job/{0}。
 */
public class SpAction extends AbstractQuestAction {

    private final Map<Integer, Integer> spByJob = new LinkedHashMap<>();

    public SpAction(Quest quest, Data data) {
        super(QuestActionType.SP, quest);
        processData(data);
    }

    @Override
    public void processData(Data data) {
        for (Data entry : data) {
            Data spValue = entry.getChildByPath("sp_value");
            Data jobs = entry.getChildByPath("job");
            if (spValue == null || jobs == null) {
                continue;
            }
            int amount = DataTool.getInt(spValue);
            for (Data jobData : jobs.getChildren()) {
                int jobId = DataTool.getInt(jobData);
                spByJob.merge(jobId, amount, Integer::sum);
            }
        }
    }

    @Override
    public void run(Character chr, Integer extSelection) {
        for (Map.Entry<Integer, Integer> entry : spByJob.entrySet()) {
            int jobId = entry.getKey();
            Job job = Job.getById(jobId);
            if (job == null) {
                continue;
            }
            if (chr.getJob() != job && !chr.getJob().isA(job)) {
                continue;
            }
            chr.gainSp(entry.getValue(), GameConstants.getSkillBook(jobId), false);
        }
    }
}
