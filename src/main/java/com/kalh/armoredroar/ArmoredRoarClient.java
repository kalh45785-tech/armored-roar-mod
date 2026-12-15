package com.kalh.armoredroar;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class ArmoredRoarClient implements ClientModInitializer {
    private static KeyBinding roarKey;
    private static int cooldown = 0;

    @Override
    public void onInitializeClient() {
        roarKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.armoredroar.roar",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.armoredroar.title"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (cooldown > 0) cooldown--;
            while (roarKey.wasPressed()) {
                if (cooldown == 0 && client.player != null) {
                    ClientPlayNetworking.send(new ArmoredRoarMod.RoarPayload());
                    cooldown = 60;
                }
            }
        });
    }
}
