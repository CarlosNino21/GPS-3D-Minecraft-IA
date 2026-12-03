package com.gps3d.client.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import org.lwjgl.glfw.GLFW;

public class GPSKeyControls {

    private static boolean initialized = false;

    public static void resolveConflict(
        MinecraftClient client
    ) {

        if (initialized || client == null) {
            return;
        }

        initialized = true;

        KeyBinding slotSeven =
            client.options.hotbarKeys[6];

        if (slotSeven.matchesKey(
            GLFW.GLFW_KEY_7, 0
        )) {

            slotSeven.setBoundKey(
                InputUtil.Type.KEYSYM.createFromCode(
                    GLFW.GLFW_KEY_KP_7
                )
            );

            KeyBinding.updateKeysByCode();
        }
    }
}
