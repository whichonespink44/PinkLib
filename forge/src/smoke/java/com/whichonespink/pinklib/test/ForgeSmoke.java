package com.whichonespink.pinklib.test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ServiceLoader;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.whichonespink.pinklib.platform.PinkPlatform;
import com.whichonespink.pinklib.platform.PlatformServices;

/**
 * Checks the packaged service on both sides in disposable launch directories.
 */
@Mod("pinklib_smoke")
public final class ForgeSmoke {

    public ForgeSmoke() {

        int providers = 0;
        for (PlatformServices service : ServiceLoader.load(PlatformServices.class)) {
            require(service.getClass().getName().equals("com.whichonespink.pinklib.forge.ForgePlatformServices"),
                "Forge provider selected");
            providers++;
        }

        require(providers == 1, "Exactly one platform provider");
        require(PinkPlatform.configDirectory().toAbsolutePath().normalize().equals(
            Path.of("config").toAbsolutePath().normalize()), "Instance config directory");
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ForgeSmokeClient.register();
        }
        else {
            ServerStartedEvent.BUS.addListener(ForgeSmoke::started);
        }
    }

    private static void started(ServerStartedEvent event) {

        passed();
        event.getServer().halt(false);
    }

    static void passed() {

        try {
            Files.writeString(Path.of("smoke-passed.txt"), "PinkLib Forge checks passed\n");
        }
        catch (IOException exception) {
            throw new IllegalStateException(exception);
        }

        System.out.println("PINKLIB FORGE SMOKE PASS");
    }

    static void require(boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
