package kete.fo;

import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** The mod settings menu: every Fleet Command accessor has a menu row, its built-in default matches the row, and the menu is organised into tabs with headers. */
public class FleetSettingsTests {
 static int checks=0;
 static void ok(boolean c,String m){if(!c)throw new AssertionError(m);checks++;}
 static List<String[]> rows()throws Exception{
  List<String[]> out=new ArrayList<String[]>();
  for(String line:Files.readAllLines(Paths.get("data/config/LunaSettings.csv"))){
   if(line.trim().isEmpty())continue;
   List<String> f=new ArrayList<String>();StringBuilder sb=new StringBuilder();boolean q=false;
   for(int i=0;i<line.length();i++){char c=line.charAt(i);if(c=='"'){if(q&&i+1<line.length()&&line.charAt(i+1)=='"'){sb.append('"');i++;}else q=!q;}else if(c==','&&!q){f.add(sb.toString());sb.setLength(0);}else sb.append(c);}
   f.add(sb.toString());out.add(f.toArray(new String[0]));
  }
  return out;
 }
 public static void main(String[] a)throws Exception{
  List<String[]> rows=rows();rows.remove(0);
  Map<String,String[]> byId=new LinkedHashMap<String,String[]>();
  for(String[] r:rows){ok(r.length==9,"a row has nine columns: "+r[0]);ok(byId.put(r[0],r)==null,"unique setting id "+r[0]);}
  Set<String> names=new HashSet<String>();for(String[] r:rows)ok(names.add(r[1]),"unique setting name (a header may not share its name with a setting): "+r[1]);
  // organisation: every tab opens with a header, and every tab is one of the planned ones
  List<String> tabs=new ArrayList<String>();String last=null;boolean first=true;
  for(String[] r:rows){if(!r[8].equals(last)){ok(!tabs.contains(r[8]),"tab "+r[8]+" is in one block, not split");tabs.add(r[8]);last=r[8];ok("Header".equals(r[2]),"tab "+r[8]+" opens with a header");}}
  ok(tabs.equals(Arrays.asList("Hero missions","Recruitment","Command Crew","AI cores","Fleet Command","Explorers","Traders","Privateers","Fleet ships","Debug")),"the tabs run from the captains to the fleets, with debug last: "+tabs);
  for(String[] r:rows)if(!"Header".equals(r[2]))ok(!r[5].trim().isEmpty(),"every setting has a description: "+r[0]);
  // every accessor has a row, and its default is the row's default
  String src=new String(Files.readAllBytes(Paths.get("src/kete/fo/FleetSettings.java")),"UTF-8");
  Matcher m=Pattern.compile("public static (int|float) (\\w+)\\(\\)\\{return (\\w+)\\(\"([^\"]+)\"").matcher(src);
  int n=0;
  while(m.find()){
   n++;String name=m.group(2),helper=m.group(3),key=m.group(4);String[] r=byId.get(key);ok(r!=null,"setting row for "+key);
   java.lang.reflect.Method me=FleetSettings.class.getMethod(name);Object v=me.invoke(null);
   double got=((Number)v).doubleValue(),want=Double.parseDouble(r[3]);if(helper.equals("p")||helper.equals("cut"))want/=100.0;
   ok(Math.abs(got-want)<1e-4,key+": the built-in default "+got+" matches the menu default "+want);
   if(!helper.equals("cut")){double mn=Double.parseDouble(r[6]),mx=Double.parseDouble(r[7]);ok(mn<=Double.parseDouble(r[3])&&Double.parseDouble(r[3])<=mx,key+": the default lies inside its range");}
   else ok(Arrays.asList(r[4].split(",")).contains(r[3]),key+": the default is one of the choices");
   ok(src.contains("\""+key+"\""),key);
  }
  ok(n>=45,"the accessors cover the menu: "+n);
  // the settings keep their ids, so saved values still apply
  for(String id:new String[]{"lh_barsPerMission","kete_heroLimit","kete_officersPerShip","kete_fc_enabled","kete_fc_horizonMargin","kete_fc_salvageThreshold","kete_fc_saleDockCommissionPct","kete_ai_eligibleDays","kete_rec_battleChance","kete_aipc_mode"})ok(byId.containsKey(id),"existing setting kept: "+id);
  ok("Debug".equals(byId.get("lh_debugMode")[8])&&"Debug".equals(byId.get("kete_aipv_debug")[8]),"the debug switches are together on the Debug tab");
  // one place reads each value: no leftover hard-coded copies of the settings in the rules
  String doctrine=new String(Files.readAllBytes(Paths.get("src/kete/fo/FleetDoctrine.java")),"UTF-8");
  ok(doctrine.contains("FleetSettings.hardHull()")&&!doctrine.contains("c.hull<HARD_HULL"),"the safety limits come from the settings");
  String intel=new String(Files.readAllBytes(Paths.get("src/kete/fo/FleetCommandIntel.java")),"UTF-8");
  ok(intel.contains("dated(t,e.when+")&&intel.contains("l.setHighlight(hs.toArray")&&!intel.contains("pad,color,Misc.getHighlightColor()")&&intel.contains("age(FleetCommand.now()-k.day),k.when);"),"fleet log dates and times are highlighted yellow");
  System.out.println("PASS: "+checks+" settings-menu checks ("+n+" accessors, "+rows.size()+" rows)");
 }
}
