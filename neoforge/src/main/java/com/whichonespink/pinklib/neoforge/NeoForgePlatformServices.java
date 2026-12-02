package com.whichonespink.pinklib.neoforge;

import java.nio.file.Path;

import net.neoforged.fml.loading.FMLPaths;

import com.whichonespink.pinklib.platform.PlatformServices;

/**
 * Resolves the instance configuration directory through NeoForge.
 */
public final class NeoForgePlatformServices implements PlatformServices {

    @Override
    public Path configDirectory() {

        return FMLPaths.CONFIGDIR.get();
    }
}
