package legendaryhulls;

/** Persistent pure lifecycle. Only explicit confirmed transactions leave REQUEST/READY. */
public class HeroUpgradeProgress {
    public static final int WAITING=0,REQUEST=1,REFIT=2,READY=3,DONE=4;
    public int phase=WAITING,completedStage=1;
    public float serviceDays,requestAfterDays,refitDays;
    public boolean requestPresented,returnPresented;
    public static float threshold(float unitRandom) {
        return 45f+30f*Math.max(0f,Math.min(1f,unitRandom));
    }
    public boolean away(){return phase==REFIT || phase==READY;}
    public boolean advance(float days,boolean serving,boolean prerequisites) {
        if(Float.isNaN(days)||Float.isInfinite(days)||days<=0)return false;
        if(phase==WAITING && serving && prerequisites) {
            serviceDays+=days;
            if(serviceDays>=requestAfterDays){phase=REQUEST;return true;}
        } else if(phase==REFIT) {
            refitDays+=days;
            if(refitDays>=30f){phase=READY;return true;}
        }
        return false;
    }
    public boolean begin() {
        if(phase!=REQUEST)return false;
        phase=REFIT;refitDays=0;returnPresented=false;return true;
    }
    public boolean returned(boolean hasNext,float nextThreshold) {
        if(phase!=READY)return false;
        completedStage++;serviceDays=0;refitDays=0;requestAfterDays=nextThreshold;
        requestPresented=false;returnPresented=false;phase=hasNext?WAITING:DONE;
        return true;
    }
}
