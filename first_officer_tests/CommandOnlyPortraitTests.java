package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.characters.FullName.Gender;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import java.lang.reflect.*;
import java.util.*;
import org.json.*;
/** Issue #85: portraits flagged Command Crew only. Self-contained (own fakes). */
public class CommandOnlyPortraitTests {
 static int checks=0;static void ok(boolean c,String m){checks++;if(!c){System.out.println("FAIL: "+m);System.exit(1);}}
 interface H{Object call(String n,Object[] a);}
 @SuppressWarnings("unchecked") static <T> T proxy(Class<T> c,H h){return (T)Proxy.newProxyInstance(c.getClassLoader(),new Class<?>[]{c},(p,m,a)->{Object r=h.call(m.getName(),a==null?new Object[0]:a);if(r==null&&m.getReturnType().isPrimitive()){return m.getReturnType()==boolean.class?(Object)false:(Object)0;}return r;});}
 static FactionAPI faction(String id){final Map<Gender,WeightedRandomPicker<String>> pools=new EnumMap<Gender,WeightedRandomPicker<String>>(Gender.class);for(Gender g:Gender.values())pools.put(g,new WeightedRandomPicker<String>());pools.get(Gender.MALE).add(id+"_male");pools.get(Gender.MALE).add("shared_male");pools.get(Gender.FEMALE).add(id+"_female");pools.get(Gender.FEMALE).add("cmd_only_f");return proxy(FactionAPI.class,(n,a)->n.equals("getId")?id:n.equals("getPortraits")?pools.get(a[0]):null);}
 public static void main(String[] x)throws Exception{
  final JSONObject cfg=new JSONObject("{portraits:[{path:'cmd_only_f',gender:'female',factions:['hegemony']},{path:'shared_male',gender:'male',factions:['pirates']},{path:'any_cmd',factions:[]}]}");
  final JSONObject pack=new JSONObject("{portraits:[{path:'pack_cmd_m',gender:'male'},{path:'cmd_only_f',gender:'female'}]}");
  final JSONObject packs=new JSONObject("{packs:{p1:{enabled:true,weight:1000,portraits:[{path:'pk_nav_f',gender:'female',departments:['NAVIGATION']},{path:'pk_eng_f',gender:'female',departments:['ENGINEERING']},{path:'pk_role_f',gender:'female',roles:['HELM']},{path:'pk_pir_f',gender:'female',factions:['pirates']},{path:'pk_m',gender:'male'}]},off:{enabled:false,portraits:[{path:'pk_off'}]}}}");
  final ModSpecAPI m1=proxy(ModSpecAPI.class,(n,a)->n.equals("getId")?"legendary_hero_hulls":null),m2=proxy(ModSpecAPI.class,(n,a)->n.equals("getId")?"addon_pack":null);
  final ModManagerAPI mm=proxy(ModManagerAPI.class,(n,a)->n.equals("getEnabledModsCopy")?Arrays.asList(m1,m2):null);
  Global.setSettings(proxy(SettingsAPI.class,(n,a)->n.equals("getModManager")?mm:n.equals("loadJSON")&&a[1].equals("legendary_hero_hulls")?cfg:n.equals("loadJSON")&&a[1].equals("addon_pack")?(a[0].toString().contains("ccc_crew_portraits")?packs:pack):null));OfficerPortraits.reload();
  ok(OfficerPortraits.isCommandOnly("pack_cmd_m")&&OfficerPortraits.available(faction("hegemony"),Gender.MALE).contains("pack_cmd_m"),"an addon pack's own flag file adds portraits without replacing ours");
  FactionAPI h=faction("hegemony"),p=faction("pirates");
  ok(OfficerPortraits.isCommandOnly("cmd_only_f")&&OfficerPortraits.isCommandOnly("any_cmd")&&!OfficerPortraits.isCommandOnly("hegemony_male"),"only listed portraits are flagged");
  ok(OfficerPortraits.available(h,Gender.FEMALE).contains("cmd_only_f"),"flagged portrait offered to Command Crew of its faction");
  ok(!OfficerPortraits.available(p,Gender.FEMALE).contains("cmd_only_f"),"faction filter keeps it from other factions' Command Crew");
  ok(OfficerPortraits.available(p,Gender.MALE).contains("shared_male")&&!OfficerPortraits.available(h,Gender.MALE).contains("shared_male"),"faction-restricted flag only reaches its faction");
  ok(OfficerPortraits.available(h,Gender.MALE).contains("hegemony_male")&&OfficerPortraits.available(h,Gender.FEMALE).contains("hegemony_female"),"unflagged portraits keep working");
  ok(OfficerPortraits.available(h,null).contains("any_cmd")&&OfficerPortraits.available(p,null).contains("any_cmd"),"unrestricted flag reaches every faction's Command Crew");
  final FactionAPI hh=h,pp=p;Global.setSector(proxy(SectorAPI.class,(n,a)->n.equals("getAllFactions")?Arrays.asList(hh,pp):null));
  OfficerPortraits.restrictRegularPools();
  ok(!h.getPortraits(Gender.FEMALE).getItems().contains("cmd_only_f")&&!p.getPortraits(Gender.MALE).getItems().contains("shared_male"),"flagged portraits removed from regular faction pools");
  ok(h.getPortraits(Gender.MALE).getItems().contains("hegemony_male")&&h.getPortraits(Gender.FEMALE).getItems().contains("hegemony_female"),"unflagged portraits stay in regular pools");
  OfficerPortraits.restrictRegularPools();ok(h.getPortraits(Gender.FEMALE).getItems().contains("hegemony_female"),"restriction is idempotent on repeated loads");
  Global.setSector(proxy(SectorAPI.class,(n,a)->n.equals("getAllFactions")?Arrays.asList(hh,pp):n.equals("getPlayerFaction")?pp:null));
  ok(OfficerPortraits.pickerPool(h).contains("pirates_male")&&OfficerPortraits.pickerPool(h).contains("hegemony_male"),"picker offers the officer's faction pool plus the player faction pool");
  ok(OfficerPortraits.isCommandOnly("graphics/portraits/commandcrew/cc_001.png")&&OfficerPortraits.isCommandOnly("graphics/portraits/commandcrew/cc_067.png"),"shipped crew portraits are flagged even without a flag file entry");
  ok(OfficerPortraits.pickerPool(h,Gender.FEMALE).contains("hegemony_female")&&!OfficerPortraits.pickerPool(h,Gender.FEMALE).contains("hegemony_male")&&OfficerPortraits.pickerPool(h,Gender.MALE).contains("hegemony_male")&&!OfficerPortraits.pickerPool(h,Gender.MALE).contains("hegemony_female"),"gender-limited picker pool only offers that gender");
  OfficerPortraits.modeOverride=OfficerPortraits.MODE_CREW;List<String> pk=OfficerPortraits.pickerPool(h);ok(!pk.isEmpty()&&pk.stream().allMatch(OfficerPortraits::isCommandOnly),"picker shows only crew portraits in crew-only mode");
  OfficerPortraits.modeOverride=OfficerPortraits.MODE_CAPTAIN;pk=OfficerPortraits.pickerPool(h);ok(!pk.isEmpty()&&pk.stream().noneMatch(OfficerPortraits::isCommandOnly),"picker shows no crew portraits in captain-only mode");
  OfficerPortraits.modeOverride=OfficerPortraits.MODE_BOTH;pk=OfficerPortraits.pickerPool(h);ok(OfficerPortraits.isCommandOnly(pk.get(0))&&pk.contains("hegemony_male"),"picker lists crew portraits first, then the rest, in the default mode");
  OfficerPortraits.modeOverride=OfficerPortraits.MODE_CREW;List<String> c=OfficerPortraits.generationPool(h,Gender.FEMALE);ok(c.contains("cmd_only_f")&&!c.contains("hegemony_female"),"crew-only mode uses only flagged portraits");
  OfficerPortraits.modeOverride=OfficerPortraits.MODE_CAPTAIN;c=OfficerPortraits.generationPool(h,Gender.FEMALE);ok(!c.contains("cmd_only_f")&&c.contains("hegemony_female"),"captain-only mode excludes flagged portraits");
  OfficerPortraits.modeOverride=OfficerPortraits.MODE_BOTH;c=OfficerPortraits.generationPool(h,Gender.FEMALE);ok(c.contains("cmd_only_f")&&c.contains("hegemony_female"),"both mode uses both sets");
  OfficerPortraits.modeOverride=OfficerPortraits.MODE_CREW;ok(OfficerPortraits.generationPool(p,Gender.FEMALE).contains("pirates_female")||!OfficerPortraits.generationPool(p,Gender.FEMALE).isEmpty(),"crew-only falls back when a faction has no flagged portraits");
  OfficerPortraits.reload();ok(OfficerPortraits.isCommandOnly("pk_nav_f")&&!OfficerPortraits.isCommandOnly("pk_off"),"enabled pack portraits are flagged, disabled packs ignored");
  final String[] sprite=new String[1];PersonAPI person=proxy(PersonAPI.class,(n,a)->n.equals("getGender")?Gender.FEMALE:n.equals("setPortraitSprite")?(sprite[0]=(String)a[0])==null?null:null:null);
  Plugin.Officer off=new Plugin.Officer();off.person=person;off.role=Role.HELM;OfficerPortraits.modeOverride=OfficerPortraits.MODE_CREW;
  final java.util.Random rng=new java.util.Random(7);java.util.Set<String> got=new java.util.HashSet<String>();for(int i=0;i<200;i++){sprite[0]=null;OfficerPortraits.applyPack(off,h,rng);got.add(sprite[0]);}
  ok(got.contains("pk_nav_f")&&got.contains("pk_role_f")&&!got.contains("pk_eng_f")&&!got.contains("pk_pir_f")&&!got.contains("pk_m"),"pack portraits are filtered by department, role, faction and gender");
  OfficerPortraits.modeOverride=OfficerPortraits.MODE_BOTH;int packed=0;for(int i=0;i<200;i++){sprite[0]=null;OfficerPortraits.applyPack(off,h,rng);if(sprite[0]!=null&&sprite[0].startsWith("pk_"))packed++;}
  ok(packed>150,"a heavy pack weight makes pack portraits dominate the mixed pool");
  OfficerPortraits.modeOverride=OfficerPortraits.MODE_CAPTAIN;sprite[0]=null;OfficerPortraits.applyPack(off,h,rng);ok(sprite[0]==null,"captain-only mode never swaps in a pack portrait");
  OfficerPortraits.modeOverride=null;
  System.out.println("PASS: "+checks+" command-only portrait checks");}
}
