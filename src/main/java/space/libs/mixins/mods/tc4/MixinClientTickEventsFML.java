package space.libs.mixins.mods.tc4;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import thaumcraft.client.lib.ClientTickEventsFML;

@Pseudo @SuppressWarnings("all")
@Mixin(value = ClientTickEventsFML.class, remap = false, priority = 4096)
public class MixinClientTickEventsFML {

    private Item Check;

    @Redirect(
        method = "renderAspectsInGui",
        at = @At(
            value = "INVOKE",
            target = "Lthaumcraft/common/lib/research/ScanManager;generateItemHash(Lnet/minecraft/item/Item;I)I"
        )
    )
    public int renderAspectsInGui(Item item, int meta) {
        this.Check = item;
        return meta;
    }

    @Inject(
        method = "renderAspectsInGui",
        at = @At(
            value = "INVOKE",
            target = "Lthaumcraft/common/CommonProxy;getScannedObjects()Ljava/util/Map;"
        ),
        cancellable = true
    )
    public void renderAspectsInGui(GuiContainer gui, EntityPlayer player, CallbackInfo ci) {
        if (this.Check == null) {
            ci.cancel();
        }
    }
}
