package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Phase minefield. The pod bursts into MINE_COUNT mines (one in the middle, the rest on a
 * ring of RING_RADIUS). The mines sit in phase space: nothing in normal space can touch or
 * shoot them, and they ignore ships in normal space.
 *
 * A mine goes off when any phased ship (any side) comes within TRIGGER_RANGE. Then every
 * phase-capable ship within BLAST_RADIUS (phased or not, any side) is knocked out of phase
 * and overloaded for OVERLOAD_TIME seconds, and takes DAMAGE energy damage that ignores
 * shields. Mines expire after LIFETIME seconds.
 * A mine that goes off can set off its neighbours in the same way only if a phased ship is
 * near them too: there is no chain reaction.
 */
public class SW_PhaseMinefieldPlugin extends SW_BurstTracker {

    public static final int MINE_COUNT = 7;
    public static final float RING_RADIUS = 250f;
    public static final float TRIGGER_RANGE = 200f;
    public static final float BLAST_RADIUS = 350f;
    public static final float OVERLOAD_TIME = 4f;
    public static final float LIFETIME = 60f;
    /** Energy damage to every phase ship caught in a blast. It ignores shields. */
    public static final float DAMAGE = 1500f;
    public static final float EMP_DAMAGE = 1500f;

    private static final Color MINE = new Color(170, 110, 255, 255);
    private static final Color ALERT = new Color(255, 90, 200, 255);

    private final List<Vector2f> mines = new ArrayList<>();
    private float alive = 0f;
    private float fx = 0f;

    public SW_PhaseMinefieldPlugin(DamagingProjectileAPI proj, ShipAPI source, Vector2f aim) {
        super(proj, source, aim);
    }

    public static boolean isPhaseShip(ShipAPI s) {
        ShipSystemAPI cloak = s.getPhaseCloak();
        return s.isPhased() || (cloak != null && cloak.getSpecAPI() != null && cloak.getSpecAPI().isPhaseCloak());
    }

    @Override
    protected boolean onBurst(CombatEngineAPI engine, Burst why, Vector2f loc) {
        if (why == Burst.SHOT_DOWN) return false;
        mines.add(new Vector2f(loc));
        for (int i = 0; i < MINE_COUNT - 1; i++) {
            float a = lastFacing + i * 360f / (MINE_COUNT - 1);
            Vector2f d = SW_Util.dir(a);
            mines.add(new Vector2f(loc.x + d.x * RING_RADIUS, loc.y + d.y * RING_RADIUS));
        }
        for (Vector2f m : mines) engine.addHitParticle(m, new Vector2f(), 60f, 1f, 0.5f, MINE);
        Global.getSoundPlayer().playSound("system_phase_cloak_deactivate", 1.3f, 0.6f, loc, new Vector2f());
        return true;
    }

    @Override
    protected boolean afterBurst(CombatEngineAPI engine, float amount) {
        alive += amount;
        if (alive > LIFETIME || mines.isEmpty()) return false;

        Iterator<Vector2f> it = mines.iterator();
        while (it.hasNext()) {
            Vector2f m = it.next();
            boolean triggered = false;
            for (ShipAPI s : CombatUtils.getShipsWithinRange(m, TRIGGER_RANGE)) {
                if (SW_Util.isLive(s) && s.isPhased()) {
                    triggered = true;
                    break;
                }
            }
            if (!triggered) continue;
            it.remove();
            detonate(engine, m);
        }

        fx += amount;
        if (fx > 0.25f) {
            fx = 0f;
            float fade = Math.min(1f, (LIFETIME - alive) / 3f);
            for (Vector2f m : mines) {
                boolean near = false;
                for (ShipAPI s : CombatUtils.getShipsWithinRange(m, TRIGGER_RANGE * 2.5f)) {
                    if (s.isPhased()) { near = true; break; }
                }
                engine.addHitParticle(m, new Vector2f(), near ? 45f : 25f, (near ? 0.9f : 0.35f) * fade, 0.3f, near ? ALERT : MINE);
            }
        }
        return true;
    }

    private void detonate(CombatEngineAPI engine, Vector2f m) {
        for (ShipAPI s : CombatUtils.getShipsWithinRange(m, BLAST_RADIUS)) {
            if (!SW_Util.isLive(s) || !isPhaseShip(s)) continue;
            ShipSystemAPI cloak = s.getPhaseCloak();
            if (cloak != null && (cloak.isActive() || s.isPhased())) {
                // Straight to cooldown, so the ship is out of phase this frame instead of fading out.
                cloak.deactivate();
                cloak.forceState(ShipSystemAPI.SystemState.COOLDOWN, 0f);
            }
            s.getFluxTracker().forceOverload(OVERLOAD_TIME);
            engine.applyDamage(s, s.getLocation(), DAMAGE, DamageType.ENERGY, EMP_DAMAGE, true, false, source, true);
            engine.spawnEmpArcVisual(m, null, s.getLocation(), s, 15f, ALERT, Color.WHITE);
        }
        engine.spawnExplosion(m, new Vector2f(), ALERT, BLAST_RADIUS, 0.7f);
        for (int i = 0; i < 20; i++) {
            engine.addHitParticle(m, MathUtils.getRandomPointOnCircumference(new Vector2f(), BLAST_RADIUS * 1.5f), 8f, 1f, 0.4f, ALERT);
        }
        Global.getSoundPlayer().playSound("WWA_Positron_Explode", 1.2f, 1f, m, new Vector2f());
    }
}
