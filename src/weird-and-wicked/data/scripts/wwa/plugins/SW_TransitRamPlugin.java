package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.ShieldAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import com.fs.starfarer.api.combat.BoundsAPI;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Transit Ram dash.
 *
 * For DASH_TIME seconds the ship is driven forward (along its current facing) at its top
 * speed plus BOOST (divided by hull size: 500 / 250 / 167 / 125), with ship-to-ship collision switched off. If it runs into other ships
 * (any side, fighters excluded) it doesn't stop and doesn't jump: it keeps flying straight
 * through at the same speed until it reaches open space where its whole hull fits (clear of
 * raised shields too, theirs and its own), even
 * if the dash time has run out by then. A crowd of ships is crossed in one go. The ghost
 * run is capped at MAX_GHOST_DISTANCE past the end of the dash, after which collision
 * comes back wherever the ship is.
 *
 * Every enemy ship it passes through takes high explosive damage once, ignoring shields:
 *     damage = sqrt(own mass) * speed at contact / DAMAGE_DIVISOR
 * and the rammer takes SELF_DAMAGE_FRACTION of that to its own bow (ignoring its shield).
 * Allies are passed through unharmed.
 */
public class SW_TransitRamPlugin extends BaseEveryFrameCombatPlugin {

    public static final float DASH_TIME = 1f;
    /** Extra speed for a frigate. Scales inversely with hull size: frigate x1, destroyer x1/2, cruiser x1/3, capital x1/4. */
    public static final float BOOST = 500f;
    public static final float DAMAGE_DIVISOR = 10f;
    public static final float SELF_DAMAGE_FRACTION = 0.2f;
    /** How far the ship may keep ghosting through ships after the dash time is over. */
    public static final float MAX_GHOST_DISTANCE = 4000f;

    /** Extra clearance around shield bubbles so the ship doesn't stop touching one. */
    public static final float SHIELD_MARGIN = 20f;

    private static final String KEY = "sw_transit_ram_active";
    private static final Color ARC_FRINGE = new Color(120, 180, 255, 255);
    private static final Color ARC_CORE = new Color(240, 250, 255, 255);
    private static final Color AFTERIMAGE = new Color(100, 160, 255, 140);

    private final ShipAPI ship;
    private final CollisionClass oldCollision;
    private final Set<ShipAPI> rammed = new HashSet<>();
    private float elapsed = 0f;
    private float ghostDistance = 0f;
    private float speed = 0f;
    private Vector2f dir = null;
    private boolean wasInside = false;

    private SW_TransitRamPlugin(ShipAPI ship) {
        this.ship = ship;
        this.oldCollision = ship.getCollisionClass();
    }

    public static void start(CombatEngineAPI engine, ShipAPI ship) {
        if (ship.getCustomData().get(KEY) != null) return; // already dashing
        ship.setCustomData(KEY, Boolean.TRUE);
        SW_TransitRamPlugin p = new SW_TransitRamPlugin(ship);
        ship.setCollisionClass(CollisionClass.NONE);
        engine.addPlugin(p);
        Global.getSoundPlayer().playSound("system_burn_drive_activate", 1.1f, 1f, ship.getLocation(), ship.getVelocity());
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;
        elapsed += amount;

        if (!SW_Util.isLive(ship)) {
            finish(engine);
            return;
        }

        boolean inside = overlapsAnything();
        boolean dashing = elapsed < DASH_TIME;

        if (!dashing && !inside) {
            finish(engine);
            return;
        }
        if (!dashing) {
            ghostDistance += speed * amount;
            if (ghostDistance > MAX_GHOST_DISTANCE) {
                finish(engine);
                return;
            }
        } else {
            // Steer with the ship until the first contact, then the line is fixed.
            if (!inside || dir == null) {
                dir = SW_Util.dir(ship.getFacing());
                speed = ship.getMaxSpeedWithoutBoost() + boostFor(ship);
            }
        }

        ship.getVelocity().set(dir.x * speed, dir.y * speed);
        ship.getEngineController().extendFlame(this, 1.5f, 1.5f, 1.5f);
        ship.setJitterUnder(this, AFTERIMAGE, 1f, 4, 10f);

        if (inside) {
            ramVictims(engine);
            if (Math.random() < amount * 20f) {
                Vector2f p = MathUtils.getRandomPointInCircle(ship.getLocation(), ship.getCollisionRadius() * 0.8f);
                engine.spawnEmpArcVisual(ship.getLocation(), ship, p, null, 12f, ARC_FRINGE, ARC_CORE);
            }
        }
        if (inside != wasInside) {
            engine.addHitParticle(ship.getLocation(), ship.getVelocity(), ship.getCollisionRadius() * 2.5f, 1f, 0.3f, ARC_FRINGE);
            Global.getSoundPlayer().playSound(inside ? "system_phase_cloak_activate" : "system_phase_teleporter", 1f, 0.8f,
                    ship.getLocation(), ship.getVelocity());
        }
        wasInside = inside;
    }

