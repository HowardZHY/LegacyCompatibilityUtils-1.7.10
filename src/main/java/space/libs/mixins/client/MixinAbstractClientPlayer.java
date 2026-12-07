package space.libs.mixins.client;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.libs.util.MappedName;
import space.libs.util.cursedmixinextensions.annotations.Public;

import static net.minecraft.client.entity.AbstractClientPlayer.getLocationSkin;

@SuppressWarnings("unused")
@Mixin(value = AbstractClientPlayer.class, priority = 200)
public abstract class MixinAbstractClientPlayer extends EntityPlayer {

    public MixinAbstractClientPlayer(World world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    private ResourceLocation locationSkin;

    @Shadow
    private ResourceLocation locationCape;

    @Shadow
    public static ThreadDownloadImageData getDownloadImageSkin(ResourceLocation resourceLocationIn, String username) {
        throw new AbstractMethodError();
    }

    public ThreadDownloadImageData field_110316_a;

    public ThreadDownloadImageData field_110315_c;

    @MappedName("getLocationCape")
    @Public
    private static ResourceLocation func_110299_g(String name) {
        return new ResourceLocation("cloaks/" + StringUtils.stripControlCodes(name));
    }

    /** Mirror URL */
    @MappedName("getSkinUrl")
    @Public
    private static String func_110300_d(String name) {
        return String.format("https://mineskin.eu/skin/%s.png", StringUtils.stripControlCodes(name));
    } // http://skins.minecraft.net/MinecraftSkins/%s.png

    @MappedName("getDownloadImage")
    @Public
    private static ThreadDownloadImageData func_110301_a(ResourceLocation location, String name, ResourceLocation fallback, IImageBuffer buffer) {
        TextureManager manager = Minecraft.getMinecraft().getTextureManager();
        ITextureObject texture = manager.getTexture(location);
        if (texture == null) {
            texture = new ThreadDownloadImageData(null, name, fallback, buffer);
            manager.loadTexture(location, texture);
        }
        return (ThreadDownloadImageData) texture;
    }

    @MappedName("setupCustomSkin")
    public void func_110302_j() {
        String name = this.getCommandSenderName();
        if (name.isEmpty()) {
            return;
        }
        this.locationSkin = getLocationSkin(name);
        this.locationCape = func_110299_g(name);
        this.field_110316_a = getDownloadImageSkin(this.locationSkin, name);
        this.field_110315_c = func_110307_b(this.locationCape, name);
    }

    @MappedName("getLocationSkull")
    @Public
    private static ResourceLocation func_110305_h(String paramString) {
        return new ResourceLocation("skull/" + StringUtils.stripControlCodes(paramString));
    }

    @MappedName("getDownloadImageCape")
    @Public
    private static ThreadDownloadImageData func_110307_b(ResourceLocation location, String name) {
        return func_110301_a(location, func_110308_e(name), null, null);
    }

    /** Mirror URL */
    @MappedName("getCapeUrl")
    @Public
    private static String func_110308_e(String name) {
        return String.format("https://mineskin.eu/cape/%s.png", StringUtils.stripControlCodes(name));
    } // http://skins.minecraft.net/MinecraftCloaks/%s.png

    @MappedName("getTextureSkin")
    public ThreadDownloadImageData func_110309_l() {
        if (this.field_110316_a == null) {
            this.field_110316_a = GetDownloadTexture(this.locationSkin);
        }
        return this.field_110316_a;
    }

    @MappedName("getTextureCape")
    public ThreadDownloadImageData func_110310_o() {
        if (this.field_110315_c == null) {
            this.field_110315_c = GetDownloadTexture(this.locationCape);
        }
        return this.field_110315_c;
    }

    private static ThreadDownloadImageData GetDownloadTexture(ResourceLocation location) {
        if (location == null) {
            return null;
        }
        ITextureObject texture = Minecraft.getMinecraft().getTextureManager().getTexture(location);
        return texture instanceof ThreadDownloadImageData ? (ThreadDownloadImageData) texture : null;
    }

    @Inject(method = "onSkinAvailable", at = @At("RETURN"))
    private void onSkinAvailable(MinecraftProfileTexture.Type type, ResourceLocation location, CallbackInfo ci) {
        switch (type) {
            case SKIN:
                this.field_110316_a = GetDownloadTexture(location);
                break;
            case CAPE:
                this.field_110315_c = GetDownloadTexture(location);
                break;
        }
    }
}
