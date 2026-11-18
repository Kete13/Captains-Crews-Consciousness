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
   for(int count=0;count<=cap;count++)if(counts[count]>0)ok(count>=Math.min(cap,2)&&count<=Math.min(cap,4),"ordinary range respects cap");
   if(cap>=4){float mean=0;for(int count=0;count<=cap;count++)mean+=count*counts[count]/(float)sample;ok(Math.abs(mean-3)<.02,"ordinary average three");}
   int total=0;for(int n=0;n<sample;n++){int count=NpcCrew.officerCount(cap,true,random);ok(count>=Math.min(cap,4)&&count<=cap,"flagship range respects cap");total+=count;}
   if(cap==6)ok(Math.abs(total/(float)sample-5)<.02,"flagship average five");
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
