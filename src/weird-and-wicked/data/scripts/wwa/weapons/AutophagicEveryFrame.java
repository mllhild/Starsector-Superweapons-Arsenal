package data.scripts.wwa.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import java.awt.Color;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Autophagic Mass Driver: no ammo reserve. When the magazine runs dry it refills at once
 * by tearing a flat amount of hull off the firing ship. The cost is the same on every
 * hull, so it hurts a destroyer far more than a capital.
 * There is no safety cutoff: keep firing and it will eat the ship. If the reload costs
 * more hull than the ship has left, the ship is destroyed by its own gun.
 */
public class AutophagicEveryFrame implements EveryFrameWeaponEffectPlugin {

    /** Hull points consumed per full magazine. Flat on purpose. */
    public static final float HULL_COST_PER_RELOAD = 500f;

    private static final Color SPARK_COLOR = new Color(255, 150, 60, 255);
    private static final Color TEXT_COLOR = new Color(255, 90, 60, 255);

    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (engine.isPaused()) return;
        ShipAPI ship = weapon.getShip();
        if (ship == null || !ship.isAlive() || ship.isHulk()) return;

        if (weapon.getAmmo() > 0) return;

        float hull = ship.getHitpoints();
        Vector2f loc = weapon.getLocation();
        weapon.setAmmo(weapon.getMaxAmmo());

        if (hull - HULL_COST_PER_RELOAD <= 0f) {
            // The gun eats the last of the ship. Kill it through the normal damage path so the
            // game handles the explosion and the hulk, instead of leaving a ship at 0 hull.
            ship.setHitpoints(1f);
            engine.applyDamage(ship, loc, 100000f, DamageType.ENERGY, 0f, true, false, ship, true);
        } else {
            ship.setHitpoints(hull - HULL_COST_PER_RELOAD);
        }

        engine.addFloatingText(loc, "-" + (int) HULL_COST_PER_RELOAD + " hull", 24f, TEXT_COLOR, ship, 0.5f, 1f);
        // Plating sucked into the breech: sparks fly inwards toward the mount.
        for (int i = 0; i < 14; i++) {
            Vector2f from = MathUtils.getRandomPointOnCircumference(loc, MathUtils.getRandomNumberInRange(30f, 60f));
            Vector2f vel = Vector2f.sub(loc, from, null);
            vel.scale(2.5f);
            Vector2f.add(vel, ship.getVelocity(), vel);
            engine.addHitParticle(from, vel, MathUtils.getRandomNumberInRange(4f, 9f), 1f, 0.4f, SPARK_COLOR);
        }
        Global.getSoundPlayer().playSound("WWA_Gauss_Explode", 0.6f, 0.5f, loc, ship.getVelocity());
    }
}
