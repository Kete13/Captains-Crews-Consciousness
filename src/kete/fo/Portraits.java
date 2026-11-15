package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.awt.Color;
import java.util.*;
import org.lwjgl.opengl.GL11;
/** Ship-anchored portraits tinted by combat side. Status cards are not ship info portraits. */
public class Portraits extends BaseEveryFrameCombatPlugin {
 private final Map<ShipAPI,List<Plugin.Officer>> crewCache=new IdentityHashMap<ShipAPI,List<Plugin.Officer>>();
 private final Set<ShipAPI> playerShips=Collections.newSetFromMap(new IdentityHashMap<ShipAPI,Boolean>());
 private List<Plugin.Officer> crew(ShipAPI ship){List<Plugin.Officer> result=crewCache.get(ship);if(result!=null)return result;FleetMemberAPI member=Plugin.member(ship.getFleetMemberId());if(member!=null)playerShips.add(ship);else member=ship.getFleetMember();result=new ArrayList<Plugin.Officer>(Plugin.active(member));crewCache.put(ship,result);return result;}
 private CombatEngineAPI combatEngine;protected Color portraitTint=new Color(115,255,65);
 public static Color sideColor(int owner,boolean ally){if(owner<0||owner==com.fs.starfarer.api.util.Misc.OWNER_NEUTRAL)return new Color(180,180,180);if(owner!=0)return new Color(255,150,65);return ally?new Color(100,190,255):new Color(115,255,65);}
 public void init(CombatEngineAPI engine){combatEngine=engine;crewCache.clear();playerShips.clear();}
 private CombatEngineAPI engine(){return combatEngine==null?Global.getCombatEngine():combatEngine;}
 public static void ensureRegistered(CombatEngineAPI engine){if(engine==null)return;Object registered=engine.getCustomData().get("kete_bridge_portraits");if(registered instanceof Portraits)return;Portraits plugin=new Portraits();plugin.init(engine);engine.addPlugin(plugin);engine.getCustomData().put("kete_bridge_portraits",plugin);}
 static Plugin.Officer officer(ShipAPI ship){if(ship==null||ship.getFleetMember()==null)return null;FleetMemberAPI member=Plugin.member(ship.getFleetMemberId());if(member==null)member=ship.getFleetMember();List<Plugin.Officer> officers=Plugin.active(member);return officers.isEmpty()?null:officers.get(0);}
 static boolean escapeDanger(ShipAPI ship){return (ship.getFluxTracker()!=null&&ship.getFluxTracker().isOverloaded())||(ship.getEngineController()!=null&&ship.getEngineController().isFlamedOut());}
 public void advance(float amount,List<com.fs.starfarer.api.input.InputEventAPI> events){CombatEngineAPI engine=engine();if(engine==null||engine.isPaused()||Plugin.state()==null)return;for(ShipAPI ship:engine.getShips())if(ship.getOwner()==0&&ship.isAlive()&&ship.getFleetMember()!=null&&!ship.isFighter()&&!ship.isStationModule()&&!crew(ship).isEmpty()&&playerShips.contains(ship)){if(ship.getLowestHullLevelReached()>0&&ship.getLowestHullLevelReached()<=.35f)Plugin.state().damagedShips.add(ship.getFleetMemberId());if(escapeDanger(ship))Plugin.state().escapeDangerShips.add(ship.getFleetMemberId());}}
 public void renderInUICoords(ViewportAPI viewport){CombatEngineAPI engine=engine();if(engine==null||Plugin.state()==null||!engine.isUIShowingHUD()||engine.isUIShowingDialog())return;
  for(ShipAPI ship:engine.getShips()){
   if(!ship.isAlive()||ship.isFighter()||ship.isStationModule())continue;List<Plugin.Officer> crew=crew(ship);if((ship.getOwner()!=0&&playerShips.contains(ship))||!ship.isAlive()||ship.isFighter()||ship.isStationModule()||!engine.isEntityInPlay(ship))continue;
   if(crew.isEmpty()||ship.getLocation()==null)continue;
   float size=portraitSize();
   // Follow the upper-right ship-info fanout; first officer sits after the captain.
   float x=viewport.convertWorldXtoScreenX(ship.getLocation().x+ship.getCollisionRadius()*.7071f)+Plugin.captainSize+12;
   float y=viewport.convertWorldYtoScreenY(ship.getLocation().y+ship.getCollisionRadius()*.7071f)+40;
   if(x+size<0||y+size<0||x>Global.getSettings().getScreenWidth()||y>Global.getSettings().getScreenHeight())continue;
   portraitTint=sideColor(ship.getOwner(),ship.isAlly());
   for(int i=0;i<crew.size();i++)draw(crew.get(i).person.getPortraitSprite(),x+i*(size+3),y,size,Math.max(0,Math.min(1,viewport.getAlphaMult())));
  }
 }
 static float portraitSize(){return Plugin.captainSize*Plugin.crewScale*.9f;}
 protected void draw(String path,float x,float y,float size,float alpha){SpriteAPI sprite=Global.getSettings().getSprite(path);if(sprite==null)return;float oldWidth=sprite.getWidth(),oldHeight=sprite.getHeight(),oldAlpha=sprite.getAlphaMult(),oldAngle=sprite.getAngle();Color oldColor=sprite.getColor();int src=sprite.getBlendSrc(),dest=sprite.getBlendDest();
  GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);try{
   GL11.glEnable(GL11.GL_BLEND);GL11.glBlendFunc(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA);
   sprite.setSize(size,size);sprite.setAngle(0);sprite.setNormalBlend();sprite.setColor(portraitTint);sprite.setAlphaMult(.68f*alpha);sprite.render(x,y);

  }finally{sprite.setSize(oldWidth,oldHeight);sprite.setAngle(oldAngle);sprite.setColor(oldColor);sprite.setAlphaMult(oldAlpha);sprite.setBlendFunc(src,dest);GL11.glPopAttrib();}
 }
}
