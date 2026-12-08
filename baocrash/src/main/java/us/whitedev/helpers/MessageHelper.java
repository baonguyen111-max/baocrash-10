package us.whitedev.helpers;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;

public class MessageHelper {
    private static final Map<String, Formatting> colorMap = new HashMap<>();

    public void sendMessage(String msg, boolean prefixBool) {
        if (prefixBool) {
            MutableText message = Text.literal("");
            message.append(Text.literal("[").formatted(Formatting.DARK_GRAY));
            message.append(Text.literal("XynisClient").formatted(Formatting.LIGHT_PURPLE));
            message.append(Text.literal("] » ").formatted(Formatting.DARK_GRAY));
            message.append(Text.literal(colorFix(msg)).formatted(Formatting.GRAY));
            MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(message);
        } else {
            MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.literal(colorFix(msg)));
        }
    }

    public void sendSeparateLine() {
        sendMessage("", false);
    }

    static {
        colorMap.put("&0", Formatting.BLACK);
        colorMap.put("&1", Formatting.DARK_BLUE);
        colorMap.put("&2", Formatting.DARK_GREEN);
        colorMap.put("&3", Formatting.DARK_AQUA);
        colorMap.put("&4", Formatting.DARK_RED);
        colorMap.put("&5", Formatting.DARK_PURPLE);
        colorMap.put("&6", Formatting.GOLD);
        colorMap.put("&7", Formatting.GRAY);
        colorMap.put("&8", Formatting.DARK_GRAY);
        colorMap.put("&9", Formatting.BLUE);
        colorMap.put("&a", Formatting.GREEN);
        colorMap.put("&b", Formatting.AQUA);
        colorMap.put("&c", Formatting.RED);
        colorMap.put("&d", Formatting.LIGHT_PURPLE);
        colorMap.put("&e", Formatting.YELLOW);
        colorMap.put("&f", Formatting.WHITE);
        colorMap.put("&k", Formatting.OBFUSCATED);
        colorMap.put("&l", Formatting.BOLD);
        colorMap.put("&m", Formatting.STRIKETHROUGH);
        colorMap.put("&n", Formatting.UNDERLINE);
        colorMap.put("&o", Formatting.ITALIC);
        colorMap.put("&r", Formatting.RESET);
    }

    private String colorFix(String string) {
        for (Map.Entry<String, Formatting> entry : colorMap.entrySet()) {
            if (entry.getValue() != null) {
                string = string.replace(entry.getKey(), "\u00A7" + entry.getValue().getCode());
            }
        }
        return string;
    }
}
