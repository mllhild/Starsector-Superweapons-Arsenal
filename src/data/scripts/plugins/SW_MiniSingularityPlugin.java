package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.List;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * A small, harmless-looking singularity left behind by an Invictus Breaker impact.
 * For DURATION seconds it drags fighters and missiles (of any side) within RADIUS toward
 * its centre. It does no damage itself and doesn't move ships.
 */
public class SW_MiniSingularityPlugin extends BaseEveryFrameCombatPlugin {

    public static final float RADIUS = 400f;
    public static final float DURATION = 2f;
    /** Pull acceleration in units per second squared at the centre, falling off linearly. */
    public static final float PULL = 900f;

    private static final Color CORE = new Color(120, 100, 255, 255);
    private static final Color DARK = new Color(20, 10, 40, 255);

    private final Vector2f loc;
    private float elapsed = 0f;
    private float fx = 0f;

    private SW_MiniSingularityPlugin(Vector2f loc) {
        this.loc = new Vector2f(loc);
    }

    public static void spawn(CombatEngineAPI engine, Vector2f loc, ShipAPI source) {
        engine.addPlugin(new SW_MiniSingularityPlugin(loc));
        engine.addNegativeParticle(loc, new Vector2f(), 200f, 1f, DURATION, DARK);
        engine.spawnExplosion(loc, new Vector2f(), CORE, 150f, 0.6f);
        Global.getSoundPlayer().playSound("Blackhole_Implode", 1.3f, 0.7f, loc, new Vector2f());
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;
        elapsed += amount;
        if (elapsed > DURATION) {
            engine.removePlugin(this);
            return;
        }

        for (ShipAPI s : CombatUtils.getShipsWithinRange(loc, RADIUS)) {
            if (s.isFighter() && SW_Util.isLive(s)) pull(s.getLocation(), s.getVelocity(), amount);
        }
        for (MissileAPI m : CombatUtils.getMissilesWithinRange(loc, RADIUS)) {
            pull(m.getLocation(), m.getVelocity(), amount);
        }

        fx += amount;
        while (fx > 0.05f) {
            fx -= 0.05f;
            Vector2f p = MathUtils.getRandomPointOnCircumference(loc, RADIUS * 0.6f);
            Vector2f v = Vector2f.sub(loc, p, null);
            v.scale(1.5f);
            engine.addSmoothParticle(p, v, 8f, 1f, 0.4f, CORE);
        }
    }

    private void pull(Vector2f at, Vector2f vel, float amount) {
        Vector2f d = Vector2f.sub(loc, at, null);
        float dist = d.length();
        if (dist < 5f) return;
        float strength = PULL * (1f - dist / RADIUS) * amount;
        d.scale(strength / dist);
        Vector2f.add(vel, d, vel);
    }
}
