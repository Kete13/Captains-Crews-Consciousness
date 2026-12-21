package legendaryhulls;

import java.util.*;
import com.fs.starfarer.api.campaign.*;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.combat.EngagementResultAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;

/** Resumable request, explicit donor selection and a second confirmation click. */
public class HeroUpgradeDialog implements InteractionDialogPlugin {
    private final int captain,stage;
    private final boolean returning;
    private transient InteractionDialogAPI dialog;
    private String selected;
    private int page;
    private boolean finished;
    private transient Runnable closed;
    private boolean embedded;
    public HeroUpgradeDialog(int captain,int stage,boolean returning){this.captain=captain;this.stage=stage;this.returning=returning;}
    public void setClose(Runnable callback){closed=callback;}
    /** Run inside another dialog (the bar): closing hands control back instead of dismissing the whole screen. */
    public HeroUpgradeDialog embedded(){embedded=true;return this;}
    public void init(InteractionDialogAPI dialog){this.dialog=dialog;show(true);}
    private void close(){if(!embedded)dialog.dismiss();if(closed!=null)closed.run();}
    private boolean valid() {
        HeroUpgrades.Record record=HeroUpgrades.record(captain);
        HeroUpgradePlans.Plan plan=HeroUpgrades.plan(record);
        return record!=null&&plan!=null&&plan.stage==stage&&record.phase==(returning?HeroUpgradeProgress.READY:HeroUpgradeProgress.REQUEST);
    }
    private void line(String words){dialog.getTextPanel().addPara(CaptainRoster.NAMES[captain]+": "+words);}
    private void option(String label,String id){dialog.getOptionPanel().addOption(label,id);}
    private void show(boolean first) {
        if(!valid()){close();return;}
        HeroUpgrades.Record record=HeroUpgrades.record(captain);HeroUpgradePlans.Plan plan=HeroUpgrades.plan(record);
        dialog.getVisualPanel().showPersonInfo(LegendRecruitment.person(captain),true);
        dialog.getOptionPanel().clearOptions();
        if(returning) {
            if(first)line("The refit is finished. "+(HeroUpgrades.market(record)==null?"I'm waiting for a safe port to arrange our meeting.":"I'm at "+HeroUpgrades.market(record).getName()+" with "+plan.shipName+". Come and find me when you can."));
            if(HeroUpgrades.atRendezvous(record))option("Welcome back. Bring "+plan.shipName+" into the fleet","collect");
            else dialog.getTextPanel().addPara("Travel to the rendezvous shown in Missions Intel, then contact the captain here. There is no collection deadline.");
            option("I'll contact you again from Intel","leave");return;
        }
        if(first) {
            line(HeroUpgradeText.reason(captain));
            line("Find me a standard "+plan.baseHull+" hull, or any faction or modded version of one, and I'll take it in for conversion. I'll be away for thirty days. Keep my present ship; I only need the donor.");
            dialog.getTextPanel().addPara("Cost: the selected ship and this captain's temporary absence. No credits. The donor's weapons, wings, hullmods, S-mods, D-mods and condition stay with that ship. Other captains and Command Crew remain with your fleet.");
        }
        if(selected!=null) {
            FleetMemberAPI ship=HeroUpgrades.member(selected);
            if(!HeroUpgrades.donor(plan,ship)){selected=null;dialog.getTextPanel().addPara("That donor is no longer available. Choose again.");show(false);return;}
            dialog.getTextPanel().addPara("Confirm handover of "+ship.getShipName()+" ["+ship.getId()+"] for conversion into "+plan.shipName+". The captain leaves now; the original hero ship remains.");
            option("Confirm: hand over this ship and release the captain for 30 days","confirm");
            option("Choose another donor instead","back");
        } else {
            List<FleetMemberAPI> ships=HeroUpgrades.donors(record);
            if(ships.isEmpty())dialog.getTextPanel().addPara("No suitable donor is currently available. Acquire the exact standard hull, bring it in your fleet and return through Intel. Stock damaged hulls qualify; faction skins, custom hulls, your flagship and AI-piloted ships do not. Stored ships must first be brought into your fleet.");
            int pages=Math.max(1,(ships.size()+5)/6);page=Math.max(0,Math.min(page,pages-1));
            for(int n=page*6;n<Math.min(ships.size(),(page+1)*6);n++){
                FleetMemberAPI ship=ships.get(n);
                option("Use "+ship.getShipName()+" ("+ship.getHullSpec().getHullName()+", "+Math.round(ship.getStatus().getHullFraction()*100)+"% hull)","donor:"+ship.getId());
            }
            if(page>0)option("Previous ships","previous");
            if(page+1<pages)option("More ships","next");
        }
        option("I'll come back to this through Intel","leave");
    }
    public void optionSelected(String text,Object data) {
        String action=String.valueOf(data);
        if("leave".equals(action)||"close".equals(action)){close();return;}
        if(finished||!valid())return;
        if("next".equals(action)){page++;show(false);return;}
        if("previous".equals(action)){page--;show(false);return;}
        if("back".equals(action)){selected=null;show(false);return;}
        if(action.startsWith("donor:")&&!returning){selected=action.substring(6);show(false);return;}
        String error;
        if("confirm".equals(action)&&!returning&&selected!=null)error=HeroUpgrades.handover(captain,stage,selected);
        else if("collect".equals(action)&&returning)error=HeroUpgrades.collect(captain,stage);
        else return;
        if(error!=null){dialog.getTextPanel().addPara(error);selected=null;show(false);return;}
        finished=true;dialog.getOptionPanel().clearOptions();
        line(returning?"Good to be back. We're ready when you are.":"I'll contact you in thirty days with a safe place to meet. Look after the old ship.");
        option("Continue","close");
    }
    public void optionMousedOver(String text,Object data){}
    public void advance(float amount){}
    public void backFromEngagement(EngagementResultAPI result){}
    public Object getContext(){return null;}
    public Map<String,MemoryAPI> getMemoryMap(){return null;}
}
