package kete.fo;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.campaign.FleetEncounterContextPlugin;
import com.fs.starfarer.api.campaign.SpecialItemData;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import org.json.JSONObject;
import com.fs.starfarer.api.campaign.CargoStackAPI;
import java.util.*;

/**
 * Issue #79: after a victory, a defeated enemy AI captain that has a personality may leave a Neural Network Matrix in the
 * salvage. The matrix is one unique cargo item (never stacks) holding a copy of the identity: name, portrait, temperament and
 * core type. Right-clicking it in cargo adds that personality to the roster, where the normal invoke flow applies.
 *
 * <p>Rules: one roll per enemy captain, ever (marked on the captain, and the roll is seeded from its id, so reopening salvage
 * or reloading cannot reroll); a matrix can be absorbed once (claimed ids are saved); named and story cores never drop one;
 * the matrix carries no subroutines and no physical core, so ship recovery and core salvage are unaffected and nothing is duplicated.
 */
public final class AiRecovery{
 private AiRecovery(){}
 public static final String ITEM="kete_personality_chip",ROLLED="$kete_aip_rolled",CLAIMED_KEY="nc_ai_chips_claimed_v1";

 /** Percent chance by core tier (LunaLib). Alpha, Omega and modded cores use the Alpha rate. */
 /** Test hook: when set, every tier uses this percentage. */
 static Integer forced;
 public static int percent(String coreId){
  if(forced!=null)return forced;
  if("gamma_core".equals(coreId))return AiSub.setting("kete_aip_recoverGamma",15,0,100);
  if("beta_core".equals(coreId))return AiSub.setting("kete_aip_recoverBeta",25,0,100);
  return AiSub.setting("kete_aip_recoverAlpha",40,0,100);
 }
 /** An enemy captain that could still drop a matrix. */
 static boolean eligible(PersonAPI p){
  if(p==null||!AiVariety.master||!AiSub.eligibleCore(p)||AiVariety.named(p)||p.getMemoryWithoutUpdate()==null)return false;
  MemoryAPI mem=p.getMemoryWithoutUpdate();
  return !mem.contains(ROLLED)&&!mem.contains(AiPersonality.MEMO);
 }
 /** Seeded by the captain, so the outcome is fixed the first time it is decided. */
 static boolean roll(PersonAPI p){
  Random random=new Random(AiPersonality.seed("recover:"+(p.getId()==null?p.getNameString():p.getId())));
  return random.nextInt(100)<percent(p.getAICoreId());
 }
 static String payload(PersonAPI p,String from){
  try{
   MemoryAPI mem=p.getMemoryWithoutUpdate();
   JSONObject o=new JSONObject();
   o.put("uid",p.getId()==null?p.getNameString():p.getId());o.put("name",p.getNameString());o.put("portrait",p.getPortraitSprite()==null?"":p.getPortraitSprite());
   o.put("core",p.getAICoreId());o.put("temp",mem.contains(AiPersonality.NPC_TEMP)?mem.getString(AiPersonality.NPC_TEMP):"");o.put("from",from==null?"":from);
   return o.toString();
  }catch(Exception e){return null;}
 }
 // ---- one personality per portrait (issue #161) --------------------------------------------------------
 /** The cargo holds that count as "owned": the player's fleet cargo and every storage. Replaced in tests. */
 static java.util.function.Supplier<List<CargoAPI>> holds=new java.util.function.Supplier<List<CargoAPI>>(){public List<CargoAPI> get(){
  List<CargoAPI> out=new ArrayList<CargoAPI>();
  try{
   if(Global.getSector()==null)return out;
   if(Global.getSector().getPlayerFleet()!=null&&Global.getSector().getPlayerFleet().getCargo()!=null)out.add(Global.getSector().getPlayerFleet().getCargo());
   for(com.fs.starfarer.api.campaign.econ.MarketAPI m:Global.getSector().getEconomy().getMarketsCopy()){
    com.fs.starfarer.api.campaign.econ.SubmarketAPI sub=m.getSubmarket(com.fs.starfarer.api.impl.campaign.ids.Submarkets.SUBMARKET_STORAGE);
    if(sub!=null&&sub.getCargo()!=null)out.add(sub.getCargo());
   }
  }catch(Throwable ignored){}
  return out;
 }};
 /** Portraits of the matrices in one hold. */
 static void matrixPortraits(CargoAPI cargo,Set<String> into){
  if(cargo==null)return;
  List<CargoStackAPI> stacks;try{stacks=cargo.getStacksCopy();}catch(RuntimeException e){return;}
  if(stacks==null)return;
  for(CargoStackAPI st:stacks){
   if(st==null||!st.isSpecialStack())continue;
   SpecialItemData d=st.getSpecialDataIfSpecial();if(d==null||!ITEM.equals(d.getId()))continue;
   JSONObject o=parse(d.getData());String portrait=o==null?"":o.optString("portrait","");
   if(!portrait.isEmpty())into.add(portrait);
  }
 }
 /** Every portrait the player already has: on the roster (invoked or not), or on a matrix in cargo, storage or this loot. */
 public static Set<String> ownedPortraits(CargoAPI loot){
  Set<String> owned=new HashSet<String>();
  for(AiPersonality.Person p:AiPersonality.all())if(p.portrait!=null&&!p.portrait.isEmpty())owned.add(p.portrait);
  List<CargoAPI> all=holds.get();if(all!=null)for(CargoAPI c:all)matrixPortraits(c,owned);
  matrixPortraits(loot,owned);
  return owned;
 }
 /** Decides one defeated captain and, on success, adds the matrix to the loot. Returns true when a matrix was added. */
 public static boolean consider(PersonAPI p,String from,CargoAPI loot){
  if(loot==null||p==null)return false;
  if(p.getMemoryWithoutUpdate()!=null&&!p.getMemoryWithoutUpdate().contains(AiPersonality.NPC_DONE))AiPersonality.npc(p);
  if(!eligible(p)||!p.getMemoryWithoutUpdate().contains(AiPersonality.NPC_DONE))return false;
  p.getMemoryWithoutUpdate().set(ROLLED,true);
  if(!roll(p))return false;
  String face=p.getPortraitSprite();
  if(face!=null&&!face.isEmpty()&&ownedPortraits(loot).contains(face))return false;   // one personality per portrait: no duplicate matrix
  String data=payload(p,from);if(data==null)return false;
  loot.addSpecial(new SpecialItemData(ITEM,data),1f);
  AiSub.tell("AI Personality: the personality of "+p.getNameString()+" ("+AiSub.coreName(p.getAICoreId())+") survived the battle. A Neural Network Matrix is in the salvage; take it to keep it.");
  return true;
 }
 /** Entry point from the loot callback. Only a victory over destroyed or disabled ships counts. */
 public static int onLoot(FleetEncounterContextPlugin context,CargoAPI loot){
  if(context==null||loot==null||Global.getSector()==null||Global.getSector().getPlayerFleet()==null)return 0;
  FleetEncounterContextPlugin.DataForEncounterSide mine=context.getDataFor(Global.getSector().getPlayerFleet());if(mine==null)return 0;
  int found=0;
  for(FleetEncounterContextPlugin.FleetMemberData d:mine.getEnemyCasualties()){
   if(d==null||d.getMember()==null)continue;
   if(d.getStatus()!=FleetEncounterContextPlugin.Status.DESTROYED&&d.getStatus()!=FleetEncounterContextPlugin.Status.DISABLED)continue;
   PersonAPI captain=d.getMember().getCaptain();
   String from=d.getMember().getShipName();
   if(consider(captain,from,loot))found++;
  }
  return found;
 }

