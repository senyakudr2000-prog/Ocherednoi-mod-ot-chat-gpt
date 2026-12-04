package dev.senyakudr.glados;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class GladosClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        GladosConfig.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.glados_ai.open_settings", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O,
            "category.glados_ai.main"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new GladosScreen());
            }
        });
    }
}