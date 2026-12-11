package data.scripts.plugins;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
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
}
