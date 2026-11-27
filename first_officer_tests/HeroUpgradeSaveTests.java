package legendaryhulls;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;

/** Mission-data serializer checks, not a substitute for a complete game-save test. */
public final class HeroUpgradeSaveTests {
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    public static void main(String[] args) {
        XStream serializer=new XStream(new DomDriver());
        serializer.allowTypesByWildcard(new String[]{"legendaryhulls.**","java.util.**","java.lang.**"});
        HeroUpgrades.Record record=new HeroUpgrades.Record(30);
        record.phase=HeroUpgradeProgress.REQUEST;record.completedStage=2;
        record.serviceDays=70;record.requestAfterDays=61;record.requestPresented=true;
        record.intel=new HeroUpgradeIntel(30);record.history.add("Redacted II collected.");
        String xml=serializer.toXML(record);
        HeroUpgrades.Record restored=(HeroUpgrades.Record)serializer.fromXML(xml);
        check(restored.captain==30&&restored.completedStage==2&&restored.phase==HeroUpgradeProgress.REQUEST,"Stage/request retained");
        check(restored.serviceDays==70&&restored.requestAfterDays==61&&restored.requestPresented,"Service roll/presentation not reset on load");
        check(restored.intel.captain==30&&restored.history.size()==1,"Intel/history retained");
        restored.advance(10000,false,false);check(restored.phase==HeroUpgradeProgress.REQUEST,"Deferred missing-hull request remains actionable after load");
        restored.begin();restored.advance(12,false,false);restored.marketId="future_port";
        restored=(HeroUpgrades.Record)serializer.fromXML(serializer.toXML(restored));
        check(restored.away()&&restored.refitDays==12&&restored.marketId.equals("future_port"),"Refit countdown/away exemption retained");
        restored.advance(18,false,false);check(restored.phase==HeroUpgradeProgress.READY,"Countdown resumes from saved elapsed days");
        HeroUpgradeDialog dialog=new HeroUpgradeDialog(30,3,false);
        dialog.setClose(()->{throw new AssertionError("UI callback must never be saved");});
        String conversation=serializer.toXML(dialog);
        check(!conversation.contains("closed")&&!conversation.contains("lambda")&&!conversation.contains("InteractionDialog"),"No UI/callback object graph in dialog save");
        System.out.println("PASS: XStream request/refit/Intel/history round trips; no UI callback graph. Held game ship/officer serialization still requires in-game acceptance.");
    }
}
