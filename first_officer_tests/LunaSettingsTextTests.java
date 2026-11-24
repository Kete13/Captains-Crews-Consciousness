package kete.fo;
import java.nio.file.*;
import java.util.*;

/** LunaLib passes setting names and descriptions to String.format, so a bare '%' crashes the mod settings screen. */
public class LunaSettingsTextTests {
 public static void main(String[] a)throws Exception{
  int checks=0;
  List<String> lines=Files.readAllLines(Paths.get("data/config/LunaSettings.csv"));
  for(int i=1;i<lines.size();i++){
   String line=lines.get(i);if(line.trim().isEmpty())continue;
   if(line.indexOf('%')>=0)throw new AssertionError("line "+(i+1)+" contains a '%', which crashes the LunaLib settings screen: "+line.substring(0,Math.min(70,line.length())));
   checks++;
  }
  String json=new String(Files.readAllBytes(Paths.get("data/config/LunaSettingsConfig.json")),"UTF-8");
  if(json.indexOf('%')>=0)throw new AssertionError("LunaSettingsConfig.json contains a '%'");
  System.out.println("PASS: "+checks+" setting rows have no '%'");
 }
}
