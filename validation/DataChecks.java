package legendaryhulls;
import java.nio.file.*;
import java.util.*;
import org.json.*;
public class DataChecks {
 static String gameComments(String s){StringBuilder out=new StringBuilder();boolean quote=false,escape=false,comment=false;for(int i=0;i<s.length();i++){char c=s.charAt(i);if(comment){if(c=='\n'){comment=false;out.append(c);}continue;}if(quote){out.append(c);if(escape)escape=false;else if(c=='\\')escape=true;else if(c=='"')quote=false;}else if(c=='#')comment=true;else{if(c=='"')quote=true;out.append(c);}}return out.toString();}
 public static void main(String[] args)throws Exception {
  int count=0;Path root=Paths.get(args[0]);
  for(Path p:(Iterable<Path>)Files.walk(root.resolve("data"))::iterator){if(!Files.isRegularFile(p))continue;String name=p.toString();if(name.endsWith(".json")||name.endsWith(".skin")||name.endsWith(".variant")||name.endsWith(".skill")||name.endsWith(".system")){try{new JSONObject(gameComments(new String(Files.readAllBytes(p),"UTF-8")));count++;}catch(Exception ex){throw new RuntimeException(p.toString(),ex);}}}
  for(String encoded:Files.readAllLines(Paths.get(args[1]))){String.format(new String(Base64.getDecoder().decode(encoded),"UTF-8"));}
  if(CaptainRoster.NAMES.length!=46||CaptainRoster.PERSONALITY.length!=46||CaptainRoster.SKILL_ID.length!=46||CaptainRoster.SIGNATURE.length!=46||CaptainRoster.EFFECT.length!=46||CaptainRoster.TITLE.length!=46||CaptainRoster.INTRO.length!=46||CaptainRoster.SKILLS.length!=46||CaptainRoster.DIFFICULTY.length!=46||CaptainRoster.SIGNED_OFF.length!=46||HeroCampaign.HERO.length!=46||HeroCampaign.BASE.length!=46||HeroCampaign.NAME.length!=46||CaptainText.CLASS.length!=46||CaptainText.RELAY.length!=46||CaptainText.TASK.length!=46||CaptainText.SITE.length!=46||CaptainText.DONE.length!=46||CaptainText.PORT.length!=46||CaptainChatter.LINES.length!=46)throw new AssertionError("Roster length mismatch");
  int signoffs=0;for(boolean b:CaptainRoster.SIGNED_OFF)if(b)signoffs++;if(signoffs!=11)throw new AssertionError("Existing signoffs changed");
  for(int i=0;i<46;i++){if(CaptainRoster.SKILLS[i].length!=6||CaptainChatter.LINES[i].length!=8)throw new AssertionError("Skill/chatter length");if(!Files.isRegularFile(root.resolve(LegendaryCaptains.portrait(i))))throw new AssertionError("Missing portrait "+i);}
  System.out.println("PASS: "+count+" game data definitions parsed with Starsector's JSON library; formatter strings and all roster lengths validated.");
 }
}
