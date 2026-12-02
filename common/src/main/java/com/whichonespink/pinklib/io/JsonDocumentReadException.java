package com.whichonespink.pinklib.io;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Reports a structured pre-parse failure and its source path when reading a JSON document.
 */
public final class JsonDocumentReadException extends IOException {

    private final Reason reason;
    private final Path path;

    public JsonDocumentReadException(Reason reason, Path path, String message) {

        super(message);
        this.reason = Objects.requireNonNull(reason, "reason");
        this.path = Objects.requireNonNull(path, "path");
    }

    public Reason reason() {

        return reason;
    }

    public Path path() {

        return path;
    }

    public enum Reason {
        NOT_A_REGULAR_FILE,
        EMPTY,
        TOO_LARGE
    }
}
