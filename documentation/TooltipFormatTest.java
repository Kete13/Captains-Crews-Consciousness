import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
public class TooltipFormatTest {
 public static void main(String[] args)throws Exception {
  int oldFailures=0,passed=0;
  for(Path file:Files.newDirectoryStream(Paths.get("build/tooltips_before"),"*.txt")){
   String old=new String(Files.readAllBytes(file),StandardCharsets.UTF_8);
   try{String.format(Locale.UK,old);}catch(IllegalFormatException e){oldFailures++;System.out.println("REPRODUCED "+file.getFileName()+": "+e.getClass().getSimpleName());}
   String fixed=new String(Files.readAllBytes(Paths.get("build/tooltips_after").resolve(file.getFileName())),StandardCharsets.UTF_8);
   String rendered=String.format(Locale.UK,fixed);
   if(!rendered.equals(old))throw new AssertionError("Visible tooltip changed: "+file.getFileName());
   passed++;
  }
  if(oldFailures==0 || passed!=11)throw new AssertionError("Expected reproduction and all 11 hullmods");
  System.out.println("PASS: reproduced "+oldFailures+" invalid original descriptions; all "+passed+" fixed descriptions format correctly and preserve visible text.");
 }
}
