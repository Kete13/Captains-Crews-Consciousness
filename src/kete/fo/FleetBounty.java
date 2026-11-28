package kete.fo;

import java.util.*;

/**
 * The rules a Privateer fleet follows when it picks a bounty (pure rules, no game objects).
 *
 * It only takes a bounty it expects to win: the target's fleet strength against its own must not exceed a share of the ratio at which
 * its commander would retreat, so a cautious commander takes only easy targets and a reckless one takes harder ones. Of the bounties
 * it can win, it takes the best reward for the distance. The fleet keeps its agreed share of the reward; the rest goes to the player.
 */
public final class FleetBounty{
 private FleetBounty(){}
 /** The share of the retreat ratio a target may be at most. */
 public static final float ACCEPT_SHARE=.75f;
 /** A bounty below this is not worth the trip. */
 public static final float MIN_REWARD=5000f;
 /** Days the fleet will chase one target before giving up. */
 public static final float MAX_CHASE_DAYS=25f;
 /** Candidates listed in the decision log. */
 public static final int LISTED=5;
 /** A system bounty (paid per hostile ship destroyed in a system) is only taken with at least this many days left on it: a hunt can run for {@link #MAX_CHASE_DAYS}. */
 public static final float MIN_SYSTEM_DAYS=15f;
 /** At most this many fleets are offered from one system bounty, the most rewarding first, so one bounty cannot fill the list. */
 public static final int PER_SYSTEM=3;
 /**
  * What the game's own system bounty would pay for destroying a fleet: for every ship, its size number (frigate up to capital, as the game rates it) times the
  * bounty's base amount. The game pays only the player; a privateer pays itself the same sum.
  */
 public static float systemReward(float baseBounty,float[] sizeNums){
  float sum=0f;if(sizeNums!=null)for(float n:sizeNums)sum+=Math.max(0f,n);
  return Math.max(0f,baseBounty)*sum;
 }
 /** Whether a system bounty has enough time left to be worth a hunt. */
 public static boolean enoughTime(float daysLeft){return daysLeft>=FleetSettings.minSystemDays();}
 /** Keeps the best {@link #PER_SYSTEM} by reward. */
 public static List<Target> topPerSystem(List<Target> ts){
  List<Target> c=new ArrayList<Target>(ts==null?new ArrayList<Target>():ts);
  Collections.sort(c,new Comparator<Target>(){public int compare(Target a,Target b){return Float.compare(b.reward,a.reward);}});
  return c.size()>FleetSettings.perSystemTargets()?new ArrayList<Target>(c.subList(0,FleetSettings.perSystemTargets())):c;
 }

 /** A bounty on offer: ratio is the target's fleet points divided by the fleet's own; ly is the distance from the base. */
 public static final class Target{
  public final String id,name,faction;public final float reward,ratio,ly;
  public Target(String id,String name,String faction,float reward,float ratio,float ly){this.id=id;this.name=name;this.faction=faction;this.reward=reward;this.ratio=ratio;this.ly=ly;}
 }

 /** How far past its range the fleet looks for bounties, so it knows when more range would open some up. */
 public static final float LOOK_FACTOR=3f;
 /**
  * What the fleet is short of when it took nothing: POWER if a bounty worth having is too strong for it, otherwise RANGE if one is out of reach.
  * Returns FleetShopping.NONE when there is simply nothing worth having on offer.
  */
 public static int shortfall(List<Target> targets,float limit,float range){
  boolean far=false;
  if(targets==null)return FleetShopping.NONE;
  for(Target t:targets){
   if(t.reward<FleetSettings.minReward())continue;
   if(t.ratio>limit)return FleetShopping.POWER;
   if(t.ly>range)far=true;
  }
  return far?FleetShopping.RANGE:FleetShopping.NONE;
 }
 /** The highest target-to-fleet strength ratio the fleet will take on. */
 public static float limit(float retreatRatio){return retreatRatio*FleetSettings.acceptShare();}

 /** Why a target is not taken, or null when it is acceptable. */
 public static String refusal(Target t,float limit){
  return refusal(t,limit,Float.MAX_VALUE);
 }
 /** As above, also refusing a target beyond the fleet's range (in light years from the base). */
 public static String refusal(Target t,float limit,float range){
  if(t.ly>range)return "out of reach: "+Math.round(t.ly)+" ly from the base against a range of "+Math.round(range)+" ly";
  if(t.ratio>limit)return "too strong: "+pct(t.ratio)+" of the fleet's strength against a limit of "+pct(limit);
  if(t.reward<FleetSettings.minReward())return "the reward of "+Math.round(t.reward)+" is under the "+Math.round(FleetSettings.minReward())+" minimum";
  return null;
 }
 static String pct(float r){return Math.round(r*100)+"%";}

 /** The best acceptable target: the largest reward per (2 + light years from the base). Null when none is acceptable. */
 public static Target choose(List<Target> targets,float limit){
  return choose(targets,limit,Float.MAX_VALUE);
 }
 public static Target choose(List<Target> targets,float limit,float range){
  Target best=null;float bestScore=0;
  if(targets==null)return null;
  for(Target t:targets){
   if(refusal(t,limit,range)!=null)continue;
   float score=t.reward/(2f+t.ly);
   if(best==null||score>bestScore){best=t;bestScore=score;}
  }
  return best;
 }

 /** The decision log entry: what was on offer, the limit applied, the chosen target and why each of the others was refused or passed over. */
 public static String describe(List<Target> targets,float limit,Target chosen){
  return describe(targets,limit,Float.MAX_VALUE,chosen);
 }
 public static String describe(List<Target> targets,float limit,float range,Target chosen){
  StringBuilder sb=new StringBuilder("Bounty decision: a target is only taken if its strength is at most "+pct(limit)+" of the fleet's ("+pct(FleetSettings.acceptShare())+" of this commander's retreat point) and it pays at least "+Math.round(FleetSettings.minReward())+"; of those, the best reward for the distance wins. ");
  if(targets==null||targets.isEmpty())return sb.append("No bounties are on offer within reach of the base.").toString();
  List<Target> sorted=new ArrayList<Target>(targets);
  Collections.sort(sorted,new Comparator<Target>(){public int compare(Target a,Target b){return Float.compare(b.reward/(2f+b.ly),a.reward/(2f+a.ly));}});
  int n=0;
  for(Target t:sorted){
   if(n++>=LISTED){sb.append(" (and "+(sorted.size()-LISTED)+" more not listed)");break;}
   String why=refusal(t,limit,range);
   sb.append(n==1?"":"; ").append(t.name).append(" (").append(t.faction==null?"":t.faction+", ").append("reward ").append(Math.round(t.reward)).append(", strength ").append(pct(t.ratio)).append(", ").append(Math.round(t.ly)).append(" ly): ")
     .append(t==chosen?"TAKEN":why!=null?"refused, "+why:"acceptable but a better one was taken");
  }
  sb.append(chosen==null?". Nothing is worth taking just now.":".");
  return sb.toString();
 }
}
