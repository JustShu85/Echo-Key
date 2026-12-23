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

/** Tiny config file: which vanilla key bind the second key copies. */
public final class SecondUseConfig {
    /** Vanilla key binds the second key can copy (only those that exist are shown). */
    public static final List<String> TARGETS = Arrays.asList(
            "key.attack", "key.use", "key.pickItem", "key.drop", "key.swapOffhand",
            "key.jump", "key.sneak", "key.sprint", "key.inventory", "key.togglePerspective",
            "key.forward", "key.back", "key.left", "key.right", "key.chat",
            "key.hotbar.1", "key.hotbar.2", "key.hotbar.3", "key.hotbar.4", "key.hotbar.5",
            "key.hotbar.6", "key.hotbar.7", "key.hotbar.8", "key.hotbar.9"
    );
    public static final String DEFAULT_TARGET = "key.use";

    public static String target = DEFAULT_TARGET;

    private SecondUseConfig() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("secondusekey.properties");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) {
            return;
        }
        try (Reader r = Files.newBufferedReader(f)) {
            Properties p = new Properties();
            p.load(r);
            String t = p.getProperty("target", DEFAULT_TARGET);
            target = TARGETS.contains(t) ? t : DEFAULT_TARGET;
        } catch (IOException | RuntimeException ignored) {
            target = DEFAULT_TARGET;
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            Properties p = new Properties();
            p.setProperty("target", target);
            p.store(w, "Second Use Key - which key bind the 2nd key copies");
        } catch (IOException ignored) {
            // config is best-effort
        }
    }
}
