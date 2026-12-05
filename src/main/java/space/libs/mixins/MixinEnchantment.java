package space.libs.mixins;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import space.libs.util.MappedName;

@Mixin(Enchantment.class)
public abstract class MixinEnchantment {

    @Shadow
    public abstract float func_152376_a(int i, EnumCreatureAttribute enumCreatureAttribute);

    @MappedName("calcModifierLiving")
    public float func_77323_a(int level, EntityLivingBase entity) {
        return this.func_152376_a(level, entity.getCreatureAttribute());
    }
}
