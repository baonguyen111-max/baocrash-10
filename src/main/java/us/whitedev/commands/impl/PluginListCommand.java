package us.whitedev.commands.impl;

import us.whitedev.commands.Command;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import com.mojang.brigadier.suggestion.Suggestion;

import java.util.*;

public class PluginListCommand implements Command {

    private static final String NAME = "pluginlist";
    private static final List<String> COMMANDS = Arrays.asList("/plugins ", "/pl ", "/ver ", "/version ", "/bukkit:plugins ", "/", "/? ");
    private static final Set<String> found = new HashSet<>();
    private static boolean active = false;

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void onCommand(String[] args) {
        if (active) return;

        active = true;
        found.clear();

        msgHelper.sendMessage("&7Checking...", true);

        int id = 1000;
        for (String cmd : COMMANDS) {
            mc.getConnection().send(new ServerboundCommandSuggestionPacket(id++, cmd));
        }
    }

    public static void handleSuggestions(ClientboundCommandSuggestionsPacket packet) {
        if (!active) return;

        for (Suggestion s : packet.getSuggestions().getList()) {
            String value = s.getText().trim();
            if (value.matches("[A-Za-z0-9_\\-]{2,}") && !value.matches("plugins|pl|help|version|ver|bukkit")) {
                found.add(value);
            }
        }
        showPlugins();
    }

    private static void showPlugins() {
        if (found.isEmpty()) return;
        active = false;

        msgHelper.sendSeparateLine();
        msgHelper.sendMessage("&7: &f" + found.size(), true);
        msgHelper.sendSeparateLine();

        List<String> list = new ArrayList<>(found);
        Collections.sort(list);

        for (String plugin : list) {
            msgHelper.sendMessage("&a" + plugin, false);
        }

        msgHelper.sendSeparateLine();
    }
}