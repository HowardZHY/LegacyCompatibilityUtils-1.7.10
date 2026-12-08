package space.libs.asm.visitors;

import org.objectweb.asm.*;

public class GameDataVisitor extends ClassVisitor implements Opcodes {

    private static final String REGISTRY_UTILS = "space/libs/util/forge/RegistryUtils";

    public GameDataVisitor(ClassVisitor cv) {
        super(Opcodes.ASM5, cv);
    }

    @Override
    public void visitEnd() {
        addMethod(ACC_PUBLIC | ACC_STATIC, "buildItemDataList", "()Ljava/util/Map;", null);
        addMethod(ACC_PUBLIC | ACC_STATIC, "injectWorldIDMap", "(Ljava/util/Map;ZZ)Ljava/util/List;", null);
        addMethod(ACC_PUBLIC | ACC_STATIC, "injectWorldIDMap", "(Ljava/util/Map;Ljava/util/Set;" + "Ljava/util/Map;Ljava/util/Map;ZZ)" + "Ljava/util/List;", null);
        addMethod(ACC_PUBLIC, "registerPersistentAlias", "(Ljava/lang/String;Ljava/lang/String;" + "Lcpw/mods/fml/common/registry/GameRegistry$Type;)V", new String[] {"space/libs/fml/ExistingAliasException"}
        );
        super.visitEnd();
    }

    private void addMethod(int access, String name, String desc, String[] ex) {
        MethodVisitor mv = super.visitMethod(access, name, desc, null, ex);
        mv.visitCode();
        int index = (access & ACC_STATIC) != 0 ? 0 : 1;
        for (Type type : Type.getArgumentTypes(desc)) {
            mv.visitVarInsn(type.getOpcode(ILOAD), index);
            index += type.getSize();
        }
        mv.visitMethodInsn(INVOKESTATIC, REGISTRY_UTILS, name, desc, false);
        mv.visitInsn(Type.getReturnType(desc).getOpcode(IRETURN));
        mv.visitMaxs(0, 0);
        mv.visitEnd();
    }
}
