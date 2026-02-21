package com.example.cinemascope;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;

public final class CinemaScopeClient implements ClientModInitializer {

    private static KeyBinding toggleKeyBinding;

    @Override
    public void onInitializeClient() {
        CinemaScopeConfigManager.load();

        CinemaScopeConfig config = CinemaScopeConfigManager.get();
        toggleKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.cinema_scope.toggle",
            InputUtil.Type.KEYSYM,
            config.toggleKeyCode,
            KeyBinding.Category.create(Identifier.of("cinema_scope", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKeyBinding.wasPressed()) {
                CinemaScopeConfig loaded = CinemaScopeConfigManager.get();
                loaded.runtimeVisible = !loaded.runtimeVisible;
                CinemaScopeConfigManager.save();
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> CinemaScopeConfigManager.save());
    }

    public static void applyKeybindFromConfig() {
        if (toggleKeyBinding == null) {
            return;
        }
        CinemaScopeConfig config = CinemaScopeConfigManager.get();
        toggleKeyBinding.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(config.toggleKeyCode));
        KeyBinding.updateKeysByCode();
    }
}
