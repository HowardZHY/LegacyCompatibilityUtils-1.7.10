package space.libs.util.compatmixinextensions;

import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.lib.tree.AnnotationNode;
import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.util.Annotations;

/**
 * @author HowardZHY
 * @implNote The Unlicense
 */
public class CompatMixinExtensions {

    public static void postApply(ClassNode targetClass) {
        AnnotationNode remove = Annotations.getVisible(targetClass, RemoveAbstract.class);
        if (remove != null) {
            targetClass.access &= ~Opcodes.ACC_ABSTRACT;
        }
    }
}
