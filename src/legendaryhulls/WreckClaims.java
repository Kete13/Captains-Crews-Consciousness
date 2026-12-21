package legendaryhulls;
import java.util.*;
/**
 * Decides which captain is voiced when several react to the same wreck: the first one that has a recording for its
 * line. Captains without a recording never claim the wreck, so an unvoiced captain can't silence a voiced one.
 * Keys are held weakly, so wrecks from finished battles are forgotten.
 */
final class WreckClaims {
 private static final Map<Object,Boolean> CLAIMED=new WeakHashMap<Object,Boolean>();
 private WreckClaims(){}
 /** True if this line should be voiced for {@code wreck}: it has a recording and no other captain has claimed the wreck yet. */
 static synchronized boolean claim(Object wreck,boolean recorded){
  if(wreck==null)return true;
  if(!recorded||CLAIMED.containsKey(wreck))return false;
  CLAIMED.put(wreck,Boolean.TRUE);
  return true;
 }
 static synchronized void clear(){CLAIMED.clear();}
}
