package kete.fo;
import java.net.*;
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;
import com.fs.starfarer.loading.scripts.B;

/** Runs widget lookup with Starsector's actual restricted parent loader. */
public class ScriptLoaderCheck {
    static class WidgetLoader extends URLClassLoader {
        WidgetLoader(String jar)throws Exception{super(new URL[]{Paths.get(jar).toUri().toURL()},new B(ScriptLoaderCheck.class.getClassLoader()));}
        @Override protected synchronized Class<?> loadClass(String name,boolean resolve)throws ClassNotFoundException {
            if(name.startsWith("kete.fo.RefitCrewBox")||name.startsWith("kete.fo.OfficerPortraits")){
                Class<?> c=findLoadedClass(name);if(c==null)c=findClass(name);if(resolve)resolveClass(c);return c;
            }
            return super.loadClass(name,resolve);
        }
    }
    static Object call(String jar)throws Exception {
        try(WidgetLoader loader=new WidgetLoader(jar)){
            Class<?> widget=loader.loadClass("kete.fo.RefitCrewBox");
            Method method=widget.getDeclaredMethod("call",Object.class,String.class);method.setAccessible(true);
            RefitCrewBoxTests.Panel panel=new RefitCrewBoxTests.Panel(RefitCrewBoxTests.position(350,160));
            return method.invoke(null,panel,"getChildrenCopy");
        }
    }
    static void portraitReload(String jar)throws Exception{
        try(WidgetLoader loader=new WidgetLoader(jar)){loader.loadClass("kete.fo.OfficerPortraits").getMethod("reload").invoke(null);}
    }
    public static void main(String[] args)throws Exception {
        BridgeCrewTests.init();
        // The isolated loader needs a logging config; security checks remain unchanged.
        Class<?> settings=Class.forName("com.fs.starfarer.settings.StarfarerSettings");
        for(Field f:settings.getDeclaredFields())if(f.getType()==org.json.JSONObject.class&&Modifier.isStatic(f.getModifiers())){f.setAccessible(true);f.set(null,new org.json.JSONObject(){@Override public boolean getBoolean(String key){return false;}});}
        if(args.length>=2){
            boolean blocked=false;try{call(args[0]);}catch(InvocationTargetException ex){blocked=ex.getCause() instanceof SecurityException;}
            if(!blocked)throw new AssertionError("Old widget should reproduce the in-game reflection security error");
            System.out.println("PASS: old build reproduces the actual script-loader reflection rejection");
        }
        com.fs.starfarer.api.Global.setSettings(BridgeCrewTests.proxy(com.fs.starfarer.api.SettingsAPI.class,(n,t,a)->{
            if(n.equals("getModManager"))return BridgeCrewTests.proxy(com.fs.starfarer.api.ModManagerAPI.class,(name,type,values)->name.equals("getEnabledModsCopy")?Collections.singletonList(BridgeCrewTests.proxy(com.fs.starfarer.api.ModSpecAPI.class,(method,result,params)->method.equals("getPath")?".":method.equals("getId")?"test":null)):null);
            if(n.equals("loadJSON"))try{return new org.json.JSONObject(new String(Files.readAllBytes(Paths.get("Bridge_Crew/data/config/kete_portrait_sources.json")),"UTF-8"));}catch(Exception ex){throw new RuntimeException(ex);}
            return null;
        }));
        if(args.length==3){boolean blocked=false;try{portraitReload(args[1]);}catch(InvocationTargetException ex){blocked=ex.getCause() instanceof SecurityException;}if(!blocked)throw new AssertionError("0.9.1 portrait startup should reproduce file-access rejection");System.out.println("PASS: 0.9.1 portrait startup reproduces actual file-access rejection");}
        portraitReload(args[args.length-1]);System.out.println("PASS: updated portrait startup works through Starsector's restricted loader");
        Object result=call(args[args.length-1]);if(!(result instanceof List))throw new AssertionError("Updated widget lookup failed through restricted loader");
        System.out.println("PASS: updated widget lookup works through Starsector's restricted loader");
    }
}

