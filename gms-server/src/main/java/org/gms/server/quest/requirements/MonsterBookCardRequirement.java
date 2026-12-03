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
package org.gms.server.quest.requirements;

import org.gms.client.Character;
import org.gms.provider.Data;
import org.gms.provider.DataTool;
import org.gms.server.quest.Quest;
import org.gms.server.quest.QuestRequirementType;
import org.gms.util.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;

/**
 * v92 "mbcard" 任务要求：需要收集指定怪物卡片并达到指定等级。
 *
 * @author Arnah (Vertisy)
 */
public class MonsterBookCardRequirement extends AbstractQuestRequirement {
    private final List<Pair<Integer, Integer>> cards = new ArrayList<>();

    public MonsterBookCardRequirement(Quest quest, Data data) {
        super(QuestRequirementType.MB_CARD);
        processData(data);
    }

    @Override
    public void processData(Data data) {
        for (Data entry : data.getChildren()) {
            cards.add(new Pair<>(DataTool.getInt("id", entry), DataTool.getInt("min", entry)));
        }
    }

    @Override
    public boolean check(Character chr, Integer npcid) {
        for (Pair<Integer, Integer> reqCard : cards) {
            boolean satisfied = false;
            for (Entry<Integer, Integer> bookCard : chr.getMonsterBook().getCards().entrySet()) {
                if (bookCard.getKey().equals(reqCard.getLeft()) && bookCard.getValue() >= reqCard.getRight()) {
                    satisfied = true;
                    break;
                }
            }
            if (!satisfied) {
                return false;
            }
        }
        return true;
    }
}
