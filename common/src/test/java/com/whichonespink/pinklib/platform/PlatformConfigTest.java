package com.whichonespink.pinklib.platform;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.whichonespink.pinklib.config.JsonConfigFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks configuration paths through service discovery without loader classes.
 */
class PlatformConfigTest {

    @TempDir
    Path directory;

    record Settings(boolean enabled) {

    }

    @Test
    void forModUsesPlatformDirectoryWithoutLoaderClasses() {

        TestPlatformServices.directory = directory;
        var config = JsonConfigFile.forMod("example", "settings.json", Settings.class,
            () -> new Settings(true), value -> value);
        assertEquals(directory.resolve("example/settings.json"), config.file());
        assertTrue(config.load().value().enabled());
        assertTrue(java.nio.file.Files.exists(config.file()));
    }
}
