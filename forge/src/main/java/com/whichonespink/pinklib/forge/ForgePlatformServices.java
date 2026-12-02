package com.whichonespink.pinklib.forge;

import java.nio.file.Path;

import net.minecraftforge.fml.loading.FMLPaths;

import com.whichonespink.pinklib.platform.PlatformServices;

/**
 * Resolves the instance's configuration directory through Forge.
 */
public final class ForgePlatformServices implements PlatformServices {

    @Override
    public Path configDirectory() {

        return FMLPaths.CONFIGDIR.get();
    }
}
