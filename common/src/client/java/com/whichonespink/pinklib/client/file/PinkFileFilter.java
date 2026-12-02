package com.whichonespink.pinklib.client.file;

import java.util.List;
import java.util.Objects;

/**
 * Describes native-dialog filename patterns and their display label.
 * Copies and validates the patterns before they are passed to the native dialog.
 */
public record PinkFileFilter(List<String> patterns, String description) {

    public PinkFileFilter {

        Objects.requireNonNull(patterns, "patterns");
        patterns = List.copyOf(patterns);
        if (patterns.isEmpty() || patterns.stream().anyMatch(PinkFileFilter::isBlankPattern)) {
            throw new IllegalArgumentException("At least one non-blank file pattern is required");
        }

        if (patterns.stream().anyMatch(PinkFileFilter::containsUnsupportedQuote)) {
            throw new IllegalArgumentException("File patterns cannot contain quotation marks");
        }

        description = Objects.requireNonNull(description, "description").trim();
        if (description.isBlank()) {
            throw new IllegalArgumentException("File filter description cannot be blank");
        }
    }

    public PinkFileFilter(String pattern, String description) {

        this(List.of(pattern), description);
    }

    private static boolean isBlankPattern(String pattern) {

        return pattern == null || pattern.isBlank();
    }

    private static boolean containsUnsupportedQuote(String value) {

        return value.indexOf('\'') >= 0 || value.indexOf('"') >= 0;
    }
}
