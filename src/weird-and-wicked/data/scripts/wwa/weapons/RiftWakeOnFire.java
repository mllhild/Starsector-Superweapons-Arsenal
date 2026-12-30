package data.scripts.wwa.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_RiftWakeManager;
import java.awt.Color;
import java.util.List;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Rift Wake torpedoes (small rack and medium launcher): a slow, unguided, tough torpedo that
 * drags a seam of slowing wake behind it. The wake only starts ARM_DISTANCE past the firing
 * ship's hull, so it doesn't catch its own launcher. The torpedo glows crimson while it is
 * laying wake. What it does when it hits a ship is RiftWakeOnHit.
 */
public class RiftWakeOnFire implements OnFireEffectPlugin {

    public static final float ARM_DISTANCE = 150f;
    private static final Color GLOW = new Color(255, 40, 90, 255);

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        ShipAPI ship = weapon.getShip();
        float arm = (ship != null ? ship.getCollisionRadius() : 0f) + ARM_DISTANCE;
        SW_RiftWakeManager.track(proj, SW_RiftWakeManager.RIFT, ship, arm);
        if (proj instanceof MissileAPI) engine.addPlugin(new Glow((MissileAPI) proj));
    }

    /** Glow while the wake is being laid. */
    private static class Glow extends BaseEveryFrameCombatPlugin {
        private final MissileAPI missile;
        private float fx = 0f;
        private boolean lit = false;

        Glow(MissileAPI missile) {
            this.missile = missile;
        }

        @Override
        public void advance(float amount, List events) {
            CombatEngineAPI engine = Global.getCombatEngine();
            if (engine == null || engine.isPaused()) return;
            if (!engine.isEntityInPlay(missile) || missile.didDamage() || missile.isFading() || missile.isFizzling()) {
                engine.removePlugin(this);
                return;
            }
            if (!SW_RiftWakeManager.isLaying(missile)) return;
            if (!lit) {
                lit = true;
                engine.addHitParticle(missile.getLocation(), missile.getVelocity(), 120f, 1f, 0.3f, GLOW);
                Global.getSoundPlayer().playSound("system_phase_cloak_activate", 0.6f, 0.6f, missile.getLocation(), missile.getVelocity());
            }
            missile.setJitter(this, new Color(255, 40, 90, 90), 1f, 3, 4f);
            fx += amount;
            if (fx > 0.05f) {
                fx = 0f;
                engine.addHitParticle(missile.getLocation(), missile.getVelocity(), MathUtils.getRandomNumberInRange(40f, 60f),
                        0.8f, 0.15f, GLOW);
                engine.addNegativeParticle(missile.getLocation(), new Vector2f(), 50f, 0.5f, 0.3f, new Color(60, 200, 160, 120));
            }
        }
    }
}
