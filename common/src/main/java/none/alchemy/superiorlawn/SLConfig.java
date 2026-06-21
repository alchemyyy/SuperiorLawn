package none.alchemy.superiorlawn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class SLConfig {
    private static final SLMode DEFAULT_MODE = SLMode.FANCY;
    private static final boolean DEFAULT_BETTER_LAYER = true;
    private static final boolean DEFAULT_DEBUG = false;

    public static final Path CONFIG_FILE_PATH = Path.of("config", "superiorlawn.toml");

    private final SuperiorLawn mod;
    private SLMode mode = DEFAULT_MODE;
    private boolean betterLayer = DEFAULT_BETTER_LAYER;
    private boolean debug = DEFAULT_DEBUG;

    public SLConfig(SuperiorLawn mod) {
        this.mod = mod;
    }

    public void load() {
        if (Files.notExists(CONFIG_FILE_PATH)) {
            this.save();
            this.mod.log("Configuration created.");
            return;
        }

        try {
            for (String line : Files.readAllLines(CONFIG_FILE_PATH, StandardCharsets.UTF_8)) {
                String stripped = line.strip();
                if (stripped.isEmpty() || stripped.startsWith("#") || !stripped.contains("=")) {
                    continue;
                }

                String[] split = stripped.split("=", 2);
                String key = split[0].strip();
                String value = split[1].strip();
                int comment = value.indexOf('#');
                if (comment >= 0) {
                    value = value.substring(0, comment).strip();
                }
                if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
                    value = value.substring(1, value.length() - 1);
                }

                switch (key) {
                    case "mode" -> this.mode = SLMode.byId(value).orElse(DEFAULT_MODE);
                    case "better_layer" -> this.betterLayer = Boolean.parseBoolean(value);
                    case "debug" -> this.debug = Boolean.parseBoolean(value);
                    default -> {
                    }
                }
            }
            this.mod.log("Configuration loaded.");
        } catch (IOException e) {
            this.mod.warn("Failed to load configuration, using defaults.", e);
        }
    }

    public void reset() {
        this.mode = DEFAULT_MODE;
        this.betterLayer = DEFAULT_BETTER_LAYER;
        this.debug = DEFAULT_DEBUG;
        this.save();
    }

    public SLMode getMode() {
        return this.mode;
    }

    public void setMode(SLMode mode) {
        this.mode = mode;
        this.save();
    }

    public boolean hasBetterLayer() {
        return this.betterLayer;
    }

    public void setBetterLayer(boolean betterLayer) {
        this.betterLayer = betterLayer;
        this.save();
    }

    public boolean isDebug() {
        return this.debug;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
        this.save();
    }

    private void save() {
        try {
            Files.createDirectories(CONFIG_FILE_PATH.getParent());
            Files.write(CONFIG_FILE_PATH, List.of(
                    "# SuperiorLawn configuration.",
                    "",
                    "# The better grass mode. Values: \"off\", \"fastest\", \"fast\" and \"fancy\".",
                    "mode = \"" + this.mode.getName() + "\"",
                    "# The better layer option.",
                    "better_layer = " + this.betterLayer,
                    "",
                    "# Debug mode. Outputs generated textures to debug/lbg_out.",
                    "debug = " + this.debug
            ), StandardCharsets.UTF_8);
        } catch (IOException e) {
            this.mod.warn("Failed to save configuration.", e);
        }
    }
}
