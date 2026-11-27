package org.magiclib.paintjobs;
import java.util.*;
public final class MagicPaintjobManager {
 private static final MagicPaintjobManager INSTANCE=new MagicPaintjobManager();
 public static final Set<String> unlocked=new HashSet<String>();public static int calls;
 public static MagicPaintjobManager getInstance(){return INSTANCE;}
 public static List<String> getUnlockedPaintjobIds(){return new ArrayList<String>(unlocked);}
 public static void unlockPaintjob(String id){calls++;unlocked.add(id);}
}

