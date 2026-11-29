package kete.fo;
import java.nio.file.*;

/** The Neural Network Matrix icon carries a small portrait in its bottom right corner (one fifth of the icon). */
public class MatrixBadgeTests extends BridgeCrewTests {
 public static void main(String[] args)throws Exception{
  float[] b=PersonalityChipPlugin.badge(100f,200f,80f,80f);
  close(b[2],32f,"the badge is two fifths of the icon");
  ok(b[0]+b[2]<=180f&&b[0]>100f,"it sits against the right edge, inside the icon");
  ok(b[1]>=200f&&b[1]+b[2]<=280f&&b[1]<=204f,"it sits at the bottom, inside the icon");
  float[] big=PersonalityChipPlugin.badge(0f,0f,200f,200f);close(big[2],80f,"the badge scales with the icon");
  float[] wide=PersonalityChipPlugin.badge(0f,0f,100f,60f);close(wide[2],24f,"a non-square box uses its shorter side");
  PersonalityChipPlugin plain=new PersonalityChipPlugin();
  plain.render(0,0,80,80,1f,0f,null);// no portrait, no GL context: must not throw
  String src=new String(Files.readAllBytes(Paths.get("src/kete/fo/PersonalityChipPlugin.java")),"UTF-8");
  ok(src.contains("GL_LINE_LOOP"),"the badge has a thin border");
  System.out.println("PASS: "+checks+" matrix badge checks");
 }
}
