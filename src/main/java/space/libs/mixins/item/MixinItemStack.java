package space.libs.mixins.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import space.libs.interfaces.IItemStack;
import space.libs.util.MappedName;
import space.libs.util.cursedmixinextensions.annotations.NewConstructor;
import space.libs.util.cursedmixinextensions.annotations.ShadowConstructor;

@SuppressWarnings("unused")
@Mixin(ItemStack.class)
public abstract class MixinItemStack implements IItemStack {

    @Shadow
    public int stackSize;

    @Shadow
    private Item theItem;

    @Shadow
    int metadata;

    @Shadow
    public abstract Item getItem();

    @ShadowConstructor
    public void ItemStack(Item item, int size, int meta) {}

    @NewConstructor
    public void ItemStack(int item, int size, int meta) {
        this.ItemStack(Item.getItemById(item), size, meta);
    }

    @MappedName(value = "itemID", until = "1.6.4")
    public int field_77993_c;

    @Override
    public int getItemID() {
        return field_77993_c;
    }

    @Inject(method = "setItem", at = @At("RETURN"))
    public void setItem(Item item, CallbackInfo ci) {
        this.field_77993_c = Item.getIdFromItem(item);
    }

    /**
     * Workarounds to prevent NPE
     */
    @Inject(method = "getMetadata", at = @At("HEAD"), cancellable = true)
    public void getMetadata(CallbackInfoReturnable<Integer> cir) {
        if (this.getItem() == null) {
            cir.setReturnValue(0);
        }
    }

    @Inject(method = "getUnlocalizedName", at = @At("HEAD"), cancellable = true)
    public void getUnlocalizedName(CallbackInfoReturnable<String> cir) {
        if (this.theItem == null) {
            cir.setReturnValue("null");
        }
    }

    @Inject(method = "toString", at = @At("HEAD"), cancellable = true)
    public void toString(CallbackInfoReturnable<String> cir) {
        if (this.theItem == null) {
            cir.setReturnValue(this.stackSize + "x" + "null" + "@" + this.metadata);
        }
    }
}
