package space.libs.mixins.entity;

import net.minecraft.entity.IEntityOwnableName;
import net.minecraft.entity.passive.EntityTameable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import space.libs.util.MappedName;

@SuppressWarnings("unused")
@Mixin(EntityTameable.class)
public abstract class MixinEntityTameable extends MixinEntityAnimal implements IEntityOwnableName {

    @Shadow
    public abstract String func_152113_b();

    @Shadow
    public abstract void func_152115_b(String uuid);

    @MappedName("getOwnerName")
    @Override
    public String func_70905_p() {
        return IEntityOwnableName.getOwnerName(this, this.compatlib$getWorld());
    }

    @MappedName("setOwner")
    public void func_70910_a(String name) {
        IEntityOwnableName.setOwner(this, this.compatlib$getWorld(), name);
    }

}
