package kete.fo;

import com.fs.starfarer.api.combat.*;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.graphics.SpriteAPI;
import com.fs.starfarer.api.input.InputEventAPI;
import java.util.*;

/** Deployment-only personality paint. Never write campaign variants, tags or shared sprite textures. */
public final class AiLiveryCombat extends BaseEveryFrameCombatPlugin {
    private CombatEngineAPI engine;
    private final Set<ShipAPI> checked = Collections.newSetFromMap(new WeakHashMap<ShipAPI, Boolean>());
    private float delay;

    @Override public void init(CombatEngineAPI engine) {
        this.engine = engine;
        checked.clear();
        delay = 0;
    }

    static String scheme(ShipAPI source, boolean fighter) {
        ShipVariantAPI variant = source.getVariant();
        if (variant != null) {
            for (String tag : variant.getTags()) {
                if (!tag.startsWith("ML_paintjob-")) continue;
                // MagicLib owns the painted ship. Its fighters can inherit the chosen scheme.
                if (fighter) for (String scheme : AiLiveryPlugin.AI_SCHEMES) {
                    if (tag.equals("ML_paintjob-" + AiLiveryPlugin.aiId(source.getHullSpec().getBaseHullId(), scheme)))
                        return scheme;
                }
                return null;
            }
        }
        PersonAPI captain = source.getCaptain();
        if (captain == null || !captain.isAICore()) return null;
        String primary = AiLiveryPlugin.baseScheme(captain.getAICoreId());
        if (primary == null) return AiLiveryPlugin.match(captain.getPortraitSprite());
        // Require an actual personality. A bare core keeps the normal hull.
        if (captain.getMemoryWithoutUpdate() != null &&
            (captain.getMemoryWithoutUpdate().contains(AiPersonality.MEMO)
             || captain.getMemoryWithoutUpdate().contains(AiPersonality.NPC_DONE))) return primary;
        // Legacy saves and standalone portrait assignments may lack CCC markers.
        return AiVariety.temperamentOf(captain.getPortraitSprite()) != null ? primary : null;
    }

    @Override public void advance(float amount, List<InputEventAPI> events) {
        if (engine == null || (delay -= amount) > 0) return;
        delay = 0.15f;
        for (ShipAPI ship : engine.getShips()) {
            if (checked.contains(ship) || ship.getHullSpec() == null) continue;
            ShipAPI source = ship;
            String hull = ship.getHullSpec().getBaseHullId();
            boolean fighter = ship.isFighter();
            if (fighter) {
                String sprite = ship.getHullSpec().getSpriteName();
                if (sprite != null && sprite.endsWith("/flare.png")) hull = "flare";
                else if (sprite != null && sprite.endsWith("/lux.png")) hull = "lux";
                else { checked.add(ship); continue; }
                FighterWingAPI wing = ship.getWing();
                if (wing == null || wing.getSourceShip() == null) continue;
                source = wing.getSourceShip();
            } else if (!AiLiveryPlugin.AI_HULLS.contains(hull)) {
                checked.add(ship);
                continue;
            }
            HullAffinity affinity = fighter ? null : HullAffinity.deployed(ship);
            if (affinity != null) affinity.apply(ship.getMutableStats());
            // Respect a manually selected finish without losing the performance bonus.
            if (affinity != null && ship.getVariant() != null) {
                for (String tag : ship.getVariant().getTags())
                    if (tag.startsWith("ML_paintjob-")) { affinity = null; break; }
            }
            String paint = affinity == null ? scheme(source, fighter) : affinity.sprite();
            checked.add(ship);
            if (paint == null) continue;
            SpriteAPI old = ship.getSpriteAPI();
            if (old == null) continue;
            float w = old.getWidth(), h = old.getHeight(), x = old.getCenterX(), y = old.getCenterY();
            ship.setSprite("ccc_ai", affinity == null ? AiLiveryPlugin.aiId(hull, paint) : paint);
            SpriteAPI painted = ship.getSpriteAPI();
            painted.setSize(w, h);
            painted.setCenter(x, y);
        }
    }
}
