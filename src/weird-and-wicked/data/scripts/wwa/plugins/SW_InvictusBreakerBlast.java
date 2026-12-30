package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.List;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * The Invictus Breaker's second charge, stuck to the hull where the torpedo hit. After DELAY
 * seconds it deals DAMAGE high-explosive damage at that spot and then HULL_FRACTION of the
 * ship's maximum hull straight to its hull (armor and shields don't stop this part).
 */
public class SW_InvictusBreakerBlast extends BaseEveryFrameCombatPlugin {

    public static final float DELAY = 1f;
    public static final float DAMAGE = 2000f;
    public static final float HULL_FRACTION = 0.5f;

    private static final Color GLOW = new Color(170, 140, 255, 255);
    private static final Color BLAST = new Color(255, 120, 90, 255);

    private final ShipAPI ship;
    private final ShipAPI source;
    /** Hit point in the ship's own frame, so the charge rides along as the ship moves and turns. */
    private final Vector2f offset;
    private float timer = 0f;
    private float fx = 0f;

    public SW_InvictusBreakerBlast(ShipAPI ship, ShipAPI source, Vector2f point) {
        this.ship = ship;
        this.source = source;
        Vector2f rel = Vector2f.sub(point, ship.getLocation(), null);
        this.offset = VectorUtils.rotate(rel, -ship.getFacing(), new Vector2f());
    }

    private Vector2f worldPoint() {
        Vector2f p = VectorUtils.rotate(offset, ship.getFacing(), new Vector2f());
        return Vector2f.add(p, ship.getLocation(), p);
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;

        if (!SW_Util.isLive(ship) || !engine.isEntityInPlay(ship)) {
            engine.removePlugin(this);
            return;
        }

        Vector2f at = worldPoint();
        timer += amount;
        if (timer < DELAY) {
            fx += amount;
            if (fx > 0.1f) {
                fx = 0f;
                engine.addHitParticle(at, ship.getVelocity(), 30f + 50f * timer / DELAY, 1f, 0.15f, GLOW);
            }
            return;
        }
        engine.removePlugin(this);

        engine.applyDamage(ship, at, DAMAGE, DamageType.HIGH_EXPLOSIVE, 0f, true, false, source, true);

        if (SW_Util.isLive(ship)) {
            float hullDamage = ship.getMaxHitpoints() * HULL_FRACTION;
            if (ship.getHitpoints() > hullDamage) {
                ship.setHitpoints(ship.getHitpoints() - hullDamage);
                engine.addFloatingDamageText(at, hullDamage, BLAST, ship, source);
            } else {
                // Lethal: go through the damage system so the kill is counted normally.
                engine.applyDamage(ship, at, ship.getHitpoints() * 10f + 2000f, DamageType.ENERGY, 0f, true, false, source, true);
            }
        }

        engine.spawnExplosion(at, ship.getVelocity(), BLAST, 300f, 1f);
        engine.spawnExplosion(at, ship.getVelocity(), GLOW, 150f, 0.6f);
        for (int i = 0; i < 25; i++) {
            engine.addHitParticle(at, MathUtils.getRandomPointInCircle(ship.getVelocity(), 300f), 10f, 1f, 0.5f, BLAST);
        }
        Global.getSoundPlayer().playSound("WWA_Photon_Explode", 0.8f, 1f, at, ship.getVelocity());
    }
}
