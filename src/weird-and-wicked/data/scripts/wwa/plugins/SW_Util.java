package data.scripts.wwa.plugins;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipAPI.HullSize;
import java.util.Map;
import org.lwjgl.util.vector.Vector2f;

/** Small helpers shared by the 3.1 idea-note weapons. */
public final class SW_Util {

    private SW_Util() {}

    /**
     * Where the firing ship wants a shot to end up. A ship flown by hand (no ship AI) aims at
     * the mouse cursor. An AI ship aims at its current ship target, or failing that at its
     * "mouse target", which the game also keeps up to date for AI ships (see ShipAPI).
     * Null if none of these is known.
     *
     * The old version only used the cursor when isUIAutopilotOn() was false, which is not the
     * same as "the player is flying": the cursor was ignored and Long Fuse rockets always went
     * off at full range.
     */
    public static Vector2f aimPoint(CombatEngineAPI engine, ShipAPI ship) {
        if (ship == null) return null;
        boolean manual = ship == engine.getPlayerShip() && ship.getShipAI() == null;
        if (manual && ship.getMouseTarget() != null) return new Vector2f(ship.getMouseTarget());
        if (ship.getShipTarget() != null) return new Vector2f(ship.getShipTarget().getLocation());
        if (ship.getMouseTarget() != null) return new Vector2f(ship.getMouseTarget());
        return null;
    }

    /** True for a ship that is still a valid thing to affect (alive, not a wreck). */
    public static boolean isLive(ShipAPI s) {
        return s != null && s.isAlive() && !s.isHulk();
    }

    /**
     * Reference counter in a ship's custom data, so overlapping effects of the same kind
     * apply once and are removed only when the last one ends. Returns the new count.
     */
    public static int addCount(ShipAPI s, String key, int delta) {
        Map<String, Object> data = s.getCustomData();
        int count = data.get(key) instanceof Integer ? (Integer) data.get(key) : 0;
        count = Math.max(0, count + delta);
        s.setCustomData(key, count);
        return count;
    }

    /** Unit vector for an angle in degrees. */
    public static Vector2f dir(float angleDeg) {
        double r = Math.toRadians(angleDeg);
        return new Vector2f((float) Math.cos(r), (float) Math.sin(r));
    }

    /**
     * True for a ship that movement weapons may shove around: alive, not a station and not
     * a module bolted to one (modules would tear away from their parent).
     */
    public static boolean isMovable(ShipAPI s) {
        return isLive(s) && !s.isStation() && !s.isStationModule() && s.getParentStation() == null;
    }

    /** Pick a value by hull size: fighter, frigate, destroyer, cruiser, capital. */
    public static float bySize(ShipAPI s, float fighter, float frigate, float destroyer, float cruiser, float capital) {
        HullSize h = s.getHullSize();
        if (h == HullSize.FIGHTER || s.isFighter()) return fighter;
        if (h == HullSize.FRIGATE) return frigate;
        if (h == HullSize.DESTROYER) return destroyer;
        if (h == HullSize.CRUISER) return cruiser;
        return capital;
    }

    /**
     * Accelerate a ship along dir (any length) by force / mass for this frame, never more
     * than maxAccel units per second squared. Heavy ships barely move, light ones fly.
     */
    public static void pull(ShipAPI s, Vector2f dir, float force, float maxAccel, float amount) {
        float len = dir.length();
        if (len <= 0.001f) return;
        float accel = Math.min(maxAccel, force / Math.max(s.getMass(), 10f));
        float k = accel * amount / len;
        s.getVelocity().x += dir.x * k;
        s.getVelocity().y += dir.y * k;
    }
}
