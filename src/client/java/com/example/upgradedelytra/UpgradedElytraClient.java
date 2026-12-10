package com.example.upgradedelytra;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class UpgradedElytraClient implements ClientModInitializer {
    public static KeyBinding BOOST_KEY;

    @Override
    public void onInitializeClient() {
        BOOST_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.upgradedelytra.boost",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_CONTROL,
                "category.upgradedelytra"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.currentScreen != null) return;
            if (BOOST_KEY.isPressed() && client.player.isGliding()) {
                ClientPlayNetworking.send(new BoostPayload());
            }
        });
    }
}
