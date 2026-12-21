package oas.dreyka.oascore.config.fixture;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

public final class GameBoot {
    private GameBoot() {
    }

    public static void start() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }
}
