package space.libs.mixins.management;

import net.minecraft.server.management.IPBanEntry;
import org.spongepowered.asm.mixin.Mixin;
import space.libs.interfaces.IBanEntry;

@Mixin(IPBanEntry.class)
public abstract class MixinIPBanEntry extends MixinBanEntry implements IBanEntry {}
