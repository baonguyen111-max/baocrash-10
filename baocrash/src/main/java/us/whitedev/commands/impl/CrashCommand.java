package us.whitedev.commands.impl;

import net.minecraft.client.MinecraftClient;
import us.whitedev.commands.Command;
import us.whitedev.commands.CommandManager;
import us.whitedev.crashers.CrashManager;

public class CrashCommand implements Command {
    private static final String COMMAND_NAME = "crash";
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final CrashManager crashManager = CrashManager.getManager();

    @Override
    public String getName() {
        return COMMAND_NAME;
    }

    @Override
    public void onCommand(String[] args) {
        if (mc.player != null && mc.getNetworkHandler() != null) {
            StringBuilder builder = new StringBuilder();
            for (String arg : args) builder.append(arg).append(" ");
            crashManager.handleMethod(CommandManager.COMMAND_PREFIX + builder);
        }
    }
}
