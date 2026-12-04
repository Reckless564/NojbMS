package org.gms.net.encryption.protocol;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.socket.SocketChannel;
import org.gms.client.Client;
import org.gms.constants.net.ServerConstants;
import org.gms.net.encryption.ClientCyphers;
import org.gms.net.encryption.InitializationVector;
import org.gms.net.encryption.MapleAESOFB;
import org.gms.net.encryption.MapleCustomEncryption;
import org.gms.net.netty.InvalidPacketHeaderException;
import org.gms.net.packet.ByteBufInPacket;
import org.gms.net.packet.ByteBufOutPacket;
import org.gms.net.packet.OutPacket;
import org.gms.net.packet.Packet;
import org.gms.util.PacketCreator;

import java.util.List;

public class GMSV92PacketProtocol implements PacketProtocol {
    private final MapleAESOFB receiveCypher;
    private final MapleAESOFB sendCypher;

    /**
     * 某国内极具影响力的天花板私服 自定义握手包（opcode 0x200），明文静态，跨连接不变。
     * 在 hello 之后、加密管线就绪后发送，经编码器加密。
     */
    private static final byte[] WINGS_HANDSHAKE_PLAIN = {
            0x00, 0x02, 0x05, (byte) 0x9E, (byte) 0xE8, 0x42, (byte) 0xE9,
            (byte) 0x8F, 0x09, 0x6B, 0x2C, 0x00, 0x00, 0x00};

    public GMSV92PacketProtocol(ClientCyphers clientCyphers) {
        this.receiveCypher = clientCyphers.getReceiveCypher();
        this.sendCypher = clientCyphers.getSendCypher();
    }

    @Override
    public void decode(ChannelHandlerContext context, ByteBuf in, List<Object> out) {
        final int header = in.readInt();

        if (!receiveCypher.isValidHeader(header)) {
            throw new InvalidPacketHeaderException("Attempted to decode a packet with an invalid header", header);
        }

        final int packetLength = decodePacketLength(header);
        byte[] packet = new byte[packetLength];
        in.readBytes(packet);
        receiveCypher.crypt(packet);
        MapleCustomEncryption.decryptData(packet);
        out.add(new ByteBufInPacket(Unpooled.wrappedBuffer(packet)));
    }

    private int decodePacketLength(int header) {
        int length = ((header >>> 16) ^ (header & 0xFFFF));
        length = ((length << 8) & 0xFF00) | ((length >>> 8) & 0xFF);
        return length;
    }

    @Override
    public void encode(ChannelHandlerContext ctx, Packet in, ByteBuf out) {
        byte[] packet = in.getBytes();
        out.writeBytes(getEncodedHeader(packet.length));

        MapleCustomEncryption.encryptData(packet);
        sendCypher.crypt(packet);
        out.writeBytes(packet);
    }

    private byte[] getEncodedHeader(int length) {
        return sendCypher.getPacketHeader(length);
    }

    @Override
    public void writeInitialUnencryptedHelloPacket(SocketChannel socketChannel, InitializationVector sendIv, InitializationVector recvIv, Client client) {
        socketChannel.writeAndFlush(Unpooled.wrappedBuffer(PacketCreator.getHello(ServerConstants.VERSION, sendIv, recvIv).getBytes()));
    }

    @Override
    public void writePostHelloHandshake(SocketChannel socketChannel) {
        OutPacket p = new ByteBufOutPacket();
        p.writeBytes(WINGS_HANDSHAKE_PLAIN);
        socketChannel.writeAndFlush(p);
    }
}