 // ---- using a matrix ---------------------------------------------------------------------------------
 static List<String> claimed(){
  if(Global.getSector()==null)return new ArrayList<String>();
  Map<String,Object> data=Global.getSector().getPersistentData();Object v=data.get(CLAIMED_KEY);
  if(!(v instanceof List)){v=new ArrayList<String>();data.put(CLAIMED_KEY,v);}
  @SuppressWarnings("unchecked") List<String> list=(List<String>)v;return list;
 }
 public static JSONObject parse(String data){try{return data==null?null:new JSONObject(data);}catch(Exception e){return null;}}
 /** Why this matrix cannot be absorbed, or null when it can. Changes nothing. */
 public static String refusal(String data){
  JSONObject o=parse(data);if(o==null)return "This matrix is unreadable.";
  String uid=o.optString("uid",null),core=o.optString("core",null),name=o.optString("name","");
  if(uid==null||core==null||name.isEmpty())return "This matrix is unreadable.";
  if(AiPersonality.state()==null)return "No campaign is loaded.";
  if(claimed().contains(uid))return name+" is already on your roster.";
  String face=o.optString("portrait","");
  if(!face.isEmpty())for(AiPersonality.Person q:AiPersonality.all())if(face.equals(q.portrait))return "A personality with this portrait ("+q.name+") is already on your roster. This matrix can only be sold.";
  return null;
 }
 /** Adds the matrix's personality to the roster once. Returns an error text, or null on success. */
 public static String absorb(String data){
  String why=refusal(data);if(why!=null)return why;
  JSONObject o=parse(data);String uid=o.optString("uid",null),core=o.optString("core",null),name=o.optString("name","");
  List<String> done=claimed();
  AiPersonality.Candidate c=new AiPersonality.Candidate();
  Set<String> taken=new HashSet<String>();for(AiPersonality.Person p:AiPersonality.all())taken.add(p.name);
  c.name=taken.contains(name)?AiPersonality.freshName(new Random(AiPersonality.seed(uid)),taken):name;
  String portrait=o.optString("portrait","");c.portrait=portrait.isEmpty()||!AiVariety.ensureTexture(portrait)?null:portrait;
  String temp=AiVariety.normalise(o.optString("temp",""));c.temperament=temp;c.description=AiPersonality.flavour(temp);
  AiPersonality.Person p=AiPersonality.create(c,core);
  AiPersonality.note(p,"Recovered from a defeated AI captain"+(o.optString("from","").isEmpty()?"":" ("+o.optString("from")+")")+".");
  done.add(uid);
  AiSub.tell("AI Personality: "+p.name+" ("+AiSub.coreName(core)+") added to your roster. Invoke it on a compatible core from the AI personalities tab.");
  return null;
 }
}

