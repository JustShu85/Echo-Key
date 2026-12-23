package dev.justshu.seconduse;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/**
 * Adds a second key (default Z) that behaves like another key bind of your choice
 * (default: Use Item / Place Block). One press = one click, holding it = holding that key.
 * It does NOT repeat or auto-click: it is exactly as fast as you press it.
 * Choose the action in Mod Menu (gear button) and the key in Options > Controls or the same screen.
 */
public class SecondUseClient implements ClientModInitializer {
    private static KeyMapping secondKey;
    private static KeyMapping heldTarget = null;
    private static KeyMapping cachedTarget = null;
    private static String cachedName = null;

    @Override
    public void onInitializeClient() {
        SecondUseConfig.load();
        // One translation key per action, so the Controls screen shows e.g. "Attack/Destroy (2nd key)".
        // (It is picked when the game starts, so changing the action updates that label after a restart.)
        secondKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.secondusekey.for." + SecondUseConfig.target,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,
                KeyMapping.Category.GAMEPLAY
        ));

        ClientTickEvents.START_CLIENT_TICK.register(SecondUseClient::onTick);
    }

    public static KeyMapping secondKey() {
        return secondKey;
    }

    /** Finds a key bind by its name, or null. */
    public static KeyMapping findMapping(Minecraft mc, String name) {
        for (KeyMapping m : mc.options.keyMappings) {
            if (m.getName().equals(name)) {
                return m;
            }
        }
        return null;
    }

    private static KeyMapping currentTarget(Minecraft mc) {
        String name = SecondUseConfig.target;
        if (cachedTarget == null || !name.equals(cachedName)) {
            cachedTarget = findMapping(mc, name);
            cachedName = name;
        }
        return cachedTarget;
    }

    private static void releaseHeld() {
        if (heldTarget != null) {
            heldTarget.setDown(false);
            heldTarget = null;
        }
    }

    private static void onTick(Minecraft mc) {
        KeyMapping target = currentTarget(mc);
        if (target == null) {
            releaseHeld();
            return;
        }
        if (heldTarget != null && heldTarget != target) {
            releaseHeld(); // action was changed while held
        }

        boolean down = mc.screen == null && mc.player != null && secondKey.isDown();
        if (down) {
            if (heldTarget == null) {
                // fresh press: one click, same as pressing the real key
                KeyMapping.click(InputConstants.getKey(target.saveString()));
            }
            target.setDown(true);
            heldTarget = target;
        } else {
            releaseHeld();
        }
    }
}
