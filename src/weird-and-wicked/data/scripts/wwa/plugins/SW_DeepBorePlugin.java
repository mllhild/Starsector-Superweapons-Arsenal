package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.List;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * A Deep Bore slug eating its way through a hull. It starts where the slug hit and moves
 * along the slug's line of flight at BORE_SPEED, which is far slower than the slug flew, so
 * you can watch it chew through the ship. Every `segment` units it deals `damage` high
 * explosive damage at its head. It stops after `maxSegments`, or when it comes out the
 * other side, or when the ship dies.
 *
 * Position and heading are kept in the ship's own frame, so the bore follows the ship as it
 * moves and turns.
 */
public class SW_DeepBorePlugin extends BaseEveryFrameCombatPlugin {

    /** Units per second the bore head moves through the hull. */
    public static final float BORE_SPEED = 200f;

    private static final Color GLOW = new Color(255, 140, 60, 255);
    private static final Color SPARK = new Color(255, 210, 140, 255);

    private final ShipAPI ship;
    private final ShipAPI source;
    private final Vector2f startLocal;
    private final float headingLocal;
    private final float segment;
    private final float damage;
    private final int maxSegments;

    private float travelled = 0f;
    private int hits = 0;
    private float fx = 0f;

    public SW_DeepBorePlugin(ShipAPI ship, ShipAPI source, Vector2f hitPoint, float facing,
                             float segment, float damage, int maxSegments) {
        this.ship = ship;
        this.source = source;
        this.startLocal = VectorUtils.rotate(Vector2f.sub(hitPoint, ship.getLocation(), null), -ship.getFacing(), new Vector2f());
        this.headingLocal = facing - ship.getFacing();
        this.segment = segment;
        this.damage = damage;
        this.maxSegments = maxSegments;
    }

    /** World position of the bore head after `dist` units. */
    private Vector2f head(float dist) {
        Vector2f d = SW_Util.dir(headingLocal);
        Vector2f local = new Vector2f(startLocal.x + d.x * dist, startLocal.y + d.y * dist);
        Vector2f world = VectorUtils.rotate(local, ship.getFacing(), new Vector2f());
        return Vector2f.add(world, ship.getLocation(), world);
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;
        if (!SW_Util.isLive(ship) || !engine.isEntityInPlay(ship) || hits >= maxSegments) {
            finish(engine);
            return;
        }

        travelled += BORE_SPEED * amount;
        Vector2f at = head(travelled);
        if (!CollisionUtils.isPointWithinBounds(at, ship)) {
            // The hit point sits right on the hull's edge, so allow a few units to get inside.
            if (travelled > 20f) finish(engine);
            return;
        }

        // Glowing head and a trail of sparks while it bores.
        fx += amount;
        if (fx > 0.04f) {
            fx = 0f;
            engine.addHitParticle(at, ship.getVelocity(), MathUtils.getRandomNumberInRange(35f, 55f), 1f, 0.25f, GLOW);
            Vector2f sparkVel = MathUtils.getRandomPointInCircle(ship.getVelocity(), 120f);
            engine.addHitParticle(at, sparkVel, 6f, 1f, 0.4f, SPARK);
            engine.addSmokeParticle(at, ship.getVelocity(), 25f, 0.3f, 0.8f, new Color(90, 70, 60, 120));
        }

        while (hits < maxSegments && travelled >= (hits + 1) * segment) {
            hits++;
            Vector2f p = head(hits * segment);
            engine.applyDamage(ship, p, damage, DamageType.HIGH_EXPLOSIVE, 0f, false, false, source, hits == 1);
            engine.addHitParticle(p, ship.getVelocity(), 70f, 1f, 0.35f, GLOW);
            Global.getSoundPlayer().playSound("WWA_Gauss_Explode", 1.4f, 0.25f, p, ship.getVelocity());
        }
    }

    private void finish(CombatEngineAPI engine) {
        engine.removePlugin(this);
        if (hits > 0 && SW_Util.isLive(ship)) {
            Vector2f p = head(Math.min(travelled, hits * segment));
            engine.spawnExplosion(p, ship.getVelocity(), GLOW, 70f, 0.5f);
            Global.getSoundPlayer().playSound("WWA_Gauss_Explode", 0.9f, 0.6f, p, ship.getVelocity());
        }
    }
}
