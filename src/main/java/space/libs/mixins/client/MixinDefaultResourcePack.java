package space.libs.mixins.client;

import com.google.common.collect.Maps;
import net.minecraft.client.resources.AbstractResourcePack;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.libs.util.MappedName;
import space.libs.util.cursedmixinextensions.annotations.NewConstructor;
import space.libs.util.cursedmixinextensions.annotations.ShadowConstructor;

import java.io.File;
import java.util.*;

@SuppressWarnings("unused")
@Mixin(DefaultResourcePack.class)
public class MixinDefaultResourcePack {

    @Shadow
    private @Final Map<String, File> field_152781_b;

    @MappedName("mapResourceFiles")
    public Map<String, File> field_110606_b;

    @MappedName("fileAssets")
    public File field_110607_c;

    private static final String META = "pack.mcmeta";

    @ShadowConstructor
    public void DefaultResourcePack(Map<String, File> mapAssets) {}

    @NewConstructor
    public void DefaultResourcePack(File file) {
        this.DefaultResourcePack(Init(file));
        this.field_110607_c = file;
        this.func_110603_a(this.field_110607_c);
    }

    @Inject(method = "<init>(Ljava/util/Map;)V", at = @At("RETURN"))
    public void DefaultResourcePack(Map<String, File> map, CallbackInfo ci) {
        this.field_110606_b = map;
    }

    @MappedName("readAssetsDir")
    public void func_110603_a(File file) {
        if (file.isDirectory()) {
            for (File files : Objects.requireNonNull(file.listFiles())) {
                this.func_110603_a(files);
            }
        } else {
            this.func_110604_a(AbstractResourcePack.getRelativeName(this.field_110607_c, file), file);
        }
    }

    @MappedName("addResourceFile")
    public void func_110604_a(String s, File file) {
        this.field_152781_b.put((new ResourceLocation(s)).toString(), file);
        this.field_110606_b = this.field_152781_b;
    }

    private static Map<String, File> Init(File file) {
        Map<String, File> map = Maps.newHashMap();
        map.put(META, new File(file, META));
        return map;
    }
}
