package org.gms.net.encryption.protocol;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.socket.SocketChannel;
import org.gms.client.Client;
import org.gms.net.encryption.InitializationVector;
import org.gms.net.packet.Packet;

import java.util.List;

public interface PacketProtocol {
    void decode(ChannelHandlerContext context, ByteBuf in, List<Object> out);
    void encode(ChannelHandlerContext ctx, Packet in, ByteBuf out);
    void writeInitialUnencryptedHelloPacket(SocketChannel socketChannel, InitializationVector sendIv, InitializationVector recvIv, Client client);

    /**
     * 在 hello 之后、加密管线就绪后发送的握手包。默认无操作；
     * 某国内极具影响力的天花板私服(v92) 客户端需要额外的 0x200 握手包。
     */
    default void writePostHelloHandshake(SocketChannel socketChannel) {
    }
}
