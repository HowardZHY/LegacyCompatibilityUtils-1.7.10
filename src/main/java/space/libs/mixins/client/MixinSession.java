package space.libs.mixins.client;

import net.minecraft.util.Session;
import org.spongepowered.asm.mixin.Mixin;
import space.libs.util.cursedmixinextensions.annotations.NewConstructor;
import space.libs.util.cursedmixinextensions.annotations.ShadowConstructor;

@SuppressWarnings("unused")
@Mixin(Session.class)
public class MixinSession {

    @ShadowConstructor
    public void Session(String user, String playerID, String token, String type) {}

    @NewConstructor
    public void Session(String user, String playerID, String token) {
        this.Session(user, playerID, token, "mojang");
    }
}
