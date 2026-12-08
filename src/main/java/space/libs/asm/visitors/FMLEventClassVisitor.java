package space.libs.asm.visitors;

import org.objectweb.asm.*;

public class FMLEventClassVisitor extends ClassVisitor implements Opcodes {

    private static final String OWNER = "cpw/mods/fml/common/eventhandler/Event";

    private static final String FORGE_UTILS = "space/libs/util/forge/ForgeUtils";

    private static final String MAP_DESC = "Ljava/util/Map;";

    private static final String MAP_SIGNATURE = "Ljava/util/Map<Ljava/lang/Class<*>;" + "Ljava/util/Map<Ljava/lang/Class<*>;Ljava/lang/Boolean;>;>;";

    private boolean hasClinit;

    public FMLEventClassVisitor(ClassVisitor cv) {
        super(ASM5, cv);
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
        MethodVisitor mv = super.visitMethod(access, name, desc, signature, exceptions);
        if ("<clinit>".equals(name)) {
            hasClinit = true;
            return new MethodVisitor(ASM5, mv) {
                @Override
                public void visitCode() {
                    super.visitCode();
                    initAnnotationMap(mv);
                }
                @Override
                public void visitMaxs(int maxStack, int maxLocals) {
                    super.visitMaxs(
                        Math.max(maxStack, 2), maxLocals
                    );
                }
            };
        }
        if ("<init>".equals(name)) {
            return new MethodVisitor(ASM5, mv) {
                // Original: hasAnnotation(Cancelable.class); hasAnnotation(Event.HasResult.class);
                @Override
                public void visitInsn(int opcode) {
                    if (opcode == RETURN) {
                        mv.visitVarInsn(ALOAD, 0);
                        mv.visitVarInsn(ALOAD, 0);
                        mv.visitMethodInsn(INVOKEVIRTUAL, OWNER, "isCancelable", "()Z", false);
                        mv.visitFieldInsn(PUTFIELD, OWNER, "isCancelable", "Z");
                        mv.visitVarInsn(ALOAD, 0);
                        mv.visitVarInsn(ALOAD, 0);
                        mv.visitMethodInsn(INVOKEVIRTUAL, OWNER, "hasResult", "()Z", false);
                        mv.visitFieldInsn(PUTFIELD, OWNER, "hasResult", "Z");
                    }
                    super.visitInsn(opcode);
                }
                @Override
                public void visitMaxs(int maxStack, int maxLocals) {
                    super.visitMaxs(
                        Math.max(maxStack, 2), maxLocals
                    );
                }
            };
        }
        return mv;
    }

    @Override
    public void visitEnd() {
        super.visitField(ACC_PUBLIC, "isCancelable", "Z", null, null).visitEnd();
        super.visitField(ACC_PUBLIC, "hasResult", "Z", null, null).visitEnd();
        super.visitField(ACC_PUBLIC | ACC_STATIC, "annotationMap", MAP_DESC, MAP_SIGNATURE, null).visitEnd();
        if (!hasClinit) {
            MethodVisitor mv = super.visitMethod(ACC_STATIC, "<clinit>", "()V", null, null);
            mv.visitCode();
            initAnnotationMap(mv);
            mv.visitInsn(RETURN);
            mv.visitMaxs(2, 0);
            mv.visitEnd();
        }
        MethodVisitor mv = super.visitMethod(ACC_PUBLIC, "hasAnnotation", "(Ljava/lang/Class;)Z", "(Ljava/lang/Class<+Ljava/lang/annotation/Annotation;>;)Z", null);
        mv.visitCode();
        mv.visitVarInsn(ALOAD, 0);
        mv.visitVarInsn(ALOAD, 1);
        mv.visitFieldInsn(GETSTATIC, OWNER, "annotationMap", MAP_DESC);
        mv.visitMethodInsn(
            INVOKESTATIC,
            FORGE_UTILS,
            "hasAnnotation",
            "(L" + OWNER + ";Ljava/lang/Class;Ljava/util/Map;)Z",
            false
        );
        mv.visitInsn(IRETURN);
        mv.visitMaxs(3, 2);
        mv.visitEnd();
        super.visitEnd();
    }

    private static void initAnnotationMap(MethodVisitor mv) {
        mv.visitTypeInsn(NEW, "java/util/concurrent/ConcurrentHashMap");
        mv.visitInsn(DUP);
        mv.visitMethodInsn(INVOKESPECIAL, "java/util/concurrent/ConcurrentHashMap", "<init>", "()V", false);
        mv.visitFieldInsn(PUTSTATIC, OWNER, "annotationMap", MAP_DESC);
    }
}
