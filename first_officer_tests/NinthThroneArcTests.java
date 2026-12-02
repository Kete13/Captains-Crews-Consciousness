package legendaryhulls;

/** Pure rules of the Ninth Throne arc: recruitment markets and odds, the shared-stage gate, the reunion and the roster data. */
public class NinthThroneArcTests {
 static int checks;
 static void ok(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
 public static void main(String[] args){
  int v=NinthThroneCaptains.VALERIA,a=NinthThroneCaptains.AURELIAN;

  // Recruitment markets: pirate-owned at any stability, or any faction at stability 4 or below; never hidden.
  ok(NinthThroneCaptains.eligibleMarket("pirates",10f,false),"pirate market at full stability qualifies");
  ok(NinthThroneCaptains.eligibleMarket("hegemony",4f,false),"stability 4 qualifies");
  ok(NinthThroneCaptains.eligibleMarket("independent",0f,false),"stability 0 qualifies");
  ok(!NinthThroneCaptains.eligibleMarket("hegemony",5f,false),"stability 5 does not qualify");
  ok(!NinthThroneCaptains.eligibleMarket("pirates",0f,true),"hidden markets never qualify");

  // One in five per captain per market-month, deterministic, independent between captains.
  int hitsV=0,hitsA=0,both=0,trials=20000;boolean stable=true;
  for(int n=0;n<trials;n++){String id="market_"+n;long month=n%37;
   boolean hv=NinthThroneCaptains.rolls(id,month,v),ha=NinthThroneCaptains.rolls(id,month,a);
   stable&=hv==NinthThroneCaptains.rolls(id,month,v);
   if(hv)hitsV++;if(ha)hitsA++;if(hv&&ha)both++;}
  ok(stable,"each roll is deterministic for its market and month");
  float pv=hitsV/(float)trials,pa=hitsA/(float)trials,pb=both/(float)trials;
  ok(Math.abs(pv-0.2f)<0.015f,"Valeria appears about one time in five: "+pv);
  ok(Math.abs(pa-0.2f)<0.015f,"Aurelian appears about one time in five: "+pa);
  ok(Math.abs(pb-0.04f)<0.01f,"the two rolls are independent: "+pb);

  // Stage 2 is standard; stage 3 needs the reunion, all four present and both at stage 2.
  ok(NinthThroneCaptains.sharedStageAllowed(1,false,false,false,false,false,1,1),"stage 2 has no shared requirement");
  ok(NinthThroneCaptains.sharedStageAllowed(2,true,true,true,true,true,2,2),"stage 3 opens when everything is in place");
  ok(!NinthThroneCaptains.sharedStageAllowed(2,false,true,true,true,true,2,2),"stage 3 waits for the reunion");
  ok(!NinthThroneCaptains.sharedStageAllowed(2,true,false,true,true,true,2,2),"stage 3 waits for Valeria");
  ok(!NinthThroneCaptains.sharedStageAllowed(2,true,true,false,true,true,2,2),"stage 3 waits for Aurelian");
  ok(!NinthThroneCaptains.sharedStageAllowed(2,true,true,true,false,true,2,2),"stage 3 waits for Jill");
  ok(!NinthThroneCaptains.sharedStageAllowed(2,true,true,true,true,false,2,2),"stage 3 waits for Jack");
  ok(!NinthThroneCaptains.sharedStageAllowed(2,true,true,true,true,true,2,1),"stage 3 waits for the partner's first upgrade");
  ok(NinthThroneCaptains.prerequisites(29,5),"other captains are never gated by the arc");

  // Reunion: once, and only with all four in the fleet.
  ok(NinthThroneCaptains.reunionReady(false,true,true,true,true),"reunion starts with all four present");
  ok(!NinthThroneCaptains.reunionReady(true,true,true,true,true),"reunion never repeats");
  ok(!NinthThroneCaptains.reunionReady(false,true,true,true,false),"reunion waits for Jack");
  ok(!NinthThroneCaptains.reunionReady(false,false,true,true,true),"reunion waits for Valeria to be serving");

  // Upgrade plans and hull ownership.
  ok("ccc_nt_valeria_dominator".equals(HeroUpgradePlans.next(v,1).hullId),"Valeria stage 2 is the Dominator");
  ok("ccc_nt_valeria_retribution".equals(HeroUpgradePlans.next(v,2).hullId),"Valeria stage 3 is the Retribution");
  ok("ccc_nt_aurelian_eagle".equals(HeroUpgradePlans.next(a,1).hullId),"Aurelian stage 2 is the Eagle");
  ok("ccc_nt_aurelian_onslaught".equals(HeroUpgradePlans.next(a,2).hullId),"Aurelian stage 3 is the Onslaught");
  ok("ccc_nt_joint_invictus".equals(HeroUpgradePlans.next(v,3).hullId)&&"invictus".equals(HeroUpgradePlans.next(v,3).baseHull),"Valeria's record carries the joint Invictus stage");
  ok(HeroUpgradePlans.next(v,4)==null&&HeroUpgradePlans.next(a,3)==null,"nothing follows the Ninth Throne; Aurelian has no stage 4 of his own");
  ok(NinthThroneCaptains.finalStage(v,4)&&!NinthThroneCaptains.finalStage(a,4)&&!NinthThroneCaptains.finalStage(v,3),"only Valeria's stage 4 is the joint handover");
  ok(HeroCampaign.heroIndex("ccc_nt_valeria_enforcer")==v&&HeroCampaign.heroIndex("ccc_nt_valeria_retribution")==v,"Valeria's hulls resolve to her");
  ok(HeroCampaign.heroIndex("ccc_nt_aurelian_hammerhead")==a&&HeroCampaign.heroIndex("ccc_nt_aurelian_onslaught_default_D")==a,"Aurelian's hulls resolve to him");
  ok(HeroCampaign.heroIndex("ccc_nt_joint_invictus")==NinthThroneCaptains.THRONE,"the Invictus belongs to The Ninth Throne");

  // Stage 4: the shared rule requires both partners to have finished stage 3.
  ok(!NinthThroneCaptains.sharedStageAllowed(3,true,true,true,true,true,3,2),"the Invictus waits for Aurelian's stage 3");
  ok(NinthThroneCaptains.sharedStageAllowed(3,true,true,true,true,true,3,3),"the Invictus opens when both are at stage 3");
  ok(NinthThroneCaptains.handoverRefusal(true,true,true)==null,"the handover proceeds with everyone present");
  ok(NinthThroneCaptains.handoverRefusal(false,true,true)!=null,"the handover needs Aurelian serving");
  ok(NinthThroneCaptains.handoverRefusal(true,false,true)!=null&&NinthThroneCaptains.handoverRefusal(true,true,false)!=null,"the handover needs both first mates");

  // Succession: after the handover the Queen's and King's ships belong to Jill and Jack.
  ok(NinthThroneCaptains.successorIndex("ccc_nt_valeria_retribution",false)<0,"before the handover the Retribution stays Valeria's");
  ok(NinthThroneCaptains.successorIndex("ccc_nt_valeria_retribution",true)==NinthThroneCaptains.JILL,"after the handover the Retribution is Jill's");
  ok(NinthThroneCaptains.successorIndex("ccc_nt_aurelian_onslaught_default_D",true)==NinthThroneCaptains.JACK,"after the handover the Onslaught is Jack's, D-hulls included");
  ok(NinthThroneCaptains.successorIndex("ccc_nt_valeria_dominator",true)<0,"earlier ships are not reassigned");
  ok(NinthThroneCaptains.successor("ccc_nt_valeria_retribution")<0,"no sector means no override");

  // The combined captain inherits the stronger partner's training, Valeria on a tie, when it beats its own start.
  ok(NinthThroneCaptains.trainingSource(9,8,7)==v&&NinthThroneCaptains.trainingSource(8,9,7)==a,"the stronger partner's training");
  ok(NinthThroneCaptains.trainingSource(8,8,7)==v,"ties go to Valeria");
  ok(NinthThroneCaptains.trainingSource(7,6,7)<0,"keeps its own build when neither partner is stronger");

  // Jill's signature condition.
  ok(NinthThroneSkills.vulnerable(true,false,false)&&NinthThroneSkills.vulnerable(false,true,false)&&NinthThroneSkills.vulnerable(false,false,true),"overloaded, venting or flamed out");
  ok(!NinthThroneSkills.vulnerable(false,false,false),"healthy targets take normal damage");

  // Roster data stays aligned, and the pair never enters the general bar offer.
  int n=HeroCampaign.HERO.length;
  ok(CaptainRoster.NAMES.length==n&&CaptainRoster.SKILL_ID.length==n&&CaptainRoster.SKILLS.length==n&&CaptainRoster.DIFFICULTY.length==n
   &&CaptainText.TASK.length==n&&CaptainText.CLASS.length==n&&HeroCampaign.NAME.length==n&&HeroCampaign.BASE.length==n,"per-captain arrays are aligned");
  for(int i=v;i<=NinthThroneCaptains.JACK;i++)ok(!CaptainRoster.barEligible(i)&&NinthThroneCaptains.isArc(i),"arc captain "+i+" stays out of the general bar offer");
  ok(!NinthThroneCaptains.isArc(46)&&!NinthThroneCaptains.isArc(52),"the arc covers exactly captains 47 to 51");
  ok("steady".equals(CaptainRoster.PERSONALITY[NinthThroneCaptains.THRONE])&&"aggressive".equals(CaptainRoster.PERSONALITY[NinthThroneCaptains.JILL])&&"steady".equals(CaptainRoster.PERSONALITY[NinthThroneCaptains.JACK]),"approved stage 4 personalities");
  ok(n==52,"52 roster captains");
  ok("reckless".equals(CaptainRoster.PERSONALITY[v])&&"cautious".equals(CaptainRoster.PERSONALITY[a]),"approved personalities");
  ok(NinthThroneMissions.slots(v).length>0&&NinthThroneMissions.slots(a).length>0,"both commissions field opposition");
  // Story scenes and acceptance lines.
  for(String id:new String[]{NinthThroneScenes.ARRIVAL_JILL,NinthThroneScenes.ARRIVAL_JACK,NinthThroneScenes.HANDOVER,NinthThroneScenes.CROWNING}){
   NinthThroneScenes.Page[] pages=NinthThroneScenes.script(id);ok(pages.length>=2,"scene "+id+" has pages");
   for(NinthThroneScenes.Page p:pages)ok(p.lines.length>0&&p.option!=null&&p.first!=null,"scene "+id+" pages are complete");
  }
  ok(NinthThroneScenes.script("missing").length==0,"unknown scenes are empty");
  for(int i=v;i<=NinthThroneCaptains.JACK;i++)ok(NinthThroneScenes.acceptance(i)!=null,"captain "+i+" has an acceptance line");
  ok(NinthThroneScenes.acceptance(0)==null,"other captains keep the standard text");
  System.out.println("PASS: "+checks+" Ninth Throne arc checks");
 }
}
