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
import org.gms.net.packet.InPacket;
import org.gms.net.packet.Packet;
import org.gms.server.maps.MapleMap;
import org.gms.util.PacketCreator;
import org.gms.exception.EmptyMovementException;

public final class MovePlayerHandler extends AbstractMovementPacketHandler {
    @Override
    public final void handlePacket(InPacket p, Client c) {
        Character mover = c.getPlayer();
        move(p, mover);
    }

    private void move(InPacket p, Character mover) {
        // WingsMS v92：opcode（及 Wings 4 字节前缀，已在 Client.channelRead 跳过）之后还有 29 字节头部，
        // 之后才是 MovePath（起始坐标 + 速度 + 元素数 + 元素）。官方抓包实测，v83 的 8 字节是错的，
        // 会导致服务端记录的玩家坐标全部错乱。
        p.skip(29);
        try {   // thanks Sa for noticing empty movement sequences crashing players
            int movementDataStart = p.getPosition();
            updatePosition(p, mover, 0);
            // MovePath 之后固定 18 字节尾部（首字节 0x11），转发给其他客户端时一并带上
            p.skip(Math.min(18, p.available()));
            long movementDataLength = p.getPosition() - movementDataStart; //how many bytes were read by updatePosition
            p.seek(movementDataStart);

            MapleMap map = mover.getMap();
            map.movePlayer(mover, mover.getPosition());
            Packet movement = PacketCreator.movePlayer(mover.getId(), p, movementDataLength);
            if (mover.isHidden()) {
                map.broadcastGMMessage(mover, movement, false);
            } else {
                map.broadcastMessage(mover, movement, false);
            }
        } catch (EmptyMovementException e) {
        }
    }
}
