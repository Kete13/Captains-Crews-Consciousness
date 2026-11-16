package kete.fo;
import java.util.*;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.fleet.*;
import com.fs.starfarer.api.impl.campaign.fleets.FleetFactoryV3;
import com.fs.starfarer.api.impl.campaign.ids.MemFlags;
/** Disposable combatants: the real fleet, ships, cargo and captains are never replaced or borrowed. */
public final class DossierTrial {
 static final String COPY="$nc_dossier_trial_copy";CampaignFleetAPI player,enemy;
 BattleCreationContext prepare(SectorEntityToken location){String friendly=DossierMissions.variant("hammerhead"),opposing=DossierMissions.variant("enforcer");if(friendly==null||opposing==null||location==null||location.getContainingLocation()==null)return null;
  player=FleetFactoryV3.createEmptyFleet("player","Gunnery trial",null);enemy=FleetFactoryV3.createEmptyFleet("pirates","Training target",null);player.getMemoryWithoutUpdate().set(COPY,true);enemy.getMemoryWithoutUpdate().set(COPY,true);fit(player,friendly);fit(enemy,opposing);
  for(CampaignFleetAPI fleet:Arrays.asList(player,enemy)){fleet.setNoAutoDespawn(true);fleet.getMemoryWithoutUpdate().set(COPY,true);fleet.getMemoryWithoutUpdate().set(MemFlags.MEMORY_KEY_NO_REP_IMPACT,true);location.getContainingLocation().addEntity(fleet);fleet.setLocation(location.getLocation().x,location.getLocation().y);}
  BattleCreationContext context=new BattleCreationContext(player,FleetGoal.ATTACK,enemy,FleetGoal.ATTACK);context.aiRetreatAllowed=false;context.objectivesAllowed=false;context.fightToTheLast=true;context.enemyDeployAll=true;return context;
 }
 void fit(CampaignFleetAPI fleet,String variant){FleetMemberAPI ship=Global.getFactory().createFleetMember(FleetMemberType.SHIP,Global.getSettings().getVariant(variant).clone());PersonAPI pilot=Global.getFactory().createPerson();pilot.setFaction(fleet.getFaction().getId());pilot.setPersonality("steady");ship.setCaptain(pilot);if(pilot.getMemoryWithoutUpdate()!=null)pilot.getMemoryWithoutUpdate().set(NpcCrew.KEY+ship.getId(),Boolean.FALSE);ship.getRepairTracker().setCR(.7f);fleet.getCargo().addCrew((int)Math.ceil(ship.getMinCrew()));fleet.getFleetData().addFleetMember(ship);fleet.getFleetData().setFlagship(ship);}
 void cleanup(){dispose(player);dispose(enemy);player=null;enemy=null;}
 static void dispose(CampaignFleetAPI fleet){if(fleet==null||fleet==Global.getSector().getPlayerFleet())return;if(fleet.getBattle()!=null)fleet.getBattle().leave(fleet,false);if(fleet.getContainingLocation()!=null)fleet.getContainingLocation().removeEntity(fleet);fleet.despawn();}
 static void cleanupAbandoned(){List<LocationAPI> locations=Global.getSector().getAllLocations();if(locations==null)return;for(LocationAPI location:locations)for(CampaignFleetAPI fleet:new ArrayList<CampaignFleetAPI>(location.getFleets()))if(fleet!=Global.getSector().getPlayerFleet()&&fleet.getMemoryWithoutUpdate().getBoolean(COPY))dispose(fleet);}
}
