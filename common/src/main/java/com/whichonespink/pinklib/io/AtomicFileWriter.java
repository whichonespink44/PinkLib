package com.whichonespink.pinklib.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * Writes UTF-8 text through a temporary sibling file before replacing the target.
 * Falls back to a regular replacement when the filesystem does not support atomic moves.
 */
public final class AtomicFileWriter {

    private AtomicFileWriter() {

    }

    /**
     * Writes UTF-8 text through a temporary sibling before replacing the target.
     */
    public static void writeUtf8(Path target, String content) throws IOException {

        Path output = Objects.requireNonNull(target, "target").toAbsolutePath().normalize();
        Objects.requireNonNull(content, "content");
        Path directory = output.getParent();
        if (directory == null) {
            throw new IOException("The selected output path has no parent directory");
        }

        Files.createDirectories(directory);
        Path temporary = Files.createTempFile(directory, ".pinklib-write-", ".tmp");
        try {
            Files.writeString(temporary, content, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, output, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(temporary);
        }
    }
}
