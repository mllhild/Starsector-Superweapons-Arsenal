package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI.WeaponType;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * The XC-T61 Cluster Torpedo's mines. They are the vanilla heavy mine that the Doom's Mine
 * Strike and the star fortresses lay (weapon "minelayer2": 2000 HE, proximity fuse, same
 * sprite and sounds), spawned the way MineStrikeStats spawns them.
 *
 * On top of the vanilla behaviour the mines drift slowly towards the nearest enemy ship
 * within DRIFT_RANGE, so a field left in a ship's path closes in on it.
 *
 * The torpedo drops them in batches (spawnBatch): a BATCH_ROWS x BATCH_COLS rectangle laid
 * square to its flight path, ROW_SPACING / COL_SPACING apart. Each mine keeps MOMENTUM of the
 * torpedo's velocity and then slows down into the drift.
 */
public class SW_ClusterMines extends BaseEveryFrameCombatPlugin {

    public static final String MINE_WEAPON = "minelayer2";
    public static final int MINE_COUNT = 18;
    /** Mines are scattered on a disc between these two radii around the burst point. */
    public static final float SPREAD_MIN = 100f;
    public static final float SPREAD_MAX = 450f;
    /** Seconds each mine stays out before it expires (vanilla Mine Strike: 5). */
    public static final float LIVE_TIME = 15f;
    public static final float DRIFT_RANGE = 1200f;
    /** Drift speed, units per second. Vanilla mines are capped at 50 anyway. */
    public static final float DRIFT_SPEED = 40f;
    public static final float DRIFT_ACCEL = 30f;

    public static final int BATCH_ROWS = 2;
    public static final int BATCH_COLS = 3;
    public static final float ROW_SPACING = 260f;
    public static final float COL_SPACING = 320f;
    public static final float MOMENTUM = 0.35f;

    private final List<MissileAPI> mines = new ArrayList<>();
    private final int owner;

    private SW_ClusterMines(int owner) {
        this.owner = owner;
    }

    /** Scatters MINE_COUNT mines around point for source's side. */
    public static void spawn(CombatEngineAPI engine, ShipAPI source, Vector2f point) {
        int owner = source != null ? source.getOwner() : 100;
        SW_ClusterMines drift = new SW_ClusterMines(owner);
        float start = (float) Math.random() * 360f;
        for (int i = 0; i < MINE_COUNT; i++) {
            float angle = start + i * 360f / MINE_COUNT + MathUtils.getRandomNumberInRange(-8f, 8f);
            float dist = MathUtils.getRandomNumberInRange(SPREAD_MIN, SPREAD_MAX);
            Vector2f d = SW_Util.dir(angle);
            Vector2f loc = new Vector2f(point.x + d.x * dist, point.y + d.y * dist);

            MissileAPI mine = (MissileAPI) engine.spawnProjectile(source, null, MINE_WEAPON, loc,
                    (float) Math.random() * 360f, null);
            if (mine == null) continue;
            if (source != null) {
                engine.applyDamageModifiersToSpawnedProjectileWithNullWeapon(source, WeaponType.MISSILE, false, mine.getDamage());
            }
            // Pushed outward a little by the burst, then the drift takes over.
            mine.getVelocity().set(d.x * DRIFT_SPEED, d.y * DRIFT_SPEED);
            mine.fadeOutThenIn(0.5f);
            mine.setFlightTime(Math.max(0f, mine.getMaxFlightTime() - LIVE_TIME));
            drift.mines.add(mine);
        }
        Global.getSoundPlayer().playSound("mine_teleport", 1f, 1f, point, new Vector2f());
        if (!drift.mines.isEmpty()) engine.addPlugin(drift);
    }

    /** One rectangular batch centred on point, aligned with facing, carrying some of vel. */
    public static void spawnBatch(CombatEngineAPI engine, ShipAPI source, Vector2f point, float facing, Vector2f vel) {
        int owner = source != null ? source.getOwner() : 100;
        SW_ClusterMines drift = new SW_ClusterMines(owner);
        Vector2f fwd = SW_Util.dir(facing);
        Vector2f side = new Vector2f(-fwd.y, fwd.x);
        for (int row = 0; row < BATCH_ROWS; row++) {
            float along = (row - (BATCH_ROWS - 1) * 0.5f) * ROW_SPACING;
            for (int col = 0; col < BATCH_COLS; col++) {
                float across = (col - (BATCH_COLS - 1) * 0.5f) * COL_SPACING;
                Vector2f loc = new Vector2f(point.x + fwd.x * along + side.x * across,
                        point.y + fwd.y * along + side.y * across);
                loc = MathUtils.getRandomPointInCircle(loc, 30f);
                MissileAPI mine = (MissileAPI) engine.spawnProjectile(source, null, MINE_WEAPON, loc,
                        (float) Math.random() * 360f, null);
                if (mine == null) continue;
                if (source != null) {
                    engine.applyDamageModifiersToSpawnedProjectileWithNullWeapon(source, WeaponType.MISSILE, false, mine.getDamage());
                }
                mine.getVelocity().set(vel.x * MOMENTUM, vel.y * MOMENTUM);
                mine.fadeOutThenIn(0.5f);
                mine.setFlightTime(Math.max(0f, mine.getMaxFlightTime() - LIVE_TIME));
                drift.mines.add(mine);
            }
        }
        Global.getSoundPlayer().playSound("mine_teleport", 1f, 1f, point, new Vector2f());
        if (!drift.mines.isEmpty()) engine.addPlugin(drift);
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;

        Iterator<MissileAPI> it = mines.iterator();
        while (it.hasNext()) {
            MissileAPI mine = it.next();
            if (!engine.isEntityInPlay(mine) || mine.isFading() || mine.didDamage() || mine.getHitpoints() <= 0f) {
                it.remove();
                continue;
            }
            if (mine.isMinePrimed()) continue; // about to go off: leave it alone

            ShipAPI target = null;
            float best = DRIFT_RANGE;
            for (ShipAPI s : CombatUtils.getShipsWithinRange(mine.getLocation(), DRIFT_RANGE)) {
                if (s.getOwner() == owner || s.getOwner() == 100 || s.isFighter() || !SW_Util.isLive(s) || s.isPhased()) continue;
                float dist = MathUtils.getDistance(s, mine.getLocation());
                if (dist < best) {
                    best = dist;
                    target = s;
                }
            }
            Vector2f vel = mine.getVelocity();
            Vector2f want = new Vector2f();
            if (target != null) {
                Vector2f to = Vector2f.sub(target.getLocation(), mine.getLocation(), null);
                if (to.lengthSquared() > 1f) {
                    to.normalise();
                    want.set(to.x * DRIFT_SPEED, to.y * DRIFT_SPEED);
                }
            }
            // Steer the velocity towards "want" at DRIFT_ACCEL.
            Vector2f diff = Vector2f.sub(want, vel, null);
            float len = diff.length();
            float step = DRIFT_ACCEL * amount;
            if (len <= step) {
                vel.set(want);
            } else {
                vel.x += diff.x / len * step;
                vel.y += diff.y / len * step;
            }
        }
        if (mines.isEmpty()) engine.removePlugin(this);
    }
}
