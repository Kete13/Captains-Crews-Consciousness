package kete.fo;

import java.util.*;

/**
 * The record kept of a fleet that is lost (issue: lost fleets used to vanish from Intel with their log). When a fleet's loss
 * is announced, its service record and last few log entries are copied into the saved state, where they stay: the Fleet
 * Command page lists them under "Fallen fleets". Recording is idempotent (one entry per fleet id) and null-safe for saves
 * made before this existed.
 */
public final class FleetMemorial{
 private FleetMemorial(){}
 /** Log entries kept per fleet, and fleets kept in all (the oldest are forgotten first). */
 public static final int KEEP_ENTRIES=6,MAX_FALLEN=40;

 /** Copies a lost fleet into the fallen list unless it is already there. */
 public static void record(FleetCommand.Fleet f){
  FleetCommand.State s=FleetCommand.state();if(s==null||f==null||f.id==null)return;
  if(s.fallen==null)s.fallen=new ArrayList<FleetCommand.Fallen>();
  for(FleetCommand.Fallen d:s.fallen)if(f.id.equals(d.id))return;
  FleetCommand.Fallen d=new FleetCommand.Fallen();
  d.id=f.id;d.name=f.name;d.role=f.role;d.commanderName=f.commanderName;d.commanderPortrait=f.commanderPortrait;d.baseName=f.baseName;
  d.lostDay=f.lostDay;d.lostText=f.lostText;d.lastLocName=f.lastLocName;
  d.ships=new ArrayList<String>();if(f.shipNames!=null)d.ships.addAll(f.shipNames.values());
  d.shipsLost=f.lostShips==null?0:f.lostShips.size();
  d.trips=f.trips;d.swept=f.swept;d.shipsTaken=f.shipsTaken;d.bounties=f.bounties;d.earned=f.earned;d.kept=f.kept;
  d.runs=f.runs;d.delivered=f.delivered;d.tradeProfit=f.tradeProfit;d.dockShipsSold=f.dockShipsSold;d.dockSales=f.dockSales;d.dockKept=f.dockKept;
  d.shipsStored=f.shipsStored;d.shipsSold=f.shipsSold;d.shipsScrapped=f.shipsScrapped;d.fundedByYou=f.fundedByYou;
  d.entries=new ArrayList<FleetCommand.Event>();
  if(f.history!=null)for(int i=Math.max(0,f.history.size()-KEEP_ENTRIES);i<f.history.size();i++){
   FleetCommand.Event e=f.history.get(i),c=new FleetCommand.Event();c.ts=e.ts;c.when=e.when;c.text=e.text;c.received=e.received;d.entries.add(c);
  }
  d.lostWhen=f.history==null||f.history.isEmpty()?null:f.history.get(f.history.size()-1).when;
  s.fallen.add(d);
  while(s.fallen.size()>MAX_FALLEN)s.fallen.remove(0);
 }
 /** Fallen fleets, newest first. */
 public static List<FleetCommand.Fallen> list(){
  FleetCommand.State s=FleetCommand.state();List<FleetCommand.Fallen> out=new ArrayList<FleetCommand.Fallen>();
  if(s==null||s.fallen==null)return out;
  for(int i=s.fallen.size()-1;i>=0;i--)out.add(s.fallen.get(i));
  return out;
 }
 static String n(int count,String one,String many){return count+" "+(count==1?one:many);}
 /** The final service record, in words: what the fleet did over its life, by role. */
 public static String serviceRecord(FleetCommand.Fallen d){
  StringBuilder b=new StringBuilder("Service record: "+n(d.trips,"trip","trips")+" completed");
  if(FleetCommand.PRIVATEER.equals(d.role)){
   b.append("; ").append(n(d.bounties,"bounty","bounties")).append(" collected, worth about ").append((int)d.earned).append(" credits, of which it kept ").append((int)d.kept).append(" and the rest came to you");
  }else if(FleetCommand.TRADER.equals(d.role)){
   b.append("; ").append(n(d.runs,"trading run","trading runs")).append(" for a profit of about ").append((int)d.tradeProfit).append(" credits, of which it kept ").append((int)d.kept).append(" and the rest came to you; ").append(n(d.delivered,"unit","units")).append(" delivered to the base's storage");
   if(d.dockShipsSold>0)b.append("; sold ").append(n(d.dockShipsSold,"ship","ships")).append(" from Sale Docks for ").append((int)d.dockSales).append(" credits, commission kept ").append((int)d.dockKept);
  }else{
   b.append("; ").append(n(d.swept,"system","systems")).append(" swept, ").append(n(d.shipsTaken,"ship","ships")).append(" taken, about ").append((int)d.earned).append(" credits' worth hauled, of which it kept ").append((int)d.kept).append(" and stored the rest");
  }
  if(d.shipsStored+d.shipsSold+d.shipsScrapped>0)b.append("; ships recovered: ").append(d.shipsStored).append(" stored, ").append(d.shipsSold).append(" sold, ").append(d.shipsScrapped).append(" salvaged");
  if(d.fundedByYou>0)b.append("; you put in ").append((int)d.fundedByYou).append(" credits");
  b.append(". ").append(d.ships==null||d.ships.isEmpty()?"":"Ships: "+join(d.ships)+(d.shipsLost>0?" ("+d.shipsLost+" lost)":"")+".");
  return b.toString().trim();
 }
 static String join(List<String> names){StringBuilder b=new StringBuilder();for(String x:names){if(b.length()>0)b.append(", ");b.append(x);}return b.toString();}
}
