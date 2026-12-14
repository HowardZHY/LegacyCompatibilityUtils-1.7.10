package space.libs.asm;

import net.minecraft.launchwrapper.IClassTransformer;
import org.objectweb.asm.*;
import space.libs.asm.visitors.*;

@SuppressWarnings("unused")
public class ClassTransformers implements IClassTransformer {

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (name == null || bytes == null) {
            return bytes;
        }
        if ("com.mojang.authlib.GameProfile".equals(name)) {
            return TransformerUtils.transformSafe(bytes, ClassWriter.COMPUTE_MAXS, GameProfileVisitor.class, 0);
        }
        if (name.startsWith("cp")) {
            switch (name) {
                case "cpw.mods.fml.common.FMLModContainer":
                    return TransformerUtils.transformSafe(bytes, ClassWriter.COMPUTE_MAXS, FMLModContainerVisitor.class, 0);
                case "cpw.mods.fml.common.ModContainerFactory":
                    return TransformerUtils.transformSafe(bytes, ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES, ModContainerFactoryVisitor.class, 0);
                case "cpw.mods.fml.common.eventhandler.Event":
                    return TransformerUtils.transformSafe(bytes, ClassWriter.COMPUTE_MAXS, FMLEventClassVisitor.class, 0);
                case "cpw.mods.fml.common.registry.GameData":
                    return TransformerUtils.transformSafe(bytes, ClassWriter.COMPUTE_MAXS, GameDataVisitor.class, 0);
            }
        } else {
            if (name.startsWith("R") && "Reika.DragonAPI.Instantiable.Data.Maps.MultiMap".equals(name)) {
                return TransformerUtils.transformSafe(bytes, ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES, DragonAPIVisitor.class, 0);
            }
        }
        if (ClassNameList.ShouldNotTransform(name)) {
            return bytes;
        } else {
            return TransformerUtils.transformSafe(bytes, 0, EventVisitor.class, 0);
        }
    }

}
