package com.whichonespink.pinklib.client.gui;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/**
 * Edits a bounded text value and validates trimmed input before saving.
 * The save callback supplies the next screen; cancellation returns to the parent.
 */
public class PinkTextEntryScreen extends PinkScreen {

    private final Component prompt;
    private final Component saveLabel;
    private final String initialValue;
    private final int maximumLength;
    private final Predicate<String> validator;
    private final Function<String, Screen> onSave;
    private EditBox valueBox;
    private Button saveButton;

    public PinkTextEntryScreen(Screen parent, Component title, Component prompt, Component saveLabel,
                               String initialValue, int maximumLength, Predicate<String> validator, Function<String, Screen> onSave) {

        super(title, parent);
        this.prompt = Objects.requireNonNull(prompt, "prompt");
        this.saveLabel = Objects.requireNonNull(saveLabel, "saveLabel");
        this.initialValue = Objects.requireNonNull(initialValue, "initialValue");
        this.maximumLength = Math.max(1, maximumLength);
        this.validator = Objects.requireNonNull(validator, "validator");
        this.onSave = Objects.requireNonNull(onSave, "onSave");
    }

    @Override
    protected void init() {

        int formWidth = Math.min(320, width - 40);
        int left = (width - formWidth) / 2;
        int top = height / 2 - 45;
        valueBox = addRenderableWidget(new EditBox(font, left, top + 22, formWidth, 20, prompt));
        valueBox.setMaxLength(maximumLength);
        valueBox.setValue(initialValue);
        valueBox.setResponder(this::valueChanged);
        saveButton = addRenderableWidget(Button.builder(saveLabel, this::savePressed)
            .bounds(left, top + 52, (formWidth - 6) / 2, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), this::cancelPressed)
            .bounds(left + (formWidth + 6) / 2, top + 52, (formWidth - 6) / 2, 20).build());
        updateSaveButton();
        setInitialFocus(valueBox);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {

        int formWidth = Math.min(340, width - 30);
        int left = (width - formWidth) / 2;
        int top = height / 2 - 62;
        PinkTheme.panel(graphics, left, top, formWidth, 105, false);
        graphics.centeredText(font, title, width / 2, top + 10, PinkTheme.TEXT);
        graphics.text(font, prompt, left + 10, top + 29, PinkTheme.MUTED, false);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {

        if (event.key() == InputConstants.KEY_RETURN && saveButton.active) {
            save();
            return true;
        }

        return super.keyPressed(event);
    }

    private void valueChanged(String value) {

        updateSaveButton();
    }

    private void savePressed(Button button) {

        save();
    }

    private void cancelPressed(Button button) {

        onClose();
    }

    private void updateSaveButton() {

        if (saveButton != null) {
            saveButton.active = validator.test(valueBox.getValue().trim());
        }
    }

    private void save() {

        String value = valueBox.getValue().trim();
        if (validator.test(value)) {
            minecraft.gui.setScreen(onSave.apply(value));
        }
    }
}
