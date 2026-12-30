package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_Util;
import java.awt.Color;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Abyssal Current Projector. While the beam is firing, every ship and fighter in a cone of
 * HALF_ARC degrees either side of the beam, out to the weapon's range, friend or foe, is
 * moved toward the HOLD point (HOLD x range from the weapon): pulled in from beyond it,
 * pushed out from inside it. Force is FORCE / mass, at most MAX_ACCEL, so fighters and
 * frigates are flung and capitals barely drift. Stations and modules are not moved.
 */
public class CurrentEveryFrame implements EveryFrameWeaponEffectPlugin {

    public static final float HALF_ARC = 25f;
    public static final float HOLD = 0.55f;
    public static final float FORCE = 80000f;
    public static final float MAX_ACCEL = 500f;

    private float fx = 0f;

    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (engine.isPaused() || !weapon.isFiring() || weapon.getChargeLevel() < 1f) return;
        ShipAPI ship = weapon.getShip();
        if (ship == null) return;
        Vector2f origin = weapon.getLocation();
        float angle = weapon.getCurrAngle();
        float range = weapon.getRange();
        float hold = range * HOLD;

        for (ShipAPI s : CombatUtils.getShipsWithinRange(origin, range)) {
            if (s == ship || !SW_Util.isMovable(s)) continue;
            float a = VectorUtils.getAngle(origin, s.getLocation());
            if (Math.abs(MathUtils.getShortestRotation(angle, a)) > HALF_ARC) continue;
            float d = MathUtils.getDistance(origin, s.getLocation());
            Vector2f out = Vector2f.sub(s.getLocation(), origin, null);
            // Strength rises with distance from the hold point, so ships settle there.
            float k = Math.min(1f, Math.abs(d - hold) / (range * 0.25f));
            if (d > hold) out.negate();
            SW_Util.pull(s, out, FORCE * k, MAX_ACCEL * k, amount);
        }

        fx += amount;
        while (fx > 0.05f) {
            fx -= 0.05f;
            float a = angle + MathUtils.getRandomNumberInRange(-HALF_ARC, HALF_ARC);
            float r = MathUtils.getRandomNumberInRange(0.15f, 1f) * range;
            Vector2f p = MathUtils.getPointOnCircumference(origin, r, a);
            Vector2f toHold = Vector2f.sub(MathUtils.getPointOnCircumference(origin, hold, a), p, null);
            toHold.scale(0.8f);
            engine.addNegativeNebulaParticle(p, toHold, 60f, 1.4f, 0.2f, 0.3f, 0.8f, new Color(50, 200, 220, 60));
        }
    }
}
