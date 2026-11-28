package kete.fo;

import com.fs.starfarer.api.campaign.CargoStackAPI;
import com.fs.starfarer.api.campaign.CoreUIAPI;
import com.fs.starfarer.api.campaign.SubmarketPlugin;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.submarkets.BaseSubmarketPlugin;
import com.fs.starfarer.api.util.Misc;

/**
 * The Sale Dock tab: free storage for ships only, at any market where you can use storage, while you have a Trader fleet.
 * A Trader within reach of its base collects the ships, sells them at the nearest friendly open market and keeps a commission (FleetSaleDock).
 * Hero hulls and ships with an officer aboard cannot be left here. Ships you take back out cost nothing.
 */
public class SaleDockPlugin extends BaseSubmarketPlugin{
 @Override public void init(com.fs.starfarer.api.campaign.econ.SubmarketAPI submarket){
  super.init(submarket);
  ships();
 }
 private void ships(){try{if(getCargo().getMothballedShips()==null)getCargo().initMothballedShips(Factions.PLAYER);}catch(Throwable ignored){}}
 /** Nothing is ever generated here: it holds only what you leave. */
 @Override public void updateCargoPrePlayerInteraction(){ships();}
 @Override public boolean isParticipatesInEconomy(){return false;}
 @Override public float getTariff(){return 0f;}
 @Override public boolean isFreeTransfer(){return true;}
 @Override public String getBuyVerb(){return "Take back";}
 @Override public String getSellVerb(){return "Leave for sale";}
 @Override public boolean showInCargoScreen(){return false;}
 @Override public boolean showInFleetScreen(){return true;}
 @Override public boolean isEnabled(CoreUIAPI ui){try{return market!=null&&Misc.playerHasStorageAccess(market);}catch(Throwable t){return false;}}
 @Override public String getTooltipAppendix(CoreUIAPI ui){
  if(!isEnabled(ui))return "Requires access to storage at this market.";
  return null;
 }
 /** Ships only. */
 @Override public boolean isIllegalOnSubmarket(CargoStackAPI stack,SubmarketPlugin.TransferAction action){return action==SubmarketPlugin.TransferAction.PLAYER_SELL;}
 @Override public boolean isIllegalOnSubmarket(String commodityId,SubmarketPlugin.TransferAction action){return action==SubmarketPlugin.TransferAction.PLAYER_SELL;}
 @Override public String getIllegalTransferText(CargoStackAPI stack,SubmarketPlugin.TransferAction action){return "The Sale Dock takes ships only.";}
 @Override public boolean isIllegalOnSubmarket(FleetMemberAPI member,SubmarketPlugin.TransferAction action){
  return action==SubmarketPlugin.TransferAction.PLAYER_SELL&&!sellable(member);
 }
 @Override public String getIllegalTransferText(FleetMemberAPI member,SubmarketPlugin.TransferAction action){
  if(member!=null&&protectedHull(member))return "A notable captain's ship is never sold.";
  if(member!=null&&captained(member))return "Unassign its officer first.";
  return "This ship cannot be sold by a fleet.";
 }
 /** A ship a Trader may sell for you: not a wing, not a notable captain's hull, and nobody in command. */
 static boolean sellable(FleetMemberAPI m){
  try{return m!=null&&!m.isFighterWing()&&!protectedHull(m)&&!captained(m);}catch(Throwable t){return false;}
 }
 static boolean protectedHull(FleetMemberAPI m){try{return FleetCommand.world.protectedShip(m);}catch(Throwable t){return true;}}
 static boolean captained(FleetMemberAPI m){return m.getCaptain()!=null&&!m.getCaptain().isDefault();}
}
