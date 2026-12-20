package legendaryhulls;
import java.awt.Color;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.*;
/** Combat-local queue; no saved references, dead-speaker replies, or cross-owner exchanges. */
public final class GroupRadio {
 static final String KEY="lh_group_radio";float next,due;ShipAPI answer,source;String response;
 static GroupRadio state(){CombatEngineAPI e=Global.getCombatEngine();Object value=e.getCustomData().get(KEY);if(!(value instanceof GroupRadio)){value=new GroupRadio();e.getCustomData().put(KEY,value);}return (GroupRadio)value;}
 static boolean present(ShipAPI caller,int who){for(ShipAPI ship:Global.getCombatEngine().getShips())if(ship!=caller&&ship.isAlive()&&!ship.isHulk()&&ship.getOwner()==caller.getOwner()&&CaptainRoster.index(ship.getCaptain())==who&&FiveHullmods.near(caller,ship,2000))return true;return false;}
 public static String call(ShipAPI caller,int who,int event){if(Global.getCombatEngine()==null)return null;GroupRadio radio=state();float now=Global.getCombatEngine().getTotalElapsedTime(false);if(now<radio.next||radio.answer!=null)return null;
  int partner=-1;String line=null,reply=null;
  if((who==2||who==29)&&present(caller,who==2?29:2)){
   partner=who==2?29:2;int stage=CaptainConversations.stage(0);boolean rook=who==2;
   if(event==CaptainChatter.DEPLOY){line=rook?(stage>=3?"Rehn. Give me a useful answer.":stage>=1?"Rehn, keep the withdrawal lane clear.":"You still owe those people."):(stage>=3?"Rook. I have your flank.":"Rook. Keep my account open.");reply=rook?(stage>=3?"Your port flank is covered.":"I will keep it open."):(stage>=3?"Then keep it that way.":"I intend to.");}
   else if(event==CaptainChatter.LOW||event==CaptainChatter.OVERLOAD){line=rook?"Rehn, I need room to withdraw.":"Rook, cover our withdrawal.";reply=rook?"Take the lane. I will hold it.":"I have you. Do not make me repeat myself.";}
   else if(event==CaptainChatter.VICTORY){line=rook?"Check the escape pods before the wrecks.":"Rescue teams are clear to launch.";reply=rook?"Already on their way.":"Send me the names when they are aboard.";}
   else return null;
  }
  else if(who==7||who==8){partner=who==7?8:7;line=who==7?"Holt, I have the bearing.":"Kade, bring them into the light.";reply=who==7?"Then I have the sentence.":"Already on their heels.";}
  else if(who>=29&&who<=31){partner=who==29?30:29;line=event==CaptainChatter.OVERLOAD?"Power saturated. Cover the withdrawal.":"One target. No loose ends.";reply=event==CaptainChatter.OVERLOAD?"Covering you. Break their lock.":"Target marked. We finish together.";}
  else if(who>=32&&who<=34){
   partner=who==32?(present(caller,33)?33:34):32;int stage=CaptainConversations.stage(2);
   if(event==CaptainChatter.LOW||event==CaptainChatter.OVERLOAD){line=who==32?"Ironbound, I need cover to disengage.":"Harker, requesting a clear retreat lane.";reply=who==32?"We hear you. Lane is covered.":stage>=3?"Granted. I am listening.":"Bring your crew home. We will cover.";}
   else if(event==CaptainChatter.DEPLOY){line=who==32?(stage>=3?"Ironbound, challenge any unsafe order.":"Ironbound, hold the line."):"Harker, our channel is open.";reply=who==32?(stage>=3?"Count on it, Admiral.":"Holding. Everyone comes home."):"I hear you. Keep it open.";}
   else if(event==CaptainChatter.VICTORY){line="Account for the crews. Not just the ships.";reply="Rescue launches away. We will check every signal.";}
   else return null;
  }
  else if(who>=35&&who<=38){partner=who==35?36:35;line=event==CaptainChatter.OVERLOAD?"Customs would call this suspicious.":"Is that manifest clean?";reply=event==CaptainChatter.OVERLOAD?"Then stop broadcasting it.":"Beautifully inaccurate.";}
  else if(who==39||who==40){partner=who==39?40:39;int stage=CaptainConversations.stage(1);
   if(event==CaptainChatter.DEPLOY){line=who==39?(stage>=1?"Echo. May I open the link?":"Can you hear me?"):(stage>=1?"Selene. Requesting a channel.":"Your next thought is not mine.");reply=stage>=1?"Yes. Channel open.":who==39?"Before you spoke.":"Good. Keep it that way.";}
   else if(event==CaptainChatter.LOW||event==CaptainChatter.OVERLOAD){line=stage>=2?"Warning signal. I need help, not an override.":"The link is saturated. Stay with me.";reply=stage>=2?"Signal received. You still have control.":"I am here. Keep speaking.";}
   else if(event==CaptainChatter.VICTORY){line=who==39?"Your voice is clear. How is mine?":"Two ships. Two signals.";reply=stage>=3?"Two voices. Both our own.":"Still here. Both of us.";}
   else return null;
  }
  else if(who>=41&&who<=45){partner=who==41?(present(caller,44)?44:42):41;
   if(event==CaptainChatter.DEPLOY){line=who==41?"Murder, sound off.":"Gallows, one more Crow on your wing.";reply=who==41?"Still here. This time we leave together.":"I have your signal. Keep your exit clear.";}
   else if(event==CaptainChatter.LOW||event==CaptainChatter.OVERLOAD){line=who==41?"Crows, cover the Gallows.":"Rook, I need a clear lane.";reply=who==41?"Crossing their guns. Take your time.":"You have it. Break contact and recover.";}
   else if(event==CaptainChatter.VICTORY){line="Count the Murder. Every signal.";reply="Checking the pods before the wrecks.";}
   else return null;
  }
  if(partner<0)return null;
  for(ShipAPI ship:Global.getCombatEngine().getShips())if(ship!=caller&&ship.isAlive()&&!ship.isHulk()&&!ship.isFighter()&&ship.getOwner()==caller.getOwner()&&CaptainRoster.index(ship.getCaptain())==partner&&FiveHullmods.near(caller,ship,2000)){radio.answer=ship;radio.source=caller;radio.response=reply;radio.due=now+1.5f;radio.next=now+25;return line;}
  return null;
 }
 public static void advance(){CombatEngineAPI e=Global.getCombatEngine();if(e==null||e.isPaused())return;GroupRadio r=state();if(r.answer==null||e.getTotalElapsedTime(false)<r.due)return;ShipAPI ship=r.answer,source=r.source;String text=r.response;r.answer=null;r.source=null;r.response=null;if(source==null||!source.isAlive()||source.isHulk()||!e.getShips().contains(source)||source.getOwner()!=ship.getOwner()||!FiveHullmods.near(source,ship,2000)||!ship.isAlive()||ship.isHulk()||!e.getShips().contains(ship))return;int who=CaptainRoster.index(ship.getCaptain());if(who<0)return;if(e.getCombatUI()!=null)e.getCombatUI().addMessage(1,ship,new Color(180,220,230),CaptainRoster.NAMES[who]+": ",Color.WHITE,text);e.addFloatingText(ship.getLocation(),text,18,new Color(180,220,230),ship,0.25f,2f);VoiceApi.radioReply(ship,who,text);}
}
