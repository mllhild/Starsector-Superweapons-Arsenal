package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import data.scripts.plugins.SW_Util;
import java.awt.Color;
import org.lazywizard.lazylib.CollisionUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Deep Bore Cannon.
 *  - Armor or hull hit: the slug keeps boring along its line of flight. Every SEGMENT units
 *    it travels inside the target's hull it deals SEGMENT_DAMAGE high explosive damage at
 *    that point, up to MAX_SEGMENTS. Long ships take many hits, frigates take one or two.
 *  - Shield hit: the slug punches through the shield and detonates on the plating behind it
 *    for SHIELD_BREACH_DAMAGE high explosive damage (no boring).
 */
public class DeepBoreOnHit implements OnHitEffectPlugin {

    public static final float SEGMENT = 50f;
    public static final float SEGMENT_DAMAGE = 250f;
    public static final int MAX_SEGMENTS = 14;
    public static final float SHIELD_BREACH_DAMAGE = 600f;

    private static final Color GLOW = new Color(255, 140, 60, 255);
    private static final Vector2f ZERO = new Vector2f();

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI damageResult, CombatEngineAPI engine) {
        if (!(target instanceof ShipAPI)) return;
        ShipAPI ship = (ShipAPI) target;
        if (!ship.isAlive() || ship.isHulk()) return;

        Vector2f dir = SW_Util.dir(proj.getFacing());

        if (shieldHit) {
            // March along the flight line until we reach the hull under the shield.
            Vector2f p = new Vector2f(point);
            for (int i = 0; i < 40; i++) {
                if (CollisionUtils.isPointWithinBounds(p, ship)) break;
                p.x += dir.x * 15f;
                p.y += dir.y * 15f;
            }
            if (!CollisionUtils.isPointWithinBounds(p, ship)) {
                p = CollisionUtils.getNearestPointOnBounds(point, ship);
            }
            engine.applyDamage(ship, p, SHIELD_BREACH_DAMAGE, DamageType.HIGH_EXPLOSIVE, 0f, false, false, proj.getSource(), true);
            engine.spawnExplosion(p, ZERO, GLOW, 90f, 0.6f);
            Global.getSoundPlayer().playSound("Gauss_Explode", 1.2f, 0.7f, p, ZERO);
            return;
        }

        Vector2f p = new Vector2f(point);
        int hits = 0;
        // Small first step so the first segment lands just inside the hit point.
        for (int step = 1; step <= MAX_SEGMENTS * 3 && hits < MAX_SEGMENTS; step++) {
            p.x += dir.x * SEGMENT;
            p.y += dir.y * SEGMENT;
            if (!CollisionUtils.isPointWithinBounds(p, ship)) break;
            engine.applyDamage(ship, p, SEGMENT_DAMAGE, DamageType.HIGH_EXPLOSIVE, 0f, false, false, proj.getSource(), true);
            engine.addHitParticle(p, ship.getVelocity(), 60f, 1f, 0.3f + hits * 0.03f, GLOW);
            hits++;
        }
        if (hits > 0) {
            engine.spawnExplosion(p, ship.getVelocity(), GLOW, 70f, 0.5f);
            Global.getSoundPlayer().playSound("Gauss_Explode", 0.9f, 0.6f, point, ZERO);
        }
    }
}
