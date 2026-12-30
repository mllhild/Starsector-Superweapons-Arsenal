package data.scripts.wwa.plugins;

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
 * the killing blow: after RUPTURE_DELAY the wreck bursts and launches copies of the Carrion
 * torpedo (same weapon, same stats, the same damage as the torpedo that made the kill) in
 * evenly spread directions. Each one prefers the nearest enemy roughly in its launch
 * direction and turns hard for the first seconds (SW_CarrionSpawnAI).
 *
 * Count: one copy per HULL_PER_MISSILE of the wreck's max hull, at least MIN_MISSILES, no
 * upper limit. A kill by a copy ruptures exactly like a kill by the original, so the
 * cascade can keep going as long as it keeps killing. Wrecks over WAVE_HULL max hull let
 * their copies out in waves of WAVE_SIZE, WAVE_INTERVAL seconds apart.
 */
public class SW_CarrionCascade extends BaseEveryFrameCombatPlugin {

    /** The copies are the torpedo itself. (sw_carrion_spawn is no longer used.) */
    public static final String SPAWN_WEAPON = "sw_carrion";
    public static final String GEN_KEY = "sw_carrion_gen";
    public static final String BURST_KEY = "sw_carrion_burst";

    public static final float KILL_WINDOW = 0.35f;
    public static final float RUPTURE_DELAY = 1.5f;
    public static final float HULL_PER_MISSILE = 500f;
    public static final int MIN_MISSILES = 3;
    public static final float WAVE_HULL = 10000f;
    public static final int WAVE_SIZE = 10;
    public static final float WAVE_INTERVAL = 0.6f;

    private static final Color THREAD = new Color(255, 230, 90, 255);
    private static final Color ROT = new Color(140, 110, 40, 200);

    private final ShipAPI source;
    private final ShipAPI victim;
    private final int generation;
    private final float damage;
    private float t = 0f;
    private boolean killed = false;
    private float fx = 0f;
    private int total = -1;
    private int released = 0;
    private float waveTimer = 0f;
    private float offset = 0f;

    public SW_CarrionCascade(ShipAPI source, ShipAPI victim, int generation, float damage) {
        this.source = source;
        this.victim = victim;
        this.generation = generation;
        this.damage = damage;
    }

    public static int generationOf(DamagingProjectileAPI proj) {
        Object g = proj.getCustomData().get(GEN_KEY);
        return g instanceof Integer ? (Integer) g : 0;
    }

    public static int missilesFor(ShipAPI ship) {
        int n = Math.round(ship.getMaxHitpoints() / HULL_PER_MISSILE);
        return Math.max(MIN_MISSILES, n);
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

        if (total < 0) {
            total = missilesFor(victim);
            offset = (float) Math.random() * 360f;
            engine.spawnExplosion(loc, new Vector2f(victim.getVelocity()), THREAD, r * 1.2f, 0.8f);
            Global.getSoundPlayer().playSound("mine_explosion", 1f, 1f, loc, new Vector2f());
            waveTimer = WAVE_INTERVAL; // first wave right away
        }
        boolean waves = victim.getMaxHitpoints() > WAVE_HULL;
        waveTimer += amount;
        if (waveTimer >= WAVE_INTERVAL) {
            waveTimer = 0f;
            int n = waves ? Math.min(WAVE_SIZE, total - released) : total - released;
            release(engine, loc, r, n);
        }
        if (released >= total) engine.removePlugin(this);
    }

    private void release(CombatEngineAPI engine, Vector2f loc, float r, int n) {
        int owner = source != null ? source.getOwner() : victim.getOriginalOwner();
        for (int k = 0; k < n; k++) {
            int i = released++;
            // Spread every copy evenly around the wreck, and stagger the waves.
            float angle = offset + i * 360f / Math.min(total, WAVE_SIZE) + (i / WAVE_SIZE) * 17f
                    + MathUtils.getRandomNumberInRange(-8f, 8f);
            Vector2f dir = SW_Util.dir(angle);
            Vector2f p = new Vector2f(loc.x + dir.x * r * 0.5f, loc.y + dir.y * r * 0.5f);
            Vector2f vel = new Vector2f(victim.getVelocity().x + dir.x * 150f, victim.getVelocity().y + dir.y * 150f);
            Object o = engine.spawnProjectile(source, null, SPAWN_WEAPON, p, angle, vel);
            if (!(o instanceof MissileAPI)) continue;
            MissileAPI m = (MissileAPI) o;
            m.setOwner(owner);
            m.setDamageAmount(damage);
            m.setCustomData(GEN_KEY, generation);
            m.setMissileAI(new SW_CarrionSpawnAI(m, angle, victim));
        }
        if (n > 0) Global.getSoundPlayer().playSound("seeker_fragment_fire", 0.8f, 1f, loc, new Vector2f());
    }
}
