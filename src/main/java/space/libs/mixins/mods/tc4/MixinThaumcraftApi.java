package space.libs.mixins.mods.tc4;

import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.libs.interfaces.IItemStack;
import thaumcraft.api.aspects.AspectList;

@SuppressWarnings("all")
@Pseudo
@Mixin(targets = "thaumcraft.api.ThaumcraftApi", remap = false, priority = 4096)
public abstract class MixinThaumcraftApi {

    @Inject(method = "registerObjectTag(Lnet/minecraft/item/ItemStack;Lthaumcraft/api/aspects/AspectList;)V", at = @At("HEAD"), cancellable = true)
    private static void registerObjectTag(ItemStack item, AspectList aspects, CallbackInfo ci) {
        if (IItemStack.invalid(item)) {
            ci.cancel();
        }
    }

    @Inject(method = "registerObjectTag(Lnet/minecraft/item/ItemStack;[ILthaumcraft/api/aspects/AspectList;)V", at = @At("HEAD"), cancellable = true)
    private static void registerObjectTag(ItemStack item, int[] meta, AspectList aspects, CallbackInfo ci) {
        if (IItemStack.invalid(item)) {
            ci.cancel();
        }
    }

    @Inject(method = "registerComplexObjectTag", at = @At("HEAD"), cancellable = true)
    private static void registerComplexObjectTag(ItemStack item, AspectList aspects, CallbackInfo ci) {
        if (IItemStack.invalid(item)) {
            ci.cancel();
        }
    }
}
