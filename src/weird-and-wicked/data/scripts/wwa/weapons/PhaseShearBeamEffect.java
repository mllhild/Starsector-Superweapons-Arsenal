package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.BeamAPI;
import com.fs.starfarer.api.combat.BeamEffectPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Phase Shear Lance.
 *  - On a raised shield: the beam's shield damage is hard flux, and BLEED of the beam's
 *    listed damage per second also goes through the shield as energy damage to armor/hull
 *    (applied in TICK-second chunks, so armor still matters).
 *  - On anything else (armor, hull, unshielded ships, shields that are down) and on
 *    stations: the beam only deals OFF_SHIELD_MULT of its damage.
 */
public class PhaseShearBeamEffect implements BeamEffectPlugin {

    public static final float BLEED = 0.4f;
    public static final float OFF_SHIELD_MULT = 0.3f;
    public static final float TICK = 0.5f;

    private static final Color SHEAR = new Color(200, 120, 255, 255);

    private float bleedBank = 0f;
    private float tick = 0f;

    @Override
    public void advance(float amount, CombatEngineAPI engine, BeamAPI beam) {
        if (engine.isPaused()) return;
        CombatEntityAPI target = beam.getDamageTarget();
        boolean shieldHit = false;
        boolean station = false;
        if (target instanceof ShipAPI) {
            ShipAPI ship = (ShipAPI) target;
            ShieldAPI shield = ship.getShield();
            shieldHit = shield != null && shield.isOn() && shield.isWithinArc(beam.getTo());
            station = ship.isStation() || ship.isStationModule();
        }

        beam.getDamage().setForceHardFlux(shieldHit);
        boolean ordinary = target != null && !(target instanceof ShipAPI);
        if (station || (!shieldHit && !ordinary)) {
            beam.getDamage().setMultiplier(OFF_SHIELD_MULT);
        } else {
            beam.getDamage().setMultiplier(1f);
        }

        if (!shieldHit || station || beam.getBrightness() < 0.99f) {
            bleedBank = 0f;
            tick = 0f;
            return;
        }

        // Base damage per second, before the multiplier set above.
        float dps = beam.getWeapon().getDamage().getDamage();
        bleedBank += dps * BLEED * amount;
        tick += amount;
        if (tick < TICK) return;
        tick = 0f;

        // The bleed lands on the hull behind the shield, a little further along the beam.
        Vector2f dir = new Vector2f(beam.getTo().x - beam.getFrom().x, beam.getTo().y - beam.getFrom().y);
        if (dir.lengthSquared() > 0f) dir.normalise();
        float depth = Math.min(target.getCollisionRadius() * 0.5f, 60f);
        Vector2f point = new Vector2f(beam.getTo().x + dir.x * depth, beam.getTo().y + dir.y * depth);
        if (MathUtils.getDistance(point, target.getLocation()) > target.getCollisionRadius()) {
            point = new Vector2f(target.getLocation());
        }
        engine.applyDamage(target, point, bleedBank, DamageType.ENERGY, 0f, true, false, beam.getSource());
        engine.addHitParticle(point, target.getVelocity(), 40f, 0.8f, 0.25f, SHEAR);
        bleedBank = 0f;
    }
}
