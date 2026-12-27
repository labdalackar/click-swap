package com.clickswap;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Click Swap"));
        this.parent = parent;
    }

    private static Component modeText(boolean hold) {
        return Component.literal("Mode: " + (hold ? "Hold (only while key is pressed)" : "Toggle (press to switch on/off)"));
    }

    private static Component msgText(boolean on) {
        return Component.literal("Show on/off message: " + (on ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        ClickSwapConfig cfg = ClickSwapConfig.get();
        int w = 260;
        int x = this.width / 2 - w / 2;
        int y = this.height / 4;

        addRenderableWidget(Button.builder(modeText(cfg.holdMode), b -> {
            cfg.holdMode = !cfg.holdMode;
            b.setMessage(modeText(cfg.holdMode));
            ClickSwapConfig.save();
        }).bounds(x, y, w, 20).build());

        addRenderableWidget(Button.builder(msgText(cfg.showMessage), b -> {
            cfg.showMessage = !cfg.showMessage;
            b.setMessage(msgText(cfg.showMessage));
            ClickSwapConfig.save();
        }).bounds(x, y + 24, w, 20).build());

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(x, y + 64, w, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.literal("Set the key in Options > Controls > Key Binds > Click Swap"),
                this.width / 2, this.height / 4 + 100, 0xFFAAAAAA);
    }

    @Override
    public void onClose() {
        ClickSwapConfig.save();
        this.minecraft.setScreen(parent);
    }
}
