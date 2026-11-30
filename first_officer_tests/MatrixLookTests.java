package kete.fo;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.*;
import org.json.JSONObject;

/** Issue #158: the portrait inside the Neural Network Matrix: window maths, baking, and the colour-by-core-type rules. */
public class MatrixLookTests extends BridgeCrewTests {
 static int sampled;static JSONObject written;static int writes;static String icon;static Color sample;static long now;
 static void seams(){
  MatrixTint.reset();sampled=0;written=null;writes=0;icon="graphics/icons/cargo/modded_core.png";sample=new Color(60,160,150);now=0;
  MatrixTint.settingColor=f->null;MatrixTint.settingFlag=f->null;
  MatrixTint.iconOf=c->icon;MatrixTint.sampler=i->{sampled++;return sample;};
  MatrixTint.storeReader=()->written;MatrixTint.storeWriter=o->{try{written=new JSONObject(o.toString());}catch(Exception e){throw new RuntimeException(e);}writes++;};
  MatrixTint.clock=()->now;
 }
 public static void main(String[] args)throws Exception{
  // --- window maths
  float[] c=MatrixPortrait.corners(100f,200f,80f,80f);
  ok(c[1]>c[7]&&c[3]>c[5],"the top corners are above the bottom corners (y up)");
  ok(c[0]<c[2]&&c[6]<c[4],"left corners are left of right corners");
  ok(c[0]>100f&&c[2]<180f&&c[4]<180f&&c[6]>100f,"the window sits inside the icon");
  ok(c[1]!=c[3]&&c[0]!=c[6],"the window is skewed with the gem, not an upright rectangle");
  float[] big=MatrixPortrait.corners(0f,0f,160f,160f);close(big[2]/c[2]*0+big[2]/160f,(c[2]-100f)/80f,"the window scales with the icon");
  // --- edge fade
  close(MatrixPortrait.fade(0f,0.5f),0f,"nothing at the left edge");close(MatrixPortrait.fade(0.5f,0f),0f,"nothing at the top edge");
  close(MatrixPortrait.fade(0.5f,0.2f),1f,"full strength in the upper middle");
  ok(MatrixPortrait.fade(0.5f,0.9f)<0.2f&&MatrixPortrait.fade(0.5f,0.7f)>MatrixPortrait.fade(0.5f,0.9f),"the bottom dissolves gradually, with no hard cut");
  // --- the icon box: the icon is drawn at its own size, centred in the slot
  float[] bx=MatrixPortrait.iconBox(100f,200f,100f,100f,new float[]{96f,96f});close(bx[0],102f,"centred across");close(bx[1],202f,"centred up");close(bx[2],96f,"the icon's own width");
  float[] fallback=MatrixPortrait.iconBox(100f,200f,100f,80f,null);ok(fallback[2]==100f&&fallback[3]==80f&&fallback[0]==100f,"an unknown icon size falls back to the slot");
  // --- softening
  int bn=32;float[] edge=new float[bn*bn];for(int j=0;j<bn;j++)for(int i=0;i<bn;i++)edge[j*bn+i]=i<bn/2?0f:1f;
  float[] soft=MatrixPortrait.blur(edge,bn,bn,2.5f);float[] flat=new float[bn*bn];Arrays.fill(flat,0.5f);float[] flatSoft=MatrixPortrait.blur(flat,bn,bn,2.5f);
  ok(soft[10*bn+bn/2-1]>0f&&soft[10*bn+bn/2]<1f&&soft[10*bn+bn/2-1]<soft[10*bn+bn/2],"a hard edge is softened but keeps its direction");
  close(flatSoft[7*bn+9],0.5f,"a flat area is unchanged");ok(MatrixPortrait.blur(edge,bn,bn,0f)==edge,"no blur leaves the channel as it was");
  // --- baking
  int n=32;int[] blue=new int[n*n],clear=new int[n*n];Arrays.fill(blue,0xFF0000FF);
  byte[] b=MatrixPortrait.bake(blue,n,n,new float[]{1f,1f,1f,1.35f});
  int mid=((n*5/16)*n+n/2)*4;
  ok((b[mid+2]&255)>(b[mid]&255)&&(b[mid]&255)>0,"most of the portrait's own colour is removed but a little stays");
  byte[] red=MatrixPortrait.bake(blue,n,n,new float[]{1f,0f,0f,1.35f});
  ok((red[mid]&255)>0&&(red[mid+1]&255)==0&&(red[mid+2]&255)==0,"the tint decides the colour");
  ok((b[3]&255)==255,"alpha is opaque (the screen blend uses premultiplied colour)");
  byte[] none=MatrixPortrait.bake(clear,n,n,new float[]{1f,1f,1f,1.35f});boolean allZero=true;for(int i=0;i<none.length;i+=4)if(none[i]!=0||none[i+1]!=0||none[i+2]!=0)allZero=false;
  ok(allZero,"a transparent portrait adds nothing");
  ok((b[0]&255)==0&&(b[mid]&255)>0,"the corner is faded out, the middle is not");
  // --- the colour rules
  Color dull=MatrixTint.adjust(new Color(180,140,100));float[] hb=Color.RGBtoHSB(dull.getRed(),dull.getGreen(),dull.getBlue(),null),h0=Color.RGBtoHSB(180,140,100,null);
  ok(hb[1]>=0.55f-0.01f&&hb[2]>=0.75f-0.01f&&Math.abs(hb[0]-h0[0])<0.02f,"a dull colour is raised to the floors and keeps its hue");
  ok(MatrixTint.adjust(new Color(128,128,128))==null&&MatrixTint.adjust(new Color(240,240,245))==null&&MatrixTint.adjust(null)==null,"grey colours have no hue and give nothing");
  float[] m=MatrixTint.multipliers(new Color(255,64,54));close(Math.max(m[0],Math.max(m[1],m[2])),1f,"the largest multiplier is 1");
  float[] gamma=MatrixTint.tint(Color.decode("#FF4036")),beta=MatrixTint.tint(Color.decode("#80C7FF")),alpha=MatrixTint.tint(Color.decode("#FFE03B"));
  close(gamma[3],1.35f,"Gamma gain");close(alpha[3],1.35f,"Alpha gain");ok(Math.abs(beta[3]-1.6f)<0.02f,"Beta, being paler, gets the 1.6 gain it was approved with");
  close(MatrixTint.white()[3],1.8f,"white is capped at the highest gain");close(MatrixTint.white()[0],1f,"white tints nothing");
  seams();
  float[] g=MatrixTint.forCore("gamma_core");ok(Math.abs(g[1]-0.25f)<0.01f&&g[0]==1f,"the base game cores use their handwritten colours");
  ok(sampled==0&&writes==0,"base game cores are never sampled or stored");
  MatrixTint.settingColor=f->"kete_matrix_tintGamma".equals(f)?Color.decode("#00FF00"):null;
  ok(MatrixTint.forCore("gamma_core")[0]==g[0],"a change in the options is not seen until the cache expires");now=5000;
  float[] g2=MatrixTint.forCore("gamma_core");ok(g2[0]==0f&&g2[1]==1f,"after that, the colour chosen in the options is used");
  seams();
  float[] t1=MatrixTint.forCore("rat_chronos_core");ok(sampled==1&&writes==1,"a modded core is sampled once and the result stored");
  ok(written.optJSONObject("rat_chronos_core").optString("color","").startsWith("#")&&!written.getJSONObject("rat_chronos_core").optBoolean("locked",true),"the stored entry holds the colour, the icon and an unlocked flag");
  ok(t1[1]>t1[0]&&t1[3]>=1.35f,"the sampled teal becomes a vivid teal tint");
  MatrixTint.cache.clear();MatrixTint.cachedAt.clear();MatrixTint.forCore("rat_chronos_core");ok(sampled==1&&writes==1,"the second look-up uses the stored colour");
  MatrixTint.store=null;MatrixTint.cache.clear();MatrixTint.cachedAt.clear();MatrixTint.storeReader=()->written;MatrixTint.forCore("rat_chronos_core");ok(sampled==1,"a later session reads the shared file instead of sampling again");
  icon="graphics/icons/cargo/changed.png";MatrixTint.cache.clear();MatrixTint.cachedAt.clear();MatrixTint.forCore("rat_chronos_core");ok(sampled==2,"an unlocked entry is redone when the core's icon changes");
  JSONObject locked=new JSONObject(written.toString());locked.getJSONObject("rat_chronos_core").put("locked",true).put("color","#123456");
  seams();written=locked;icon="graphics/icons/cargo/other.png";float[] lk=MatrixTint.forCore("rat_chronos_core");
  ok(sampled==0&&writes==0&&Math.abs(lk[2]-1f)<0.001f,"a locked entry is used as written and never overwritten");
  seams();sample=new Color(128,128,128);float[] gr=MatrixTint.forCore("mod_grey_core");ok(gr[0]==1f&&gr[1]==1f&&gr[2]==1f,"a grey core gets a white tint");
  ok("#FFFFFF".equals(written.getJSONObject("mod_grey_core").optString("color")),"and the white is stored so it is not sampled again");
  seams();MatrixTint.settingFlag=f->MatrixTint.AUTO.equals(f)?Boolean.FALSE:null;float[] off=MatrixTint.forCore("rat_chronos_core");ok(off[0]==1f&&off[1]==1f&&sampled==0&&writes==0,"with automatic colours off a modded core is white and nothing is sampled");
  seams();icon=null;float[] unknown=MatrixTint.forCore("mystery_core");ok(unknown[0]==1f&&writes==0,"a core with no commodity icon gets white and stores nothing");
  ok(MatrixTint.white()[0]==MatrixTint.forCore(null)[0]&&MatrixTint.forCore("")[3]==MatrixTint.white()[3],"no core id gives white");
  // --- wiring and assets
  String src=new String(Files.readAllBytes(Paths.get("src/kete/fo/PersonalityChipPlugin.java")),"UTF-8");
  ok(src.contains("MatrixPortrait.draw")&&src.contains("kete_matrix_front")&&src.contains("catch(Throwable"),"the item draws the portrait, then the front overlay, and cannot throw");
  ok(!src.contains("GL_LINE_LOOP")&&!src.contains("badge("),"the old corner badge is gone");
  String settings=new String(Files.readAllBytes(Paths.get("data/config/settings.json")),"UTF-8");
  ok(settings.contains("\"kete_matrix_front\": \"graphics/notablecrews/icons/neural_network_matrix_front.png\""),"the front overlay is registered");
  String csv=new String(Files.readAllBytes(Paths.get("data/config/LunaSettings.csv")),"UTF-8");
  for(String id:new String[]{"kete_matrix_tintGamma,Gamma core colour,Color,#FF4036","kete_matrix_tintBeta,Beta core colour,Color,#80C7FF","kete_matrix_tintAlpha,Alpha core colour,Color,#FFE03B","kete_matrix_autoTint,"})ok(csv.contains(id),"option present: "+id);
  for(String f:new String[]{"neural_network_matrix.png","neural_network_matrix_front.png"}){
   BufferedImage im=javax.imageio.ImageIO.read(Paths.get("graphics/notablecrews/icons/"+f).toFile());ok(im.getWidth()==96&&im.getHeight()==96&&im.getColorModel().hasAlpha(),f+" is a 96 pixel image with transparency, small enough for a cargo slot");}
  BufferedImage opal=javax.imageio.ImageIO.read(Paths.get("graphics/notablecrews/icons/neural_network_matrix.png").toFile()),front=javax.imageio.ImageIO.read(Paths.get("graphics/notablecrews/icons/neural_network_matrix_front.png").toFile());
  ok((opal.getRGB(1,1)>>>24)==0&&(front.getRGB(48,26)>>>24)<40,"the opal has a transparent background, and the front overlay is clear over the window");
  System.out.println("PASS: "+checks+" matrix look checks");
 }
}
