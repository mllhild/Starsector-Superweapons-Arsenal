package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Fanblade flak missile. Instead of a round blast it throws its fragments forward in a
 * cone, CONE_RANGE long and CONE_HALF_ANGLE degrees to either side of its heading.
 *
 * It detonates on impact, when an enemy fighter, missile or ship comes within FUSE_RANGE
 * inside the cone, or when it runs out of fuel. Everything in the cone takes
 * CONE_DAMAGE fragmentation damage once: enemy missiles, enemy ships, and fighters of
 * BOTH sides (the fragments don't check transponders).
 *
 * The Fanblade Flak Torpedo uses the same plugin with a longer, wider, harder-hitting cone
 * (the TORP_ constants).
 */
public class SW_FanbladePlugin extends SW_BurstTracker {

    public static final float CONE_RANGE = 700f;
    public static final float CONE_HALF_ANGLE = 30f;
    public static final float FUSE_RANGE = 300f;
    public static final float CONE_DAMAGE = 300f;

    public static final float TORP_CONE_RANGE = 900f;
    public static final float TORP_CONE_HALF_ANGLE = 40f;
    public static final float TORP_FUSE_RANGE = 350f;
    public static final float TORP_CONE_DAMAGE = 600f;

    private final float coneRange, halfAngle, fuseRange, damage;

    private static final Color SPARK = new Color(255, 210, 140, 255);

    public SW_FanbladePlugin(DamagingProjectileAPI proj, ShipAPI source) {
        this(proj, source, CONE_RANGE, CONE_HALF_ANGLE, FUSE_RANGE, CONE_DAMAGE);
    }

    public SW_FanbladePlugin(DamagingProjectileAPI proj, ShipAPI source, float coneRange, float halfAngle,
                             float fuseRange, float damage) {
        super(proj, source, null);
        this.coneRange = coneRange;
        this.halfAngle = halfAngle;
        this.fuseRange = fuseRange;
        this.damage = damage;
    }

    private boolean inCone(Vector2f origin, float facing, Vector2f p, float range) {
        if (MathUtils.getDistance(origin, p) > range) return false;
        float angle = VectorUtils.getAngle(origin, p);
        return Math.abs(MathUtils.getShortestRotation(facing, angle)) <= halfAngle;
    }

    @Override
    protected void whileFlying(CombatEngineAPI engine, float amount) {
        Vector2f at = proj.getLocation();
        float facing = proj.getFacing();
        int side = proj.getOwner();
        boolean trigger = false;
        for (ShipAPI s : CombatUtils.getShipsWithinRange(at, fuseRange)) {
            if (s.getOwner() != side && SW_Util.isLive(s) && !s.isPhased() && inCone(at, facing, s.getLocation(), fuseRange + s.getCollisionRadius())) {
                trigger = true;
                break;
            }
        }
        if (!trigger) {
            for (MissileAPI m : CombatUtils.getMissilesWithinRange(at, fuseRange)) {
                if (m.getOwner() != side && inCone(at, facing, m.getLocation(), fuseRange)) {
                    trigger = true;
                    break;
                }
            }
        }
        if (trigger) {
            burstDistance = 1f; // bursts next frame at the current spot
        }
    }

    @Override
    protected boolean onBurst(CombatEngineAPI engine, Burst why, Vector2f loc) {
        if (why == Burst.SHOT_DOWN) return false;
        if (engine.isEntityInPlay(proj)) engine.removeEntity(proj);
        int side = proj.getOwner();
        float facing = lastFacing;

        List<CombatEntityAPI> hit = new ArrayList<>();
        for (ShipAPI s : CombatUtils.getShipsWithinRange(loc, coneRange)) {
            if (!SW_Util.isLive(s) || s.isPhased()) continue;
            if (s.isFighter()) {
                if (inCone(loc, facing, s.getLocation(), coneRange)) hit.add(s);
            } else if (s.getOwner() != side) {
                Vector2f near = CollisionUtils.getNearestPointOnBounds(loc, s);
                if (inCone(loc, facing, near, coneRange)) hit.add(s);
            }
        }
        for (MissileAPI m : CombatUtils.getMissilesWithinRange(loc, coneRange)) {
            if (m != proj && m.getOwner() != side && inCone(loc, facing, m.getLocation(), coneRange)) hit.add(m);
        }
        for (CombatEntityAPI e : hit) {
            Vector2f p = e instanceof ShipAPI && !((ShipAPI) e).isFighter()
                    ? CollisionUtils.getNearestPointOnBounds(loc, e) : e.getLocation();
            engine.applyDamage(e, p, damage, DamageType.FRAGMENTATION, 0f, false, false, source, true);
        }

        for (int i = 0; i < 60; i++) {
            float a = facing + MathUtils.getRandomNumberInRange(-halfAngle, halfAngle);
            Vector2f v = SW_Util.dir(a);
            v.scale(MathUtils.getRandomNumberInRange(coneRange * 0.8f, coneRange * 2f));
            engine.addHitParticle(loc, v, MathUtils.getRandomNumberInRange(4f, 9f), 1f, 0.45f, SPARK);
        }
        engine.spawnExplosion(loc, new Vector2f(), SPARK, 60f, 0.4f);
        Global.getSoundPlayer().playSound("WWA_Phalanx_Explode", 1.4f, 0.6f, loc, new Vector2f());
        return false;
    }
}
