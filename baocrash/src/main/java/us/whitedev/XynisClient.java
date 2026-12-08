package us.whitedev;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.main.Main;
import net.minecraft.util.Identifier;
import us.whitedev.commands.CommandManager;
import us.whitedev.commands.impl.*;
import us.whitedev.crashers.CrashManager;
import us.whitedev.crashers.impl.*;
import us.whitedev.exploits.ExploitManager;
import us.whitedev.exploits.impl.*;

public class XynisClient {
    public static XynisClient xynisClient;
    public static boolean DEBUG_MODE = false;
    public static boolean SONAR_ANTIBOT_FIX = false;
    public static final String VERSION = "6.3";

    public static XynisClient getInstance() {
        if (xynisClient == null) xynisClient = new XynisClient();
        return xynisClient;
    }

    public void start() {
        MinecraftClient.LOGGER.info("XynisClient Initialization...");
        initializeClient();
    }

    private void initializeClient() {
        MinecraftClient.LOGGER.info("Registration Commands...");
        CommandManager.getManager().addCommands(
                new CrashCommand(),
                new ExploitCommand()
        );

        MinecraftClient.LOGGER.info("Registration Crash Methods...");
        CrashManager.getManager().addMethod(
                new Strong1(),
                new Rogue1(),
                new Rogue2(),
                new Shift1(),
                new Shift2(),
                new Nova1(),
                new Nova2(),
                new Creative1(),
                new Vortex1(),
                new Vortex2(),
                new Vortex3(),
                new Vortex4(),
                new Onyx1(),
                new Onyx2(),
                new Echo1(),
                new Echo2(),
                new Cipher1(),
                new Cipher2(),
                new Cipher3(),
                new Smite1(),
                new Spectre1(),
                new Spectre2(),
                new Spectre3(),
                new Flare1(),
                new Shock1(),
                new Void1(),
                new Pulse1(),
                new Ignite1(),
                new Lux1(),
                new Storm1(),
                new Nexus1(),
                new Banshee1(),
                new Pearl1(),
                new Typhoon1(),
                new Test2()
        );

        MinecraftClient.LOGGER.info("Registration Crash Exploits...");
        ExploitManager.getManager().addExploit(
                new BungeeExploit(),
                new ConsoleSpammer(),
                new CommandsExploit(),
                new EntityExploit(),
                new EssentialsExploit(),
                new FaweExploit(),
                new ForceOpExploit(),
                new Log4JExploit(),
                new LuckPermsExploit(),
                new BundleExploit(),
                new MVCExploit(),
                new PexExploit(),
                new SignExploit(),
                new PluginExploit(),
                new LogsExploit(),
                new LPXExploit(),
                new WorldEditExploit(),
                new PVExploit(),
                new PurpurExploit(),
                new ModernSignExploit()
        );
    }

    public String getTitle() {
        return "XynisClient [1.21.4] - " + VERSION;
    }
}
