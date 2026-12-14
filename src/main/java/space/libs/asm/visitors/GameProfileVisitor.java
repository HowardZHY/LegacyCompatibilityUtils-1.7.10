package space.libs.asm.visitors;

import org.objectweb.asm.*;

public class GameProfileVisitor extends ClassVisitor implements Opcodes {

    public GameProfileVisitor(ClassVisitor classVisitor) {
        super(ASM5, classVisitor);
    }

    private static final String STRING_CTOR = "(Ljava/lang/String;Ljava/lang/String;)V";

    private boolean hasStringConstructor;

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        if ("<init>".equals(name) && STRING_CTOR.equals(descriptor)) {
            hasStringConstructor = true;
        }
        return super.visitMethod(access, name, descriptor, signature, exceptions);
    }

    @Override
    public void visitEnd() {
        if (!hasStringConstructor) {
            MethodVisitor mv = super.visitMethod(ACC_PUBLIC, "<init>", STRING_CTOR, null, null);
            if (mv != null) {
                mv.visitCode();
                mv.visitVarInsn(ALOAD, 0);
                mv.visitVarInsn(ALOAD, 1);
                mv.visitVarInsn(ALOAD, 2);
                mv.visitMethodInsn(INVOKESTATIC, "space/libs/util/PlayerUtils", "GamProfileUUID", "(Ljava/lang/String;Ljava/lang/String;)Ljava/util/UUID;", false);
                mv.visitVarInsn(ALOAD, 2);
                mv.visitMethodInsn(INVOKESPECIAL, "com/mojang/authlib/GameProfile", "<init>", "(Ljava/util/UUID;Ljava/lang/String;)V", false);
                mv.visitInsn(RETURN);
                mv.visitMaxs(3, 3);
                mv.visitEnd();
            }
        }
        super.visitEnd();
    }
}
