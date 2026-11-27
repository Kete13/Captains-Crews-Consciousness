package legendaryhulls;
/** One canonical commission per group; member indexes remain stable for individual officers and hulls. */
public final class HeroGroups {
 public static final int[][] MEMBERS={{29,30,31},{32,33,34},{35,36,37,38},{39,40},{41,42,43,44,45}};
 public static final String[] NAMES={"The Black Ledger","The Ironbound","The Ghost Convoy","The Drowned Choir","Murder of Crows"};
 private HeroGroups(){}
 public static int group(int i){for(int g=0;g<MEMBERS.length;g++)for(int m:MEMBERS[g])if(m==i)return g;return -1;}
 public static int lead(int i){int g=group(i);return g<0?i:MEMBERS[g][0];}
 public static int[] members(int i){int g=group(i);return g<0?new int[]{i}:MEMBERS[g];}
 public static String name(int i){if(i==7||i==8)return "Kade and Holt";int g=group(i);return g<0?CaptainRoster.NAMES[i]:NAMES[g];}
 public static boolean allRecruited(int i){for(int m:members(i))if(!(lead(i)==41&&LegendRecruitment.state(m).betrayed)&&!LegendRecruitment.state(m).departed&&!LegendRecruitment.recruited(m))return false;return true;}
 public static boolean pending(int i){if(group(i)<0||lead(i)!=i)return false;LegendState s=LegendRecruitment.state(i);return s.phase>=LegendState.RETURN&&!s.betrayed&&!allRecruited(i);}
 public static String reward(int i){StringBuilder text=new StringBuilder("Reward: ");int[] all=members(i);for(int k=0;k<all.length;k++){if(k>0)text.append("; ");text.append(CaptainRoster.NAMES[all[k]]).append(" with ").append(HeroCampaign.NAME[all[k]]);}return text+". One shared commission; recruit members individually, with overflow captains joining unassigned in reserve.";}
}
