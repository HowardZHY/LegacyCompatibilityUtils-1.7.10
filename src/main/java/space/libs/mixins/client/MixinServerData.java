package space.libs.mixins.client;

import net.minecraft.client.multiplayer.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import space.libs.util.MappedName;

@SuppressWarnings("unused")
@Mixin(ServerData.class)
public abstract class MixinServerData {

    public boolean field_78842_g = true;

    @MappedName("acceptsTextures")
    public boolean field_78848_h;

    @MappedName("hideAddress")
    public boolean field_82823_k;

    @Shadow
    public void setResourceMode(ServerData.ServerResourceMode mode) {}

    @Shadow
    public abstract ServerData.ServerResourceMode getResourceMode();

    @MappedName("setAcceptsTextures")
    public void func_78838_a(boolean enabled) {
        this.field_78848_h = enabled;
        this.field_78842_g = false;
        if (!enabled) {
            this.setResourceMode(ServerData.ServerResourceMode.DISABLED);
        } else {
            this.setResourceMode(ServerData.ServerResourceMode.ENABLED);
        }
    }

    @MappedName("setHideAddress")
    public void func_82819_b(boolean hide) {
        this.field_82823_k = hide;
    } // unused

    @MappedName("isHidingAddress")
    public boolean func_82820_d() {
        return this.field_82823_k;
    } // unused

    @MappedName("getAcceptsTextures")
    public boolean func_147408_b() {
        return this.getResourceMode() != ServerData.ServerResourceMode.DISABLED;
    }

    public boolean func_147410_c() {
        return this.field_78842_g;
    }

}
