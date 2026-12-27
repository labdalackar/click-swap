package com.clickswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class ClickSwapClient implements ClientModInitializer {
    private static volatile boolean active = false;
    private static KeyMapping swapKey;

    @Override
    public void onInitializeClient() {
        ClickSwapConfig.load();

        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("clickswap", "main"));
        swapKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.clickswap.swap", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft mc) {
        ClickSwapConfig cfg = ClickSwapConfig.get();
        boolean before = active;

        if (cfg.holdMode) {
            // drain any queued presses so they don't flip anything when switching modes
            while (swapKey.consumeClick()) {
                // nothing
            }
            active = swapKey.isDown();
        } else {
            while (swapKey.consumeClick()) {
                active = !active;
                if (cfg.showMessage && mc.player != null) {
                    mc.player.displayClientMessage(
                            Component.literal("Clicks swapped: " + (active ? "ON" : "OFF")), true);
                }
            }
        }

        if (active != before) {
            // let go of attack/use so no button is left "stuck" down under the old mapping
            KeyMapping.releaseAll();
        }
    }

    /** Called from the mixin: swaps left (0) and right (1) mouse buttons while active. */
    public static InputConstants.Key remap(InputConstants.Key key) {
        if (!active || key.getType() != InputConstants.Type.MOUSE) {
            return key;
        }
        int v = key.getValue();
        if (v == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return InputConstants.Type.MOUSE.getOrCreate(GLFW.GLFW_MOUSE_BUTTON_RIGHT);
        }
        if (v == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
            return InputConstants.Type.MOUSE.getOrCreate(GLFW.GLFW_MOUSE_BUTTON_LEFT);
        }
        return key;
    }
}
