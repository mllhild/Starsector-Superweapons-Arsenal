package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.util.List;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Follows one projectile or missile until it "bursts", then hands over to the subclass.
 *
 * A shot bursts when it reaches the aim point it was given (measured as distance from the
 * launch point, so it bursts even if the target moved), hits something, is shot down, or
 * runs out of flight time. The subclass learns which of those happened and where.
 */
public abstract class SW_BurstTracker extends BaseEveryFrameCombatPlugin {

    public enum Burst { AIM_REACHED, HIT, SHOT_DOWN, EXPIRED }

    protected final DamagingProjectileAPI proj;
    protected final ShipAPI source;
    protected final Vector2f launch;
    protected final Vector2f lastLoc;
    /** Distance from the launch point at which the shot bursts; <= 0 means "only on hit or expiry". */
    protected float burstDistance;
    protected float lastFacing;

    private boolean burst = false;

    protected SW_BurstTracker(DamagingProjectileAPI proj, ShipAPI source, Vector2f aim) {
        this.proj = proj;
        this.source = source;
        this.launch = new Vector2f(proj.getLocation());
        this.lastLoc = new Vector2f(proj.getLocation());
        this.lastFacing = proj.getFacing();
        this.burstDistance = aim == null ? -1f : MathUtils.getDistance(launch, aim);
    }

    @Override
    public final void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;

        if (!burst) {
            Burst why = check(engine);
            if (why == null) {
                whileFlying(engine, amount);
                return;
            }
            burst = true;
            if (why == Burst.AIM_REACHED || why == Burst.EXPIRED) {
                if (engine.isEntityInPlay(proj)) engine.removeEntity(proj);
            }
            if (!onBurst(engine, why, new Vector2f(lastLoc))) {
                engine.removePlugin(this);
            }
            return;
        }
        if (!afterBurst(engine, amount)) engine.removePlugin(this);
    }

    private Burst check(CombatEngineAPI engine) {
        boolean inPlay = engine.isEntityInPlay(proj);
        if (inPlay) {
            lastLoc.set(proj.getLocation());
            lastFacing = proj.getFacing();
        }
        if (proj.didDamage()) return Burst.HIT;
        if (proj instanceof MissileAPI && proj.getHitpoints() <= 0f) return Burst.SHOT_DOWN;
        if (!inPlay) return Burst.EXPIRED;
        if (proj.isFading()) return Burst.EXPIRED;
        if (proj instanceof MissileAPI && ((MissileAPI) proj).isFizzling()) return Burst.EXPIRED;
        if (burstDistance > 0f && MathUtils.getDistance(launch, lastLoc) >= burstDistance) return Burst.AIM_REACHED;
        return null;
    }

    /** Called every frame while the shot is still flying. */
    protected void whileFlying(CombatEngineAPI engine, float amount) {}

    /** The shot has burst at loc. Return true to keep receiving afterBurst() calls. */
    protected abstract boolean onBurst(CombatEngineAPI engine, Burst why, Vector2f loc);

    /** Called every frame after the burst. Return false when done. */
    protected boolean afterBurst(CombatEngineAPI engine, float amount) {
        return false;
    }
}
