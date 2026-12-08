package us.whitedev.gui.hud;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import us.whitedev.XynisClient;
import us.whitedev.gui.clickgui.ClickGui;
import us.whitedev.gui.hud.utils.HudOptions;
import us.whitedev.gui.hud.utils.NotificationManager;
import us.whitedev.gui.hud.utils.ServerInfoUtil;
import us.whitedev.helpers.PacketHelper;
import us.whitedev.gui.common.RenderUtils;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class HudRenderer {
    private static final Minecraft mc = Minecraft.getInstance();
    private static final ServerInfoUtil serverUtil = new ServerInfoUtil();

    private static final float BASE_SCALE = 0.85f;
    private static final int REFERENCE_MC_GUI_SCALE = 2;

    private static final int INNER_PADDING = 12;
    private static final int BORDER_RADIUS = 16;
    private static final int HEADER_SPACING = 4;
    private static final int ITEM_HEIGHT = 14;
    private static final int TITLE_SIZE = 18;
    private static final int SUBTITLE_SIZE = 11;

    private static final List<String> itemsOrder = new ArrayList<>();

    static {
        itemsOrder.add("IP");
        itemsOrder.add("Engine");
        itemsOrder.add("Last Packet");
        itemsOrder.add("XYZ");
        itemsOrder.add("FPS");
        itemsOrder.add("PPS");
    }

    private static int themeColorInt = new Color(236, 72, 153).getRGB();

    public static void renderHud(GuiGraphics graphics) {
        if (mc.player == null ||
                !mc.player.connection.getConnection().isConnected() ||
                ClickGui.HUD_PLACE == ClickGui.HudPlace.HIDE
        ) return;

        updateThemeColors();

        PoseStack pose = graphics.pose();

        int visibleCount = 0;
        for (String k : itemsOrder) if (HudOptions.getOption(k)) visibleCount++;

        float titleH = RenderUtils.getCustomFontHeight(TITLE_SIZE, true);
        float subtitleH = RenderUtils.getCustomFontHeight(SUBTITLE_SIZE, false);
        float contentTotalHeight = titleH + HEADER_SPACING + subtitleH + 6 + visibleCount * ITEM_HEIGHT;
        int width = 280;
        int height = (int) (contentTotalHeight + INNER_PADDING);

        int screenW = mc.getWindow().getGuiScaledWidth();
        int startX = switch (ClickGui.HUD_PLACE) {
            case RIGHT -> Math.max(5, screenW - width - 5);
            default -> 5;
        };
        int startY = 5;

        float effective = getEffectiveHudScale();

        pose.pushPose();
        pose.translate(startX, startY, 0);
        pose.scale(effective, effective, 1f);

        RenderUtils.drawRoundedRect(pose, 0, 0, width, height, BORDER_RADIUS, new Color(0, 0, 0, 179).getRGB());
        RenderUtils.drawRoundedRectOutline(pose, 0, 0, width, height, BORDER_RADIUS, 2, themeColorInt);

        int contentX = INNER_PADDING;
        float contentY = (height - contentTotalHeight) / 2f - INNER_PADDING;

        String title = "XynisClient ";
        String version = XynisClient.VERSION;
        float titleWidth = RenderUtils.getCustomStringWidth(title, true, TITLE_SIZE);
        float versionWidth = RenderUtils.getCustomStringWidth(version, true, TITLE_SIZE);
        float totalTitleWidth = titleWidth + versionWidth;
        float titleStartX = (width - totalTitleWidth) / 2f;
        RenderUtils.drawCustomString(pose, title, titleStartX, contentY + RenderUtils.getCustomFontAscent(TITLE_SIZE, true), themeColorInt, true, TITLE_SIZE);
        RenderUtils.drawCustomString(pose, version, titleStartX + titleWidth, contentY + RenderUtils.getCustomFontAscent(TITLE_SIZE, true), new Color(255,255,255).getRGB(), true, TITLE_SIZE);
        contentY += RenderUtils.getCustomFontHeight(TITLE_SIZE, true) + HEADER_SPACING;

        String subtitle = "» Exclusive Minecraft Crash/Exploit Client «";
        float subtitleW = RenderUtils.getCustomStringWidth(subtitle, false, SUBTITLE_SIZE);
        float subtitleX = (width - subtitleW) / 2f;
        RenderUtils.drawCustomString(pose, subtitle, subtitleX, contentY + RenderUtils.getCustomFontAscent(SUBTITLE_SIZE, false), new Color(156,163,175).getRGB(), false, SUBTITLE_SIZE);
        contentY += RenderUtils.getCustomFontHeight(SUBTITLE_SIZE, false) + 6;

        for (String keyRaw : itemsOrder) {
            if (!HudOptions.getOption(keyRaw)) continue;
            String key = keyRaw.replace(" ", "");
            String label = keyRaw + " ";
            RenderUtils.drawCustomString(pose, label, contentX, contentY + 2, new Color(255,255,255).getRGB(), true, 13);
            float keyW = RenderUtils.getCustomStringWidth(label, true, 13);
            RenderUtils.drawCustomString(pose, "» ", contentX + keyW, contentY + 2, new Color(107,114,128).getRGB(), false, 13);

            String value;
            switch (key) {
                case "IP" -> value = serverUtil.getServerIp();
                case "Engine" -> value = serverUtil.getBrand();
                case "LastPacket" -> value = PacketHelper.lagTimeForSec() + " sec";
                case "XYZ" -> value = serverUtil.getPlayerCoordinates();
                case "FPS" -> value = mc.getFps() + " fps";
                case "PPS" -> value = PacketHelper.packetSent + "s / " + PacketHelper.packetReceived + "r";
                default -> value = "";
            }

            float valueW = RenderUtils.getCustomStringWidth(value, false, 13);
            float valueX = width - INNER_PADDING - valueW;
            if (key.equals("LastPacket")) {
                int packetColor = parsePacketColor(PacketHelper.getServerLagTime());
                RenderUtils.drawCustomString(pose, value, valueX, contentY + 2, packetColor, false, 13);
            } else {
                RenderUtils.drawCustomString(pose, value, valueX, contentY + 2, themeColorInt, false, 13);
            }

            contentY += ITEM_HEIGHT;
        }

        pose.popPose();

        NotificationManager.render(graphics);
    }

    private static void updateThemeColors() {
        themeColorInt = ClickGui.getCurrentThemeColor();
    }

    private static int parsePacketColor(long lagTime) {
        if (lagTime > 25000) return new Color(220,38,38).getRGB();
        if (lagTime > 15000) return new Color(234,88,12).getRGB();
        if (lagTime > 10000) return new Color(217,119,6).getRGB();
        if (lagTime > 5000)  return new Color(202,138,4).getRGB();
        if (lagTime > 100)   return new Color(22,163,74).getRGB();
        return themeColorInt;
    }

    private static float getEffectiveHudScale() {
        try {
            int mcGuiScale = (int) mc.getWindow().getGuiScale();
            if (mcGuiScale <= 0) mcGuiScale = 1;
            return BASE_SCALE * ((float) REFERENCE_MC_GUI_SCALE / (float) mcGuiScale);
        } catch (Exception e) {
            return BASE_SCALE;
        }
    }
}