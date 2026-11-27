/* Offline incremental update for the existing Java 8 runtime. This tool is
 * never shipped inside HeroHulls.jar. A normal SDK build compiles the source.
 * Usage (JDK 17+): java --add-exports java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED
 *   tools/UpgradeJarPatch.java INPUT.jar OUTPUT.jar CLASSES_DIRECTORY
 */
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;

public final class UpgradeJarPatch {
    public static void main(String[] args) throws Exception {
        Path input=Paths.get(args[0]), output=Paths.get(args[1]), classes=Paths.get(args[2]);
        if (input.equals(output)) throw new IllegalArgumentException("Use a separate output jar");
        int[] patched={0};
        try (ZipFile source=new ZipFile(input.toFile());
             ZipOutputStream target=new ZipOutputStream(Files.newOutputStream(output))) {
            Enumeration<? extends ZipEntry> entries=source.entries();
            while(entries.hasMoreElements()) {
                ZipEntry entry=entries.nextElement();
                if(entry.getName().equals("legendaryhulls/HeroUpgradeHulls.class"))
                    throw new IllegalStateException("Patch only an unmodified input jar");
                byte[] data=source.getInputStream(entry).readAllBytes();
                if(entry.getName().equals("legendaryhulls/HeroCampaign.class")) {
                    if(new String(data,java.nio.charset.StandardCharsets.ISO_8859_1).contains("HeroUpgradeHulls"))
                        throw new IllegalStateException("Runtime already patched");
                    ClassReader reader=new ClassReader(data);
                    ClassWriter writer=new ClassWriter(reader,ClassWriter.COMPUTE_MAXS);
                    reader.accept(new ClassVisitor(Opcodes.ASM8,writer) {
                        public MethodVisitor visitMethod(int access,String name,String desc,String signature,String[] exceptions) {
                            MethodVisitor delegate=super.visitMethod(access,name,desc,signature,exceptions);
                            if(!name.equals("heroIndex") || !desc.equals("(Ljava/lang/String;)I")) return delegate;
                            patched[0]++;
                            return new MethodVisitor(Opcodes.ASM8,delegate) {
                                public void visitCode() {
                                    super.visitCode();
                                    visitVarInsn(Opcodes.ALOAD,0);
                                    visitMethodInsn(Opcodes.INVOKESTATIC,"legendaryhulls/HeroUpgradeHulls","heroIndex","(Ljava/lang/String;)I",false);
                                    visitInsn(Opcodes.DUP);
                                    Label fallback=new Label();
                                    visitJumpInsn(Opcodes.IFLT,fallback);
                                    visitInsn(Opcodes.IRETURN);
                                    visitLabel(fallback);
                                    visitFrame(Opcodes.F_SAME1,0,null,1,new Object[]{Opcodes.INTEGER});
                                    visitInsn(Opcodes.POP);
                                }
                            };
                        }
                    },0);
                    data=writer.toByteArray();
                }
                ZipEntry copy=new ZipEntry(entry.getName());copy.setTime(entry.getTime());
                target.putNextEntry(copy);target.write(data);target.closeEntry();
            }
            if(patched[0]!=1)throw new IllegalStateException("Expected exactly one heroIndex method");
            ZipEntry registry=new ZipEntry("legendaryhulls/HeroUpgradeHulls.class");registry.setTime(0);
            target.putNextEntry(registry);target.write(Files.readAllBytes(classes.resolve(registry.getName())));target.closeEntry();
        }
        // Byte-for-byte preservation of every unrelated bundled entry.
        try(ZipFile before=new ZipFile(input.toFile());ZipFile after=new ZipFile(output.toFile())) {
            Enumeration<? extends ZipEntry> entries=before.entries();
            while(entries.hasMoreElements()) {
                ZipEntry entry=entries.nextElement();
                if(!entry.getName().equals("legendaryhulls/HeroCampaign.class") &&
                   !Arrays.equals(before.getInputStream(entry).readAllBytes(),after.getInputStream(after.getEntry(entry.getName())).readAllBytes()))
                    throw new IllegalStateException("Unrelated runtime changed: "+entry.getName());
            }
        }
        System.out.println("Updated upgrade aliases only; all unrelated runtime entries preserved.");
    }
}
