package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import com.fs.starfarer.api.loading.DamagingExplosionSpec;
import data.scripts.plugins.SW_ClusterMines;
import java.awt.Color;
import java.util.List;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * XC-T61 Cluster Torpedo in flight. After FIRST_DROP units it drops one rectangular batch
 * of heavy mines (SW_ClusterMines.spawnBatch), then another every BATCH_DISTANCE units,
 * BATCHES batches in all (at 1,000 / 1,500 / 2,000). At the end of its range (the weapon's
 * range) or flight time it drops any batch still due and detonates where it is (radius 400,
 * full damage).
 * A hit on a ship is ClusterTorpedoOnHit: a bigger, double-damage blast and no mines.
 *
 * Replaces the old ClusterTorpedoEveryFrame, which forced the launcher's max ammo to 1
 * (so Expanded Missile Racks and Missile Specialization did nothing) and emptied it after
 * the first torpedo went off.
 */
public class ClusterTorpedoOnFire implements OnFireEffectPlugin {

    public static final float FIRST_DROP = 1000f;
    public static final float BATCH_DISTANCE = 500f;
    public static final float DEFAULT_RANGE = 2000f;
    public static final int BATCHES = 3;
    public static final float BLAST_RADIUS = 400f;
    public static final float BLAST_CORE = 250f;

    static final Color COLOR1 = new Color(115, 100, 235, 70);
    static final Color COLOR2 = new Color(130, 120, 230, 145);

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        float range = weapon != null && weapon.getRange() > 0f ? weapon.getRange() : DEFAULT_RANGE;
        engine.addPlugin(new Flight(proj, weapon != null ? weapon.getShip() : proj.getSource(), range));
    }

    /** Damaging blast with the torpedo's look; also used by the on-hit effect. */
    static void blast(CombatEngineAPI engine, ShipAPI source, Vector2f point, float damage, float radius, float core) {
        DamagingExplosionSpec spec = new DamagingExplosionSpec(0.1f, radius, core, damage, damage,
                CollisionClass.HITS_SHIPS_AND_ASTEROIDS, CollisionClass.FIGHTER,
                12f, 20f, 0.5f, 10, COLOR1, COLOR2);
        spec.setShowGraphic(false);
        engine.spawnDamagingExplosion(spec, source, point, true);
        engine.spawnExplosion(point, new Vector2f(), COLOR1, radius * 2.5f, 1.6f);
        engine.spawnExplosion(point, new Vector2f(), COLOR2, radius * 1.9f, 1.1f);
        Global.getSoundPlayer().playSound("Photon_Explode", 1f, 1f, point, new Vector2f());
    }

    private static class Flight extends BaseEveryFrameCombatPlugin {
        private final DamagingProjectileAPI proj;
        private final ShipAPI source;
        private final float range;
        private final Vector2f last;
        private final Vector2f lastVel;
        private float lastFacing;
        private float travelled = 0f;
        private int dropped = 0;

        Flight(DamagingProjectileAPI proj, ShipAPI source, float range) {
            this.proj = proj;
            this.source = source;
            this.range = range;
            this.last = new Vector2f(proj.getLocation());
            this.lastVel = new Vector2f(proj.getVelocity());
            this.lastFacing = proj.getFacing();
        }

        @Override
        public void advance(float amount, List events) {
            CombatEngineAPI engine = Global.getCombatEngine();
            if (engine == null || engine.isPaused()) return;

            if (proj.didDamage() || proj.getHitpoints() <= 0f) {
                // Hit something (ClusterTorpedoOnHit handles it) or shot down: done.
                engine.removePlugin(this);
                return;
            }
            boolean inPlay = engine.isEntityInPlay(proj);
            if (!inPlay || proj.isFading() || proj.isExpired()) {
                finish(engine, inPlay);
                return;
            }

            Vector2f now = proj.getLocation();
            travelled += MathUtils.getDistance(last, now);
            last.set(now);
            lastVel.set(proj.getVelocity());
            lastFacing = proj.getFacing();
            while (dropped < BATCHES && travelled >= FIRST_DROP + BATCH_DISTANCE * dropped) {
                dropped++;
                SW_ClusterMines.spawnBatch(engine, source, new Vector2f(now), lastFacing, lastVel);
            }
            if (travelled >= range) finish(engine, true);
        }

        /** End of range or flight: drop a batch that is (nearly) due, then detonate. */
        private void finish(CombatEngineAPI engine, boolean inPlay) {
            while (dropped < BATCHES && travelled >= FIRST_DROP + BATCH_DISTANCE * (dropped - 0.5f)) {
                dropped++;
                SW_ClusterMines.spawnBatch(engine, source, new Vector2f(last), lastFacing, lastVel);
            }
            blast(engine, source, new Vector2f(last), proj.getDamageAmount(), BLAST_RADIUS, BLAST_CORE);
            if (inPlay) engine.removeEntity(proj);
            engine.removePlugin(this);
        }
    }
}
