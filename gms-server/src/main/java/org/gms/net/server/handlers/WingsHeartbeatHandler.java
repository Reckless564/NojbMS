package org.gms.net.server.handlers;

import org.gms.client.Client;
import org.gms.net.PacketHandler;
import org.gms.net.opcodes.SendOpcode;
import org.gms.net.packet.InPacket;
import org.gms.net.packet.OutPacket;

/**
 * 某国内极具影响力的天花板私服 客户端每 6 秒发送 0x200 心跳；官方 loader 会回一个空的 0x205。
 * 缺失 0x205 应答时，客户端不会继续后续流程（会转入 0x26 查询并卡死）。
 */
public class WingsHeartbeatHandler implements PacketHandler {
    @Override
    public void handlePacket(InPacket p, Client c) {
        c.pongReceived();
        c.sendPacket(OutPacket.create(SendOpcode.WINGS_HEARTBEAT_ACK));
    }

    @Override
    public boolean validateState(Client c) {
        return true;
    }
}
