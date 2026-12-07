package space.libs.mixins.management;

import net.minecraft.server.management.UserListBansEntry;
import org.spongepowered.asm.mixin.Mixin;
import space.libs.interfaces.IBanEntry;

@Mixin(UserListBansEntry.class)
public abstract class MixinUserListBansEntry extends MixinBanEntry implements IBanEntry {}
