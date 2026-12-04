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
import org.gms.server.life.Monster;
import org.gms.server.maps.MapObject;
import org.gms.server.maps.MapObjectType;
import org.gms.server.maps.MapleMap;
import org.gms.util.PacketCreator;
import org.gms.exception.EmptyMovementException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 怪物移动（0xDC MOVE_LIFE）。
 *
 * 某国内极具影响力的天花板私服 v92 的怪物移动包在 oid/moveid 之后还有一段头部（技能/多目标表），
 * 之后才是 MovePath（起始坐标 + 速度 + 元素数 + 元素）。
 * 头部结构：2B + 4B + int 目标数(每个 8B) + int 目标数(每个 4B) + 1B + 4×int = 31B。
 * 之前用“18B 尾部 + 0x11”签名扫描定位 MovePath，但实际怪物包尾部是 17B 且首字节不是 0x11，
 * 导致所有怪物移动都无法解析、服务端坐标停留在出生点，掉落物因而出现在刷新点。
 * 这里改为按 v92 头部结构精确定位，再复用 consumeMovePath 更新坐标。
 */
public final class MoveLifeHandler extends AbstractMovementPacketHandler {
    private static final Logger log = LoggerFactory.getLogger(MoveLifeHandler.class);

    @Override
    public void handlePacket(InPacket p, Client c) {
        Character player = c.getPlayer();
        MapleMap map = player.getMap();

        if (player.isChangingMaps()) {  // thanks Lame for noticing mob movement shuffle (mob OID on different maps) happening on map transitions
            return;
        }

        int objectid = p.readInt();
        short moveid = p.readShort();
        MapObject mmo = map.getMapObject(objectid);
        if (mmo == null || mmo.getType() != MapObjectType.MONSTER) {
            return;
        }

        Monster monster = (Monster) mmo;

        Boolean aggro = monster.aggroMoveLifeUpdate(player);
        if (aggro == null) {
            return;
        }

        c.sendPacket(PacketCreator.moveMonsterResponse(objectid, moveid, monster.getMp(), aggro));

        if (!skipMonsterMoveHeader(p)) {
            // 头部不合法时保留原坐标，不抛异常打断后续包
            log.debug("MOVE_LIFE 头部解析失败 oid={} remaining={}", objectid, p.available());
            return;
        }

        try {
            updatePosition(p, monster, -2); // Thanks Doodle & ZERO傑洛 for noticing sponge-based bosses moving out of stage in case of no-offset applied
            map.moveMonster(monster, monster.getPosition());
        } catch (EmptyMovementException e) {
            // ignore malformed movement
        }
    }

    /**
     * 跳过 某国内极具影响力的天花板私服 v92 怪物移动包头部的技能/多目标表。
     *
     * @return 头部合法返回 true，此时 readerIndex 正好位于 MovePath 起点
     */
    private static boolean skipMonsterMoveHeader(InPacket p) {
        if (p.available() < 31) {
            return false;
        }
        p.skip(2);  // nextAttackPossible / skill
        p.skip(4);  // 技能等级数据
        int attackTargets = p.readInt();
        if (attackTargets < 0 || attackTargets > 16 || p.available() < attackTargets * 8 + 4) {
            return false;
        }
        p.skip(attackTargets * 8);
        int skillTargets = p.readInt();
        if (skillTargets < 0 || skillTargets > 32 || p.available() < skillTargets * 4 + 17) {
            return false;
        }
        p.skip(skillTargets * 4);
        p.skip(17); // 1B + 4×int
        return true;
    }
}
