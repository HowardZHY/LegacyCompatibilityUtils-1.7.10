package space.libs.mixins.management;

import net.minecraft.server.management.BanList;
import net.minecraft.server.management.UserListBans;
import org.spongepowered.asm.mixin.Mixin;
import space.libs.util.cursedmixinextensions.annotations.ChangeSuperClass;

@ChangeSuperClass(BanList.class)
@Mixin(UserListBans.class)
public abstract class MixinUserListBans {}
