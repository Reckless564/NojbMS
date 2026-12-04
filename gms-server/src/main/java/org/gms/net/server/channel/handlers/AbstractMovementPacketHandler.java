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
import org.gms.net.AbstractPacketHandler;
import org.gms.net.packet.InPacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.gms.server.maps.AnimatedMapObject;
import org.gms.server.movement.AbsoluteLifeMovement;
import org.gms.server.movement.ChangeEquip;
import org.gms.server.movement.JumpDownMovement;
import org.gms.server.movement.LifeMovementFragment;
import org.gms.server.movement.RelativeLifeMovement;
import org.gms.server.movement.TeleportMovement;
import org.gms.exception.EmptyMovementException;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractMovementPacketHandler extends AbstractPacketHandler {
    private static final Logger log = LoggerFactory.getLogger(AbstractMovementPacketHandler.class);

    /**
     * v83 风格解析（仅宠物等旧路径还在用，保留原逻辑）。
     */
    protected List<LifeMovementFragment> parseMovement(InPacket p) throws EmptyMovementException {
        List<LifeMovementFragment> res = new ArrayList<>();
        byte numCommands = p.readByte();
        if (numCommands < 1) {
            throw new EmptyMovementException(p);
        }
        for (byte i = 0; i < numCommands; i++) {
            byte command = p.readByte();
            switch (command) {
                case 0: // normal move
                case 5:
                case 17: { // Float
                    short xpos = p.readShort();
                    short ypos = p.readShort();
                    short xwobble = p.readShort();
                    short ywobble = p.readShort();
                    short fh = p.readShort();
                    byte newstate = p.readByte();
                    short duration = p.readShort();
                    AbsoluteLifeMovement alm = new AbsoluteLifeMovement(command, new Point(xpos, ypos), duration, newstate);
                    alm.setFh(fh);
                    alm.setPixelsPerSecond(new Point(xwobble, ywobble));
                    res.add(alm);
                    break;
                }
                case 1: // jump
                case 2: // knockback
                case 6: // fj
                case 12:
                case 13: // Shot-jump-back thing
                case 16: // Float
                case 18:
                case 19: // Springs on maps
                case 20: // Aran Combat Step
                case 22: {
                    short xpos = p.readShort();
                    short ypos = p.readShort();
                    byte newstate = p.readByte();
                    short duration = p.readShort();
                    RelativeLifeMovement rlm = new RelativeLifeMovement(command, new Point(xpos, ypos), duration, newstate);
                    res.add(rlm);
                    break;
                }
                case 3: // teleport disappear
                case 4: // teleport appear
                case 7: // assaulter
                case 8: // assassinate
                case 9: // rush
                case 11: //chair
                {
                    short xpos = p.readShort();
                    short ypos = p.readShort();
                    short xwobble = p.readShort();
                    short ywobble = p.readShort();
                    byte newstate = p.readByte();
                    TeleportMovement tm = new TeleportMovement(command, new Point(xpos, ypos), newstate);
                    tm.setPixelsPerSecond(new Point(xwobble, ywobble));
                    res.add(tm);
                    break;
                }
                case 14:
                    p.skip(9); // jump down (?)
                    break;
                case 10: // Change Equip
                    res.add(new ChangeEquip(p.readByte()));
                    break;
                case 15: {
                    short xpos = p.readShort();
                    short ypos = p.readShort();
                    short xwobble = p.readShort();
                    short ywobble = p.readShort();
                    short fh = p.readShort();
                    short ofh = p.readShort();
                    byte newstate = p.readByte();
                    short duration = p.readShort();
                    JumpDownMovement jdm = new JumpDownMovement(command, new Point(xpos, ypos), duration, newstate);
                    jdm.setFh(fh);
                    jdm.setPixelsPerSecond(new Point(xwobble, ywobble));
                    jdm.setOriginFh(ofh);
                    res.add(jdm);
                    break;
                }
                case 21: {
                    p.skip(3);
                    break;
                }
                default:
                    log.warn("Unhandled case: {}", command);
                    throw new EmptyMovementException(p);
            }
        }

        if (res.isEmpty()) {
            throw new EmptyMovementException(p);
        }
        return res;
    }

    /**
     * 某国内极具影响力的天花板私服 v92 移动路径（MovePath）解析：
     * [startX short][startY short][vx short][vy short][count byte] + count 个元素。
     * 返回最终落点（绝对坐标元素覆盖，相对位移元素累加）。
     *
     * 元素长度（含 1 字节 type）依据官方抓包实测：
     * 0/5/14/35/36 = 18B，12 = 20B，3/4/6/7/8/10/11 = 10B，17 = 12B，
     * 1/2/13/16/18/31/32/33/34 = 8B，9 = 2B，其他 = 4B。
     */
    protected static Point consumeMovePath(InPacket p, int yOffset) throws EmptyMovementException {
        if (p.available() < 9) {
            throw new EmptyMovementException(p);
        }
        int x = p.readShort();
        int y = p.readShort() + yOffset;
        p.skip(4); // start velocity
        int commands = p.readByte() & 0xFF;
        if (commands < 1 || commands > 0x3C) {
            throw new EmptyMovementException(p);
        }

        Point pos = new Point(x, y);
        for (int i = 0; i < commands; i++) {
            ensure(p, 1);
            int type = p.readByte() & 0xFF;
            switch (type) {
                case 0, 5, 14, 35, 36 -> {
                    ensure(p, 17);
                    short nx = p.readShort();
                    short ny = p.readShort();
                    p.skip(10); // vx, vy, fh, xOffset, yOffset
                    p.skip(3);  // bMoveAction, tElapse
                    pos = new Point(nx, ny + yOffset);
                }
                case 12 -> {
                    ensure(p, 19);
                    short nx = p.readShort();
                    short ny = p.readShort();
                    p.skip(12); // vx, vy, fh, fhFallStart, xOffset, yOffset
                    p.skip(3);  // bMoveAction, tElapse
                    pos = new Point(nx, ny + yOffset);
                }
                case 3, 4, 6, 7, 8, 10 -> {
                    ensure(p, 9);
                    short nx = p.readShort();
                    short ny = p.readShort();
                    p.skip(5); // fh, bMoveAction, tElapse
                    pos = new Point(nx, ny + yOffset);
                }
                case 11 -> {
                    ensure(p, 9);
                    p.skip(9); // vx, vy, fhFallStart, bMoveAction, tElapse
                }
                case 17 -> {
                    ensure(p, 11);
                    short nx = p.readShort();
                    short ny = p.readShort();
                    p.skip(7); // vx, vy, bMoveAction, tElapse
                    pos = new Point(nx, ny + yOffset);
                }
                case 1, 2, 13, 16, 18, 31, 32, 33, 34 -> {
                    ensure(p, 7);
                    short dx = p.readShort();
                    short dy = p.readShort();
                    p.skip(3); // bMoveAction, tElapse
                    pos.translate(dx, dy);
                }
                case 9 -> {
                    ensure(p, 1);
                    p.skip(1); // bStat
                }
                default -> {
                    ensure(p, 3);
                    p.skip(3); // bMoveAction, tElapse
                }
            }
        }
        return pos;
    }

    private static void ensure(InPacket p, int bytes) throws EmptyMovementException {
        if (p.available() < bytes) {
            throw new EmptyMovementException(p);
        }
    }

    protected void updatePosition(InPacket p, AnimatedMapObject target, int yOffset) throws EmptyMovementException {
        Point finalPos = consumeMovePath(p, yOffset);
        if (finalPos != null) {
            target.setPosition(finalPos);
        }
    }
}
