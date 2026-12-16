package kete.fo;
import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.function.BiFunction;

public class AiLiveryTests {
    static <T> T stub(Class<T> type, BiFunction<String,Object[],Object> f) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type}, (p,m,a) -> {
            if (m.getName().equals("hashCode")) return System.identityHashCode(p);
            if (m.getName().equals("equals")) return p == a[0];
            return f.apply(m.getName(),a);
        }));
    }
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    static ShipAPI ship(String hull, String portrait, Set<String> tags, ShipAPI carrier, List<String> painted) {
        ShipHullSpecAPI spec=stub(ShipHullSpecAPI.class,(m,a)->m.equals("getSpriteName")?"ships/remnants/"+hull+".png":hull);
        ShipVariantAPI variant=stub(ShipVariantAPI.class,(m,a)->tags);
        SpriteAPI sprite=stub(SpriteAPI.class,(m,a)->10f);
        FighterWingAPI wing=stub(FighterWingAPI.class,(m,a)->carrier);
        PersonAPI captain=stub(PersonAPI.class,(m,a)->m.equals("isAICore")?Boolean.TRUE:portrait);
        return stub(ShipAPI.class,(m,a)->{
            switch(m){
                case "getHullSpec": return spec;
                case "getWing": return wing;
                case "getVariant": return variant;
                case "getCaptain": return captain;
                case "isFighter": return carrier!=null;
                case "getSpriteAPI": return sprite;
                case "setSprite": painted.add((String)a[1]); return null;
                default: throw new AssertionError(m);
            }
        });
    }
    public static void main(String[] args) {
        check(AiLiveryPlugin.match(null)==null);
        check(AiLiveryPlugin.match("graphics/portraits/ai_variety/alpha/alpha_02.png")==null);
        check(AiLiveryPlugin.match("graphics/portraits/ai_variety/gamma/gamma_10.png")==null);
        check(AiLiveryPlugin.match("graphics/portraits/ai_variety/gamma/gamma_99.png")==null);
        check(AiLiveryPlugin.AI_HULLS.size()==8 && AiLiveryPlugin.AI_SCHEMES.size()==5);
        for(String scheme:AiLiveryPlugin.AI_SCHEMES) for(String hull:AiLiveryPlugin.AI_HULLS) {
            String id=AiLiveryPlugin.aiId(hull,scheme);
            String path="graphics/portraits/ai_variety/"+scheme.split("_")[0]+"/"+scheme+".png";
            String[] aliases = {"ai_variety/beta/beta_13.png", "ai_variety/beta/beta_21.png",
                    "ai_variety/gamma/gamma_21.png", "ai_variety/alpha/alpha_09.png", "ai_variety/beta/beta_02.png"};
            check(scheme.equals(AiLiveryPlugin.match(path)));
            path = "graphics/portraits/"+aliases[AiLiveryPlugin.AI_SCHEMES.indexOf(scheme)];
            AiPersonality.State state = new AiPersonality.State();
            check(AiLiveryPlugin.earned(state).isEmpty());
            AiPersonality.Person person = new AiPersonality.Person();
            person.portrait = path;
            state.people.add(person);
            check(AiLiveryPlugin.earned(state).equals(Collections.singleton(scheme)));
            person.status = "ACTIVE";
            check(AiLiveryPlugin.earned(state).equals(Collections.singleton(scheme)));
            Set<String> tags=new HashSet<>();
            List<String> painted=new ArrayList<>();
            ShipAPI parent=ship(hull,path,tags,null,painted);
            List<ShipAPI> ships=new ArrayList<>();
            ships.add(parent);
            for(String fighter:Arrays.asList("flare","lux","other")) ships.add(ship(fighter,null,tags,parent,painted));
            AiLiveryCombat plugin=new AiLiveryCombat();
            plugin.init(stub(CombatEngineAPI.class,(m,a)->ships));
            plugin.advance(1,null); plugin.advance(1,null);
            check(painted.equals(Arrays.asList(id,"ccc_ai_flare_"+scheme,"ccc_ai_lux_"+scheme)));
            tags.add("ML_paintjob-other");
            check(AiLiveryCombat.scheme(parent,false)==null && AiLiveryCombat.scheme(parent,true)==null);
            tags.clear(); tags.add("ML_paintjob-ccc_ai_"+hull+"_alpha_12");
            check(AiLiveryCombat.scheme(parent,false)==null && "alpha_12".equals(AiLiveryCombat.scheme(parent,true)));
            check(AiLiveryCombat.scheme(ship(hull,"other.png",new HashSet<>(),null,painted),false)==null);
        }
        System.out.println("PASS: 40 ship mappings, wing inheritance, manual priority and unmatched portraits");
    }
}
