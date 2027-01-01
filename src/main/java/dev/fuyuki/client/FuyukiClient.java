package dev.fuyuki.client;

import dev.fuyuki.client.config.FuyukiConfig;
import dev.fuyuki.client.core.Compat;
import dev.fuyuki.client.core.FastMath;
import dev.fuyuki.client.core.PlatformInfo;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FuyukiClient implements ClientModInitializer {
    public static final String MOD_ID = "fuyuki";
    public static final String VERSION = /*$ mod_version*/ "1.2.0";
    public static final Logger LOG = LoggerFactory.getLogger("Fuyuki");

    @Override
    public void onInitializeClient() {
        Compat.init();
        FastMath.warm();
        FuyukiConfig.load();

        String env = PlatformInfo.isMobileLauncher() ? "mobile/pojav-style" : "desktop";
        LOG.info("Fuyuki {} ready ({}, preset: {})", VERSION, env, FuyukiConfig.get().preset.label);

        if (Compat.hasAnyOverlap()) {
            LOG.info("Detected companion optimization mod(s): {}", Compat.summary());
        }
    }
}
