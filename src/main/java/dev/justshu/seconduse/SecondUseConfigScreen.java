package dev.justshu.seconduse;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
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

/** Settings screen: a row per extra key = [action drop-down] [key] [On/Off] [x]. */
public class SecondUseConfigScreen extends Screen {
    private static final int LIST_ROWS = 6;
    private static final int ROW_H = 24;

    private final Screen parent;
    private int openRow = -1;   // row whose drop-down list is open
    private int scroll = 0;
    private int listening = -1; // row waiting for a key press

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

    private String fit(String s, int width) {
        return this.font.plainSubstrByWidth(s, width);
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int left = cx - 156;
        int top = 40;
        int lastRow = openRow >= 0 ? openRow : SecondUseConfig.count - 1;

        for (int i = 0; i <= lastRow; i++) {
            addRow(i, left, top + i * ROW_H);
        }

        if (openRow >= 0) {
            addList(left, top + openRow * ROW_H + 22);
        } else if (SecondUseConfig.count < SecondUseConfig.MAX) {
            this.addRenderableWidget(Button.builder(Component.literal("+ Add key"), b -> {
                int n = SecondUseConfig.count;
                SecondUseConfig.target[n] = SecondUseConfig.DEFAULT_TARGET;
                SecondUseConfig.enabled[n] = true;
                SecondUseConfig.count = n + 1;
                SecondUseConfig.save();
                this.rebuildWidgets();
            }).bounds(cx - 50, top + SecondUseConfig.count * ROW_H + 4, 100, 20).build());
        }

        this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> this.onClose())
                .bounds(cx - 100, this.height - 28, 200, 20).build());
    }

    private void addRow(int i, int x, int y) {
        // action drop-down
        String arrow = (openRow == i) ? "  ^" : "  v";
        this.addRenderableWidget(Button.builder(
                Component.literal(fit(label(SecondUseConfig.target[i]), 134) + arrow),
                b -> {
                    openRow = (openRow == i) ? -1 : i;
                    scroll = 0;
                    listening = -1;
                    this.rebuildWidgets();
                }).bounds(x, y, 160, 20).build());

        // key box (small, like in Controls)
        String keyText = listening == i
                ? "> ? <"
                : SecondUseClient.slot(i).getTranslatedKeyMessage().getString();
        this.addRenderableWidget(Button.builder(
                Component.literal(fit(keyText, 70)),
                b -> {
                    listening = i;
                    openRow = -1;
                    this.rebuildWidgets();
                }).bounds(x + 164, y, 80, 20).build());

        // On / Off
        boolean on = SecondUseConfig.enabled[i];
        Component onOff = on
                ? Component.literal("ON").withStyle(ChatFormatting.GREEN)
                : Component.literal("OFF").withStyle(ChatFormatting.RED);
        this.addRenderableWidget(Button.builder(onOff, b -> {
            SecondUseConfig.enabled[i] = !SecondUseConfig.enabled[i];
            SecondUseConfig.save();
            this.rebuildWidgets();
        }).bounds(x + 248, y, 40, 20).build());

        // remove row
        Button remove = Button.builder(Component.literal("x"), b -> removeRow(i))
                .bounds(x + 292, y, 20, 20).build();
        remove.active = SecondUseConfig.count > 1;
        this.addRenderableWidget(remove);
    }

    private void addList(int x, int y) {
        List<String> names = available();
        int maxScroll = Math.max(0, names.size() - LIST_ROWS);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
        y = Math.min(y, this.height - 34 - LIST_ROWS * 20);
        final int row = openRow;
        for (int k = 0; k < LIST_ROWS && scroll + k < names.size(); k++) {
            final String name = names.get(scroll + k);
            this.addRenderableWidget(Button.builder(Component.literal(label(name)), b -> {
                SecondUseConfig.target[row] = name;
                SecondUseConfig.save();
                openRow = -1;
                this.rebuildWidgets();
            }).bounds(x, y + k * 20, 134, 20).build());
        }
        this.addRenderableWidget(Button.builder(Component.literal("^"), b -> {
            scroll = Math.max(0, scroll - 3);
            this.rebuildWidgets();
        }).bounds(x + 138, y, 22, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("v"), b -> {
            scroll = Math.min(maxScroll, scroll + 3);
            this.rebuildWidgets();
        }).bounds(x + 138, y + (LIST_ROWS - 1) * 20, 22, 20).build());
    }

    private void removeRow(int i) {
        int n = SecondUseConfig.count;
        for (int j = i; j < n - 1; j++) {
            SecondUseConfig.target[j] = SecondUseConfig.target[j + 1];
            SecondUseConfig.enabled[j] = SecondUseConfig.enabled[j + 1];
            SecondUseClient.slot(j).setKey(InputConstants.getKey(SecondUseClient.slot(j + 1).saveString()));
        }
        SecondUseClient.slot(n - 1).setKey(InputConstants.UNKNOWN);
        SecondUseConfig.count = n - 1;
        KeyMapping.resetMapping();
        this.minecraft.options.save();
        SecondUseConfig.save();
        openRow = -1;
        listening = -1;
        this.rebuildWidgets();
    }

    private void bind(InputConstants.Key key) {
        SecondUseClient.slot(listening).setKey(key);
        KeyMapping.resetMapping();
        this.minecraft.options.save();
        listening = -1;
        this.rebuildWidgets();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listening >= 0) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                listening = -1;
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
        if (listening >= 0) {
            bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 16, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("secondusekey.config.note"),
                this.width / 2, this.height - 44, 0xFFAAAAAA);
    }

    @Override
    public void onClose() {
        SecondUseConfig.save();
        this.minecraft.setScreen(parent);
    }
}
