import java.nio.file.*;
import java.util.*;
import org.json.JSONObject;
import com.fs.starfarer.api.combat.ShipSystemAIScript;
import com.fs.starfarer.api.plugins.ShipSystemStatsScript;
public class SystemDefinitionChecks {
 static int checked,negatives;
 static JSONObject read(Path p)throws Exception{return new JSONObject(new String(Files.readAllBytes(p),"UTF-8").replaceAll("(?m)#.*$",""));}
 static void validate(JSONObject d)throws Exception {
  for(String key:new String[]{"id","type","aiType"})if(!d.has(key)||d.getString(key).trim().length()==0)throw new IllegalArgumentException("Required field: "+key);
  if(d.has("statsScript")){if(!d.getString("type").equals("STAT_MOD"))throw new IllegalArgumentException("Incorrect stats system type");if(!ShipSystemStatsScript.class.isAssignableFrom(Class.forName(d.getString("statsScript"))))throw new IllegalArgumentException("Wrong stats script interface");}
  if(d.getString("aiType").equals("CUSTOM")){if(!d.has("aiScript")||d.getString("aiScript").trim().length()==0)throw new IllegalArgumentException("CUSTOM AI requires aiScript");if(!ShipSystemAIScript.class.isAssignableFrom(Class.forName(d.getString("aiScript"))))throw new IllegalArgumentException("Wrong AI interface");}
  if(d.has("aiScript")&&!d.getString("aiType").equals("CUSTOM"))throw new IllegalArgumentException("Custom AI script must use CUSTOM type");
 }
 static void rejects(JSONObject d)throws Exception{try{validate(d);}catch(IllegalArgumentException ex){negatives++;return;}throw new AssertionError("Invalid system definition passed validation");}
 public static void main(String[] args)throws Exception {
  DirectoryStream<Path> files=Files.newDirectoryStream(Paths.get(args[0]),"*.system");
  for(Path p:files){JSONObject d=read(p);validate(d);checked++;if(d.has("aiScript")){JSONObject missingType=new JSONObject(d.toString());missingType.remove("aiType");rejects(missingType);JSONObject missingScript=new JSONObject(d.toString());missingScript.remove("aiScript");rejects(missingScript);}}
  files.close();DirectoryStream<Path> old=Files.newDirectoryStream(Paths.get(args[1]),"*.system");int oldFailures=0;
  for(Path p:old){JSONObject d=read(p);if(d.has("aiScript")){rejects(d);oldFailures++;}}old.close();
  if(checked!=11||oldFailures!=8||negatives!=24)throw new AssertionError("Unexpected system totals");
  System.out.println("PASS: all "+checked+" systems validate, both script interfaces resolve, and "+negatives+" negative checks reject omissions (including all 8 original broken definitions).");
 }
}
