package space.libs.mixins.mods.tc4;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import org.spongepowered.asm.mixin.*;
import space.libs.interfaces.IItemStack;
import thaumcraft.api.aspects.AspectList;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@SuppressWarnings("all")
@Pseudo
@Mixin(targets = "thaumcraft.api.ThaumcraftApi", remap = false, priority = 40)
public abstract class MixinThaumcraftApiLow {

    @Shadow
    public static ConcurrentHashMap<List<?>, AspectList> objectTags;

    /**
     * @author HowardZHY
     * @reason Prevent NPE
     */
    @Overwrite
    public static void registerObjectTag(String oreDict, AspectList aspects) {
        if (aspects == null) {
            aspects = new AspectList();
        }
        ArrayList<ItemStack> ores = OreDictionary.getOres(oreDict);
        if (ores != null && ores.size() > 0) {
            for (ItemStack ore : ores) {
                if (!IItemStack.invalid(ore)) {
                    try {
                        objectTags.put(Arrays.asList(ore.getItem(), ore.getMetadata()), aspects);
                    } catch (Exception ignored) {}
                }
            }
        }
    }
}
