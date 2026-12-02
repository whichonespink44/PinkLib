package com.whichonespink.pinklib.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;

/**
 * Tracks a bounded scroll position and renders a horizontal or vertical scrollbar.
 * Handles thumb dragging and page-sized track clicks independently of the owning screen.
 */
public class PinkScrollbar {

    public static final int THICKNESS = 6;
    private static final int MINIMUM_THUMB_LENGTH = 12;
    private static final int TRACK = 0xFF11141A;
    private static final int INACTIVE_THUMB = 0xFF404756;

    private final Orientation orientation;
    private int x;
    private int y;
    private int length;
    private int viewportSize;
    private int contentSize;
    private int value;
    private boolean dragging;
    private double dragOffset;

    public PinkScrollbar(Orientation orientation) {

        this.orientation = orientation;
    }

    public void configure(int x, int y, int length, int viewportSize, int contentSize) {

        this.x = x;
        this.y = y;
        this.length = Math.max(THICKNESS, length);
        this.viewportSize = Math.max(1, viewportSize);
        this.contentSize = Math.max(0, contentSize);
        setValue(value);
    }

    public int value() {

        return value;
    }

    public void setValue(int value) {

        this.value = Math.clamp(value, 0, maximum());
    }

    public void scrollBy(int amount) {

        setValue(value + amount);
    }

    public boolean isActive() {

        return maximum() > 0;
    }

    public boolean mouseClicked(MouseButtonEvent event) {

        if (event.button() != 0 || !contains(event.x(), event.y())) {
            return false;
        }

        if (!isActive()) {
            return true;
        }

        double position = axisPosition(event.x(), event.y());
        int thumbStart = thumbStart();
        int thumbLength = thumbLength();
        if (position >= thumbStart && position < thumbStart + thumbLength) {
            dragging = true;
            dragOffset = position - thumbStart;
        }
        else {
            scrollBy(position < thumbStart ? -viewportSize : viewportSize);
        }

        return true;
    }

    public boolean mouseDragged(MouseButtonEvent event) {

        if (!dragging || event.button() != 0) {
            return false;
        }

        int available = innerLength() - thumbLength();
        if (available <= 0) {
            setValue(0);
            return true;
        }

        double requested = axisPosition(event.x(), event.y()) - innerStart() - dragOffset;
        setValue((int) Math.round(requested * maximum() / available));
        return true;
    }

    public boolean mouseReleased(MouseButtonEvent event) {

        if (event.button() != 0 || !dragging) {
            return false;
        }

        dragging = false;
        return true;
    }

    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {

        graphics.fill(x, y, x + width(), y + height(), TRACK);
        graphics.outline(x, y, width(), height(), PinkTheme.BORDER);
        int thumbStart = thumbStart();
        int color;
        if (!isActive()) {
            color = INACTIVE_THUMB;
        }
        else if (dragging || contains(mouseX, mouseY)) {
            color = PinkTheme.ACCENT;
        }
        else {
            color = PinkTheme.MUTED;
        }

        if (orientation == Orientation.VERTICAL) {
            graphics.fill(x + 1, thumbStart, x + THICKNESS - 1, thumbStart + thumbLength(), color);
        }
        else {
            graphics.fill(thumbStart, y + 1, thumbStart + thumbLength(), y + THICKNESS - 1, color);
        }
    }

    private int maximum() {

        return Math.max(0, contentSize - viewportSize);
    }

    private int thumbLength() {

        if (!isActive() || contentSize == 0) {
            return innerLength();
        }

        return Math.clamp((int) Math.round((double) innerLength() * viewportSize / contentSize),
            Math.min(MINIMUM_THUMB_LENGTH, innerLength()), innerLength());
    }

    private int thumbStart() {

        if (!isActive()) {
            return innerStart();
        }

        int available = innerLength() - thumbLength();
        return innerStart() + (int) Math.round((double) available * value / maximum());
    }

    private int innerStart() {

        return (orientation == Orientation.VERTICAL ? y : x) + 1;
    }

    private int innerLength() {

        return Math.max(1, length - 2);
    }

    private double axisPosition(double mouseX, double mouseY) {

        return orientation == Orientation.VERTICAL ? mouseY : mouseX;
    }

    private boolean contains(double mouseX, double mouseY) {

        return PinkTheme.inside(mouseX, mouseY, x, y, width(), height());
    }

    private int width() {

        return orientation == Orientation.VERTICAL ? THICKNESS : length;
    }

    private int height() {

        return orientation == Orientation.VERTICAL ? length : THICKNESS;
    }

    public enum Orientation {
        VERTICAL,
        HORIZONTAL
    }
}
