package dev.fuyuki.client.core;

import net.fabricmc.loader.api.FabricLoader;

import java.util.ArrayList;
import java.util.List;

public final class Compat {
    public static boolean sodium;
    public static boolean lithium;
    public static boolean entityCulling;
    public static boolean noFog;
    private static String summary = "";

    private Compat() {}

    public static void init() {
        FabricLoader loader = FabricLoader.getInstance();
        sodium = loader.isModLoaded("sodium") || loader.isModLoaded("embeddium");
        lithium = loader.isModLoaded("lithium");
        entityCulling = loader.isModLoaded("entityculling");
        noFog = loader.isModLoaded("nofog") || loader.isModLoaded("clearview");

        List<String> list = new ArrayList<>();
        if (sodium) list.add("Sodium/Embeddium");
        if (lithium) list.add("Lithium");
        if (entityCulling) list.add("EntityCulling");
        if (noFog) list.add("NoFog");
        summary = String.join(", ", list);
    }

    public static boolean hasAnyOverlap() {
        return !summary.isEmpty();
    }

    public static String summary() {
        return summary;
    }
}
