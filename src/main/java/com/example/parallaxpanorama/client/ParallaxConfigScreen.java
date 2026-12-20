package com.example.parallaxpanorama.client;

import com.example.parallaxpanorama.config.ParallaxConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ParallaxConfigScreen extends Screen {
    private static final ParallaxConfig CONFIG = ParallaxConfig.INSTANCE;
    private final Screen parent;
    private Component hint;
    private int top;

    public ParallaxConfigScreen(Screen parent) {
        super(Component.translatable("screen.parallaxpanorama.title"));
        this.parent = parent;
    }

    private static Component label(String key) {
        return Component.translatable("option.parallaxpanorama." + key);
    }

    @Override
    protected void init() {
        int w = Math.min(260, width - 16);
        int x = (width - w) / 2;
        int half = (w - 4) / 2;
        top = (height - 160) / 2;

        addRenderableWidget(CycleButton.onOffBuilder(CONFIG.enabled)
                .create(x, top + 32, w, 20, label("enabled"), (button, enabled) -> {
                    CONFIG.enabled = enabled;
                    updateHint();
                }));
        addRenderableWidget(new StrengthSlider(x, top + 56, w));
        Component reverse = label("reverse");
        Component normal = label("normal");
        addRenderableWidget(CycleButton.booleanBuilder(reverse, normal, CONFIG.xDirection > 0)
                .create(x, top + 80, w, 20, label("invert_x"),
                        (button, inverted) -> CONFIG.xDirection = inverted ? 1 : -1));
        addRenderableWidget(CycleButton.booleanBuilder(reverse, normal, CONFIG.yDirection < 0)
                .create(x, top + 104, w, 20, label("invert_y"),
                        (button, inverted) -> CONFIG.yDirection = inverted ? -1 : 1));

        addRenderableWidget(Button.builder(label("reset"), button -> {
            CONFIG.reset();
            rebuildWidgets();
        }).bounds(x, top + 140, half, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(x + w - half, top + 140, half, 20).build());
        updateHint();
    }

    private void updateHint() {
        if (!CONFIG.enabled) hint = label("disabled");
        else if (CONFIG.strength == 0) hint = label("zero");
        else hint = label(minecraft.level == null ? "preview" : "menu");
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) {
            extractPanorama(graphics, delta);
            extractTransparentBackground(graphics);
        } else {
            super.extractBackground(graphics, mouseX, mouseY, delta);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.centeredText(font, title, width / 2, top, 0xFFFFFFFF);
        graphics.centeredText(font, hint, width / 2, top + 15, 0xFFE0E0E0);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public void removed() {
        CONFIG.save();
        super.removed();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    private final class StrengthSlider extends AbstractSliderButton {
        StrengthSlider(int x, int y, int width) {
            super(x, y, width, 20, Component.empty(), CONFIG.strength / ParallaxConfig.MAX_STRENGTH);
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("option.parallaxpanorama.strength",
                    Math.round(value * ParallaxConfig.MAX_STRENGTH * 100)));
        }

        @Override
        protected void applyValue() {
            CONFIG.strength = Math.round(value * ParallaxConfig.MAX_STRENGTH * 100) / 100.0;
            updateHint();
        }
    }
}
