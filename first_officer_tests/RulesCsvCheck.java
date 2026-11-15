import com.fs.starfarer.api.util.Misc;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.*;
import org.json.*;
public class RulesCsvCheck {
 public static void main(String[] args)throws Exception {
  com.fs.starfarer.api.Global.setSettings((com.fs.starfarer.api.SettingsAPI)Proxy.newProxyInstance(RulesCsvCheck.class.getClassLoader(),new Class<?>[]{com.fs.starfarer.api.SettingsAPI.class},(p,m,a)->{if(m.getReturnType()==float.class)return 0f;if(m.getReturnType()==int.class)return 0;if(m.getReturnType()==boolean.class)return false;return null;}));
  String text=new String(Files.readAllBytes(Paths.get(args[0])),StandardCharsets.UTF_8);
  Class<?> parser=Class.forName("com.fs.starfarer.loading.G");
  Method parse=parser.getMethod("o00000",String.class);
  JSONArray rows=(JSONArray)parse.invoke(null,text);
  int lines=0;
  for(int i=0;i<rows.length();i++){
   JSONObject row=rows.getJSONObject(i);String id=row.optString("id");
   if(id.isEmpty()||id.startsWith("#"))continue;
   for(String key:new String[]{"conditions","script"}){
    String cell=row.optString(key,"").replace("\r","").trim();
    for(String line:cell.split("\n")){line=line.trim();if(line.isEmpty()||line.startsWith("#"))continue;
     try{Misc.tokenize(line);lines++;}catch(Exception ex){throw new RuntimeException(id+" / "+key+" parsed as ["+cell+"]",ex);}
    }
   }
  }
  if(rows.length()!=6)throw new AssertionError("Expected six rules, got "+rows.length());
  System.out.println("PASS: actual Starsector CSV loader and tokenizer parsed "+rows.length()+" rules / "+lines+" expressions");
 }
}

