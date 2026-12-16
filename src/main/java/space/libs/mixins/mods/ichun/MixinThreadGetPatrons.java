package space.libs.mixins.mods.ichun;

import org.spongepowered.asm.mixin.*;

@SuppressWarnings("all")
@Pseudo
@Mixin(targets = "ichun.client.thread.ThreadGetPatrons", remap = false)
public class MixinThreadGetPatrons {

    /**
     * @author HowardZHY
     * @reason Optimize
     */
    @Overwrite
    public void run() {}
}
