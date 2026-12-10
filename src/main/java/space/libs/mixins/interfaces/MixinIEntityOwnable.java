package space.libs.mixins.interfaces;

import com.mojang.authlib.GameProfile;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.IEntityOwnableName;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import space.libs.util.PlayerUtils;

@SuppressWarnings("unused")
@Mixin(IEntityOwnable.class)
public interface MixinIEntityOwnable extends IEntityOwnableName {

    /**
     * @implNote Situations <br>
     * 1. Legacy Mod extends EntityTameable <br>
     * 2. Legacy Mod doesn't extends EntityTameable but implements IEntityOwnable <br>
     * 3. Modern Mod extends EntityTameable <br>
     * 4. Modern Mod doesn't extends EntityTameable but implements IEntityOwnable
     */
    @Override
    default String func_70905_p() {
        return IEntityOwnableName.getOwnerName(this, this.compatlib$getWorld());
    }

    /**
     * @author HowardZHY
     * @reason No longer abstract
     */
    @SuppressWarnings("OverwriteModifiers")
    @Override
    @Overwrite
    default String func_152113_b() {
        String name = this.func_70905_p();
        if (name == null || name.isEmpty()) {
            return "";
        }
        World world = this.compatlib$getWorld();
        if (world != null) {
            EntityPlayer player = world.getPlayerEntityByName(name);
            if (player != null) {
                return player.getUniqueID().toString();
            }
        }
        GameProfile profile = PlayerUtils.GetOrCreateGameProfile(name);
        return profile.getId().toString();
    }

    default World compatlib$getWorld() {
        return IEntityOwnableName.getWorld(this);
    }
}
