package legendaryhulls;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignEngineLayers;
import com.fs.starfarer.api.combat.ViewportAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.impl.campaign.BaseCustomEntityPlugin;

/** Draws a mission marker's own artwork, the same way the Convergence mist draws its sprites. */
public class MarkerPlugin extends BaseCustomEntityPlugin {
 private transient SpriteAPI sprite;
 private transient String drawnType;
 private static final java.util.Set<String> LOGGED=new java.util.HashSet<String>();
 @Override public void render(CampaignEngineLayers layer,ViewportAPI viewport){
  try{
   if(layer!=CampaignEngineLayers.STATIONS||entity==null||viewport==null)return;
   String type=entity.getCustomEntityType();
   if(sprite==null||drawnType==null||!drawnType.equals(type)){
    String id=MissionMarkers.artId(type);
    sprite=id==null?null:Global.getSettings().getSprite("lh_markers",id);
    drawnType=type;
   }
   if(LOGGED.add(type))Global.getLogger(MarkerPlugin.class).info("Marker plugin drawing "+type+" art="+(sprite==null?"none":sprite.getTextureWidth()+"x"+sprite.getTextureHeight())+" at "+entity.getLocation());
   if(sprite==null||sprite.getTextureWidth()<=0f)return;
   float size=192f;
   sprite.setSize(size,size);
   sprite.setAlphaMult(viewport.getAlphaMult());
   sprite.setNormalBlend();
   sprite.renderAtCenter(entity.getLocation().x,entity.getLocation().y);
  }catch(RuntimeException ex){
   Global.getLogger(MarkerPlugin.class).warn("Marker drawing failed: "+ex);
  }
 }
}
