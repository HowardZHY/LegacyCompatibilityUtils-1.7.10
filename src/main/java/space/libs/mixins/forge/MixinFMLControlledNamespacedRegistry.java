package space.libs.mixins.forge;

import com.google.common.collect.*;
import cpw.mods.fml.common.registry.FMLControlledNamespacedRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.IBlock;
import net.minecraft.item.IItem;
import net.minecraft.item.Item;
import net.minecraft.util.RegistryNamespaced;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import space.libs.fml.ExistingAliasException;
import space.libs.interfaces.IFMLControlledNamespacedRegistry;

import java.util.Map;

@SuppressWarnings("unused")
@Mixin(FMLControlledNamespacedRegistry.class)
public abstract class MixinFMLControlledNamespacedRegistry extends RegistryNamespaced implements IFMLControlledNamespacedRegistry {

    public BiMap<String, String> persistentAliases = HashBiMap.create();

    public Map<String, String> getPersistentAliases() {
        return ImmutableBiMap.copyOf(persistentAliases);
    }

    @Override
    public void addPersistentAlias(String fromName, String toName) throws ExistingAliasException {
        if (persistentAliases.containsKey(fromName) || persistentAliases.containsKey(toName) || persistentAliases.containsValue(fromName) || persistentAliases.containsValue(toName)) {
            throw new ExistingAliasException(fromName, toName);
        }
        persistentAliases.put(fromName, toName);
    }

    @Inject(method = "addObjectRaw", at = @At("RETURN"))
    public void addObjectRaw(int id, String name, Object thing, CallbackInfo ci) {
        if (id > -1 && id < 32000) {
            if (thing instanceof Block) {
                if (id < 4096) {
                    ((IBlock) thing).SetLegacyID(id);
                }
            } else if (thing instanceof Item) {
                ((IItem) thing).SetLegacyID(id);
            }
        }
    }
}