    /** BOOST divided by the hull size step: 500 / 250 / 167 / 125 for frigate to capital. */
    public static float boostFor(ShipAPI s) {
        return BOOST / SW_Util.bySize(s, 1f, 1f, 2f, 3f, 4f);
    }

    private void finish(CombatEngineAPI engine) {
        ship.setCollisionClass(oldCollision);
        ship.getCustomData().remove(KEY);
        engine.removePlugin(this);
    }

    private boolean isObstacle(ShipAPI s) {
        return s != ship && !s.isFighter() && SW_Util.isLive(s) && !s.isPhased();
    }

    /** Points spread over our own hull: its outline (exact bounds) plus the centre. */
    private List<Vector2f> hullSamples() {
        List<Vector2f> pts = new ArrayList<>();
        pts.add(new Vector2f(ship.getLocation()));
        BoundsAPI b = ship.getExactBounds();
        if (b != null) {
            b.update(ship.getLocation(), ship.getFacing());
            for (BoundsAPI.SegmentAPI seg : b.getSegments()) {
                pts.add(new Vector2f(seg.getP1()));
                Vector2f mid = new Vector2f((seg.getP1().x + seg.getP2().x) * 0.5f, (seg.getP1().y + seg.getP2().y) * 0.5f);
                pts.add(mid);
            }
        } else {
            float r = ship.getCollisionRadius() * 0.7f;
            for (int i = 0; i < 8; i++) {
                Vector2f d = SW_Util.dir(i * 45f);
                pts.add(new Vector2f(ship.getLocation().x + d.x * r, ship.getLocation().y + d.y * r));
            }
        }
        return pts;
    }

    /**
     * Ships we overlap right now: hull on hull, or our hull inside their raised shield, or
     * their hull inside our raised shield. Shields count because collision comes back when
     * the dash ends, and a ship that stops inside a shield bubble gets stuck in it.
     */
    private List<ShipAPI> overlapping() {
        List<ShipAPI> out = new ArrayList<>();
        List<Vector2f> pts = hullSamples();
        float reach = ship.getCollisionRadius() + 50f;
        ShieldAPI own = ship.getShield();
        boolean ownUp = own != null && own.isOn();
        if (ownUp) reach = Math.max(reach, own.getRadius() + 50f);
        for (ShipAPI s : CombatUtils.getShipsWithinRange(ship.getLocation(), reach)) {
            if (!isObstacle(s)) continue;
            boolean hit = CollisionUtils.isPointWithinBounds(s.getLocation(), ship);
            for (int i = 0; !hit && i < pts.size(); i++) {
                if (CollisionUtils.isPointWithinBounds(pts.get(i), s)) hit = true;
            }
            ShieldAPI sh = s.getShield();
            if (!hit && sh != null && sh.isOn()) {
                float r = sh.getRadius() + SHIELD_MARGIN;
                for (int i = 0; !hit && i < pts.size(); i++) {
                    if (MathUtils.getDistance(pts.get(i), sh.getLocation()) < r) hit = true;
                }
            }
            if (!hit && ownUp) {
                Vector2f near = CollisionUtils.getNearestPointOnBounds(own.getLocation(), s);
                if (near == null) near = s.getLocation();
                if (MathUtils.getDistance(near, own.getLocation()) < own.getRadius() + SHIELD_MARGIN
                        || CollisionUtils.isPointWithinBounds(own.getLocation(), s)) hit = true;
            }
            if (hit) out.add(s);
        }
        return out;
    }

    private boolean overlapsAnything() {
        return !overlapping().isEmpty();
    }

    private void ramVictims(CombatEngineAPI engine) {
        for (ShipAPI s : overlapping()) {
            if (s.getOwner() == ship.getOwner() || !rammed.add(s)) continue;
            Vector2f at = CollisionUtils.getNearestPointOnBounds(ship.getLocation(), s);
            if (at == null) at = new Vector2f(s.getLocation());
            float damage = (float) Math.sqrt(Math.max(1f, ship.getMass())) * speed / DAMAGE_DIVISOR;
            engine.applyDamage(s, at, damage, DamageType.HIGH_EXPLOSIVE, 0f, true, false, ship, true);
            engine.spawnExplosion(at, s.getVelocity(), ARC_FRINGE, 120f, 0.6f);
            engine.spawnEmpArcVisual(ship.getLocation(), ship, at, s, 20f, ARC_FRINGE, ARC_CORE);

            float self = damage * SELF_DAMAGE_FRACTION;
            Vector2f bow = new Vector2f(ship.getLocation().x + dir.x * ship.getCollisionRadius() * 0.5f,
                    ship.getLocation().y + dir.y * ship.getCollisionRadius() * 0.5f);
            engine.applyDamage(ship, bow, self, DamageType.HIGH_EXPLOSIVE, 0f, true, false, ship, false);
            if (ship == engine.getPlayerShip()) {
                engine.addFloatingText(ship.getLocation(), "-" + Math.round(self) + " ram stress", 24f,
                        new Color(255, 120, 80), ship, 0.5f, 1.5f);
            }
        }
    }
}
