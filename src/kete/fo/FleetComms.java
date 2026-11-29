package kete.fo;

/**
 * Fleet Command phase 2 (issue #68): the communications model. Pure rules, no game access.
 *
 * <p>Connected: the fleet is beside the player or in a system with a friendly comm relay; messages arrive at once.
 * Delayed: otherwise, within {@link #RANGE_LY} light-years of the player; each message takes distance x {@link #DAYS_PER_LY} days.
 * Disconnected: beyond that range; messages wait until contact returns, then take the usual delay.
 */
public final class FleetComms{
 private FleetComms(){}
 public static final String CONNECTED="connected",DELAYED="delayed",DISCONNECTED="disconnected";
 public static final float RANGE_LY=18f,DAYS_PER_LY=.25f,MIN_DELAY=.25f;
 public static final class Link{
  public final String state;public final float delay;
  public Link(String state,float delay){this.state=state;this.delay=delay;}
  public boolean connected(){return CONNECTED.equals(state);}
  public boolean disconnected(){return DISCONNECTED.equals(state);}
 }
 public static final Link UP=new Link(CONNECTED,0f);
 public static Link classify(boolean nearPlayer,boolean relayInSystem,float lightYearsFromPlayer){
  if(nearPlayer||relayInSystem)return UP;
  if(lightYearsFromPlayer>FleetSettings.commRangeLY())return new Link(DISCONNECTED,0f);
  return new Link(DELAYED,Math.max(FleetSettings.commMinDelay(),lightYearsFromPlayer*FleetSettings.commDaysPerLY()));
 }
 public static String describe(String state,float delay){
  if(CONNECTED.equals(state))return "in contact";
  if(DELAYED.equals(state))return "delayed: about "+(Math.round(delay*10f)/10f)+" days each way";
  return "no contact";
 }
}
