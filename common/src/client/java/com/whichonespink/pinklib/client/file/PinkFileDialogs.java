package com.whichonespink.pinklib.client.file;

import java.io.File;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import net.minecraft.client.Minecraft;

/**
 * Non-blocking native file dialogs. Only one PinkLib dialog can be open at once;
 * successful and failure callbacks are dispatched on the Minecraft client thread.
 * Cancelling a dialog invokes neither callback.
 */
public final class PinkFileDialogs {

    private static final AtomicBoolean DIALOG_OPEN = new AtomicBoolean();

    private PinkFileDialogs() {

    }

    public static boolean chooseSaveFile(Minecraft client, String title, Path suggestedFile,
                                         PinkFileFilter filter, Consumer<Path> onSelected, Consumer<RuntimeException> onFailure) {

        Objects.requireNonNull(suggestedFile, "suggestedFile");
        return open(client, onSelected, onFailure, () -> {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer filters = filters(stack, filter);
                return TinyFileDialogs.tinyfd_saveFileDialog(dialogSafeText(title),
                    dialogSafeDefault(suggestedFile, false), filters, dialogSafeText(filter.description()));
            }
        });
    }

    public static boolean chooseOpenFile(Minecraft client, String title, Path initialDirectory,
                                         PinkFileFilter filter, Consumer<Path> onSelected, Consumer<RuntimeException> onFailure) {

        Objects.requireNonNull(initialDirectory, "initialDirectory");
        return open(client, onSelected, onFailure, () -> {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer filters = filters(stack, filter);
                return TinyFileDialogs.tinyfd_openFileDialog(dialogSafeText(title),
                    dialogSafeDefault(initialDirectory, true), filters, dialogSafeText(filter.description()), false);
            }
        });
    }

    public static boolean isDialogOpen() {

        return DIALOG_OPEN.get();
    }

    private static PointerBuffer filters(MemoryStack stack, PinkFileFilter filter) {

        Objects.requireNonNull(filter, "filter");
        PointerBuffer filters = stack.mallocPointer(filter.patterns().size());
        for (String pattern : filter.patterns()) {
            filters.put(stack.UTF8(pattern));
        }

        return filters.flip();
    }

    private static String dialogSafeDefault(Path path, boolean directory) {

        String absolute = path.toAbsolutePath().normalize().toString();
        if (!containsUnsupportedQuote(absolute)) {
            return directory ? absolute + File.separator : absolute;
        }

        if (directory) {
            return "";
        }

        return dialogSafeText(path.getFileName().toString());
    }

    private static String dialogSafeText(String value) {

        return Objects.requireNonNull(value, "dialog text").replace('\'', '_').replace('"', '_');
    }

    private static boolean containsUnsupportedQuote(String value) {

        return value.indexOf('\'') >= 0 || value.indexOf('"') >= 0;
    }

    private static boolean open(Minecraft client, Consumer<Path> onSelected, Consumer<RuntimeException> onFailure,
                                DialogCall dialog) {

        Objects.requireNonNull(client, "client");
        Objects.requireNonNull(onSelected, "onSelected");
        Objects.requireNonNull(onFailure, "onFailure");
        if (!DIALOG_OPEN.compareAndSet(false, true)) {
            return false;
        }

        Thread.ofPlatform().daemon(true).name("PinkLib file dialog").start(() -> {
            try {
                String selected = dialog.open();
                if (selected != null && !selected.isBlank()) {
                    client.execute(() -> onSelected.accept(Path.of(selected)));
                }
            }
            catch (RuntimeException exception) {
                client.execute(() -> onFailure.accept(exception));
            }
            finally {
                DIALOG_OPEN.set(false);
            }
        });
        return true;
    }

    @FunctionalInterface
    private interface DialogCall {

        String open();
    }
}
