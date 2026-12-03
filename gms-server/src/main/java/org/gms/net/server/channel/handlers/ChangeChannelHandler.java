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
import org.gms.net.server.Server;
import org.gms.util.PacketCreator;

/**
 * @author Matze
 */
public final class ChangeChannelHandler extends AbstractPacketHandler {

    @Override
    public final void handlePacket(InPacket p, Client c) {
        // 客户端发送的频道号与登录界面一致，为 0-based（与 SET_FIELD/好友等频道字段一致），转为服务端 1-based 频道 id
        int channel = p.readByte() + 1;
        p.readInt();
        c.getPlayer().getAutoBanManager().setTimestamp(6, Server.getInstance().getCurrentTimestamp(), 3);
        if (c.getChannel() == channel) {
            // 选择当前所在频道时只是空操作，不能因此断开连接（否则账号会被踢下线而客户端仍然存活）
            c.sendPacket(PacketCreator.enableActions());
            return;
        } else if (c.getPlayer().getCashShop().isOpened() || c.getPlayer().getMiniGame() != null || c.getPlayer().getPlayerShop() != null || c.getPlayer().getTrade() != null) {
            c.sendPacket(PacketCreator.enableActions());
            return;
        }

        c.changeChannel(channel);
    }
}