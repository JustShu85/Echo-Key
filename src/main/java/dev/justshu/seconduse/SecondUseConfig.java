package dev.justshu.seconduse;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/** Config file: up to MAX extra keys, each copies one vanilla key bind and can be switched on/off. */
public final class SecondUseConfig {
    public static final int MAX = 6;

    /** Vanilla key binds an extra key can copy (only those that exist are shown). */
    public static final List<String> TARGETS = Arrays.asList(
            "key.attack", "key.use", "key.pickItem", "key.drop", "key.swapOffhand",
            "key.jump", "key.sneak", "key.sprint", "key.inventory", "key.togglePerspective",
            "key.forward", "key.back", "key.left", "key.right", "key.chat",
            "key.hotbar.1", "key.hotbar.2", "key.hotbar.3", "key.hotbar.4", "key.hotbar.5",
            "key.hotbar.6", "key.hotbar.7", "key.hotbar.8", "key.hotbar.9"
    );
    public static final String DEFAULT_TARGET = "key.use";

    public static int count = 1;
    public static final String[] target = new String[MAX];
    public static final boolean[] enabled = new boolean[MAX];

    static {
        reset();
    }

    private SecondUseConfig() {}

    private static void reset() {
        count = 1;
        for (int i = 0; i < MAX; i++) {
            target[i] = DEFAULT_TARGET;
            enabled[i] = true;
        }
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("secondusekey.properties");
    }

    public static void load() {
        reset();
        Path f = file();
        if (!Files.exists(f)) {
            return;
        }
        try (Reader r = Files.newBufferedReader(f)) {
            Properties p = new Properties();
            p.load(r);
            // old single-key config (v1.1): "target"
            String old = p.getProperty("target");
            if (old != null && TARGETS.contains(old)) {
                target[0] = old;
            }
            count = clamp(Integer.parseInt(p.getProperty("count", "1")), 1, MAX);
            for (int i = 0; i < MAX; i++) {
                String t = p.getProperty("target." + i);
                if (t != null && TARGETS.contains(t)) {
                    target[i] = t;
                }
                enabled[i] = !"false".equals(p.getProperty("enabled." + i));
            }
        } catch (IOException | RuntimeException ignored) {
            reset();
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            Properties p = new Properties();
            p.setProperty("count", Integer.toString(count));
            for (int i = 0; i < MAX; i++) {
                p.setProperty("target." + i, target[i]);
                p.setProperty("enabled." + i, Boolean.toString(enabled[i]));
            }
            p.store(w, "Echo Keys - each extra key copies one key bind");
        } catch (IOException ignored) {
            // best effort
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
