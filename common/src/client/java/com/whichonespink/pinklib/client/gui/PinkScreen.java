package com.whichonespink.pinklib.client.gui;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Provides a non-pausing screen that returns to its parent when closed.
 * Shares header and warning rendering with derived screens.
 */
public abstract class PinkScreen extends Screen {

    protected final @Nullable Screen parent;

    protected PinkScreen(Component title, @Nullable Screen parent) {

        super(title);
        this.parent = parent;
    }

    @Override
    public void onClose() {

        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {

        return false;
    }

    protected void renderPinkHeader(GuiGraphicsExtractor graphics, String breadcrumb, @Nullable String warning) {

        graphics.fill(0, 0, width, 34, PinkTheme.BACKGROUND);
        if (parent == null) {
            graphics.text(font, title, 12, 9, PinkTheme.TEXT);
            if (breadcrumb != null && !breadcrumb.isBlank()) {
                graphics.text(font, PinkTheme.trim(font, breadcrumb, Math.max(20, width - 210)),
                    12, 22, PinkTheme.MUTED, false);
            }
        }

        if (warning != null && !warning.isBlank()) {
            graphics.fill(0, height - 22, width, height, 0xEE6B4C19);
            graphics.text(font, PinkTheme.trim(font, warning, width - 24), 12, height - 16, 0xFFFFFFFF);
        }
    }
}
