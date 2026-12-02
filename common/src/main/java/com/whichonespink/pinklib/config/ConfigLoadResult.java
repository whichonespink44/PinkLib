package com.whichonespink.pinklib.config;

import java.util.Optional;

/**
 * Carries a loaded configuration, whether defaults were used, and an optional recovery warning.
 */
public record ConfigLoadResult<T>(T value, boolean createdDefaults, String warning) {

    public Optional<String> warningMessage() {

        return Optional.ofNullable(warning);
    }
}
