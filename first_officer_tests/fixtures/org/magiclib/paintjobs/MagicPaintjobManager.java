package org.magiclib.paintjobs;
import java.util.*;
public final class MagicPaintjobManager {
 private static final MagicPaintjobManager INSTANCE=new MagicPaintjobManager();
 public static final Set<String> unlocked=new HashSet<String>();public static int calls;
 public static MagicPaintjobManager getInstance(){return INSTANCE;}
 public boolean isPaintjobUnlocked(String id){return unlocked.contains(id);}
 public static void unlockPaintjob(String id){calls++;unlocked.add(id);}
}
