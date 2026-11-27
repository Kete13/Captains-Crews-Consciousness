package legendaryhulls;

import java.util.*;

public final class HeroUpgradeProgressTests {
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    static HeroUpgradeProgress waiting(float threshold){HeroUpgradeProgress p=new HeroUpgradeProgress();p.requestAfterDays=threshold;return p;}
    public static void main(String[] args) {
        check(HeroUpgradeProgress.threshold(0)==45,"Earliest request");
        check(HeroUpgradeProgress.threshold(1)==75,"Latest request");
        for(int n=0;n<=100;n++){float t=HeroUpgradeProgress.threshold(n/100f);check(t>=45&&t<=75,"Request range");}
        HeroUpgradeProgress p=waiting(60);
        check(!p.advance(100,false,true)&&p.serviceDays==0,"Away/dismissed service must pause");
        check(!p.advance(100,true,false)&&p.serviceDays==0,"Leader must wait for prerequisites");
        check(!p.advance(59.9f,true,true),"Not before threshold");
        check(p.advance(.2f,true,true)&&p.phase==HeroUpgradeProgress.REQUEST,"Request crossing");
        p.advance(1000,true,true);check(p.phase==HeroUpgradeProgress.REQUEST,"Missing hull/request never expires");
        check(!p.returned(true,45),"No return before handover");
        check(p.begin()&&!p.begin()&&p.away(),"Handover exactly once");
        check(!p.advance(29.9f,false,false),"Thirty full refit days");
        check(p.advance(.2f,false,false)&&p.phase==HeroUpgradeProgress.READY,"Refit does not require aboard captain");
        p.advance(10000,false,false);check(p.phase==HeroUpgradeProgress.READY&&p.away(),"No collection deadline");
        check(p.returned(true,75)&&p.completedStage==2&&p.serviceDays==0&&!p.away(),"Return resets service timer");
        check(!p.returned(true,45),"No duplicate return");
        check(!p.advance(74.9f,true,true)&&p.advance(.2f,true,true),"Second-stage fresh delay");
        p.begin();p.advance(100,false,false);p.returned(false,60);
        check(p.phase==HeroUpgradeProgress.DONE&&p.completedStage==3,"Finite final stage");
        p.advance(1000,true,true);check(p.phase==HeroUpgradeProgress.DONE,"No endless cruisers/capitals");
        HeroUpgradeProgress q=waiting(45);q.advance(-3,true,true);q.advance(Float.NaN,true,true);q.advance(Float.POSITIVE_INFINITY,true,true);
        check(q.serviceDays==0,"Reject invalid time deltas");
        check(!HeroUpgradePlans.prerequisites(29,1,2)&&!HeroUpgradePlans.prerequisites(29,2,1),"Both Ledger escorts must return");
        check(HeroUpgradePlans.prerequisites(29,2,2)&&HeroUpgradePlans.prerequisites(30,1,1),"Leader unlock/independent escort");
        check(HeroUpgradePlans.matchesDonor("eagle","eagle")&&HeroUpgradePlans.matchesDonor("eagle","eagle_default_D"),"Stock damaged donors");
        for(String bad:new String[]{null,"falcon","eagle_xiv","lh_gallows","lh_gallows_ii","eagle_pirates"})
            check(!HeroUpgradePlans.matchesDonor("eagle",bad),"Exclude custom/skin donor: "+bad);
        Set<String> stages=new HashSet<String>();
        for(HeroUpgradePlans.Plan plan:HeroUpgradePlans.ALL) {
            check(stages.add(plan.captain+":"+plan.stage),"Duplicate stage");
            check(HeroUpgradePlans.next(plan.captain,plan.stage-1)==plan,"Stage lookup");
            check(plan.shipName.endsWith(plan.stage==2?" II":" III"),"Ship naming");
        }
        check(stages.size()==36,"All 36 stages");
        System.out.println("PASS: service/refit timing, indefinite requests/collection, repeat stages, Ledger dependency, exact donors and all 36 plans.");
    }
}
