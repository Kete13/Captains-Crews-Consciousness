package legendaryhulls;

import java.util.*;

/**
 * Adapted from Service Liveries' HullFamilies so that a hero upgrade accepts any version of the hull it asks for.
 * Differences from the original: {@code donors} mode keeps faction, pirate, Lion's Guard and XIV versions that the
 * conversion workshop leaves out (a ship you already own is a fine donor whatever its blueprint tags say), and the
 * explicit links file is data/config/ccc_hull_families.csv.
 *
 * Groups faction versions of a hull with their standard hull, for any mod:
 * 1. a .skin names its base hull (vanilla, Persean League Expansion, most mods);
 * 2. a full .ship copy named "Name (Suffix)" is matched to the standard hull called Name of the same hull size;
 * 3. data/config/ccc_hull_families.csv (merged across mods) links or excludes hulls explicitly.
 * This class is pure logic over {@link Hull} records so it can be tested without the game.
 */
public final class HullFamilies {

    /** What the family logic needs to know about one hull. */
    public static final class Hull {
        public final String id,baseId,name,size,manufacturer;
        public final Set<String> hints,tags,builtInMods,slots;
        public final boolean dHull,restoreToBase,compatibleWithBase;
        public Hull(String id,String baseId,String name,String size,String manufacturer,Collection<String> hints,Collection<String> tags,
                    Collection<String> builtInMods,Collection<String> slots,boolean dHull,boolean restoreToBase){
            this(id,baseId,name,size,manufacturer,hints,tags,builtInMods,slots,dHull,restoreToBase,true);
        }
        /** @param compatibleWithBase false for a skin with "incompatibleWithBaseHull": a distinct ship, not a re-badge. */
        public Hull(String id,String baseId,String name,String size,String manufacturer,Collection<String> hints,Collection<String> tags,
                    Collection<String> builtInMods,Collection<String> slots,boolean dHull,boolean restoreToBase,boolean compatibleWithBase){
            this.id=id;this.baseId=baseId==null||baseId.isEmpty()?id:baseId;this.name=name==null?"":name.trim();this.size=size;
            this.manufacturer=manufacturer==null?"":manufacturer;
            this.hints=set(hints);this.tags=set(tags);this.builtInMods=set(builtInMods);this.slots=set(slots);
            this.dHull=dHull;this.restoreToBase=restoreToBase;this.compatibleWithBase=compatibleWithBase;
        }
        private static Set<String> set(Collection<String> c){return c==null?Collections.<String>emptySet():Collections.unmodifiableSet(new LinkedHashSet<String>(c));}
        public boolean skin(){return !baseId.equals(id);}
    }

    public enum Kind { STANDARD, FACTION, LIONS_GUARD, XIV }

    private static final Set<String> EXCLUDED_HINTS=new HashSet<String>(Arrays.asList(
        "STATION","MODULE","UNBOARDABLE","SHIP_WITH_MODULES","HIDE_IN_CODEX"));
    private static final Set<String> EXCLUDED_TAGS=new HashSet<String>(Arrays.asList(
        "restricted","no_sell","omega","remnant","derelict","threat","dweller","monster",
        // Ships whose blueprints never drop are one-offs: named captain hulls, quest rewards.
        "no_bp_drop","no_drop"));

    /** Tags about blueprints and sales only; donors keep these, because they say nothing about the ship itself. */
    private static final Set<String> BLUEPRINT_TAGS=new HashSet<String>(Arrays.asList("no_bp_drop","no_drop","no_sell"));

    private final Map<String,Hull> hulls=new LinkedHashMap<String,Hull>();
    private final Map<String,String> rootOf=new HashMap<String,String>();
    private final Map<String,List<String>> members=new LinkedHashMap<String,List<String>>();
    private final Map<String,String> why=new LinkedHashMap<String,String>();
    private Set<String> blocked=Collections.emptySet();
    private final boolean donors;

