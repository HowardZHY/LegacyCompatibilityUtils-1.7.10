package space.libs.core;

import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import org.spongepowered.asm.mixin.MixinEnvironment;
import space.libs.CompatLib;
import space.libs.util.ModDetector;

import java.util.*;

@SuppressWarnings({"unused", "SpellCheckingInspection"})
@LateMixin
public class CompatLibLateMixin implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins.compatlib.mods.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        final boolean client = !(MixinEnvironment.getCurrentEnvironment().getSide().equals(MixinEnvironment.Side.SERVER));
        List<String> mixins = new ArrayList<>();
        if (loadedMods.contains("eternisles")) {
            ModDetector.AOA1 = true;
            CompatLib.LOGGER.info("Found Eternal Isles. Injecting Required Fixes...");
            mixins.add("aoa.MixinArmorEffects");
            mixins.add("aoa.MixinClientProxy");
        } else {
            CompatLib.LOGGER.info("Eternal Isles was not found.");
        }
        if (loadedMods.contains("nevermine")) {
            ModDetector.AOA2 = true;
            CompatLib.LOGGER.info("Found AoA2. Disabling Update Checker...");
            mixins.add("aoa.MixinUpdateChecker");
            if (ModDetector.hasClassBytes("net.nevermine.item.blueprint.GardenciaBlueprint")) {
                mixins.add("aoa.MixinChunkProviderGardencia");
            }
        } else {
            CompatLib.LOGGER.info("AoA2 was not found.");
        }
        if (client) {
            if (loadedMods.contains("DamageIndicatorsMod")) {
                CompatLib.LOGGER.info("Found Damage Indicators. Disabling Update Checker...");
                mixins.add("di.MixinDIClientProxy");
            } else {
                CompatLib.LOGGER.info("Damage Indicators was not found.");
            }
        }
        if (loadedMods.contains("iChunUtil")) {
            CompatLib.LOGGER.info("Found iChunUtil. Disabling Update Checker & Get Patrons...");
            mixins.add("ichun.MixinModVersionChecker");
            mixins.add("ichun.MixinThreadGetPatrons");
            if (CompatLibDebug.DEBUG && loadedMods.contains("MobDismemberment")) {
                mixins.add("mobdis.MixinEntityHelper");
                mixins.add("mobdis.MixinModelGib");
                mixins.add("mobdis.MixinTickHandlerClient");
            }
        } else {
            CompatLib.LOGGER.info("iChunUtil was not found.");
        }
        if (loadedMods.contains("Thaumcraft")) {
            CompatLib.LOGGER.info("Found Thaumcraft. Preventing invalid ItemStack in Aspect");
            mixins.add("tc4.MixinThaumcraftApi");
            mixins.add("tc4.MixinThaumcraftApiLow");
            if (client) {
                mixins.add("tc4.MixinClientTickEventsFML");
            }
        }
        return mixins;
    }

}
