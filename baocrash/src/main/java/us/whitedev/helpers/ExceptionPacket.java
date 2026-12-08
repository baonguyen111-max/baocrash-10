package us.whitedev.helpers;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.network.packet.Packet;

/**
 * LPX 3.4.0/3.4.2 PacketEvent ABUSER
 * This packet is only for creating an exception by sending a random invalid packet id.
 */
public class ExceptionPacket implements Packet<ServerPlayPacketListener> {

    @Override
    public void write(PacketByteBuf buf) {
        // intentionally empty — sends malformed/zero-byte payload to trigger server-side exception
    }

    @Override
    public void apply(ServerPlayPacketListener listener) {
        // never called client-side
    }
}
