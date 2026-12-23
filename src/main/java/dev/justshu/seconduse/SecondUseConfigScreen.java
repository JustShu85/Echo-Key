package dev.justshu.seconduse;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Settings screen: pick the action (drop-down) and the key. */
public class SecondUseConfigScreen extends Screen {
    private static final int ROWS = 7;

    private final Screen parent;
    private boolean listOpen = false;
    private int scroll = 0;
    private boolean listening = false;

    public SecondUseConfigScreen(Screen parent) {
        super(Component.translatable("secondusekey.config.title"));
        this.parent = parent;
    }

    private List<String> available() {
        List<String> out = new ArrayList<>();
        for (String name : SecondUseConfig.TARGETS) {
            if (SecondUseClient.findMapping(this.minecraft, name) != null) {
                out.add(name);
            }
        }
        return out;
    }

    private static String label(String name) {
        return Component.translatable(name).getString();
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = 52;

        // 1) drop-down: which action the second key performs
        String arrow = listOpen ? "  ^" : "  v";
        this.addRenderableWidget(Button.builder(
                Component.literal("Action:  " + label(SecondUseConfig.target) + arrow),
                b -> {
                    listOpen = !listOpen;
                    listening = false;
                    this.rebuildWidgets();
                }).bounds(cx - 110, top, 220, 20).build());

        if (listOpen) {
            List<String> names = available();
            int maxScroll = Math.max(0, names.size() - ROWS);
            scroll = Math.max(0, Math.min(scroll, maxScroll));
            for (int i = 0; i < ROWS && scroll + i < names.size(); i++) {
                final String name = names.get(scroll + i);
                this.addRenderableWidget(Button.builder(Component.literal(label(name)), b -> {
                    SecondUseConfig.target = name;
                    SecondUseConfig.save();
                    listOpen = false;
                    this.rebuildWidgets();
                }).bounds(cx - 110, top + 22 + i * 20, 190, 20).build());
            }
            this.addRenderableWidget(Button.builder(Component.literal("^"), b -> {
                scroll = Math.max(0, scroll - 3);
                this.rebuildWidgets();
            }).bounds(cx + 84, top + 22, 26, 20).build());
            this.addRenderableWidget(Button.builder(Component.literal("v"), b -> {
                scroll = Math.min(maxScroll, scroll + 3);
                this.rebuildWidgets();
            }).bounds(cx + 84, top + 22 + (ROWS - 1) * 20, 26, 20).build());
        } else {
            // 2) key box: click it, then press the key you want
            String keyText = listening
                    ? "> press a key <"
                    : SecondUseClient.secondKey().getTranslatedKeyMessage().getString();
            this.addRenderableWidget(Button.builder(
                    Component.literal("Key:  " + keyText),
                    b -> {
                        listening = true;
                        this.rebuildWidgets();
                    }).bounds(cx - 110, top + 28, 220, 20).build());
        }

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                .bounds(cx - 100, this.height - 28, 200, 20).build());
    }

    private void bind(InputConstants.Key key) {
        SecondUseClient.secondKey().setKey(key);
        KeyMapping.resetMapping();
        this.minecraft.options.save();
        listening = false;
        this.rebuildWidgets();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listening) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                listening = false;
                this.rebuildWidgets();
            } else {
                bind(InputConstants.getKey(event));
            }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (listening) {
            bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("secondusekey.config.note"),
                this.width / 2, this.height - 46, 0xFFAAAAAA);
    }

    @Override
    public void onClose() {
        SecondUseConfig.save();
        this.minecraft.setScreen(parent);
    }
}
