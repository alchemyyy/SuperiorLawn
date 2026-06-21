package none.alchemy.superiorlawn.gui;

import none.alchemy.superiorlawn.SLConfig;
import none.alchemy.superiorlawn.SLMode;
import none.alchemy.superiorlawn.SuperiorLawn;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public final class SettingsScreen extends Screen {
    private final SLConfig config;
    private final @Nullable Screen parent;

    private Button modeButton;
    private Button betterLayerButton;
    private Button debugButton;

    public SettingsScreen(@Nullable Screen parent) {
        super(Component.translatable("superiorlawn.menu.title"));
        this.config = SuperiorLawn.get().config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = Math.max(42, this.height / 4 - 20);

        this.modeButton = this.addRenderableWidget(Button.builder(this.modeMessage(), button -> {
                    this.config.setMode(this.config.getMode().next());
                    button.setMessage(this.modeMessage());
                    reloadWorldRenderer();
                })
                .bounds(centerX - 155, top, 150, 20)
                .tooltip(Tooltip.create(Component.translatable(
                        "superiorlawn.tooltip.mode",
                        SLMode.OFF.getTranslatedText(),
                        SLMode.FASTEST.getTranslatedText(),
                        SLMode.FAST.getTranslatedText(),
                        SLMode.FANCY.getTranslatedText()
                )))
                .build());

        this.betterLayerButton = this.addRenderableWidget(Button.builder(this.betterLayerMessage(), button -> {
                    this.config.setBetterLayer(!this.config.hasBetterLayer());
                    button.setMessage(this.betterLayerMessage());
                    reloadWorldRenderer();
                })
                .bounds(centerX + 5, top, 150, 20)
                .tooltip(Tooltip.create(Component.translatable("superiorlawn.tooltip.better_snow")))
                .build());

        this.debugButton = this.addRenderableWidget(Button.builder(this.debugMessage(), button -> {
                    this.config.setDebug(!this.config.isDebug());
                    button.setMessage(this.debugMessage());
                })
                .bounds(centerX - 155, top + 24, 150, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.translatable("controls.reset"), button -> {
                    this.config.reset();
                    this.modeButton.setMessage(this.modeMessage());
                    this.betterLayerButton.setMessage(this.betterLayerMessage());
                    this.debugButton.setMessage(this.debugMessage());
                    reloadWorldRenderer();
                })
                .bounds(centerX + 5, top + 24, 150, 20)
                .build());

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                .bounds(centerX - 100, this.height - 28, 200, 20)
                .build());
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 14, 0xFFFFFF);

        int textTop = Math.max(104, this.height / 2 - 20);
        graphics.drawCenteredString(this.font, Component.translatable("superiorlawn.menu.title.info").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), this.width / 2, textTop, 0xFFFFFF);
        graphics.drawCenteredString(this.font, Component.translatable("superiorlawn.menu.info.1"), this.width / 2, textTop + 18, 0xD0D0D0);
        graphics.drawCenteredString(this.font, Component.translatable("superiorlawn.menu.info.2"), this.width / 2, textTop + 30, 0xD0D0D0);
        graphics.drawCenteredString(this.font, Component.translatable("superiorlawn.menu.info.3"), this.width / 2, textTop + 42, 0xD0D0D0);
    }

    private Component modeMessage() {
        return Component.translatable("superiorlawn.option.mode")
                .append(": ")
                .append(this.config.getMode().getTranslatedText());
    }

    private Component betterLayerMessage() {
        return Component.translatable("superiorlawn.option.better_snow")
                .append(": ")
                .append(this.config.hasBetterLayer() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private Component debugMessage() {
        return Component.literal("Debug: ")
                .append(this.config.isDebug() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private static void reloadWorldRenderer() {
        Minecraft client = Minecraft.getInstance();
        if (client.levelRenderer != null) {
            client.levelRenderer.allChanged();
        }
    }
}
