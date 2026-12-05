package space.libs.mixins.forge.client;

import cpw.mods.fml.client.FMLConfigGuiFactory;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = FMLConfigGuiFactory.class, remap = false)
public class MixinFMLConfigGuiFactory {

    public Minecraft minecraft;

    @Inject(method = "initialize", at = @At("RETURN"))
    public void initialize(Minecraft minecraftInstance, CallbackInfo ci) {
        this.minecraft = minecraftInstance;
    }
}
