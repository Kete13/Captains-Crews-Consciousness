package kete.fo;

/**
 * Fleet Command phase 2 (issue #68): how a fleet commander judges risk. Pure decisions, no game access.
 *
 * <p>Personality moves the soft thresholds, but the hard limits always win and any time a hard limit overrides what the personality
 * would have done, the decision says so (it is logged as a survival override). Nothing here knows whether the fleet is in contact with
 * the player: a fleet out of contact decides exactly as one in contact, with no extra appetite for risk.
 */
public final class FleetDoctrine{
 private FleetDoctrine(){}
 public static final int CONTINUE=0,RETREAT=1,RESUPPLY=2;
 /** Hard limits no personality can override. Ratios are hostile strength divided by own strength. */
 public static final float HARD_RATIO=1.75f,HARD_HULL=.35f,HARD_CR=.3f,HARD_SUPPLIES=.1f,HARD_FUEL=.1f;

 /** Hostile strength near the fleet compared with its own. */
 public static final class Threat{
  public final float ratio;final int hostiles;
  Threat(float ratio,int hostiles){this.ratio=ratio;this.hostiles=hostiles;}
  public static final Threat NONE=new Threat(0f,0);
 }
 /** Average fractions, 0 to 1. */
 public static final class Condition{
  public final float hull,cr,supplies,fuel;
  public Condition(float hull,float cr,float supplies,float fuel){this.hull=hull;this.cr=cr;this.supplies=supplies;this.fuel=fuel;}
  public static final Condition FINE=new Condition(1f,1f,1f,1f);
 }
 public static final class Decision{
  public final int action;public final boolean override,engage;public final String reason;
  public Decision(int action,boolean override,boolean engage,String reason){this.action=action;this.override=override;this.engage=engage;this.reason=reason;}
 }

 /** The vanilla personality ids; unknown or missing ones count as steady, timid as cautious. */
 public static String normalise(String personality){
  if("timid".equals(personality)||"cautious".equals(personality))return "cautious";
  if("aggressive".equals(personality)||"reckless".equals(personality)||"steady".equals(personality))return personality;
  return "steady";
 }
 /** The hostile-to-own strength ratio above which this personality retreats. */
 public static float retreatRatio(String p){
  String n=normalise(p);return "cautious".equals(n)?.6f:"aggressive".equals(n)?1.4f:"reckless".equals(n)?2.0f:1.0f;
 }
 /** The ratio below which a retreating fleet may resume its mission. */
 public static float resumeRatio(String p){return Math.min(retreatRatio(p),FleetSettings.hardRatio())*.7f;}
 public static float softHull(String p){
  String n=normalise(p);return "cautious".equals(n)?.6f:"aggressive".equals(n)?.3f:"reckless".equals(n)?.2f:.45f;
 }
 /** Supplies or fuel below this send the fleet to resupply. */
 public static float resupplyAt(String p){
  String n=normalise(p);return "cautious".equals(n)?.45f:"aggressive".equals(n)?.2f:"reckless".equals(n)?.05f:.3f;
 }
 public static float repairAt(String p){return resupplyAt(p)+.2f;}
 /** True when the fleet is stocked and repaired well enough to go back to its mission. */
 public static boolean restocked(String p,Condition c){
  return c.supplies>=Math.max(resupplyAt(p)+.2f,.5f)&&c.fuel>=Math.max(resupplyAt(p)+.2f,.5f)&&c.cr>=Math.max(repairAt(p),.6f);
 }

 public static Decision decide(String personality,float ratio,Condition c){
  float retreatAt=retreatRatio(personality);
  boolean wantsRetreat=ratio>retreatAt||c.hull<softHull(personality);
  boolean mustRetreat=ratio>=FleetSettings.hardRatio()||c.hull<FleetSettings.hardHull();
  if(mustRetreat||wantsRetreat){
   boolean override=mustRetreat&&!wantsRetreat;
   String why=ratio>=FleetSettings.hardRatio()||ratio>retreatAt?"hostile strength is "+Math.round(ratio*100)+"% of ours":"hulls are down to "+Math.round(c.hull*100)+"%";
   return new Decision(RETREAT,override,false,why);
  }
  boolean hardStock=c.supplies<FleetSettings.hardSupplies()||c.fuel<FleetSettings.hardFuel()||c.cr<FleetSettings.hardCr();
  boolean softStock=c.supplies<resupplyAt(personality)||c.fuel<resupplyAt(personality)||c.cr<repairAt(personality);
  boolean engage=ratio<retreatAt*.6f;
  if(hardStock||softStock){
   String what=c.supplies<FleetSettings.hardSupplies()||(softStock&&c.supplies<resupplyAt(personality))?"supplies are at "+Math.round(c.supplies*100)+"%":c.fuel<FleetSettings.hardFuel()||c.fuel<resupplyAt(personality)?"fuel is at "+Math.round(c.fuel*100)+"%":"combat readiness is "+Math.round(c.cr*100)+"%";
   return new Decision(RESUPPLY,hardStock&&!softStock,engage,what);
  }
  return new Decision(CONTINUE,false,engage,null);
 }
}
