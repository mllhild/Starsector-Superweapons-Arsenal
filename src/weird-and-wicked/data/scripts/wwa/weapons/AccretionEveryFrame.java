package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.lazywizard.lazylib.MathUtils;

/**
 * Accretion Driver: a slug's damage grows with the distance it has flown.
 * At the muzzle it deals MIN_MULT of its listed damage, rising linearly to MAX_MULT
 * after RAMP_DISTANCE units. Range bonuses let it fly further and so hit harder.
 */
public class AccretionEveryFrame implements EveryFrameWeaponEffectPlugin {

    public static final float MIN_MULT = 0.25f;
    public static final float MAX_MULT = 2f;
    public static final float RAMP_DISTANCE = 2000f;

    private static final Color TRAIL = new Color(120, 200, 255, 255);

    /** Projectile -> its damage before scaling. */
    private final Map<DamagingProjectileAPI, Float> base = new HashMap<>();

    public static float multAt(float distance) {
        float t = Math.max(0f, distance / RAMP_DISTANCE);
        return MIN_MULT + (MAX_MULT - MIN_MULT) * t;
    }

    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (engine.isPaused()) return;

        for (DamagingProjectileAPI p : engine.getProjectiles()) {
            if (p.getWeapon() != weapon || base.containsKey(p)) continue;
            base.put(p, p.getDamageAmount());
        }

        Iterator<Map.Entry<DamagingProjectileAPI, Float>> it = base.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<DamagingProjectileAPI, Float> e = it.next();
            DamagingProjectileAPI p = e.getKey();
            if (!engine.isEntityInPlay(p) || p.didDamage()) {
                it.remove();
                continue;
            }
            float mult = multAt(MathUtils.getDistance(p.getSpawnLocation(), p.getLocation()));
            p.setDamageAmount(e.getValue() * mult);
            if (Math.random() < 0.5f) {
                engine.addHitParticle(p.getLocation(), p.getVelocity(), 10f + 25f * mult, 0.3f + 0.3f * mult, 0.1f, TRAIL);
            }
        }
    }
}
