package data.scripts.plugins;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.util.Map;
import org.lwjgl.util.vector.Vector2f;

/** Small helpers shared by the 3.1 idea-note weapons. */
public final class SW_Util {

    private SW_Util() {}

    /**
     * Where the firing ship wants a shot to end up: the mouse cursor when the player is flying
     * the ship by hand, otherwise the ship's current target. Null if neither is known.
     */
    public static Vector2f aimPoint(CombatEngineAPI engine, ShipAPI ship) {
        if (ship == null) return null;
        if (ship == engine.getPlayerShip() && !engine.isUIAutopilotOn() && ship.getMouseTarget() != null) {
            return new Vector2f(ship.getMouseTarget());
        }
        if (ship.getShipTarget() != null) return new Vector2f(ship.getShipTarget().getLocation());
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
