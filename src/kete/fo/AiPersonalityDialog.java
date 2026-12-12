package kete.fo;
import com.fs.starfarer.api.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.FullName;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import java.util.*;

/**
 * The development event: after enough service an AI core's personality begins to emerge and the player steers it by choosing one of
 * three directions. Declining leaves it available from Intel > Command Crew > AI personalities.
 */
public class AiPersonalityDialog implements InteractionDialogPlugin {
 private final String shipId;private InteractionDialogAPI dialog;private List<AiPersonality.Candidate> choices;
 public AiPersonalityDialog(String shipId){this.shipId=shipId;}
 /** A throwaway person used only to show a candidate's face and name in the dialog. */
 static PersonAPI preview(AiPersonality.Candidate c,PersonAPI core){
  PersonAPI p=Global.getFactory().createPerson();p.setName(new FullName(c.name,"",FullName.Gender.ANY));
  p.setPortraitSprite(c.portrait!=null&&AiVariety.ensureTexture(c.portrait)?c.portrait:core.getPortraitSprite());
  p.setFaction(core.getFaction()==null?"neutral":core.getFaction().getId());return p;
 }
 /** Scales a sprite to fit inside a box without distortion. Returns {width,height}; a square box when the sprite size is unknown. */
 static float[] fit(float w,float h,float max){
  if(w<=0||h<=0)return new float[]{max,max};
  float scale=Math.min(max/w,max/h);return new float[]{w*scale,h*scale};
 }
 /** Shows the ship's sprite in the dialog text, so the player sees which ship the personality is for. Never fails the dialog. */
 static void shipSprite(InteractionDialogAPI d,FleetMemberAPI m){
  try{
   String path=m.getHullSpec().getSpriteName();if(path==null||path.isEmpty())return;
   float w=0,h=0;try{com.fs.starfarer.api.graphics.SpriteAPI sprite=Global.getSettings().getSprite(path);w=sprite.getWidth();h=sprite.getHeight();}catch(RuntimeException ignored){}
   float[] size=fit(w,h,SHIP_SPRITE);
   com.fs.starfarer.api.ui.TooltipMakerAPI t=d.getTextPanel().beginTooltip();t.addImage(path,size[0],size[1],4);d.getTextPanel().addTooltip();
  }catch(RuntimeException noSprite){/* the dialog works without the picture */}
 }
 static final float SHIP_SPRITE=140f;
 public void init(InteractionDialogAPI d){
  dialog=d;FleetMemberAPI m=Plugin.member(shipId);
  if(m==null||!AiSub.eligibleShip(m)||!AiPersonality.ready(m)){d.getTextPanel().addPara("This AI core is no longer waiting to develop a personality.");d.getOptionPanel().addOption("Close","close");return;}
  String core=AiSub.coreName(m.getCaptain().getAICoreId());
  choices=AiPersonality.candidates(m.getCaptain().getAICoreId(),new Random());
  if(choices==null||choices.size()<3){d.getTextPanel().addPara("This AI core has no personality directions available right now.");d.getOptionPanel().addOption("Close","close");return;}
  d.getTextPanel().addPara("The "+core+" on "+m.getShipName()+" ("+m.getHullSpec().getHullNameWithDashClass()+") has served for "+AiPersonality.developDays()+" days, and something in its patterns is settling into a personality. You can steer which way it develops.");
  shipSprite(d,m);
  d.getTextPanel().addPara("Choose a direction. Each has its own temperament and face. The choice is permanent for that personality, and it joins your roster so it can be invoked on any ship with a compatible core later.");
  PersonAPI first=preview(choices.get(0),m.getCaptain()),second=preview(choices.get(1),m.getCaptain()),third=preview(choices.get(2),m.getCaptain());
  d.getVisualPanel().showPersonInfo(first,false);d.getVisualPanel().showSecondPerson(second);d.getVisualPanel().showThirdPerson(third);
  for(int i=0;i<choices.size();i++){AiPersonality.Candidate c=choices.get(i);d.getTextPanel().addPara((i+1)+". "+c.name+" - "+c.temperament+": "+c.description);}
  for(int i=0;i<choices.size();i++)d.getOptionPanel().addOption(choices.get(i).name+" ("+choices.get(i).temperament+")","pick:"+i);
  d.getOptionPanel().addOption("Not now","close");
 }
 public void optionSelected(String text,Object id){
  String key=String.valueOf(id);
  if(key.startsWith("pick:")&&choices!=null){
   int i=Integer.parseInt(key.substring(5));FleetMemberAPI m=Plugin.member(shipId);
   String error=i>=0&&i<choices.size()?AiPersonality.develop(choices.get(i),m):"That choice is not available.";
   Plugin.sync(true);
   if(error!=null){dialog.getTextPanel().addPara(error);dialog.getOptionPanel().clearOptions();dialog.getOptionPanel().addOption("Close","close");return;}
   dialog.getTextPanel().addPara(choices.get(i).name+" takes command of "+m.getShipName()+".");
   dialog.getVisualPanel().showPersonInfo(m.getCaptain(),true);dialog.getOptionPanel().clearOptions();dialog.getOptionPanel().addOption("Continue","close");return;
  }
  dialog.dismiss();
 }
 public void optionMousedOver(String text,Object id){}public void advance(float a){}public void backFromEngagement(EngagementResultAPI r){}public Object getContext(){return null;}public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
