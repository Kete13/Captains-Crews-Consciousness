package kete.fo;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.listeners.EconomyTickListener;
import com.fs.starfarer.api.campaign.econ.MonthlyReport;
import com.fs.starfarer.api.impl.campaign.shared.SharedData;
public class Payroll implements EconomyTickListener {
 public void reportEconomyTick(int index){
 try{MonthlyReport report=SharedData.getData().getCurrentReport();MonthlyReport.FDNode parent=report.getNode(report.getNode(MonthlyReport.FLEET),"kete_bridge_crew");parent.name="Command Crew payroll";float fraction=1f/Math.max(1,Global.getSettings().getFloat("economyIterPerMonth"));for(Plugin.Officer o:Plugin.state().roster){MonthlyReport.FDNode n=report.getNode(parent,o.person.getId());n.name=o.person.getNameString()+" - "+o.role.title;n.upkeep+=Plugin.salary*fraction;}
 }catch(Throwable lhFail){Safe.fail("Payroll.reportEconomyTick:7",lhFail);}
}
 public void reportEconomyMonthEnd(){}
}
