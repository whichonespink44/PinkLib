package com.whichonespink.pinklib.fabric;

import java.nio.file.Path;

import net.fabricmc.loader.api.FabricLoader;

import com.whichonespink.pinklib.platform.PlatformServices;

/**
 * Resolves the instance configuration directory through Fabric Loader.
 */
public final class FabricPlatformServices implements PlatformServices {

    @Override
    public Path configDirectory() {

        return FabricLoader.getInstance().getConfigDir();
    }
}
