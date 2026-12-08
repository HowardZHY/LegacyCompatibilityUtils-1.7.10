package space.libs.mixins.server;

import net.minecraft.server.management.UserList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import space.libs.interfaces.IUserList;

import java.io.File;

@Mixin(UserList.class)
public class MixinUserListServer implements IUserList {

    @Override
    @Shadow
    public File getSaveFile() {
        throw new AbstractMethodError();
    }

    @Override
    @Shadow
    public boolean hasEntries() {
        throw new AbstractMethodError();
    }

    @Override
    @Shadow
    public void readSavedFile() {}

}
