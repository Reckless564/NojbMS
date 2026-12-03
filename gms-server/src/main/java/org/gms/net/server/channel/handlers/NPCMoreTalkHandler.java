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

import org.gms.client.Client;
import org.gms.net.AbstractPacketHandler;
import org.gms.net.packet.InPacket;
import org.gms.scripting.npc.NPCScriptManager;
import org.gms.scripting.quest.QuestScriptManager;

/**
 * @author Matze
 */
public final class NPCMoreTalkHandler extends AbstractPacketHandler {
    @Override
    public final void handlePacket(InPacket p, Client c) {
        byte lastMsg = p.readByte(); // 00 (last msg type I think)
        byte action = p.readByte(); // 00 = end chat, 01 == follow
        // 客户端回传的是 v92 的 ScriptMessageType，脚本仍按 v83 的编号判断 type，
        // 这里统一翻译回 v83 编号后再交给脚本。
        byte scriptType = toScriptMsgType(lastMsg);
        // v92 的 AskText = 3，回包为 lastMsg + action + string；
        // 仅当确实带有回传文本时才按文本输入处理
        if (lastMsg == 3 && p.available() > 0) {
            if (action != 0) {
                String returnText = p.readString();
                if (c.getQM() != null) {
                    c.getQM().setGetText(returnText);
                    if (c.getQM().isStart()) {
                        QuestScriptManager.getInstance().start(c, action, scriptType, -1);
                    } else {
                        QuestScriptManager.getInstance().end(c, action, scriptType, -1);
                    }
                } else {
                    c.getCM().setGetText(returnText);
                    cmRouting(c, action, scriptType, -1);
                }
            } else if (c.getQM() != null) {
                c.getQM().dispose();
            } else {
                c.getCM().dispose();
            }
            return;
        }
        int selection = -1;
        if (p.available() >= 4) {
            selection = p.readInt();
        } else if (p.available() > 0) {
            selection = p.readUnsignedByte();
        }
        if (c.getQM() != null) {
            if (c.getQM().isStart()) {
                QuestScriptManager.getInstance().start(c, action, scriptType, selection);
            } else {
                QuestScriptManager.getInstance().end(c, action, scriptType, selection);
            }
        } else if (c.getCM() != null) {
            cmRouting(c, action, scriptType, selection);
        }
    }

    /**
     * v92 ScriptMessageType -> v83 脚本使用的 type 编号。
     * 0 Say / 2 AskYesNo / 3 AskText / 4 AskNumber / 5 AskMenu / 8 AskAvatar / 13 AskAccept
     */
    private static byte toScriptMsgType(byte msgType) {
        return switch (msgType) {
            case 2 -> 1;   // AskYesNo   -> sendYesNo
            case 3 -> 2;   // AskText    -> sendGetText
            case 4 -> 3;   // AskNumber  -> sendGetNumber
            case 5 -> 4;   // AskMenu    -> sendSimple
            case 8 -> 7;   // AskAvatar  -> sendStyle
            case 13 -> 12; // AskAccept  -> sendAcceptDecline
            default -> msgType;
        };
    }

    private void cmRouting(Client c, byte action, byte lastMsg, int selection) {
        if (c.getCM().getNextLevelContext().getLevelType() == null) {
            NPCScriptManager.getInstance().action(c, action, lastMsg, selection);
        } else {
            NPCScriptManager.getInstance().nextLevel(c, action, lastMsg, selection);
        }
    }
}