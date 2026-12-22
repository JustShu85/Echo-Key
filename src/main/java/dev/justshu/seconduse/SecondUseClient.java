package dev.justshu.seconduse;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/**
 * Adds a second key (default Z) that behaves like the vanilla "Use Item / Place Block" key.
 * One press = one use click, holding it = holding right click.
 * Rebind it in Options > Controls > Gameplay.
 */
public class SecondUseClient implements ClientModInitializer {
    private static KeyMapping secondUse;
    private static boolean heldByUs = false;

    @Override
    public void onInitializeClient() {
        secondUse = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.secondusekey.use",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,
                KeyMapping.Category.GAMEPLAY
        ));

        ClientTickEvents.START_CLIENT_TICK.register(SecondUseClient::onTick);
    }

    private static void onTick(Minecraft mc) {
        KeyMapping use = mc.options.keyUse;
        boolean down = mc.screen == null && mc.player != null && secondUse.isDown();

        if (down) {
            if (!heldByUs) {
                // fresh press: queue exactly one use click, same as pressing the real use key
                KeyMapping.click(InputConstants.getKey(use.saveString()));
            }
            // keep "use" held while Z is held (bows, shields, repeated placing)
            use.setDown(true);
            heldByUs = true;
        } else if (heldByUs) {
            use.setDown(false);
            heldByUs = false;
        }
    }
}
