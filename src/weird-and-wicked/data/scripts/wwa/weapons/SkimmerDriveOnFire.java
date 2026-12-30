package data.scripts.wwa.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.BoundsAPI;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.FluxTrackerAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipEngineControllerAPI.ShipEngineAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_Util;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Phase Skimmer Drives. The "shot" is only a trigger: firing makes the ship skim through
 * phase space like the vanilla Phase Skimmer system, reappearing DASH_DISTANCE away.
 *  - Refitted Phase Skimmer Drive (sw_skimmer_refit): in the direction the ship is moving
 *    (its facing if it is standing still).
 *  - Phase Skimmer Drive Core Gun (sw_skimmer_core): in the direction the weapon is aimed.
 *
 * The ship never lands inside another ship, wreck or raised shield: if the spot DASH_DISTANCE
 * away is blocked, it lands at the farthest free spot along the line, which is past the
 * obstacle when there is room before DASH_DISTANCE and in front of it otherwise.
 *
 * The price is the same for both: every point of soft flux on the ship turns into hard flux,
 * and the jump overloads the ship's own systems: each weapon and each engine has
 * DISRUPT_CHANCE to be knocked out by an EMP arc, as if hit by EMP damage.
 */
public class SkimmerDriveOnFire implements OnFireEffectPlugin {

    public static final float DASH_DISTANCE = 450f;
    public static final float DISRUPT_CHANCE = 0.3f;
    /** Step used when backing off a blocked landing spot. */
    public static final float STEP = 10f;

    private static final Color JITTER = new Color(100, 165, 255, 155);
    private static final Color ARC_FRINGE = new Color(100, 165, 255, 255);
    private static final Color ARC_CORE = new Color(230, 240, 255, 255);

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        engine.removeEntity(proj);
        ShipAPI ship = weapon.getShip();
        if (!SW_Util.isMovable(ship)) return;

        float angle;
        if ("sw_skimmer_core".equals(weapon.getId())) {
            angle = weapon.getCurrAngle();
        } else {
            Vector2f v = ship.getVelocity();
            angle = v.lengthSquared() > 25f ? (float) Math.toDegrees(Math.atan2(v.y, v.x)) : ship.getFacing();
        }

        Vector2f from = new Vector2f(ship.getLocation());
        Vector2f d = SW_Util.dir(angle);
        Vector2f to = landingPoint(ship, from, d);

        // Afterimage where the ship was, then the skim.
        engine.addHitParticle(from, new Vector2f(), ship.getCollisionRadius() * 2.5f, 1f, 0.35f, JITTER);
        ship.getLocation().set(to);
        engine.addHitParticle(to, ship.getVelocity(), ship.getCollisionRadius() * 2.5f, 1f, 0.35f, JITTER);
        Global.getSoundPlayer().playSound("system_phase_skimmer", 1f, 1f, to, ship.getVelocity());
        engine.addPlugin(new Shimmer(ship));

        // Downside 1: all soft flux becomes hard flux.
        FluxTrackerAPI flux = ship.getFluxTracker();
        flux.setHardFlux(flux.getCurrFlux());

        // Downside 2: the jump fries some of the ship's own weapons and engines.
        for (WeaponAPI w : ship.getAllWeapons()) {
            if (w == weapon || w.isDecorative() || w.isDisabled() || w.isPermanentlyDisabled()) continue;
            if (Math.random() >= DISRUPT_CHANCE) continue;
            w.disable();
            engine.spawnEmpArcVisual(ship.getLocation(), ship, w.getLocation(), ship, 8f, ARC_FRINGE, ARC_CORE);
        }
        if (ship.getEngineController() != null) {
            for (ShipEngineAPI e : ship.getEngineController().getShipEngines()) {
                if (e.isDisabled() || e.isPermanentlyDisabled() || e.isSystemActivated()) continue;
                if (Math.random() >= DISRUPT_CHANCE) continue;
                e.disable();
                engine.spawnEmpArcVisual(ship.getLocation(), ship, e.getLocation(), ship, 8f, ARC_FRINGE, ARC_CORE);
            }
        }
        Global.getSoundPlayer().playSound("system_emp_emitter_impact", 1f, 0.8f, to, ship.getVelocity());
    }

    /**
     * Farthest point along dir, up to DASH_DISTANCE, where the ship fits without touching
     * another hull (live or wreck) or a raised shield. Walks back from full distance in
     * STEP increments. If nothing fits, the ship stays where it is.
     */
    private static Vector2f landingPoint(ShipAPI ship, Vector2f from, Vector2f dir) {
        Vector2f loc = ship.getLocation();
        Vector2f out = new Vector2f(from);
        try {
            for (float dist = DASH_DISTANCE; dist > 0f; dist -= STEP) {
                loc.set(from.x + dir.x * dist, from.y + dir.y * dist);
                if (fits(ship)) {
                    out.set(loc);
                    return out;
                }
            }
        } finally {
            loc.set(from);
        }
        return out;
    }

    /** True if the ship, where it is right now, overlaps no other non-fighter ship, wreck or shield. */
    private static boolean fits(ShipAPI ship) {
        List<Vector2f> pts = new ArrayList<>();
        pts.add(new Vector2f(ship.getLocation()));
        BoundsAPI b = ship.getExactBounds();
        if (b != null) {
            b.update(ship.getLocation(), ship.getFacing());
            for (BoundsAPI.SegmentAPI seg : b.getSegments()) {
                pts.add(new Vector2f(seg.getP1()));
                pts.add(new Vector2f((seg.getP1().x + seg.getP2().x) * 0.5f, (seg.getP1().y + seg.getP2().y) * 0.5f));
            }
        } else {
            float r = ship.getCollisionRadius() * 0.7f;
            for (int i = 0; i < 8; i++) {
                Vector2f d = SW_Util.dir(i * 45f);
                pts.add(new Vector2f(ship.getLocation().x + d.x * r, ship.getLocation().y + d.y * r));
            }
        }
        for (ShipAPI s : CombatUtils.getShipsWithinRange(ship.getLocation(), ship.getCollisionRadius() + 50f)) {
            if (s == ship || s.isFighter() || s.isPhased() || s.getParentStation() == ship) continue;
            if (CollisionUtils.isPointWithinBounds(s.getLocation(), ship)) return false;
            for (Vector2f p : pts) {
                if (CollisionUtils.isPointWithinBounds(p, s)) return false;
            }
            ShieldAPI sh = s.getShield();
            if (s.isAlive() && !s.isHulk() && sh != null && sh.isOn()) {
                for (Vector2f p : pts) {
                    if (MathUtils.getDistance(p, sh.getLocation()) < sh.getRadius() + 20f) return false;
                }
            }
        }
        return true;
    }

    /** Phase shimmer on the ship for a moment after the skim, like the vanilla system. */
    private static class Shimmer extends BaseEveryFrameCombatPlugin {
        private final ShipAPI ship;
        private float t = 0f;

        Shimmer(ShipAPI ship) {
            this.ship = ship;
        }

        @Override
        public void advance(float amount, List events) {
            CombatEngineAPI engine = Global.getCombatEngine();
            if (engine == null || engine.isPaused()) return;
            t += amount;
            float level = 1f - t / 0.5f;
            if (level <= 0f || !SW_Util.isLive(ship)) {
                engine.removePlugin(this);
                return;
            }
            ship.setJitter(this, JITTER, level, 10, 0f, ship.getCollisionRadius() * 0.5f * level);
        }
    }
}
