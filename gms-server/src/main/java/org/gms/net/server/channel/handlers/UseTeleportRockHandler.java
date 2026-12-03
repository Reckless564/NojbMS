package org.gms.net.server.channel.handlers;

import org.gms.client.Character;
import org.gms.client.Client;
import org.gms.client.inventory.InventoryType;
import org.gms.client.inventory.Item;
import org.gms.net.AbstractPacketHandler;
import org.gms.net.packet.InPacket;
import org.gms.server.maps.MapleMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * v92 传送石（C2S 0x5B）。
 * 客户端载荷：short 道具槽位 + int 道具 id + byte 目标类型（0=地图 id，1=角色名）+ 目标数据，
 * 末尾还有一个客户端时间戳 int（忽略）。
 * 普通传送石 2320000 / 现金传送石 5040000 / 高级传送石 5041000。
 */
public final class UseTeleportRockHandler extends AbstractPacketHandler {
    private static final Logger log = LoggerFactory.getLogger(UseTeleportRockHandler.class);

    private static final int TELEPORT_ROCK = 2320000;
    private static final int CASH_TELEPORT_ROCK = 5040000;
    private static final int VIP_TELEPORT_ROCK = 5041000;

    @Override
    public void handlePacket(InPacket p, Client c) {
        if (p.available() < 7) {
            return;
        }
        short slot = (short) p.readShort();
        int itemId = p.readInt();
        if (itemId != TELEPORT_ROCK && itemId != CASH_TELEPORT_ROCK && itemId != VIP_TELEPORT_ROCK) {
            return;
        }
        Item item = c.getPlayer().getInventory(InventoryType.USE).getItem(slot);
        if (item == null || item.getItemId() != itemId) {
            // 现金传送石可能放在 CASH 背包
            item = c.getPlayer().getInventory(InventoryType.CASH).getItem(slot);
            if (item == null || item.getItemId() != itemId) {
                return;
            }
        }
        if (p.available() < 1) {
            return;
        }
        int mode = p.readByte();
        Character chr = c.getPlayer();
        if (mode == 0) {
            if (p.available() < 4) {
                return;
            }
            int mapId = p.readInt();
            MapleMap target = c.getChannelServer().getMapFactory().getMap(mapId);
            if (target == null || target.getId() != mapId) {
                return;
            }
            chr.changeMap(target, 0);
        } else {
            if (p.available() < 1) {
                return;
            }
            String targetName = p.readString();
            Character target = c.getWorldServer().getPlayerStorage().getCharacterByName(targetName);
            if (target == null || target == chr) {
                return;
            }
            MapleMap targetMap = target.getMap();
            if (targetMap == null || targetMap.getFieldLimit() != 0) {
                log.debug("Teleport rock target {} map {} not allowed", targetName, target.getMapId());
                return;
            }
            chr.changeMap(targetMap, 0);
        }
    }
}
