/* Verify the actual bundled lookup bytecode without game API fixtures.
 * Extract only the pure lookup method and string-array initializer, unchanged,
 * into an isolated class. No game methods or game API classes are loaded.
 */
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;

public class CheckUpgradeRuntime {
    static class Isolated extends ClassLoader {
        Isolated(){super(null);}
        Class<?> define(byte[] code){return defineClass(null,code,0,code.length);}
    }
    public static void main(String[] args) throws Exception {
        try(ZipFile jar=new ZipFile(args[0])) {
            ClassReader reader=new ClassReader(jar.getInputStream(jar.getEntry("legendaryhulls/HeroCampaign.class")));
            ClassWriter writer=new ClassWriter(0);
            reader.accept(new ClassVisitor(Opcodes.ASM8,writer) {
                public void visit(int version,int access,String name,String signature,String parent,String[] interfaces) {
                    super.visit(version,access,name,signature,parent,new String[0]);
                }
                public FieldVisitor visitField(int access,String name,String desc,String signature,Object value) {
                    return (access&Opcodes.ACC_STATIC)!=0 ? super.visitField(access,name,desc,signature,value) : null;
                }
                public MethodVisitor visitMethod(int access,String name,String desc,String signature,String[] exceptions) {
                    return name.equals("heroIndex")||name.equals("<clinit>") ? super.visitMethod(access,name,desc,signature,exceptions) : null;
                }
            },0);
            Isolated loader=new Isolated();
            Class<?> registry=loader.define(jar.getInputStream(jar.getEntry("legendaryhulls/HeroUpgradeHulls.class")).readAllBytes());
            Class<?> campaign=loader.define(writer.toByteArray());
            Method lookup=campaign.getMethod("heroIndex",String.class);
            Field ids=registry.getDeclaredField("HULLS"),indexes=registry.getDeclaredField("CAPTAINS");
            ids.setAccessible(true);indexes.setAccessible(true);
            String[] hulls=(String[])ids.get(null);int[] captains=(int[])indexes.get(null);
            if(hulls.length!=36||captains.length!=36)throw new AssertionError("Upgrade count");
            for(int i=0;i<hulls.length;i++) {
                if(!lookup.invoke(null,hulls[i]).equals(captains[i]))throw new AssertionError(hulls[i]);
                if(!lookup.invoke(null,hulls[i]+"_default_D").equals(captains[i]))throw new AssertionError("D hull: "+hulls[i]);
            }
            String[] originals=(String[])campaign.getField("HERO").get(null);
            if(originals.length!=47)throw new AssertionError("Encounter roster changed");
            for(int i=0;i<originals.length;i++) {
                if(!lookup.invoke(null,originals[i]).equals(i))throw new AssertionError(originals[i]);
                if(!lookup.invoke(null,originals[i]+"_default_D").equals(i))throw new AssertionError(originals[i]);
            }
            for(String ordinary:new String[]{null,"", "fury","lh_bloodhound_iv","lh_dead_drop_ii_unknown"})
                if(!lookup.invoke(null,ordinary).equals(-1))throw new AssertionError("False hero match");
            System.out.println("PASS: actual runtime lookup bytecode verifies; 36 upgrades + 47 originals, including damaged hulls, null and unknown IDs.");
        }
    }
}
