package com.whichonespink.pinklib.platform;

import java.nio.file.Path;
import java.util.ServiceLoader;

/**
 * Lazily resolves the single platform provider packaged by the selected loader artifact.
 */
public final class PinkPlatform {

    private PinkPlatform() {

    }

    public static Path configDirectory() {

        return Holder.SERVICE.configDirectory();
    }

    private static final class Holder {

        private static final PlatformServices SERVICE = load();

        private static PlatformServices load() {

            var providers = ServiceLoader.load(PlatformServices.class,
                PlatformServices.class.getClassLoader()).iterator();
            if (!providers.hasNext()) {
                throw new IllegalStateException("PinkLib requires its Fabric, NeoForge or Forge artifact. "
                    + "The common artifact alone is not a runtime mod.");
            }

            PlatformServices service = providers.next();
            if (providers.hasNext()) {
                throw new IllegalStateException(
                    "Multiple PinkLib platform providers found; install only the matching loader artifact.");
            }

            return service;
        }
    }
}
