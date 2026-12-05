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
import org.gms.client.inventory.Pet;
import org.gms.exception.EmptyMovementException;
import org.gms.net.packet.InPacket;
import org.gms.util.PacketCreator;

public final class MovePetHandler extends AbstractMovementPacketHandler {
    @Override
    public final void handlePacket(InPacket p, Client c) {
        // v92 C2S MOVE_PET = 宠物唯一ID(long) + MovePath
        long petId = p.readLong();
        Character player = c.getPlayer();
        byte slot = -1;
        for (byte i = 0; i < 3; i++) {
            Pet pet = player.getPet(i);
            if (pet != null && pet.getUniqueId() == petId) {
                slot = i;
                break;
            }
        }
        if (slot == -1) {
            return;
        }

        try {
            int movementDataStart = p.getPosition();
            Pet pet = player.getPet(slot);
            java.awt.Point pos = consumeMovePath(p, 0);
            if (pos != null) {
                pet.setPos(pos);
            }
            long movementDataLength = p.getPosition() - movementDataStart;
            p.seek(movementDataStart);

            player.getMap().broadcastMessage(player, PacketCreator.movePet(player.getId(), slot, p, movementDataLength), false);
        } catch (EmptyMovementException e) {
        }
    }
}
