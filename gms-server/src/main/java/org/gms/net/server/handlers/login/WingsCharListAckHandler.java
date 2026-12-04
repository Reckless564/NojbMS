package org.gms.net.server.handlers.login;

import org.gms.client.Client;
import org.gms.net.AbstractPacketHandler;
import org.gms.net.opcodes.SendOpcode;
import org.gms.net.packet.InPacket;
import org.gms.net.packet.OutPacket;

/**
 * 某国内极具影响力的天花板私服 适配器查询包（opcode 0x26）：
 * [01 00][26 00 00 00][u16 len][u32 token][u16 opcode][服务端包体]
 * 单机直连模式下没有 loader 适配器，这里原样回显查询体，模拟适配器的应答。
 */
public class WingsCharListAckHandler extends AbstractPacketHandler {
    @Override
    public void handlePacket(InPacket p, Client c) {
        final OutPacket ack = OutPacket.create(SendOpcode.WINGS_QUERY_ACK);
        ack.writeBytes(p.getBytes());
        c.sendPacket(ack);
    }
}
