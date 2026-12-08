package us.whitedev;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import us.whitedev.gui.CrashScreen;

public class XynisClientMod implements ClientModInitializer {

    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        // Boot existing logic
        XynisClient.getInstance().start();

        // Register F6 keybind
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.xynisclient.opengui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F6,
                "category.xynisclient"
        ));

        // Open GUI on key press (checked every tick on client thread)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.player != null && client.currentScreen == null) {
                    client.setScreen(new CrashScreen());
                }
            }
        });
    }
}
