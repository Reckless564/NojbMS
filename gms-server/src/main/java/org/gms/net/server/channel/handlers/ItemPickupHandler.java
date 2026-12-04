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
import org.gms.client.autoban.AutobanFactory;
import org.gms.net.AbstractPacketHandler;
import org.gms.net.packet.InPacket;
import org.gms.util.I18nUtil;
import org.gms.util.PacketCreator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.gms.server.maps.MapObject;

import java.awt.*;

/**
 * @author Matze
 * @author Ronan
 */
public final class ItemPickupHandler extends AbstractPacketHandler {
    private static final Logger log = LoggerFactory.getLogger(ItemPickupHandler.class);

    @Override
    public void handlePacket(final InPacket p, final Client c) {
        Point clientPos;
        int oid;
        if (p.available() >= 17) {
            // 某国内极具影响力的天花板私服 v92（Vertisy v92）：byte + int timestamp + pos + int oid + int 保留
            p.readByte();
            p.readInt(); //Timestamp
            clientPos = p.readPos(); //cpos
            oid = p.readInt();
        } else {
            // 旧版 v83：int timestamp + byte + pos + int oid
            p.readInt(); //Timestamp
            p.readByte();
            clientPos = p.readPos(); //cpos
            oid = p.readInt();
        }
        Character chr = c.getPlayer();
        MapObject ob = chr.getMap().getMapObject(oid);
        if (ob == null) {
            // 拾取包结构识别失败时便于排查（正常不打印）
            log.info("WINGS_PICKUP oid={} not found remaining={}", oid, p.available());
            c.sendPacket(PacketCreator.enableActions());
            return;
        }

        // 服务端坐标来自 0x2E 移动包，Wings 的移动包格式尚未适配，改用客户端上报的拾取坐标校验
        Point obPos = ob.getPosition();
        if (Math.abs(clientPos.getX() - obPos.getX()) > 800 || Math.abs(clientPos.getY() - obPos.getY()) > 600) {

//            AutobanFactory.DISTANCE_HACK.alert(chr, "玩家" + chr.getName() + "地图ID：" + chr.getMapId() + "距离物品: " + Math.abs(clientPos.getX() - obPos.getX()) + " " + Math.abs(clientPos.getY() - obPos.getY()));
            AutobanFactory.ITEM_VAC.addPoint(chr.getAutoBanManager(), "玩家" + chr.getName() + "地图ID：" + chr.getMapId() + "距离物品: " + Math.abs(clientPos.getX() - obPos.getX()) + " " + Math.abs(clientPos.getY() - obPos.getY()));
            log.warn(I18nUtil.getLogMessage("ItemPickupHandler.handlePacket.warn1"), chr.getName(), chr.getMapId(), Math.abs(clientPos.getX() - obPos.getX()), Math.abs(clientPos.getY() - obPos.getY()));
            c.sendPacket(PacketCreator.enableActions());
            return;
        }

        chr.pickupItem(ob);
    }
}
