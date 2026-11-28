package kete.fo;

import java.util.*;

/**
 * Which fleet log entries are routine detail, and when they can go. A fleet's log is kept in the save, so the day-to-day detail (decision working, trip plans,
 * arrivals, hunt progress) is cleared once it is old, when the fleet is back at its base. Losses, purchases and sales, payouts, orders and the fleet's
 * founding are never cleared.
 */
public final class FleetLogRules{
 private FleetLogRules(){}
 /** Routine entries older than this many days are cleared. */
 public static final float KEEP_DAYS=60f;
 /** Entries that start with one of these are routine detail. */
 static final String[] ROUTINE={
  "Salvage decision for","Bounty decision:","Hunt for ","Trip plan","Preparing for","Setting out","Waiting at","Arrived at","Docked at","Skipping a target",
  "Would like more","The fleet is at","Nothing left to explore","Not setting out","Resupplying:","Resupplied and repaired","Hostile forces at","Lost its heading",
  "No bounty worth taking","Going through what","Needs you:","Order not carried out","Order received","Looked at ","Surveyed","Explored ","Visited "};
 public static boolean routine(String text){
  if(text==null)return false;
  for(String p:ROUTINE)if(text.startsWith(p))return true;
  return false;
 }
 /** True when an entry this many days old should be cleared. */
 public static boolean expired(String text,float ageDays){return ageDays>FleetSettings.logKeepDays()&&routine(text);}
}
