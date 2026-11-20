package kete.fo;
import java.util.*;
import org.json.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/** New identities use their own versioned map; the original five-officer save arrays are untouched. */
public final class DossierCrew {
 public static final String KEY="nc_dossier_crew_v1",TARGET="$nc_dossier_site",PREFIX="nc_dossier_";
 public static final List<Definition> DEFINITIONS=new ArrayList<Definition>();
 public static class Definition {public String id,name,bio,signature,effect,title,intro,gender;public Role role;public JSONObject data;public JSONArray stages,events;}
 public static class Record {public boolean accepted,joined,battleWon,refused,clientFeeAsked,clientFeePaid,recruitedThroughMission;public int stage,recruitmentRewardStage;public DossierMissionIntel intel;public SectorEntityToken origin,site;public CampaignFleetAPI opposition;public Set<String> events=new LinkedHashSet<String>();public long lastEvent,lastCache,lastLead;public boolean eventUsed,cacheUsed,leadUsed;public String quest;public int questStage;public Set<String> questDone=new LinkedHashSet<String>();public String modification,buff;public long buffStarted;public int buffDays,recruitLine;public boolean safeguard;public DossierQuestIntel questIntel;public int questLine;public boolean questCancelled;}
 public static class Story {public String who,event,outcome;public int line;public boolean read,resolved;}
 public static class State {public Map<String,Record> records=new LinkedHashMap<String,Record>();public Map<String,String> barOffers=new LinkedHashMap<String,String>();public List<Story> stories=new ArrayList<Story>();public Set<String> processed=new LinkedHashSet<String>(),leads=new LinkedHashSet<String>();}
 public static void configure(JSONObject root)throws JSONException{DossierQuests.configure(root.optJSONObject("personalQuests"));DEFINITIONS.clear();JSONArray a=root.getJSONArray("officers");Set<String> ids=new HashSet<String>();for(int i=0;i<a.length();i++){JSONObject j=a.getJSONObject(i);Definition d=new Definition();d.data=j;d.id=j.getString("id");if(!ids.add(d.id))throw new IllegalArgumentException("Duplicate dossier officer: "+d.id);d.name=j.getString("name");d.bio=j.getString("bio");d.signature=j.getString("signature");d.effect=j.getString("effect");d.title=j.getString("title");d.intro=j.getString("intro");d.gender=j.getString("gender");d.role=Role.valueOf(j.getString("role"));d.stages=j.getJSONArray("stages");d.events=j.getJSONArray("events");DEFINITIONS.add(d);}}
 public static void load()throws Exception{configure(Global.getSettings().loadJSON("data/config/nc_dossier_officers.json","legendary_hero_hulls"));for(Definition d:DEFINITIONS)Global.getSettings().loadTexture(portrait(d.id));}
 public static State state(){Object value=Global.getSector().getPersistentData().get(KEY);if(!(value instanceof State)){value=new State();Global.getSector().getPersistentData().put(KEY,value);}State state=(State)value;if(state.stories==null)state.stories=new ArrayList<Story>();return state;}
 public static Definition def(String id){for(Definition d:DEFINITIONS)if(d.id.equals(id))return d;return null;}
 public static Record record(String id){if(def(id)==null)throw new IllegalArgumentException("Unknown dossier officer: "+id);Record r=state().records.get(id);if(r==null){r=new Record();state().records.put(id,r);}if(r.events==null)r.events=new LinkedHashSet<String>();if(r.questDone==null)r.questDone=new LinkedHashSet<String>();return r;}
 public static String id(Plugin.Officer o){if(o==null||o.person==null)return null;String id=o.person.getId();return id!=null&&id.startsWith(PREFIX)&&def(id.substring(PREFIX.length()))!=null?id.substring(PREFIX.length()):null;}
 public static Plugin.Officer officer(String id){if(Plugin.state()!=null)for(Plugin.Officer o:Plugin.state().roster)if(id.equals(id(o)))return o;return null;}
 public static boolean active(String id){Plugin.Officer o=officer(id);if(o==null)return false;FleetMemberAPI m=Plugin.member(o.ship);return m!=null&&Plugin.active(m).contains(o);}
 public static String supportSignature(){if(Plugin.state()==null)return "";StringBuilder s=new StringBuilder();for(String id:new String[]{"unit_k47_patch","nyra_sable","sol_renn","mei_lin_tan"})if(active(id))s.append(id).append(';');for(Definition d:DEFINITIONS)if(active(d.id)){Record r=record(d.id);if(buffActive(r))s.append(d.id).append(':').append(r.buff);}return s.toString();}
 public static String portrait(String id){return "graphics/portraits/notablecrews/"+id+".png";}
 public static Plugin.Officer create(String id){Definition d=def(id);if(d==null)throw new IllegalArgumentException(id);Plugin.Officer o=new Plugin.Officer();o.person=Global.getFactory().createPerson();o.person.setId(PREFIX+id);o.person.setName(new FullName(d.name,"",FullName.Gender.valueOf(d.gender)));o.person.setPortraitSprite(portrait(id));o.person.setFaction("independent");o.person.setPersonality(d.data.optString("personality","steady"));o.person.getStats().setLevel(1);o.person.getStats().setSkillLevel(PREFIX+id,1);o.role=d.role;o.background=d.data.optString("origin","independent");o.story=d.bio;o.source=d.title;o.familiarityModel=1;return o;}
 public static boolean join(String id){Record r=record(id);if(r.joined||r.refused||officer(id)!=null)return false;Plugin.Officer o=create(id);Plugin.state().roster.add(o);CrewHistory.recruited(o);r.joined=true;r.accepted=true;if(r.clientFeeAsked&&!r.clientFeePaid){Global.getSector().getPlayerFleet().getCargo().getCredits().add(2000);r.clientFeePaid=true;}cleanup(r);if(r.intel!=null)r.intel.setImportant(false);Plugin.sync(true);notice(id,def(id).name+" joined your Command Crew. Available in reserve; assign through the Crew Board.");return true;}
 public static void cleanup(Record r){if(r.site!=null){r.site.getMemoryWithoutUpdate().unset(TARGET);r.site.setExpired(true);r.site=null;}if(r.opposition!=null){r.opposition.getMemoryWithoutUpdate().unset("$makeHostile");r.opposition.clearAssignments();r.opposition.despawn();r.opposition=null;}}
 public static void notice(String who,String text){Plugin.Officer o=officer(who);if(o!=null)CrewHistory.record(o,"event","Specialist update",text,"dossier-notice:"+who+":"+Global.getSector().getClock().getTimestamp()+":"+text);Global.getSector().getIntelManager().addIntel(new DossierNotice(who,text));}
 public static boolean buffActive(Record r){return r.buff!=null&&Global.getSector().getClock().getElapsedDaysSince(r.buffStarted)<r.buffDays;}
 public static void install(){for(Definition d:DEFINITIONS)if(officer(d.id)!=null){record(d.id).joined=true;record(d.id).accepted=true;}Global.getSector().removeTransientScriptsOfClass(DossierActivity.class);for(CampaignEventListener old:new ArrayList<CampaignEventListener>(Global.getSector().getAllListeners()))if(old instanceof DossierActivity)Global.getSector().removeListener(old);Global.getSector().getListenerManager().removeListenerOfClass(DossierActivity.class);DossierActivity activity=new DossierActivity();Global.getSector().addTransientScript(activity);Global.getSector().addTransientListener(activity);Global.getSector().getListenerManager().addListener(activity,true);DossierMissions.install();DossierQuests.install();}
 private DossierCrew(){}
}



