package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.List;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Skipcharge torpedo. It skips in and out of phase space while it flies: PHASED_TIME
 * seconds phased (it can't hit or be hit, and passes through ships and shields), then
 * REAL_TIME seconds in normal space (it can hit and be shot down like any torpedo).
 *
 * If it drops back into normal space while inside an enemy hull, it detonates there for
 * INTERNAL_DAMAGE high explosive damage that ignores shields. Big ships have a lot of
 * inside to land in; small ships are usually skipped straight over.
 */
public class SW_SkipchargePlugin extends BaseEveryFrameCombatPlugin {

    public static final float FIRST_PHASE_DELAY = 0.3f;
    public static final float PHASED_TIME = 0.5f;
    public static final float REAL_TIME = 0.35f;
    public static final float INTERNAL_DAMAGE = 3000f;

    private static final Color PHASE = new Color(160, 120, 255, 255);
    private static final Color BLAST = new Color(255, 150, 255, 255);

    private final MissileAPI missile;
    private final ShipAPI source;
    private final float phasedTime;
    private final float realTime;
    private final float internalDamage;
    private final CollisionClass realCollision;
    private boolean phased = false;
    private float timer = 0f;
    private float fx = 0f;

    public SW_SkipchargePlugin(MissileAPI missile, ShipAPI source) {
        this(missile, source, PHASED_TIME, REAL_TIME, INTERNAL_DAMAGE);
    }

    /** Same skipping with other timings and internal damage (the Phase Reaper uses this). */
    public SW_SkipchargePlugin(MissileAPI missile, ShipAPI source, float phasedTime, float realTime, float internalDamage) {
        this.missile = missile;
        this.source = source;
        this.phasedTime = phasedTime;
        this.realTime = realTime;
        this.internalDamage = internalDamage;
        this.realCollision = missile.getCollisionClass();
        this.timer = -FIRST_PHASE_DELAY + realTime;
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;
        if (!engine.isEntityInPlay(missile) || missile.didDamage() || missile.isFading() || missile.isFizzling()) {
            engine.removePlugin(this);
            return;
        }

        timer += amount;
        if (phased) {
            fx += amount;
            if (fx > 0.05f) {
                fx = 0f;
                engine.addHitParticle(missile.getLocation(), new Vector2f(), 30f, 0.5f, 0.2f, PHASE);
            }
            if (timer >= phasedTime) {
                timer = 0f;
                phased = false;
                missile.setCollisionClass(realCollision);
                missile.setSpriteAlphaOverride(1f);
                if (checkInternal(engine)) return;
            }
        } else if (timer >= realTime) {
            timer = 0f;
            phased = true;
            missile.setCollisionClass(CollisionClass.NONE);
            missile.setSpriteAlphaOverride(0.3f);
            Global.getSoundPlayer().playSound("system_phase_cloak_activate", 1.8f, 0.3f, missile.getLocation(), missile.getVelocity());
        }
    }

    /** Just materialized: detonate if we are inside an enemy hull. */
    private boolean checkInternal(CombatEngineAPI engine) {
        Vector2f at = missile.getLocation();
        for (ShipAPI s : CombatUtils.getShipsWithinRange(at, 50f)) {
            if (s.getOwner() == missile.getOwner() || s.isFighter() || !SW_Util.isLive(s) || s.isPhased()) continue;
            if (!CollisionUtils.isPointWithinBounds(at, s)) continue;
            engine.applyDamage(s, at, internalDamage, DamageType.HIGH_EXPLOSIVE, 0f, true, false, source, true);
            engine.spawnExplosion(at, s.getVelocity(), BLAST, 220f, 0.9f);
            engine.addFloatingText(at, "Internal detonation", 26f, BLAST, s, 0.5f, 1.5f);
            Global.getSoundPlayer().playSound("Photon_Explode", 1.1f, 1f, at, s.getVelocity());
            engine.removeEntity(missile);
            engine.removePlugin(this);
            return true;
        }
        return false;
    }
}
