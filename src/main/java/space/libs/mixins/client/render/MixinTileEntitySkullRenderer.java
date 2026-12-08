package space.libs.mixins.client.render;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@SuppressWarnings("unused")
@Mixin(TileEntitySkullRenderer.class)
public abstract class MixinTileEntitySkullRenderer extends TileEntitySpecialRenderer {

    @Shadow
    public abstract void func_152674_a(float f, float g, float h, int i, float j, int damage, GameProfile profile);

    public void func_147530_a(float f, float g, float h, int i, float j, int damage, String name) {
        this.func_152674_a(f, g, h, i, j, damage, new GameProfile(null, name));
    }

}
