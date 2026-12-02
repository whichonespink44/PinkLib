package com.whichonespink.pinklib.test;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import net.minecraftforge.event.TickEvent;

import com.whichonespink.pinklib.client.gui.PinkTextEntryScreen;

/**
 * Exercises a shared screen's validation and save callback after the client has loaded.
 */
final class ForgeSmokeClient {

    private static boolean finished;
    private static String saved;
    private static String previousScreen;

    static void register() {

        TickEvent.RenderTickEvent.Post.BUS.addListener(ForgeSmokeClient::tick);
    }

    private static void tick(TickEvent.RenderTickEvent.Post event) {

        Minecraft client = Minecraft.getInstance();
        String currentScreen = String.valueOf(client.gui.screen());
        if (!currentScreen.equals(previousScreen)) {
            System.out.println("PINKLIB SMOKE SCREEN " + currentScreen);
            previousScreen = currentScreen;
        }

        if (finished || client.gui.overlay() != null || !(client.gui.screen() instanceof TitleScreen)) {
            return;
        }

        finished = true;
        var screen = new PinkTextEntryScreen(client.gui.screen(), Component.literal("Smoke check"),
            Component.literal("Value"), Component.literal("Save"), "", 30,
            ForgeSmokeClient::valid, ForgeSmokeClient::save);
        client.setScreenAndShow(screen);
        EditBox field = null;
        Button save = null;
        for (var child : screen.children()) {
            if (child instanceof EditBox edit) {
                field = edit;
            }

            if (child instanceof Button button && button.getMessage().getString().equals("Save")) {
                save = button;
            }
        }

        ForgeSmoke.require(field != null && save != null && !save.active, "Empty value rejected");
        field.setValue("  Forge  ");
        ForgeSmoke.require(save.active, "Valid value accepted");
        save.onPress(null);
        ForgeSmoke.require("Forge".equals(saved), "Save callback receives trimmed input");
        ForgeSmoke.passed();
        client.stop();
    }

    private static boolean valid(String text) {

        return !text.isBlank();
    }

    private static Screen save(String text) {

        saved = text;
        return new TitleScreen();
    }
}
