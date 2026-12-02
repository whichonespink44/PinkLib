package com.whichonespink.pinklib.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Provides shared UI colours, panel rendering, text trimming and hit-testing helpers.
 */
public final class PinkTheme {

    public static final int BACKGROUND = 0xD9151820;
    public static final int PANEL = 0xEB242832;
    public static final int PANEL_HOVER = 0xF0333947;
    public static final int BORDER = 0xFF586174;
    public static final int ACCENT = 0xFFF38BAA;
    public static final int TEXT = 0xFFF4F4F5;
    public static final int MUTED = 0xFFADB3C0;
    public static final int DANGER = 0xFFE05252;
    public static final int SUCCESS = 0xFF68C87A;
    public static final int SLOT = 0xFF171A21;
    public static final int SLOT_HOVER = 0xFF3B4352;
    public static final int SLOT_SELECTED = 0xFF394D68;

    private PinkTheme() {

    }

    public static void panel(GuiGraphicsExtractor graphics, int x, int y, int width, int height, boolean hovered) {

        graphics.fill(x, y, x + width, y + height, hovered ? PANEL_HOVER : PANEL);
        graphics.outline(x, y, width, height, hovered ? ACCENT : BORDER);
    }

    public static String trim(Font font, String text, int maximumWidth) {

        if (font.width(text) <= maximumWidth) {
            return text;
        }

        String suffix = "...";
        int end = text.length();
        while (end > 0 && font.width(text.substring(0, end) + suffix) > maximumWidth) {
            end--;
        }

        return text.substring(0, end) + suffix;
    }

    public static boolean inside(double x, double y, int left, int top, int width, int height) {

        return x >= left && x < left + width && y >= top && y < top + height;
    }
}
