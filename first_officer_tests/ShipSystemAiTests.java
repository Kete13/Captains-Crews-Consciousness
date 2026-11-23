package kete.fo;

import java.io.File;

/** A stat-mod system must not claim a built-in system AI: the game casts the system to that AI's own class and crashes when a ship deploys. */
public class ShipSystemAiTests extends BridgeCrewTests {
 public static void main(String[] a)throws Exception{
  File[] files=new File("data/shipsystems").listFiles();int checked=0;
  for(File f:files){
   if(!f.getName().endsWith(".system"))continue;String text=AiVarietyTests.read("data/shipsystems/"+f.getName());
   if(!text.contains("\"STAT_MOD\""))continue;
   boolean custom=text.contains("\"aiType\": \"CUSTOM\"")&&text.contains("\"aiScript\"");
   boolean fortress=text.contains("FORTRESS_SHIELD");
   ok(!fortress,f.getName()+" does not use the fortress shield AI");checked++;
   if(f.getName().equals("lh_hold_the_line.system"))ok(custom,"Hold the Line uses the mod's own system AI");
  }
  ok(checked>5,"the system files were found");
  String ai=AiVarietyTests.read("src/legendaryhulls/SixSystemAI.java");
  ok(ai.contains("lh_iron_testament"),"the Iron Testament has an activation rule in the mod's system AI");
  System.out.println("PASS: "+checks+" ship system AI checks");
 }
}
