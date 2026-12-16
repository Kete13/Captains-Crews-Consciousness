package kete.fo;

/**
 * Fleet Command and display values the player can change in the LunaLib mod settings. Each accessor returns the setting, clamped to the range the menu allows,
 * or the built-in default when LunaLib is not running (as in tests) or the value is missing. The defaults are the constants these replaced.
 */
public final class FleetSettings{
 private FleetSettings(){}
 static final String MOD="legendary_hero_hulls";
 static Integer raw(String key){try{return lunalib.lunaSettings.LunaSettings.getInt(MOD,key);}catch(Throwable ignored){return null;}}
 static int i(String key,int def,int min,int max){Integer v=raw(key);return v==null?def:Math.max(min,Math.min(max,v));}
 static float f(String key,float def,float min,float max){try{Double v=lunalib.lunaSettings.LunaSettings.getDouble(MOD,key);if(v!=null)return (float)Math.max(min,Math.min(max,v));}catch(Throwable ignored){}return def;}
 static float fi(String key,float def,int min,int max){Integer v=raw(key);return v==null?def:(float)Math.max(min,Math.min(max,v));}
 /** A whole-number percent in the menu, a fraction here. */
 static float p(String key,float def,int min,int max){Integer v=raw(key);return v==null?def:Math.max(min,Math.min(max,v))/100f;}
 static float cut(String key,float def){try{String s=lunalib.lunaSettings.LunaSettings.getString(MOD,key);if(s!=null)return Integer.parseInt(s.trim())/100f;}catch(Throwable ignored){}return def;}

