package space.libs.mixins;

import net.minecraft.enchantment.EnchantmentDamage;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import org.spongepowered.asm.mixin.*;
import space.libs.util.MappedName;

@SuppressWarnings("unused")
@Mixin(EnchantmentDamage.class)
public abstract class MixinEnchantmentDamage extends MixinEnchantment {

    @Shadow
    public @Final int damageType;

    @Override
    @Shadow
    public abstract float func_152376_a(int level, EnumCreatureAttribute attribute);

    @Override
    @MappedName("calcModifierLiving")
    public float func_77323_a(int level, EntityLivingBase entity) {
        return this.func_152376_a(level, entity.getCreatureAttribute());
    }

}