    /**
     * @param links explicit hullId to baseHullId links from hull_families.csv
     * @param excluded hull IDs hull_families.csv excludes
     */
    public HullFamilies(Collection<Hull> all,Map<String,String> links,Set<String> excluded){this(all,links,excluded,false);}
    /** @param donors true to accept any ship the player may own (see class comment). */
    public HullFamilies(Collection<Hull> all,Map<String,String> links,Set<String> excluded,boolean donors){
        this.donors=donors;
        for(Hull h:all)if(h!=null&&h.id!=null)hulls.put(h.id,h);
        blocked=excluded==null?Collections.<String>emptySet():new HashSet<String>(excluded);
        Map<String,String> explicit=links==null?Collections.<String,String>emptyMap():links;
        Map<String,List<Hull>> byName=new HashMap<String,List<Hull>>();
        for(Hull h:hulls.values())if(eligible(h,blocked)&&!h.skin()&&suffix(h.name)==null)
            put(byName,key(h.name,h.size),h);
        for(Hull h:hulls.values()){
            if(!eligible(h,blocked))continue;
            String root=root(h,explicit,byName,blocked,new HashSet<String>());
            if(root==null||!eligible(hulls.get(root),blocked))continue;
            rootOf.put(h.id,root);
        }
        for(Map.Entry<String,String> e:rootOf.entrySet()){
            List<String> list=members.get(e.getValue());
            if(list==null){list=new ArrayList<String>();members.put(e.getValue(),list);}
            list.add(e.getKey());
        }
        for(Iterator<Map.Entry<String,List<String>>> it=members.entrySet().iterator();it.hasNext();){
            Map.Entry<String,List<String>> e=it.next();
            if(e.getValue().size()<2){rootOf.remove(e.getValue().get(0));it.remove();continue;}
            Collections.sort(e.getValue(),new Comparator<String>(){public int compare(String a,String b){
                boolean ra=a.equals(e.getKey()),rb=b.equals(e.getKey());
                if(ra!=rb)return ra?-1:1;return a.compareTo(b);}});
        }
    }

    private String root(Hull h,Map<String,String> explicit,Map<String,List<Hull>> byName,Set<String> blocked,Set<String> seen){
        if(!seen.add(h.id))return null;
        String link=explicit.get(h.id);
        if(link!=null){
            Hull base=hulls.get(link);
            if(base==null){why.put(h.id,"hull_families.csv links to missing hull "+link);return null;}
            if(base.id.equals(h.id))return h.id;
            why.put(h.id,"linked by hull_families.csv");
            String r=root(base,explicit,byName,blocked,seen);return r==null?base.id:r;
        }
        if(h.skin()){
            Hull base=hulls.get(h.baseId);
            if(base==null)return null;
            why.put(h.id,"skin of "+base.id);
            String r=root(base,explicit,byName,blocked,seen);return r==null?base.id:r;
        }
        String stem=suffix(h.name);
        if(stem==null)return h.id;
        Hull best=null;double bestScore=-1;int ties=0;
        List<Hull> candidates=byName.get(key(stem,h.size));
        if(candidates!=null)for(Hull c:candidates){
            if(c.id.equals(h.id))continue;
            double score=similarity(h.slots,c.slots);
            if(score>bestScore){best=c;bestScore=score;ties=0;}else if(score==bestScore)ties++;
        }
        if(best==null)return h.id;
        // Name and hull size decide; weapon slots only choose between several same-named standard hulls.
        if(ties>0){why.put(h.id,"name matches several standard hulls with equally similar slots; add a hull_families.csv row");return h.id;}
        why.put(h.id,"inferred from name and hull size: "+best.id);
        String r=root(best,explicit,byName,blocked,seen);return r==null?best.id:r;
    }

    /** "Sunder (HV)" gives "Sunder"; a name without a parenthesised suffix gives null. */
    static String suffix(String name){
        if(name==null)return null;
        String n=name.trim();
        if(!n.endsWith(")"))return null;
        int open=n.lastIndexOf(" (");
        if(open<=0)return null;
        return n.substring(0,open).trim();
    }
    private static String key(String name,String size){return name.trim().toLowerCase(Locale.ROOT)+"|"+size;}
    private static void put(Map<String,List<Hull>> map,String k,Hull h){List<Hull> l=map.get(k);if(l==null){l=new ArrayList<Hull>();map.put(k,l);}l.add(h);}
    /**
     * How alike two hulls' weapon slots are, 0 to 1. Slot signatures are id|type|size|mount. Copies
     * often renumber their slots ("WS 001" becomes "WS0001"), so the layout alone (type, size and
     * mount, counted with repeats) is compared too, and the better of the two scores is used.
     * Two hulls without slot data count as alike.
     */
    static double similarity(Set<String> a,Set<String> b){
        if(a.isEmpty()&&b.isEmpty())return 1;
        return Math.max(jaccard(a,b),jaccard(layout(a),layout(b)));
    }
    private static double jaccard(Set<String> a,Set<String> b){
        Set<String> union=new HashSet<String>(a);union.addAll(b);
        Set<String> both=new HashSet<String>(a);both.retainAll(b);
        return union.isEmpty()?0:(double)both.size()/union.size();
    }
    /** Slot signatures without their IDs, numbered so repeats count: "ENERGY|SMALL|T#1", "ENERGY|SMALL|T#2". */
    static Set<String> layout(Set<String> slots){
        Map<String,Integer> seen=new HashMap<String,Integer>();Set<String> out=new HashSet<String>();
        for(String slot:slots){
            int cut=slot.indexOf('|');String kind=cut<0?slot:slot.substring(cut+1);
            Integer n=seen.get(kind);n=n==null?1:n+1;seen.put(kind,n);out.add(kind+"#"+n);
        }
        return out;
    }

