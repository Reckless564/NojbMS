package org.gms.net.server.channel.handlers;

import org.gms.client.Client;
import org.gms.client.inventory.InventoryType;
import org.gms.client.inventory.Item;
import org.gms.client.inventory.manipulator.InventoryManipulator;
import org.gms.net.AbstractPacketHandler;
import org.gms.net.packet.InPacket;
import org.gms.util.PacketCreator;

/**
 * v92 使用雅典娜的猫头鹰（C2S 0x5A）。
 * 客户端载荷：short 道具槽位 + int 道具 id（2310000）。
 * 消耗 1 个猫头鹰并下发猫头鹰界面（热门搜索列表）。
 */
public final class UseOwlItemHandler extends AbstractPacketHandler {
    private static final int ATHENA_OWL = 2310000;

    @Override
    public void handlePacket(InPacket p, Client c) {
        if (p.available() < 6) {
            return;
        }
        short slot = (short) p.readShort();
        int itemId = p.readInt();
        if (itemId != ATHENA_OWL) {
            return;
        }
        Item item = c.getPlayer().getInventory(InventoryType.USE).getItem(slot);
        if (item == null || item.getItemId() != itemId) {
            return;
        }
        InventoryManipulator.removeFromSlot(c, InventoryType.USE, slot, (short) 1, false);
        UseOwlOfMinervaHandler.sendOwlOpen(c);
        c.sendPacket(PacketCreator.enableActions());
    }
}
