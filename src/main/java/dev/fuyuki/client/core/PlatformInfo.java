package dev.fuyuki.client.core;

import java.util.Locale;

public final class PlatformInfo {
    private static final boolean MOBILE_LAUNCHER = detectMobileLauncher();

    private PlatformInfo() {}

    public static boolean isMobileLauncher() {
        return MOBILE_LAUNCHER;
    }

    private static boolean detectMobileLauncher() {
        if (hasEnv("POJAV_RENDERER") || hasEnv("POJAV_ENVIRON") || hasEnv("MOJO_RENDERER")) {
            return true;
        }
        String lib = prop("org.lwjgl.opengl.libname");
        if (lib.contains("gl4es") || lib.contains("ltw") || lib.contains("zink") || lib.contains("mobileglues")) {
            return true;
        }
        String vendor = prop("java.vendor");
        if (vendor.contains("android") || vendor.contains("termux")) {
            return true;
        }
        String os = prop("os.name");
        String arch = prop("os.arch");
        return os.contains("android") || (os.contains("linux") && (arch.contains("aarch64") || arch.contains("arm")));
    }

    private static boolean hasEnv(String key) {
        String val = System.getenv(key);
        return val != null && !val.isEmpty();
    }

    private static String prop(String key) {
        String val = System.getProperty(key);
        return val == null ? "" : val.toLowerCase(Locale.ROOT);
    }
}
