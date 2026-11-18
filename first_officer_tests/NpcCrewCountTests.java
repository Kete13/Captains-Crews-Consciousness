package kete.fo;
import java.util.*;
import com.fs.starfarer.api.campaign.FactionAPI;

/** Seeded sampling and constrained faction preference checks, without a combat renderer. */
public class NpcCrewCountTests extends BridgeCrewTests {
 public static void main(String[] args){init();
  Random random=new Random(160016);int sample=120000;
  for(int cap=0;cap<=6;cap++){
   int[] counts=new int[cap+1];
   for(int n=0;n<sample;n++){int count=NpcCrew.officerCount(cap,random);ok(count>=0&&count<=cap,"count respects cap");counts[count]++;}
   if(cap==0)ok(counts[0]==sample,"zero-cap ship never selected");
   else{
    ok(Math.abs(counts[0]/(float)sample-2f/3)<.006,"one-third prevalence retained");
    for(int count=1;count<=cap;count++){
     float expected=(cap+1-count)/(3f*(cap*(cap+1)/2));
     ok(counts[count]>0&&Math.abs(counts[count]/(float)sample-expected)<.006,"all positive counts follow descending weights");
    }
   }
   System.out.println("cap="+cap+" counts="+Arrays.toString(counts));
  }
  ok(NpcCrew.officerCount(-1,random)==0,"negative cap safe");
  Random a=new Random(16),b=new Random(16);for(int i=0;i<100;i++)ok(NpcCrew.officerCount(6,a)==NpcCrew.officerCount(6,b),"stable deterministic seed");
  Affinity.preferences.put("test_faction",Arrays.asList(Role.GUNNERY,Role.PHASE_SYSTEMS));
  FactionAPI faction=proxy(FactionAPI.class,(n,t,v)->n.equals("getId")?"test_faction":null);
  int gunnery=0;for(int i=0;i<100000;i++){
   Role role=Affinity.chooseRole(faction,random,Arrays.asList(Role.GUNNERY,Role.HELM));
   ok(role==Role.GUNNERY||role==Role.HELM,"disallowed faction favourite cannot escape role filter");if(role==Role.GUNNERY)gunnery++;
  }
  ok(gunnery>79000&&gunnery<81000,"existing four-to-one faction role weighting retained");
  System.out.println("PASS: "+checks+" crew count and constrained faction-weight checks");
 }
}
