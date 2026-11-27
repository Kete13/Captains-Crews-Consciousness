package legendaryhulls;

import java.util.*;
import java.lang.reflect.*;
import com.fs.starfarer.api.*;
import org.json.*;
import org.magiclib.paintjobs.MagicPaintjobManager;
import org.magiclib.paintjobs.MagicPaintjobSpec;

/** Run separately with the actual MagicLib.jar, never its test fixture. */
public class MagicLibUnlockContractTests {
 public static void main(String[] args)throws Exception {
  String[] common={"{\"unlockedPaintjobs\":[]}"};int[] writes={0};
  Global.setSettings((SettingsAPI)Proxy.newProxyInstance(SettingsAPI.class.getClassLoader(),new Class[]{SettingsAPI.class},(p,m,a)->{
   if(m.getName().equals("getHullSpec")||m.getName().equals("getSprite"))return Proxy.newProxyInstance(m.getReturnType().getClassLoader(),new Class[]{m.getReturnType()},(q,method,values)->null);
   if(m.getName().equals("loadJSONFromCommon"))return new JSONObject(common[0]);
   if(m.getName().equals("readTextFileFromCommon"))return common[0];
   if(m.getName().equals("writeTextFileToCommon")){common[0]=(String)a[1];writes[0]++;return null;}
   if(m.getReturnType()==boolean.class)return false;
   if(m.getReturnType()==int.class)return 0;
   if(m.getReturnType()==float.class)return 0f;
   return null;
  }));
  String id="ccc_upgrade_contract_test";
  MagicPaintjobSpec spec=new MagicPaintjobSpec("kete_first_officer","CCC",id,"eagle",Arrays.asList("eagle"),"Test upgrade","Receive upgraded ship","Test",false,"test.png",Collections.<String>emptyList(),null,null,"");
  MagicPaintjobManager.addPaintJob(spec);
  Class<?> bridge=Class.forName("legendaryhulls.HeroLiveries$MagicLibBridge");
  Method unlock=bridge.getDeclaredMethod("unlock",String.class);unlock.setAccessible(true);
  if(!(Boolean)unlock.invoke(null,id)||!MagicPaintjobManager.getUnlockedPaintjobIds().contains(id))throw new AssertionError("Real MagicLib did not receive the unlock");
  int saved=writes[0];if(!(Boolean)unlock.invoke(null,id)||writes[0]!=saved)throw new AssertionError("Repeated real unlock should be idempotent");
  System.out.println("PASS: actual MagicLib.jar accepts and persists the production unlock adapter; repeated call is idempotent.");
 }
}
