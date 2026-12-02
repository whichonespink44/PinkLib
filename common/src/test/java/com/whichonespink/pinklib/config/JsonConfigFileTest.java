package com.whichonespink.pinklib.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks default creation, backup recovery and configuration validation.
 */
final class JsonConfigFileTest {

    @TempDir
    Path directory;

    @Test
    void missingConfigCreatesValidatedDefaults() throws IOException {

        Path file = directory.resolve("example.json");
        JsonConfigFile<ExampleConfig> config = config(file);

        ConfigLoadResult<ExampleConfig> result = config.load();

        assertTrue(result.createdDefaults());
        assertTrue(result.warningMessage().isEmpty());
        assertEquals(new ExampleConfig("Default", 1), result.value());
        assertTrue(Files.exists(file));
    }

    @Test
    void invalidPrimaryRecoversLastValidBackup() throws IOException {

        Path file = directory.resolve("example.json");
        JsonConfigFile<ExampleConfig> config = config(file);
        config.save(new ExampleConfig("First", 2));
        config.save(new ExampleConfig("Second", 3));
        Files.writeString(file, "{ definitely not JSON");

        ConfigLoadResult<ExampleConfig> result = config.load();

        assertFalse(result.createdDefaults());
        assertTrue(result.warningMessage().isPresent());
        assertEquals(new ExampleConfig("First", 2), result.value());
    }

    @Test
    void validatorNormalisesLoadedValues() throws IOException {

        Path file = directory.resolve("example.json");
        Files.writeString(file, "{\"name\":\"  Trim me  \",\"columns\":0}");

        ConfigLoadResult<ExampleConfig> result = config(file).load();

        assertEquals(new ExampleConfig("Trim me", 1), result.value());
    }

    private JsonConfigFile<ExampleConfig> config(Path file) {

        return new JsonConfigFile<>(file, ExampleConfig.class,
            () -> new ExampleConfig("Default", 0),
            value -> new ExampleConfig(value.name().trim(), Math.max(1, value.columns())));
    }

    private record ExampleConfig(String name, int columns) {

    }
}
