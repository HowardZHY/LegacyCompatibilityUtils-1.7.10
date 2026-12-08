package space.libs.mixins.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import space.libs.util.cursedmixinextensions.annotations.NewConstructor;
import space.libs.util.cursedmixinextensions.annotations.ShadowConstructor;

@SuppressWarnings("unused")
@Mixin(ScaledResolution.class)
public class MixinScaledResolution {

    @ShadowConstructor
    public void ScaledResolution(Minecraft mc, int x, int y) {}

    @NewConstructor
    public void ScaledResolution(GameSettings settings, int field_71443_c, int field_71440_d) {
        ScaledResolution(Minecraft.getMinecraft(), field_71443_c, field_71440_d);
    }
}
