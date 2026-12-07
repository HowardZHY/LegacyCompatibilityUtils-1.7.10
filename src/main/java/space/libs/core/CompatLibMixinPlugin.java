package space.libs.core;

import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import space.libs.util.compatmixinextensions.CompatMixinExtensions;
import space.libs.util.cursedmixinextensions.CursedMixinExtensions;

import java.util.List;
import java.util.Set;

public class CompatLibMixinPlugin implements IMixinConfigPlugin {

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.endsWith("PlayerManager")) {
            return CompatLibCore.BUKKIT = false;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String s, ClassNode classNode, String s1, IMixinInfo iMixinInfo) {

    }

    @Override
    public void postApply(String str1, ClassNode classNode, String str2, IMixinInfo iMixinInfo) {
        CompatMixinExtensions.postApply(classNode);
        CursedMixinExtensions.postApply(classNode);
    }

}
