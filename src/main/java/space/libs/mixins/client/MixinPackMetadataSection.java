package space.libs.mixins.client;

import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.util.*;
import org.spongepowered.asm.mixin.*;
import space.libs.util.MappedName;
import space.libs.util.cursedmixinextensions.annotations.*;

@SuppressWarnings("unused")
@Mixin(PackMetadataSection.class)
public abstract class MixinPackMetadataSection {

    @Shadow
    public abstract IChatComponent func_152805_a();

    @ShadowConstructor
    public void PackMetadataSection(IChatComponent desc, int format) {}

    @NewConstructor
    public void PackMetadataSection(String desc, int format) {
        this.PackMetadataSection(new ChatComponentText(desc), format);
    }

    @MappedName("getPackDescription")
    public String func_110461_a() {
        return this.func_152805_a().getFormattedText();
    }

}
