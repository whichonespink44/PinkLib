package com.whichonespink.pinklib.io;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

/**
 * Reads size-bounded JSON documents and writes them through a temporary sibling file.
 * Reports invalid input paths and empty or oversized documents before parsing.
 */
public final class JsonDocumentFile<T> {

    private static final Gson DEFAULT_GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final Type type;
    private final long maximumReadBytes;
    private final Gson gson;

    public JsonDocumentFile(Type type, long maximumReadBytes) {

        this(type, maximumReadBytes, DEFAULT_GSON);
    }

    public JsonDocumentFile(Type type, long maximumReadBytes, Gson gson) {

        this.type = Objects.requireNonNull(type, "type");
        if (maximumReadBytes < 1) {
            throw new IllegalArgumentException("maximumReadBytes must be positive");
        }

        this.maximumReadBytes = maximumReadBytes;
        this.gson = Objects.requireNonNull(gson, "gson");
    }

    public T read(Path source) throws IOException, JsonParseException {

        Path input = Objects.requireNonNull(source, "source").toAbsolutePath().normalize();
        if (!Files.isRegularFile(input)) {
            throw new JsonDocumentReadException(JsonDocumentReadException.Reason.NOT_A_REGULAR_FILE, input,
                "The selected path is not a regular file");
        }

        long size = Files.size(input);
        if (size == 0) {
            throw new JsonDocumentReadException(JsonDocumentReadException.Reason.EMPTY, input,
                "The JSON document is empty");
        }

        if (size > maximumReadBytes) {
            throw new JsonDocumentReadException(JsonDocumentReadException.Reason.TOO_LARGE, input,
                "The JSON document exceeds its maximum permitted size");
        }

        T document = gson.fromJson(Files.readString(input, StandardCharsets.UTF_8), type);
        if (document == null) {
            throw new JsonDocumentReadException(JsonDocumentReadException.Reason.EMPTY, input,
                "The JSON document contains null instead of an object");
        }

        return document;
    }

    public void write(Path target, T document) throws IOException {

        Objects.requireNonNull(document, "document");
        AtomicFileWriter.writeUtf8(target, gson.toJson(document, type));
    }

    public long maximumReadBytes() {

        return maximumReadBytes;
    }
}
