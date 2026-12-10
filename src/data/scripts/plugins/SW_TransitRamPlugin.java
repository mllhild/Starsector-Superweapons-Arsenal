package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Transit Ram dash.
 *
 * For DASH_TIME seconds the ship is driven forward (along its current facing) at its top
 * speed plus BOOST, with ship-to-ship collision switched off. If its nose meets another
 * ship (any side, fighters excluded), it doesn't stop: it jumps along the same line to the
 * nearest spot on the far side where it fits without overlapping any ship. Every enemy
 * ship on the line between takes high explosive damage that ignores shields:
 *     damage = sqrt(own mass) * speed at contact / DAMAGE_DIVISOR
 * The rammer then takes SELF_DAMAGE_FRACTION of the total as damage to its own bow
 * (ignoring its shield).
 * Allies on the line are passed through unharmed.
 */
public class SW_TransitRamPlugin extends BaseEveryFrameCombatPlugin {

    public static final float DASH_TIME = 1f;
    public static final float BOOST = 500f;
    public static final float DAMAGE_DIVISOR = 10f;
    public static final float SELF_DAMAGE_FRACTION = 0.2f;
    public static final float MAX_JUMP = 4000f;
    /** Collision stays off this long after the dash at most, while still overlapping something. */
    public static final float MAX_GHOST_TIME = 2f;

    private static final String KEY = "sw_transit_ram_active";
    private static final Color ARC_FRINGE = new Color(120, 180, 255, 255);
    private static final Color ARC_CORE = new Color(240, 250, 255, 255);
    private static final Color AFTERIMAGE = new Color(100, 160, 255, 140);

    private final ShipAPI ship;
    private final CollisionClass oldCollision;
    private float elapsed = 0f;
    private boolean dashing = true;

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

        if (dashing) {
            Vector2f dir = SW_Util.dir(ship.getFacing());
            float speed = ship.getMaxSpeedWithoutBoost() + BOOST;
            ship.getVelocity().set(dir.x * speed, dir.y * speed);
            ship.getEngineController().extendFlame(this, 1.5f, 1.5f, 1.5f);
            ship.setJitterUnder(this, AFTERIMAGE, 1f, 4, 10f);

            ShipAPI hit = findContact(dir);
            if (hit != null) {
                passThrough(engine, dir, speed);
                dashing = false;
            } else if (elapsed >= DASH_TIME) {
                dashing = false;
            }
            return;
        }

        // Dash over: turn collision back on once we no longer overlap another ship.
        if (!overlapsAnything(ship.getLocation(), ship.getCollisionRadius() * 0.5f) || elapsed > DASH_TIME + MAX_GHOST_TIME) {
            finish(engine);
        }
    }

    private void finish(CombatEngineAPI engine) {
        ship.setCollisionClass(oldCollision);
        ship.getCustomData().remove(KEY);
        engine.removePlugin(this);
    }

    private ShipAPI findContact(Vector2f dir) {
        float r = ship.getCollisionRadius();
        Vector2f nose = new Vector2f(ship.getLocation().x + dir.x * r * 0.75f, ship.getLocation().y + dir.y * r * 0.75f);
        for (ShipAPI s : CombatUtils.getShipsWithinRange(ship.getLocation(), r * 2f)) {
            if (!isObstacle(s)) continue;
            if (CollisionUtils.isPointWithinBounds(nose, s) || CollisionUtils.isPointWithinBounds(ship.getLocation(), s)) return s;
        }
        return null;
    }

    private boolean isObstacle(ShipAPI s) {
        return s != ship && !s.isFighter() && SW_Util.isLive(s) && !s.isPhased();
    }

    private boolean overlapsAnything(Vector2f p, float r) {
        Vector2f dir = SW_Util.dir(ship.getFacing());
        Vector2f perp = new Vector2f(-dir.y, dir.x);
        Vector2f[] samples = {
                p,
                new Vector2f(p.x + dir.x * r * 1.2f, p.y + dir.y * r * 1.2f),
                new Vector2f(p.x - dir.x * r * 1.2f, p.y - dir.y * r * 1.2f),
                new Vector2f(p.x + perp.x * r, p.y + perp.y * r),
                new Vector2f(p.x - perp.x * r, p.y - perp.y * r),
        };
        for (ShipAPI s : CombatUtils.getShipsWithinRange(p, r * 3f + 400f)) {
            if (!isObstacle(s)) continue;
            for (Vector2f q : samples) {
                if (CollisionUtils.isPointWithinBounds(q, s)) return true;
            }
        }
        return false;
    }

    private void passThrough(CombatEngineAPI engine, Vector2f dir, float speed) {
        Vector2f from = new Vector2f(ship.getLocation());
        float r = ship.getCollisionRadius() * 0.5f;
        Map<ShipAPI, Vector2f> victims = new LinkedHashMap<>();
        Vector2f landing = null;
        boolean wasInside = true;

        for (float d = 20f; d <= MAX_JUMP; d += 20f) {
            Vector2f p = new Vector2f(from.x + dir.x * d, from.y + dir.y * d);
            for (ShipAPI s : CombatUtils.getShipsWithinRange(p, 50f)) {
                if (!isObstacle(s) || s.getOwner() == ship.getOwner() || victims.containsKey(s)) continue;
                if (CollisionUtils.isPointWithinBounds(p, s)) victims.put(s, p);
            }
            boolean inside = overlapsAnything(p, r);
            if (!inside && !wasInside) {
                landing = p;
                break;
            }
            wasInside = inside;
        }
        if (landing == null) return; // nowhere to go: just stop dashing

        float damage = (float) Math.sqrt(Math.max(1f, ship.getMass())) * speed / DAMAGE_DIVISOR;
        float total = 0f;
        for (Map.Entry<ShipAPI, Vector2f> e : victims.entrySet()) {
            engine.applyDamage(e.getKey(), e.getValue(), damage, DamageType.HIGH_EXPLOSIVE, 0f, true, false, ship, true);
            engine.spawnExplosion(e.getValue(), e.getKey().getVelocity(), ARC_FRINGE, 120f, 0.6f);
            total += damage;
        }

        ship.getLocation().set(landing);
        engine.spawnEmpArcVisual(from, null, landing, ship, 25f, ARC_FRINGE, ARC_CORE);
        engine.addHitParticle(from, new Vector2f(), ship.getCollisionRadius() * 3f, 1f, 0.4f, ARC_FRINGE);
        engine.addHitParticle(landing, new Vector2f(), ship.getCollisionRadius() * 3f, 1f, 0.4f, ARC_FRINGE);
        Global.getSoundPlayer().playSound("system_phase_teleporter", 1f, 1f, landing, ship.getVelocity());

        if (total > 0f) {
            Vector2f bow = new Vector2f(landing.x + dir.x * ship.getCollisionRadius() * 0.5f,
                    landing.y + dir.y * ship.getCollisionRadius() * 0.5f);
            engine.applyDamage(ship, bow, total * SELF_DAMAGE_FRACTION, DamageType.HIGH_EXPLOSIVE, 0f, true, false, ship, false);
            if (ship == engine.getPlayerShip()) {
                engine.addFloatingText(landing, "-" + Math.round(total * SELF_DAMAGE_FRACTION) + " ram stress", 24f,
                        new Color(255, 120, 80), ship, 0.5f, 1.5f);
            }
        }
    }
}
