package dev.fuyuki.client;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class FuyukiMixinPlugin implements IMixinConfigPlugin {
    private boolean hasSodium;
    private boolean hasLithium;
    private boolean hasEntityCulling;
    private boolean hasNoFog;

    @Override
    public void onLoad(String mixinPackage) {
        FabricLoader loader = FabricLoader.getInstance();
        hasSodium = loader.isModLoaded("sodium") || loader.isModLoaded("embeddium");
        hasLithium = loader.isModLoaded("lithium");
        hasEntityCulling = loader.isModLoaded("entityculling");
        hasNoFog = loader.isModLoaded("nofog") || loader.isModLoaded("clearview");
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // Yield cleanly to dedicated mods instead of double-patching the same hot path.
        if (mixinClassName.endsWith("LeavesBlockMixin") && hasSodium) return false;
        if (mixinClassName.endsWith("MthMixin") && hasLithium) return false;
        if (mixinClassName.endsWith("EntityRenderDispatcherMixin") && hasEntityCulling) return false;
        if (mixinClassName.endsWith("FogRendererMixin") && hasNoFog) return false;
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
