package us.whitedev.helpers;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import us.whitedev.gui.clickgui.ClickGui;
import us.whitedev.gui.clickgui.utils.ColorTheme;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public class MessageHelper {
    private static final Map<String, ChatFormatting> colorMap = new HashMap<>();

    public void sendMessage(String msg, boolean prefixBool) {
        if (prefixBool) {
            MutableComponent message = Component.literal("");

            message.append(Component.literal("[").withStyle(ChatFormatting.DARK_GRAY));

            MutableComponent name = Component.literal("XynisClient");
            if (ClickGui.COLOR_THEME == ColorTheme.CUSTOM) {
                try {
                    String hex = ClickGui.CUSTOM_HEX;
                    if (hex == null || hex.isEmpty()) hex = "#FFFFFF";
                    int rgb = Color.decode(hex).getRGB();
                    name.withStyle(Style.EMPTY.withColor(rgb));
                } catch (Exception e) {
                    name.withStyle(ChatFormatting.WHITE);
                }
            } else {
                String code = ClickGui.COLOR_THEME.getMinecraftColorCode();
                ChatFormatting fmt = colorMap.get(code);
                if (fmt == null) fmt = ChatFormatting.LIGHT_PURPLE;
                name.withStyle(fmt);
            }
            message.append(name);

            message.append(Component.literal("] » ").withStyle(ChatFormatting.DARK_GRAY));

            message.append(Component.literal(colorFix(msg)).withStyle(ChatFormatting.GRAY));

            Minecraft.getInstance().gui.getChat().addMessage(message);
        } else {
            Minecraft.getInstance().gui.getChat().addMessage(Component.literal(colorFix(msg)));
        }
    }

    public void sendSeparateLine(){
        sendMessage("", false);
    }

    static {
        colorMap.put("&0", ChatFormatting.BLACK);
        colorMap.put("&1", ChatFormatting.DARK_BLUE);
        colorMap.put("&2", ChatFormatting.DARK_GREEN);
        colorMap.put("&3", ChatFormatting.DARK_AQUA);
        colorMap.put("&4", ChatFormatting.DARK_RED);
        colorMap.put("&5", ChatFormatting.DARK_PURPLE);
        colorMap.put("&6", ChatFormatting.GOLD);
        colorMap.put("&7", ChatFormatting.GRAY);
        colorMap.put("&8", ChatFormatting.DARK_GRAY);
        colorMap.put("&9", ChatFormatting.BLUE);
        colorMap.put("&a", ChatFormatting.GREEN);
        colorMap.put("&b", ChatFormatting.AQUA);
        colorMap.put("&c", ChatFormatting.RED);
        colorMap.put("&d", ChatFormatting.LIGHT_PURPLE);
        colorMap.put("&e", ChatFormatting.YELLOW);
        colorMap.put("&f", ChatFormatting.WHITE);

        colorMap.put("&k", ChatFormatting.OBFUSCATED);
        colorMap.put("&l", ChatFormatting.BOLD);
        colorMap.put("&m", ChatFormatting.STRIKETHROUGH);
        colorMap.put("&n", ChatFormatting.UNDERLINE);
        colorMap.put("&o", ChatFormatting.ITALIC);
        colorMap.put("&r", ChatFormatting.RESET);
    }

    private String colorFix(String string) {
        for (Map.Entry<String, ChatFormatting> entry : colorMap.entrySet()) {
            if (entry.getValue() != null) {
                string = string.replace(entry.getKey(), "\u00A7" + entry.getValue().getChar());
            }
        }
        return string;
    }
}