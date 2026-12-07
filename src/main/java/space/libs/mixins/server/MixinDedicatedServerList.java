package space.libs.mixins.server;

import net.minecraft.server.dedicated.DedicatedPlayerList;
import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.libs.mixins.management.MixinServerConfigurationManager;
import space.libs.util.MappedName;
import space.libs.util.cursedmixinextensions.annotations.ShadowSuper;

import java.io.File;

@Mixin(DedicatedPlayerList.class)
public abstract class MixinDedicatedServerList extends MixinServerConfigurationManager {

    @MappedName("whiteList")
    public File field_72422_f;

    @MappedName("opsList")
    public File field_72423_e;

    @Shadow
    private void saveOpsList() {}

    @Shadow
    private void saveWhiteList() {}

    @ShadowSuper("isWhiteListEnabled")
    public abstract boolean isWhiteListEnabled();

    @Inject(method = "<init>", at = @At("RETURN"))
    public void init(DedicatedServer server, CallbackInfo ci) {
        this.field_72423_e = server.getFile("ops.txt");
        this.field_72422_f = server.getFile("white-list.txt");
    }

    @MappedName("addToWhiteList")
    @Override
    public void func_72359_h(String name) {
        super.func_72359_h(name);
        this.saveWhiteList();
    }

    @MappedName("removeOP")
    @Override
    public void func_72360_c(String name) {
        super.func_72360_c(name);
        this.saveOpsList();
    }

    @MappedName("isAllowedToLogin")
    @Override
    public boolean func_72370_d(String name) {
        name = name.trim().toLowerCase();
        return (!this.isWhiteListEnabled() || this.func_72353_e(name) || this.func_72388_h().contains(name));
    }

    @MappedName("removeFromWhitelist")
    @Override
    public void func_72379_i(String paramString) {
        super.func_72379_i(paramString);
        this.saveWhiteList();
    }

    @MappedName("addOp")
    @Override
    public void func_72386_b(String paramString) {
        super.func_72386_b(paramString);
        this.saveOpsList();
    }
}
