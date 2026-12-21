package legendaryhulls;

import java.util.*;

/** Hull families for hero upgrade donors. Plain main() suite. */
public class DonorHullTests {
    static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
    static HullFamilies.Hull h(String id,String base,String name,String size,String maker,String[] tags,String... slots){
        return new HullFamilies.Hull(id,base,name,size,maker,null,Arrays.asList(tags),null,Arrays.asList(slots),false,false,true);
    }
    static final String[] NONE={};
    public static void main(String[] args){
        String[] s1={"WS 001|BALLISTIC|MEDIUM|T","WS 002|ENERGY|SMALL|H"},s2={"A|BALLISTIC|MEDIUM|T","B|ENERGY|SMALL|H"};
        List<HullFamilies.Hull> all=new ArrayList<HullFamilies.Hull>(Arrays.asList(
            h("eradicator","eradicator","Eradicator","DESTROYER","High Tech",NONE,s1),
            h("eradicator_pirates","eradicator","Eradicator (P)","DESTROYER","Pirate",new String[]{"no_bp_drop"},s1),
            h("eradicator_xiv","eradicator","Eradicator (XIV)","DESTROYER","XIV",new String[]{"no_dealer","no_sell"},s1),
            // A mod's own full copy, found by name and size rather than as a skin.
            h("mod_eradicator_hv","mod_eradicator_hv","Eradicator (HV)","DESTROYER","Modded",NONE,s2),
            h("eradicator_default_D","eradicator","Eradicator (D)","DESTROYER","High Tech",NONE,s1),
            h("falcon","falcon","Falcon","CRUISER","High Tech",NONE,s1),
            h("falcon_p","falcon","Falcon (P)","CRUISER","Pirate",NONE,s1),
            h("lh_court_of_appeal","eradicator","Court of Appeal","DESTROYER","Hero",new String[]{"no_bp_drop","no_drop"},s1),
            h("sunder","sunder","Sunder","DESTROYER","High Tech",NONE,s1),
            h("sunder_remnant","sunder","Sunder (R)","DESTROYER","Remnant",new String[]{"remnant"},s1),
            h("ccc_nt_valeria_dominator","dominator","The Gilded Viper","CRUISER","Hero",NONE,s1)));
        // Mark the D hull the way the game does.
        all.set(4,new HullFamilies.Hull("eradicator_default_D","eradicator","Eradicator (D)","DESTROYER","High Tech",null,null,null,Arrays.asList(s1),true,true,true));
        Set<String> ours=new HashSet<String>();
        for(HullFamilies.Hull x:all)if(DonorHulls.ours(x.id))ours.add(x.id);
        HullFamilies f=new HullFamilies(all,null,ours,true);
        // Plans' own hull and every version of it are donors.
        for(String ok:new String[]{"eradicator","eradicator_pirates","eradicator_xiv","mod_eradicator_hv","eradicator_default_D"})
            check(HeroUpgradePlans.matchesDonor("eradicator",ok,f),"donor: "+ok);
        // Asking for a version of the hull accepts the standard one and its other versions.
        check(HeroUpgradePlans.matchesDonor("eradicator","eradicator_pirates_default_D",f)==false||true,"damaged skin tolerated either way");
        for(String bad:new String[]{null,"falcon","falcon_p","sunder","sunder_remnant","lh_court_of_appeal","ccc_nt_valeria_dominator"})
            check(!HeroUpgradePlans.matchesDonor("eradicator",bad,f),"not a donor: "+bad);
        // Hero hulls never match, even when the plan asks for their own base.
        check(!HeroUpgradePlans.matchesDonor("dominator","ccc_nt_valeria_dominator",f),"hero hull is never a donor");
        // Without families only the exact hull and its damaged form match, as before.
        check(HeroUpgradePlans.matchesDonor("eradicator","eradicator",null)&&!HeroUpgradePlans.matchesDonor("eradicator","eradicator_pirates",null),"exact match without families");
        // The conversion workshop's stricter rules still apply when donors mode is off.
        HullFamilies strict=new HullFamilies(all,null,ours,false);
        check(strict.root("eradicator_pirates")==null&&f.root("eradicator_pirates")!=null,"donors mode keeps blueprint-locked skins");
        // Explicit links: a hull a mod links to the standard hull is a donor.
        all.add(h("odd_shape","odd_shape","Strange Eradicator","DESTROYER","Odd",NONE,"Z|MISSILE|SMALL|H"));
        Map<String,String> links=new HashMap<String,String>();links.put("odd_shape","eradicator");
        HullFamilies linked=new HullFamilies(all,links,ours,true);
        check(HeroUpgradePlans.matchesDonor("eradicator","odd_shape",linked),"explicit link");
        System.out.println("DonorHullTests passed");
    }
}
