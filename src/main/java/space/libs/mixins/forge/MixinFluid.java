package space.libs.mixins.forge;

import com.google.common.collect.Maps;
import net.minecraftforge.fluids.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import space.libs.util.cursedmixinextensions.annotations.Public;

import java.util.Locale;
import java.util.Map;

@Mixin(Fluid.class)
public class MixinFluid {

    @Public
    private static Map<String, String> legacyNames = Maps.newHashMap();

    @Public
    private static String convertLegacyName(String fluidName) {
        return fluidName != null && legacyNames.containsKey(fluidName) ? legacyNames.get(fluidName) : fluidName;
    }

    /**
     * Register a legacy liquid name with the Fluids system
     * @param legacyName The legacy name to recognize
     * @param canonicalName The canonical fluid name it will become
     */
    @Public
    private static void registerLegacyName(String legacyName, String canonicalName) {
        legacyNames.put(legacyName.toLowerCase(Locale.ENGLISH), canonicalName);
    }
}
