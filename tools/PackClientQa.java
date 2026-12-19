import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import jdk.internal.org.objectweb.asm.*;

// Disposable ModDev client only. Fighting Arts 0.1.0 ships without its development commands.
public final class PackClientQa implements ClassFileTransformer {
    public static void premain(String args, Instrumentation inst) {
        inst.addTransformer(new PackClientQa());
    }

    @Override
    public byte[] transform(ClassLoader loader, String name, Class<?> type, ProtectionDomain domain, byte[] bytes) {
        if (!"fightingarts/FightingArts".equals(name)) return null;
        var reader = new ClassReader(bytes);
        var writer = new ClassWriter(reader, 0);
        reader.accept(new ClassVisitor(Opcodes.ASM8, writer) {
            @Override
            public MethodVisitor visitMethod(int flags, String method, String desc, String sig, String[] exceptions) {
                var delegate = super.visitMethod(flags, method, desc, sig, exceptions);
                if (!method.equals("<init>")) return delegate;
                return new MethodVisitor(Opcodes.ASM8, delegate) {
                    @Override
                    public void visitFieldInsn(int op, String owner, String field, String desc) {
                        if (op == Opcodes.GETSTATIC && owner.equals("net/neoforged/fml/loading/FMLEnvironment")
                                && field.equals("production") && desc.equals("Z")) {
                            System.out.println("SMP QA Fighting Arts constructor using production branch");
                            super.visitInsn(Opcodes.ICONST_1);
                        } else super.visitFieldInsn(op, owner, field, desc);
                    }
                };
            }
        }, 0);
        return writer.toByteArray();
    }
}
