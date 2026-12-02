package com.whichonespink.pinklib.platform;

import java.nio.file.Path;

/**
 * Supplies a temporary configuration directory for shared platform tests.
 */
public final class TestPlatformServices implements PlatformServices {

    public static Path directory;

    @Override
    public Path configDirectory() {

        return directory;
    }
}
