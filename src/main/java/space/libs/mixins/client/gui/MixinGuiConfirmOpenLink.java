package space.libs.mixins.client.gui;

import net.minecraft.client.gui.*;
import org.spongepowered.asm.mixin.Mixin;
import space.libs.util.cursedmixinextensions.annotations.NewConstructor;
import space.libs.util.cursedmixinextensions.annotations.ShadowConstructor;

@SuppressWarnings("unused")
@Mixin(GuiConfirmOpenLink.class)
public class MixinGuiConfirmOpenLink extends MixinGuiYesNo {

    @ShadowConstructor
    public void GuiConfirmOpenLink(GuiYesNoCallback parent, String text, int id, boolean flag) {}

    @NewConstructor
    public void GuiConfirmOpenLink(GuiScreen parent, String text, int id, boolean flag) {
        this.GuiConfirmOpenLink((GuiYesNoCallback) parent, text, id, flag);
    }

}
