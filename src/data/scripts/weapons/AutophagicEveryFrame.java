package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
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
 * It refuses to reload if that would leave the ship below MIN_HULL_FRACTION.
 */
public class AutophagicEveryFrame implements EveryFrameWeaponEffectPlugin {

    /** Hull points consumed per full magazine. Flat on purpose. */
    public static final float HULL_COST_PER_RELOAD = 500f;
    /** Will not reload if the ship would end up below this fraction of max hull. */
    public static final float MIN_HULL_FRACTION = 0.2f;

    private static final Color SPARK_COLOR = new Color(255, 150, 60, 255);
    private static final Color TEXT_COLOR = new Color(255, 90, 60, 255);

    private boolean warned = false;

    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (engine.isPaused()) return;
        ShipAPI ship = weapon.getShip();
        if (ship == null || !ship.isAlive() || ship.isHulk()) return;

        if (weapon.getAmmo() > 0) {
            warned = false;
            return;
        }

        float hull = ship.getHitpoints();
        float floor = ship.getMaxHitpoints() * MIN_HULL_FRACTION;
        Vector2f loc = weapon.getLocation();

        if (hull - HULL_COST_PER_RELOAD < floor) {
            if (!warned && ship == engine.getPlayerShip()) {
                engine.addFloatingText(loc, "Hull too low to reload", 24f, TEXT_COLOR, ship, 0.5f, 1f);
            }
            warned = true;
            return;
        }

        ship.setHitpoints(hull - HULL_COST_PER_RELOAD);
        weapon.setAmmo(weapon.getMaxAmmo());

        engine.addFloatingText(loc, "-" + (int) HULL_COST_PER_RELOAD + " hull", 24f, TEXT_COLOR, ship, 0.5f, 1f);
        // Plating sucked into the breech: sparks fly inwards toward the mount.
        for (int i = 0; i < 14; i++) {
            Vector2f from = MathUtils.getRandomPointOnCircumference(loc, MathUtils.getRandomNumberInRange(30f, 60f));
            Vector2f vel = Vector2f.sub(loc, from, null);
            vel.scale(2.5f);
            Vector2f.add(vel, ship.getVelocity(), vel);
            engine.addHitParticle(from, vel, MathUtils.getRandomNumberInRange(4f, 9f), 1f, 0.4f, SPARK_COLOR);
        }
        Global.getSoundPlayer().playSound("Gauss_Explode", 0.6f, 0.5f, loc, ship.getVelocity());
    }
}
