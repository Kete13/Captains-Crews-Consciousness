package kete.fo;

import java.nio.file.*;
import org.json.JSONObject;

/** The .version file (Version Checker and TriOS install links) must always match mod_info.json and be registered. */
public class VersionFileTests {
 static int checks;
 static void ok(boolean v,String why){checks++;if(!v)throw new AssertionError(why);}
 static String read(String p)throws Exception{return new String(Files.readAllBytes(Paths.get(p)),"UTF-8");}
 public static void main(String[] a)throws Exception{
  JSONObject info=new JSONObject(read("mod_info.json")),ver=new JSONObject(read("Captains-Crews-Consciousness.version"));
  JSONObject v=ver.getJSONObject("modVersion");
  ok((v.getInt("major")+"."+v.getInt("minor")+"."+v.getInt("patch")).equals(info.getString("version")),"the .version file says "+v+" but mod_info.json says "+info.getString("version"));
  ok(info.getString("name").equals(ver.getString("modName")),"mod names match");
  ok(ver.getString("masterVersionFile").startsWith("https://raw.githubusercontent.com/Kete13/Captains-Crews-Consciousness/main/")&&ver.getString("masterVersionFile").endsWith("Captains-Crews-Consciousness.version"),"the master file is the raw copy on main");
  ok(ver.getString("directDownloadURL").contains(info.getString("version")),"the download link names the current version");
  String csv=read("data/config/version/version_files.csv");
  ok(csv.startsWith("version file")&&csv.contains("Captains-Crews-Consciousness.version"),"the version file is registered for Version Checker");
  String cl=read("documentation/CHANGELOG.txt");ok(cl.startsWith(info.getString("version")+" - "),"the changelog's newest section is this version");
  System.out.println("PASS: "+checks+" version file checks");
 }
}
