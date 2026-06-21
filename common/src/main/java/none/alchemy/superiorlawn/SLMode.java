package none.alchemy.superiorlawn;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.Optional;

public enum SLMode {
    OFF(Component.translatable("options.off"), ChatFormatting.RED),
    FASTEST(Component.translatable("options.graphics.fast"), ChatFormatting.GOLD),
    FAST(Component.translatable("options.graphics.fancy"), ChatFormatting.YELLOW),
    FANCY(Component.translatable("options.graphics.fabulous"), ChatFormatting.GREEN);

    private final Component text;

    SLMode(Component text, ChatFormatting formatting) {
        this.text = text.copy().withStyle(formatting);
    }

    public boolean isEnabled() {
        return this != OFF;
    }

    public SLMode next() {
        SLMode[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }

    public Component getTranslatedText() {
        return this.text;
    }

    public String getName() {
        return this.name().toLowerCase();
    }

    public static Optional<SLMode> byId(String id) {
        return Arrays.stream(values()).filter(mode -> mode.getName().equalsIgnoreCase(id)).findFirst();
    }
}
