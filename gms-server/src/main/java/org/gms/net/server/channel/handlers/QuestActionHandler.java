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
package org.gms.net.server.channel.handlers;

import org.gms.client.Character;
import org.gms.client.Client;
import org.gms.constants.id.MapId;
import org.gms.net.AbstractPacketHandler;
import org.gms.net.packet.InPacket;
import org.gms.scripting.quest.QuestScriptManager;
import org.gms.server.life.NPC;
import org.gms.server.quest.Quest;
import org.gms.util.I18nUtil;
import org.gms.util.PacketCreator;

import java.awt.*;

/**
 * @author Matze
 */
public final class QuestActionHandler extends AbstractPacketHandler {
    private static final short LOST_WHITE_ESSENCE_QUEST = 4522;
    private static final short CAPTAIN_LATANICA_RETURN_QUEST = 4523;
    private static final int WHITE_ESSENCE = 4000381;

    private static void sendNpcOk(Client c, int npc, String message) {
        c.sendPacket(PacketCreator.getNPCTalk(npc, (byte) 0, message, "00 00", (byte) 0));
    }

    // isNpcNearby thanks to GabrielSin
    private static boolean isNpcNearby(InPacket p, Character player, Quest quest, int npcId) {
        Point playerP;
        Point pos = player.getPosition();

        if (p.available() >= 4) {
            playerP = new Point(p.readShort(), p.readShort());
            if (playerP.distance(pos) > 1000) {     // thanks Darter (YungMoozi) for reporting unchecked player position
                playerP = pos;
            }
        } else {
            playerP = pos;
        }

        if (!quest.isAutoStart() && !quest.isAutoComplete()) {
            NPC npc = player.getMap().getNPCById(npcId);
            if (npc == null) {
                // 任务面板（灯泡）可在任意地图远程接受/完成任务，此时当前地图没有该 NPC，
                // 无法做距离校验，直接放行，避免点击“接受”后没有任何反应。
                return true;
            }

            Point npcP = npc.getPosition();
            if (Math.abs(npcP.getX() - playerP.getX()) > 1200 || Math.abs(npcP.getY() - playerP.getY()) > 800) {
                player.dropMessage(5, I18nUtil.getMessage("QuestActionHandler.isNpcNearby.message1"));
                return false;
            }
        }

        return true;
    }

    @Override
    public final void handlePacket(InPacket p, Client c) {
        byte action = p.readByte();
        short questid = p.readShort();
        Character player = c.getPlayer();
        Quest quest = Quest.getInstance(questid);
        if (player.getMapId() == MapId.JAIL) {   //监狱地图不可使用任务脚本
            player.dropMessage(1,I18nUtil.getMessage("ActionHandler.map.message1"));
            return;
        }
        switch (action) {
            case 0: // Restore lost item, Credits Darter ( Rajan )
                p.readInt();
                int itemid = p.readInt();
                quest.restoreLostItem(player, itemid);
                break;
            case 1: { // Start Quest
                int npc = p.readInt();
                if (!isNpcNearby(p, player, quest, npc)) {
                    return;
                }
                if (quest.canStart(player, npc)) {
                    boolean success = QuestScriptManager.getInstance().checkFunctionExists(c, questid, npc, "start");
                    boolean hasScriptRequirement = quest.hasScriptRequirement(false);
                    if (hasScriptRequirement && success) {
                        QuestScriptManager.getInstance().start(c, questid, npc);
                    } else {
                        quest.start(player, npc);
                    }
                } else if (questid == LOST_WHITE_ESSENCE_QUEST && player.haveItem(WHITE_ESSENCE)) {
                    sendNpcOk(c, npc, I18nUtil.getMessage("QuestActionHandler.hasWhiteEssence.message1"));
                } else if (questid == CAPTAIN_LATANICA_RETURN_QUEST && player.haveItem(WHITE_ESSENCE)) {
                    sendNpcOk(c, npc, I18nUtil.getMessage("QuestActionHandler.hasWhiteEssenceForLatanica.message1"));
                }
                break;
            }
            case 2: { // Complete Quest
                int npc = p.readInt();
                if (!isNpcNearby(p, player, quest, npc)) {
                    return;
                }
                if (quest.canComplete(player, npc)) {
                    boolean success = QuestScriptManager.getInstance().checkFunctionExists(c, questid, npc, "end");
                    boolean hasScriptRequirement = quest.hasScriptRequirement(true);
                    if (hasScriptRequirement && success) {
                        QuestScriptManager.getInstance().end(c, questid, npc);
                    } else {
                        if (p.available() >= 2) {
                            int selection = p.readShort();
                            quest.complete(player, npc, selection);
                        } else {
                            quest.complete(player, npc);
                        }
                    }
                }
                break;
            }
            case 3: // forfeit quest
                quest.forfeit(player);
                break;
            case 4: { // scripted start quest
                int npc = p.readInt();
                if (!isNpcNearby(p, player, quest, npc)) {
                    return;
                }
                if (QuestScriptManager.getInstance().isScriptActive(c, questid, true)) {
                    // v92：脚本“接受/拒绝”弹窗点接受会再次发 action 4，按接受推进脚本
                    QuestScriptManager.getInstance().start(c, (byte) 1, (byte) 1, 0);
                    return;
                }
                if (quest.canStart(player, npc)) {
                    if (QuestScriptManager.getInstance().checkFunctionExists(c, questid, npc, "start")) {
                        QuestScriptManager.getInstance().start(c, questid, npc);
                    } else {
                        // 客户端认为该任务有脚本（点击“接受”走 action 4），但服务端没有对应脚本，
                        // 这里回退为普通开始任务，避免点击接受后毫无反应。
                        quest.start(player, npc);
                    }
                }
                break;
            }
            case 5: { // scripted end quests
                int npc = p.readInt();
                if (!isNpcNearby(p, player, quest, npc)) {
                    return;
                }
                if (QuestScriptManager.getInstance().isScriptActive(c, questid, false)) {
                    // 同理：结束脚本的接受弹窗再次发 action 5
                    QuestScriptManager.getInstance().end(c, (byte) 1, (byte) 1, 0);
                    return;
                }
                if (quest.canComplete(player, npc)) {
                    if (QuestScriptManager.getInstance().checkFunctionExists(c, questid, npc, "end")) {
                        QuestScriptManager.getInstance().end(c, questid, npc);
                    } else {
                        // 同上：缺少结束脚本时回退为普通完成任务
                        if (p.available() >= 2) {
                            int selection = p.readShort();
                            quest.complete(player, npc, selection);
                        } else {
                            quest.complete(player, npc);
                        }
                    }
                }
                break;
            }
        }
    }
}
