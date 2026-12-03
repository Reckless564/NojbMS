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
import org.gms.net.AbstractPacketHandler;
import org.gms.net.packet.InPacket;
import org.gms.net.server.coordinator.world.InviteCoordinator;
import org.gms.net.server.coordinator.world.InviteCoordinator.InviteResult;
import org.gms.net.server.coordinator.world.InviteCoordinator.InviteResultType;
import org.gms.net.server.coordinator.world.InviteCoordinator.InviteType;
import org.gms.net.server.world.Party;
import org.gms.util.PacketCreator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * v92 组队邀请结果独立为 C2S 0x8F（v83 是 0x8E 的子操作码）。
 * 客户端反编译：0x8F + byte action + int partyId
 * 0x1A = 接受邀请，0x1B = 拒绝邀请；0x16/0x17/0x18 为组队搜索相关动作。
 */
public final class PartyResultHandler extends AbstractPacketHandler {
    private static final Logger log = LoggerFactory.getLogger(PartyResultHandler.class);

    @Override
    public void handlePacket(InPacket p, Client c) {
        int action = p.readUnsignedByte();
        int partyId = p.available() >= 4 ? p.readInt() : -1;
        Character player = c.getPlayer();
        log.info("DEBUG PARTY_RESULT action=0x{} partyId={}", Integer.toHexString(action), partyId);
        switch (action) {
            case 0x1A: { // accept invite
                InviteResult res = InviteCoordinator.answerInvite(InviteType.PARTY, player.getId(), partyId, true);
                if (res.result == InviteResultType.ACCEPTED) {
                    Party.joinParty(player, partyId, false);
                } else {
                    c.sendPacket(PacketCreator.serverNotice(5, "You couldn't join the party due to an expired invitation request."));
                }
                break;
            }
            case 0x1B: { // deny invite
                InviteCoordinator.answerInvite(InviteType.PARTY, player.getId(), partyId, false);
                break;
            }
            default:
                // 组队搜索等动作暂不处理，仅记录，避免误解析
                log.info("DEBUG PARTY_RESULT unhandled action=0x{}", Integer.toHexString(action));
        }
    }
}
