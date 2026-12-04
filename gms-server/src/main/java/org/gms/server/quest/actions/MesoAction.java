/*
 This file is part of the OdinMS Maple Story Server
 Copyright (C) 2008 Patrick Huy <patrick.huy@frz.cc>
 Matthias Butz <matze@odinms.de>
 Jan Christian Meyer <vimes@odinms.de>

 This program is free software: you can redistribute it and/or modify
 it under the terms of the GNU Affero General Public License as
 published by the Free Software Foundation version 3 as published by
 the Free Software Foundation. You may not use, modify or distribute
 this program under any other version of the GNU Affero General Public
 License.

 This program is distributed in the hope that it will be useful,
 but WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 GNU Affero General Public License for more details.

 You should have received a copy of the GNU Affero General Public License
 along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.gms.server.quest.actions;

import org.gms.client.Character;
import org.gms.provider.Data;
import org.gms.provider.DataTool;
import org.gms.server.quest.Quest;
import org.gms.server.quest.QuestActionType;
import org.gms.util.NumberTool;

/**
 * @author Tyler (Twdtwd)
 */
public class MesoAction extends AbstractQuestAction {
    int mesos;

    public MesoAction(Quest quest, Data data) {
        super(QuestActionType.MESO, quest);
        questID = quest.getId();
        processData(data);
    }


    @Override
    public void processData(Data data) {
        mesos = DataTool.getInt(data);
    }

    @Override
    public void run(Character chr, Integer extSelection) {
        int gain = mesos;
        if (gain >= 0) {
            // 任务金币不受任务倍率影响（任务倍率只作用于任务经验）
            gain = NumberTool.floatToInt(gain * chr.getMesoRate());
        }
        // 使用客户端原生金币状态行（“金币增加了/减少了 (±N)”），与任务经验提示同款式
        chr.gainMeso(gain, true, false, true);
    }

    public static void runAction(Character chr, int gain) {
        if (gain < 0) {
            chr.gainMeso(gain, true, false, true);
        } else {
            // 任务金币不受任务倍率影响（任务倍率只作用于任务经验）
            chr.gainMeso(NumberTool.floatToInt(gain * chr.getMesoRate()), true, false, true);
        }
    }
} 
