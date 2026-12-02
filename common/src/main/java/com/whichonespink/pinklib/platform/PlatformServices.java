package com.whichonespink.pinklib.platform;

import java.nio.file.Path;

/**
 * Defines the loader services required by shared PinkLib code.
 */
public interface PlatformServices {

    Path configDirectory();
}
