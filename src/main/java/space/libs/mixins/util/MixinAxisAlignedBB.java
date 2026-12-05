package space.libs.mixins.util;

import net.minecraft.util.*;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import space.libs.util.MappedName;
import space.libs.util.cursedmixinextensions.annotations.Public;

@SuppressWarnings("unused")
@Mixin(AxisAlignedBB.class)
public class MixinAxisAlignedBB {

    @MappedName("theAABBLocalPool")
    @Public
    private static @Final ThreadLocal<AABBPool> field_72335_g = new AABBLocalPool();

    @MappedName("getAABBPool")
    @Public
    private static AABBPool func_72332_a() {
        return new AABBPool(300, 2000);
    }

}