    /** Hulls never offered for conversion: unique, story, automated, stations, modules, damaged. */
    public boolean eligible(Hull h,Set<String> blocked){return ineligibility(h,blocked)==null;}

    /** Why a hull is never offered for conversion, or null if it may be. */
    String ineligibility(Hull h,Set<String> blocked){
        if(h==null)return "unknown hull";
        if(h.dHull)return "damaged (D) hull";
        if(h.restoreToBase)return "damaged version, restored by the game instead";
        if(blocked.contains(h.id))return "excluded by hull_families.csv";
        // Authored damaged versions such as "Mercury (D)" are restored by the game, not converted.
        if(h.name.endsWith("(D)"))return "damaged version, restored by the game instead";
        // A skin its author marked incompatible with its base hull is its own ship (named captain hulls,
        // corrupted or transformed stages), not a faction re-badge of the base.
        if(h.skin()&&!h.compatibleWithBase)return "its own ship (marked incompatible with "+h.baseId+")";
        if("FIGHTER".equals(h.size))return "fighter";
        for(String hint:h.hints)if(EXCLUDED_HINTS.contains(hint))return "special hull ("+hint+")";
        for(String tag:h.tags)if(EXCLUDED_TAGS.contains(tag)&&!(donors&&BLUEPRINT_TAGS.contains(tag)))return "unique or special hull (tag "+tag+")";
        if(h.builtInMods.contains("automated"))return "automated hull";
        Kind k=kindOf(h);
        if(!donors&&h.tags.contains("no_dealer")&&k!=Kind.LIONS_GUARD&&k!=Kind.XIV)return "unique hull (tag no_dealer)";
        return null;
    }

    /** Why this hull cannot be converted, or null if it can. Shown in the workshop. */
    public String whyNot(String id){
        Hull h=hulls.get(id);
        if(h==null)return "hull "+id+" was not loaded";
        String own=ineligibility(h,blocked);
        if(own!=null)return own;
        if(rootOf.containsKey(id))return null;
        String root=h.skin()?h.baseId:null;
        if(root!=null&&hulls.containsKey(root)){
            String baseWhy=ineligibility(hulls.get(root),blocked);
            if(baseWhy!=null)return "its base hull "+root+" is excluded: "+baseWhy;
        }
        String note=why.get(id);
        return note!=null&&!note.startsWith("skin of")&&!note.startsWith("inferred")&&!note.startsWith("linked")?note:"no standard hull or faction versions found";
    }

    static Kind kindOf(Hull h){
        String m=h.manufacturer.toLowerCase(Locale.ROOT);
        if(h.tags.contains("XIV_bp")||m.contains("xiv"))return Kind.XIV;
        if(h.tags.contains("LG_bp")||m.contains("lion's guard"))return Kind.LIONS_GUARD;
        return Kind.FACTION;
    }
    public Kind kind(String id){
        String root=rootOf.get(id);
        if(root==null)return null;
        return root.equals(id)?Kind.STANDARD:kindOf(hulls.get(id));
    }

    public String root(String id){return rootOf.get(id);}
    public boolean convertible(String id){return rootOf.containsKey(id);}
    /** Other members of this hull's family, standard hull first. */
    public List<String> targets(String id){
        String root=rootOf.get(id);
        if(root==null)return Collections.emptyList();
        List<String> out=new ArrayList<String>(members.get(root));out.remove(id);return out;
    }
    public Map<String,List<String>> families(){return Collections.unmodifiableMap(members);}
    public Hull hull(String id){return hulls.get(id);}
    /** How each hull was linked (or why it was not); written to the log as one block. */
    public Map<String,String> explanations(){return Collections.unmodifiableMap(why);}
}