 public static int familiarityDays(){return i("kete_familiarityDays",(int)Familiarity.DAYS_PER_TIER,5,365);}
 public static float pipOpacity(){return p("kete_pipOpacity",CombatCrewPips.ALPHA,10,100);}
 public static int commRangeLY(){return i("kete_fc_commRange",(int)FleetComms.RANGE_LY,1,500);}
 public static float commDaysPerLY(){return f("kete_fc_commDaysPerLY",FleetComms.DAYS_PER_LY,0f,2f);}
 public static float commMinDelay(){return f("kete_fc_commMinDelay",FleetComms.MIN_DELAY,0f,10f);}
 public static int silenceDays(){return i("kete_fc_silenceDays",(int)FleetCommand.SILENCE_DAYS,1,60);}
 public static int missingLimit(){return i("kete_fc_missingLimit",FleetCommand.MISSING_LIMIT,1,20);}
 public static float logKeepDays(){return fi("kete_fc_logKeepDays",FleetLogRules.KEEP_DAYS,10,3650);}
 public static int historyLimit(){return i("kete_fc_historyLimit",FleetCommand.HISTORY_LIMIT,100,5000);}
 public static float remindDays(){return fi("kete_fc_remindDays",FleetCommand.REMIND_DAYS,1,30);}
 public static float defaultCut(){return cut("kete_fc_defaultCut",FleetBase.DEFAULT_CUT);}
 public static float baseSpend(){return p("kete_fc_baseSpendPct",FleetCommand.BASE_SPEND,0,100);}
 public static float resupplyShare(){return p("kete_fc_resupplySharePct",FleetCommand.RESUPPLY_SHARE,1,100);}
 public static float resupplyCooldown(){return fi("kete_fc_resupplyCooldown",FleetCommand.RESUPPLY_COOLDOWN,0,60);}
 public static float restDays(){return f("kete_fc_restDays",FleetCommand.REST_DAYS,0f,30f);}
 public static float idleDays(){return f("kete_fc_idleDays",FleetCommand.IDLE_DAYS,1f,60f);}
 public static float avoidDays(){return f("kete_fc_avoidDays",FleetCommand.AVOID_DAYS,1f,365f);}
 public static float hardRatio(){return p("kete_fc_hardRatioPct",FleetDoctrine.HARD_RATIO,50,1000);}
 public static float hardHull(){return p("kete_fc_hardHullPct",FleetDoctrine.HARD_HULL,5,90);}
 public static float hardCr(){return p("kete_fc_hardCrPct",FleetDoctrine.HARD_CR,5,90);}
 public static float hardSupplies(){return p("kete_fc_hardSuppliesPct",FleetDoctrine.HARD_SUPPLIES,0,90);}
 public static float hardFuel(){return p("kete_fc_hardFuelPct",FleetDoctrine.HARD_FUEL,0,90);}
 public static int threatRange(){return i("kete_fc_threatRange",2500,500,20000);}
 public static float surviveChance(){return p("kete_fc_surviveChancePct",FleetRecovery.SURVIVE,0,100);}
 public static float hideMin(){return f("kete_fc_hideMinDays",FleetRecovery.HIDE_MIN,0f,60f);}
 public static float hideMax(){return f("kete_fc_hideMaxDays",FleetRecovery.HIDE_MAX,0f,60f);}
 public static float sweepDays(){return f("kete_fc_sweepDays",10f,1f,60f);}
 public static float tripMargin(){return p("kete_fc_tripMarginPct",1.25f,100,300);}
 public static int legFailLimit(){return i("kete_fc_legFailLimit",FleetCommand.LEG_FAIL_LIMIT,1,10);}
 public static float skipDays(){return fi("kete_fc_skipDays",FleetCommand.SKIP_DAYS,10,720);}
 public static float minMargin(){return p("kete_fc_minMarginPct",FleetTrade.MIN_MARGIN,0,500);}
 public static int minProfit(){return i("kete_fc_minProfit",(int)FleetTrade.MIN_PROFIT,0,1000000);}
 public static float maxSpend(){return p("kete_fc_maxSpendPct",FleetTrade.MAX_SPEND,5,100);}
 public static int minProfitUnits(){return i("kete_fc_minProfitUnits",FleetTrade.MIN_PROFIT_UNITS,1,1000);}
 public static int stockSupplies(){return i("kete_fc_stockSupplies",150,0,10000);}
 /** A base counts as short of a stock commodity only below this share of its target (percent); a run then refills it to the full target. */
 public static int stockTriggerPct(){return i("kete_fc_stockTriggerPct",50,1,100);}
 public static int stockFuel(){return i("kete_fc_stockFuel",200,0,10000);}
 public static int stockMachinery(){return i("kete_fc_stockMachinery",15,0,1000);}
 public static int minStockUnits(){return i("kete_fc_minStockUnits",FleetTrade.MIN_STOCK_UNITS,1,1000);}
 public static float maxStockPrice(){return p("kete_fc_maxStockPricePct",FleetTrade.MAX_STOCK_PRICE,100,1000);}
 public static int saleDockPerRun(){return i("kete_fc_saleDockPerRun",FleetSaleDock.MAX_PER_RUN,1,30);}
 public static float acceptShare(){return p("kete_fc_acceptSharePct",FleetBounty.ACCEPT_SHARE,10,200);}
 public static int minReward(){return i("kete_fc_minReward",(int)FleetBounty.MIN_REWARD,0,10000000);}
 public static float maxChaseDays(){return fi("kete_fc_maxChaseDays",FleetBounty.MAX_CHASE_DAYS,2,120);}
 public static int smallFleet(){return i("kete_fc_smallFleet",FleetShopping.SMALL_FLEET,0,100);}
 public static int maxShips(){return i("kete_fc_maxShips",FleetShopping.MAX_SHIPS,1,100);}
 public static float shopDays(){return f("kete_fc_shopDays",FleetCommand.SHOP_DAYS,1f,60f);}
 public static float minGain(){return p("kete_fc_minGainPct",FleetShopping.MIN_GAIN,101,500);}
 public static float cargoFull(){return p("kete_fc_cargoFullPct",FleetShopping.FULL,50,100);}
 public static int frequentRetreats(){return i("kete_fc_frequentRetreats",FleetShopping.FREQUENT_RETREATS,1,10);}
 public static float retreatDays(){return f("kete_fc_retreatDays",FleetShopping.RETREAT_DAYS,5f,365f);}

 public static float minSystemDays(){return fi("kete_fc_minSystemDays",FleetBounty.MIN_SYSTEM_DAYS,1,365);}
 public static int perSystemTargets(){return i("kete_fc_perSystemTargets",FleetBounty.PER_SYSTEM,1,20);}
 /** Units of base stock to keep per fleet for supplies, fuel and heavy machinery, in that order. */
 public static int perFleet(int index){return index==0?stockSupplies():index==1?stockFuel():stockMachinery();}
 /** A survivor never hides for less time than the shortest. */
 public static float hideSpan(){return Math.max(hideMin(),hideMax());}
}
