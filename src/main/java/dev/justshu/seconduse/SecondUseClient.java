package dev.justshu.seconduse;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/**
 * Echo Keys: up to six extra keys. Each one copies a key bind of your choice
 * (default: Use Item / Place Block) and can be switched on or off.
 * One press = one click, holding = holding. No repeating, no auto-clicking.
 * Set them up with the gear button in Mod Menu, or the keys in Options > Controls.
 */
public class SecondUseClient implements ClientModInitializer {
    private static final KeyMapping[] slots = new KeyMapping[SecondUseConfig.MAX];
    private static final KeyMapping[] held = new KeyMapping[SecondUseConfig.MAX];
    private static Map<String, KeyMapping> byName = null;

    @Override
    public void onInitializeClient() {
        SecondUseConfig.load();
        for (int i = 0; i < SecondUseConfig.MAX; i++) {
            slots[i] = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                    "key.secondusekey.slot." + (i + 1),
                    InputConstants.Type.KEYSYM,
                    i == 0 ? GLFW.GLFW_KEY_Z : GLFW.GLFW_KEY_UNKNOWN,
                    KeyMapping.Category.GAMEPLAY
            ));
        }
        ClientTickEvents.START_CLIENT_TICK.register(SecondUseClient::onTick);
    }

    public static KeyMapping slot(int i) {
        return slots[i];
    }

    /** Finds a key bind by its name, or null. */
    public static KeyMapping findMapping(Minecraft mc, String name) {
        if (byName == null) {
            byName = new HashMap<>();
            for (KeyMapping m : mc.options.keyMappings) {
                byName.put(m.getName(), m);
            }
        }
        return byName.get(name);
    }

    private static void release(int i) {
        if (held[i] != null) {
            held[i].setDown(false);
            held[i] = null;
        }
    }

    private static void onTick(Minecraft mc) {
        boolean canUse = mc.screen == null && mc.player != null;
        for (int i = 0; i < SecondUseConfig.MAX; i++) {
            KeyMapping target = (i < SecondUseConfig.count && SecondUseConfig.enabled[i])
                    ? findMapping(mc, SecondUseConfig.target[i]) : null;

            if (held[i] != null && held[i] != target) {
                release(i); // switched off or action changed while held
            }
            if (target == null) {
                continue;
            }

            if (canUse && slots[i].isDown()) {
                if (held[i] == null) {
                    // fresh press: one click, same as pressing the real key
                    KeyMapping.click(InputConstants.getKey(target.saveString()));
                }
                target.setDown(true);
                held[i] = target;
            } else {
                release(i);
            }
        }
    }
}
