package com.baosmp.baocrashv10.helpers;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
public class PacketHelper {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    public static void send(Packet<?> packet) {
        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection().isOpen()) mc.getNetworkHandler().sendPacket(packet);
    }
    public static void sendChat(String msg) {
        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection().isOpen()) mc.getNetworkHandler().sendChatMessage(msg);
    }
    public static void sendCmd(String cmd) {
        if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection().isOpen()) mc.getNetworkHandler().sendCommand(cmd);
    }
    public static boolean isConnected() { return mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection().isOpen(); }
}