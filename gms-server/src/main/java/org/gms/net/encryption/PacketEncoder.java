package org.gms.net.encryption;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import org.gms.constants.net.ServerConstants;
import org.gms.net.encryption.protocol.ProtocolFactory;
import org.gms.net.packet.Packet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PacketEncoder extends MessageToByteEncoder<Packet> {
    private static final Logger log = LoggerFactory.getLogger(PacketEncoder.class);
    private final ProtocolFactory protocolFactory;

    public PacketEncoder(ProtocolFactory protocolFactory) {
        this.protocolFactory = protocolFactory;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, Packet in, ByteBuf out) {
        // DEBUG: 记录所有 S2C 包（opcode + 包体长度 + 远端端口），用于和官方抓包逐包比对
        byte[] raw = in.getBytes();
        if (raw.length >= 2) {
            int opcode = (raw[0] & 0xFF) | ((raw[1] & 0xFF) << 8);
            // 全量 S2C 封包日志：opcode + 包体长度 + 十六进制（超长截断）
            int dump = Math.min(raw.length, 516);
            log.info("PKT S2C op=0x{} len={} hex={}{}", String.format("%02X", opcode), raw.length - 2,
                    org.gms.util.HexTool.toHexString(java.util.Arrays.copyOf(raw, dump)),
                    raw.length > dump ? " ...(truncated)" : "");
        }
        protocolFactory.getProtocol(ServerConstants.VERSION).encode(ctx, in, out);
    }
}
