package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.List;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Carrion Cascade rupture.
 *
 * Watches a ship that was just hit. If it dies within KILL_WINDOW seconds the hit counts as
 * the killing blow: after RUPTURE_DELAY the wreck bursts and launches swarm missiles in
 * evenly spread directions. Each one prefers the nearest ship (any side) roughly in its
 * launch direction and turns hard for the first seconds (SW_CarrionSpawnAI).
 *
 * Count: maxHull / HULL_PER_MISSILE, between MIN and MAX, for a kill by the torpedo
 * (generation 1). A kill by a swarm missile (generation 2) releases half as many, and
 * swarm missiles born from that do not rupture again.
 */
public class SW_CarrionCascade extends BaseEveryFrameCombatPlugin {

    public static final String SPAWN_WEAPON = "sw_carrion_spawn";
    public static final String GEN_KEY = "sw_carrion_gen";
    public static final String BURST_KEY = "sw_carrion_burst";
    public static final int MAX_GENERATION = 2;

    public static final float KILL_WINDOW = 0.35f;
    public static final float RUPTURE_DELAY = 1.5f;
    public static final float HULL_PER_MISSILE = 1500f;
    public static final int MIN_MISSILES = 3;
    public static final int MAX_MISSILES = 12;

    private static final Color THREAD = new Color(255, 230, 90, 255);
    private static final Color ROT = new Color(140, 110, 40, 200);

    private final ShipAPI source;
    private final ShipAPI victim;
    private final int generation;
    private float t = 0f;
    private boolean killed = false;
    private float fx = 0f;

    public SW_CarrionCascade(ShipAPI source, ShipAPI victim, int generation) {
        this.source = source;
        this.victim = victim;
        this.generation = generation;
    }

    public static int generationOf(DamagingProjectileAPI proj) {
        Object g = proj.getCustomData().get(GEN_KEY);
        return g instanceof Integer ? (Integer) g : 0;
    }

    public static int missilesFor(ShipAPI ship, int generation) {
        int n = Math.round(ship.getMaxHitpoints() / HULL_PER_MISSILE);
        n = Math.max(MIN_MISSILES, Math.min(MAX_MISSILES, n));
        if (generation > 1) n = (n + 1) / 2;
        return n;
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;
        t += amount;

        if (!killed) {
            boolean dead = victim.isHulk() || !victim.isAlive();
            if (dead) {
                if (victim.getCustomData().containsKey(BURST_KEY)) {
                    engine.removePlugin(this);
                    return;
                }
                victim.setCustomData(BURST_KEY, true);
                killed = true;
                t = 0f;
                Global.getSoundPlayer().playSound("seeker_fragment_fire", 0.6f, 1f, victim.getLocation(), new Vector2f());
            } else if (t > KILL_WINDOW) {
                engine.removePlugin(this);
            }
            return;
        }

        Vector2f loc = victim.getLocation();
        float r = victim.getCollisionRadius();
        fx += amount;
        while (fx > 0.05f) {
            fx -= 0.05f;
            Vector2f p = MathUtils.getRandomPointInCircle(loc, r * 0.7f);
            engine.addNebulaParticle(p, new Vector2f(victim.getVelocity()), 30f + r * 0.2f, 1.5f, 0.1f, 0.3f, 0.6f, ROT);
            engine.addHitParticle(p, new Vector2f(victim.getVelocity()), 10f + 30f * (t / RUPTURE_DELAY), 1f, 0.15f, THREAD);
        }
        if (t < RUPTURE_DELAY) return;

        rupture(engine, loc, r);
        engine.removePlugin(this);
    }

    private void rupture(CombatEngineAPI engine, Vector2f loc, float r) {
        int n = missilesFor(victim, generation);
        engine.spawnExplosion(loc, new Vector2f(victim.getVelocity()), THREAD, r * 1.2f, 0.8f);
        Global.getSoundPlayer().playSound("mine_explosion", 1f, 1f, loc, new Vector2f());

        float offset = (float) Math.random() * 360f;
        int owner = source != null ? source.getOwner() : victim.getOriginalOwner();
        for (int i = 0; i < n; i++) {
            float angle = offset + i * 360f / n + MathUtils.getRandomNumberInRange(-8f, 8f);
            Vector2f dir = SW_Util.dir(angle);
            Vector2f p = new Vector2f(loc.x + dir.x * r * 0.5f, loc.y + dir.y * r * 0.5f);
            Vector2f vel = new Vector2f(victim.getVelocity().x + dir.x * 150f, victim.getVelocity().y + dir.y * 150f);
            Object o = engine.spawnProjectile(source, null, SPAWN_WEAPON, p, angle, vel);
            if (!(o instanceof MissileAPI)) continue;
            MissileAPI m = (MissileAPI) o;
            m.setOwner(owner);
            m.setCustomData(GEN_KEY, generation);
            m.setMissileAI(new SW_CarrionSpawnAI(m, angle, victim));
        }
    }
}
