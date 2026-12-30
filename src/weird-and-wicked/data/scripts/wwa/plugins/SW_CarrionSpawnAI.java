package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.GuidedMissileAI;
import com.fs.starfarer.api.combat.MissileAIPlugin;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Carrion torpedo copy from a Carrion Cascade rupture. It hunts the nearest enemy ship of
 * its side, preferring one within CONE degrees of the direction it erupted in, so a swarm
 * fans out instead of piling onto one target. For BOOST_TIME seconds it turns BOOST_MULT
 * times faster than normal.
 *
 * Copies erupt from inside the wreck, so they start with collision off (they used to hit the
 * wreck, or the pieces it broke into, and die on the spot). Collision comes back once the
 * copy is outside every wreck's hull, or after GHOST_MAX seconds at the latest.
 */
public class SW_CarrionSpawnAI implements MissileAIPlugin, GuidedMissileAI {

    public static final float CONE = 50f;
    public static final float SEARCH = 2500f;
    public static final float STRAIGHT_TIME = 0.25f;
    public static final float BOOST_TIME = 2.5f;
    public static final float GHOST_MAX = 2f;
    public static final float BOOST_MULT = 3f;
    private static final String BOOST = "sw_carrion_boost";

    private final MissileAPI missile;
    private final float launchAngle;
    private final ShipAPI wreck;
    private CombatEntityAPI target;
    private float t = 0f;
    private boolean boosted = false;
    private final CollisionClass collision;
    private boolean ghost = true;

    public SW_CarrionSpawnAI(MissileAPI missile, float launchAngle, ShipAPI wreck) {
        this.missile = missile;
        this.launchAngle = launchAngle;
        this.wreck = wreck;
        missile.getEngineStats().getMaxTurnRate().modifyMult(BOOST, BOOST_MULT);
        missile.getEngineStats().getTurnAcceleration().modifyMult(BOOST, BOOST_MULT);
        boosted = true;
        collision = missile.getCollisionClass();
        missile.setCollisionClass(CollisionClass.NONE);
        target = pick(true);
    }

    private boolean valid(ShipAPI s) {
        return SW_Util.isLive(s) && s != wreck && !s.isFighter() && !s.isPhased()
                && s.getOwner() != missile.getOwner() && s.getOwner() != 100;
    }

    private ShipAPI pick(boolean preferCone) {
        CombatEngineAPI engine = Global.getCombatEngine();
        ShipAPI best = null, bestAny = null;
        float bestD = Float.MAX_VALUE, bestAnyD = Float.MAX_VALUE;
        for (ShipAPI s : engine.getShips()) {
            if (!valid(s)) continue;
            float d = MathUtils.getDistance(missile.getLocation(), s.getLocation());
            if (d > SEARCH) continue;
            if (d < bestAnyD) { bestAnyD = d; bestAny = s; }
            float a = VectorUtils.getAngle(missile.getLocation(), s.getLocation());
            if (preferCone && Math.abs(MathUtils.getShortestRotation(launchAngle, a)) <= CONE && d < bestD) {
                bestD = d;
                best = s;
            }
        }
        return best != null ? best : bestAny;
    }

    @Override
    public void advance(float amount) {
        if (missile.isFading() || missile.isFizzling()) return;
        t += amount;
        if (boosted && t > BOOST_TIME) {
            missile.getEngineStats().getMaxTurnRate().unmodify(BOOST);
            missile.getEngineStats().getTurnAcceleration().unmodify(BOOST);
            boosted = false;
        }
        if (ghost && (t > GHOST_MAX || (t > 0.1f && !insideWreck()))) {
            missile.setCollisionClass(collision);
            ghost = false;
        }
        if (!(target instanceof ShipAPI) || !valid((ShipAPI) target)) target = pick(false);

        missile.giveCommand(ShipCommand.ACCELERATE);
        if (t < STRAIGHT_TIME || target == null) return;

        // Simple lead: aim where the target will be when the missile gets there.
        float d = MathUtils.getDistance(missile.getLocation(), target.getLocation());
        float speed = Math.max(missile.getMaxSpeed(), 1f);
        float lead = Math.min(d / speed, 1.5f);
        Vector2f aim = new Vector2f(target.getLocation().x + target.getVelocity().x * lead,
                target.getLocation().y + target.getVelocity().y * lead);
        float want = VectorUtils.getAngle(missile.getLocation(), aim);
        float diff = MathUtils.getShortestRotation(missile.getFacing(), want);
        // Damp the turn as we line up so the missile doesn't oscillate.
        if (Math.abs(diff) < Math.abs(missile.getAngularVelocity()) * 0.4f) {
            missile.setAngularVelocity(diff / 0.4f);
        } else if (diff > 0) {
            missile.giveCommand(ShipCommand.TURN_LEFT);
        } else {
            missile.giveCommand(ShipCommand.TURN_RIGHT);
        }
    }

    /** True while the missile is inside the hull of any wreck (the one it came from or its pieces). */
    private boolean insideWreck() {
        Vector2f loc = missile.getLocation();
        for (ShipAPI s : CombatUtils.getShipsWithinRange(loc, 30f)) {
            if (s.isAlive() && !s.isHulk()) continue;
            if (CollisionUtils.isPointWithinBounds(loc, s)
                    || MathUtils.getDistance(loc, s.getLocation()) < s.getCollisionRadius() * 0.3f) return true;
        }
        if (wreck != null && wreck.getExactBounds() == null
                && MathUtils.getDistance(loc, wreck.getLocation()) < wreck.getCollisionRadius()) return true;
        return false;
    }

    @Override
    public CombatEntityAPI getTarget() {
        return target;
    }

    @Override
    public void setTarget(CombatEntityAPI target) {
        this.target = target;
    }
}
