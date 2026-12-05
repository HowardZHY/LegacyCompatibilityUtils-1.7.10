package net.minecraft.util;

import space.libs.util.MappedName;

@SuppressWarnings("unused")
public class AABBLocalPool extends ThreadLocal<AABBPool> {

    @MappedName("createNewDefaultPool")
    public AABBPool func_72341_a() {
        return new AABBPool(300, 2000);
    }

    @Override
    public AABBPool initialValue() {
        return new AABBPool(300, 2000);
    }
}
