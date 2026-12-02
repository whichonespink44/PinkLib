package com.whichonespink.pinklib.io;

import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.JsonParseException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks JSON document replacement, input limits and structured read failures.
 */
final class JsonDocumentFileTest {

    @TempDir
    Path directory;

    @Test
    void atomicallyWritesReadsAndReplacesDocuments() throws Exception {

        Path file = directory.resolve("document.json");
        JsonDocumentFile<ExampleDocument> documents = new JsonDocumentFile<>(ExampleDocument.class, 1024);

        documents.write(file, new ExampleDocument("First", 1));
        documents.write(file, new ExampleDocument("Second", 2));

        assertEquals(new ExampleDocument("Second", 2), documents.read(file));
        try (var temporaryFiles = Files.list(directory)) {
            assertTrue(temporaryFiles.noneMatch(path -> path.getFileName().toString().startsWith(".pinklib-write-")));
        }
    }

    @Test
    void reportsMissingEmptyNullAndOversizedDocuments() throws Exception {

        JsonDocumentFile<ExampleDocument> documents = new JsonDocumentFile<>(ExampleDocument.class, 16);
        JsonDocumentReadException missing = assertThrows(JsonDocumentReadException.class,
            () -> documents.read(directory.resolve("missing.json")));
        assertEquals(JsonDocumentReadException.Reason.NOT_A_REGULAR_FILE, missing.reason());

        Path empty = directory.resolve("empty.json");
        Files.createFile(empty);
        assertEquals(JsonDocumentReadException.Reason.EMPTY,
            assertThrows(JsonDocumentReadException.class, () -> documents.read(empty)).reason());

        Path nullDocument = directory.resolve("null.json");
        Files.writeString(nullDocument, "null");
        assertEquals(JsonDocumentReadException.Reason.EMPTY,
            assertThrows(JsonDocumentReadException.class, () -> documents.read(nullDocument)).reason());

        Path oversized = directory.resolve("oversized.json");
        Files.writeString(oversized, "x".repeat(17));
        assertEquals(JsonDocumentReadException.Reason.TOO_LARGE,
            assertThrows(JsonDocumentReadException.class, () -> documents.read(oversized)).reason());
    }

    @Test
    void leavesJsonSyntaxErrorsAvailableToTheCaller() throws Exception {

        Path malformed = directory.resolve("malformed.json");
        Files.writeString(malformed, "{ definitely not json");
        JsonDocumentFile<ExampleDocument> documents = new JsonDocumentFile<>(ExampleDocument.class, 1024);

        assertThrows(JsonParseException.class, () -> documents.read(malformed));
    }

    @Test
    void requiresAPositiveReadLimit() {

        assertThrows(IllegalArgumentException.class, () -> new JsonDocumentFile<>(ExampleDocument.class, 0));
    }

    private record ExampleDocument(String name, int value) {

    }
}
