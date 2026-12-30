package data.scripts.wwa.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import com.fs.starfarer.api.loading.DamagingExplosionSpec;
import data.scripts.wwa.plugins.SW_CarrionCascade;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;

/**
 * Carrion Cascade (the torpedo and every copy of it a wreck releases).
 *
 * The torpedo itself hits for its high explosive damage (500), then bursts into a
 * fragmentation blast of FRAG_MULT times that (7,500), which cracks hull and cleans up
 * whatever the first hit stripped. If the hit kills a ship, the wreck ruptures and releases
 * a new swarm of copies (SW_CarrionCascade). Copies carry the same damage.
 */
public class CarrionOnHit implements OnHitEffectPlugin {

    /** Fragmentation blast = FRAG_MULT x the torpedo's HE damage (500 x 15 = 7,500). */
    public static final float FRAG_MULT = 15f;
    public static final float FRAG_RADIUS = 120f;
    public static final float FRAG_CORE = 70f;

    private static final Color FRAG = new Color(255, 200, 80, 255);
    private static final Color FRAG_CORE_COLOR = new Color(255, 240, 180, 255);

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI result, CombatEngineAPI engine) {
        float frag = proj.getDamageAmount() * FRAG_MULT;
        DamagingExplosionSpec spec = new DamagingExplosionSpec(0.1f, FRAG_RADIUS, FRAG_CORE, frag, frag * 0.5f,
                CollisionClass.PROJECTILE_NO_FF, CollisionClass.PROJECTILE_FIGHTER,
                4f, 6f, 0.8f, 40, FRAG, FRAG_CORE_COLOR);
        spec.setDamageType(DamageType.FRAGMENTATION);
        spec.setShowGraphic(true);
        engine.spawnDamagingExplosion(spec, proj.getSource(), point, false);
        Global.getSoundPlayer().playSound("mine_explosion", 1.2f, 0.8f, point, new Vector2f());

        if (!(target instanceof ShipAPI)) return;
        ShipAPI ship = (ShipAPI) target;
        if (ship.isFighter() || ship.isStation() || ship.isStationModule()) return;
        int gen = SW_CarrionCascade.generationOf(proj);
        engine.addPlugin(new SW_CarrionCascade(proj.getSource(), ship, gen + 1, proj.getDamageAmount()));
    }
}
