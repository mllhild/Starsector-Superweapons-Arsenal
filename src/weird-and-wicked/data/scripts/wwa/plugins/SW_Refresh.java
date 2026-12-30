package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Short-lived effects on ships that are kept alive by refreshing them.
 *
 * A weapon calls maintain() every frame (or once, with a longer duration) while its effect
 * should hold. The effect is applied the first time, every() runs each frame while it is
 * active, and unapply() runs once nobody has refreshed it for its duration. This is how the
 * beams (Tether, Current) and the slow fields (Rift Wake) clean up after themselves even
 * though a beam plugin stops being called the moment the beam turns off.
 *
 * One plugin instance per battle, stored in the engine's custom data.
 */
public class SW_Refresh extends BaseEveryFrameCombatPlugin {

    public interface Effect {
        void apply(ShipAPI s);
        void unapply(ShipAPI s);
        /** Called every frame while the effect is active. */
        default void every(ShipAPI s, float amount) {}
    }

    private static final String KEY = "sw_refresh_plugin";

    private static final class Entry {
        final ShipAPI ship;
        final Effect effect;
        float left;
        Entry(ShipAPI ship, Effect effect, float left) {
            this.ship = ship;
            this.effect = effect;
            this.left = left;
        }
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();

    private static SW_Refresh get(CombatEngineAPI engine) {
        Object o = engine.getCustomData().get(KEY);
        if (o instanceof SW_Refresh) return (SW_Refresh) o;
        SW_Refresh r = new SW_Refresh();
        engine.getCustomData().put(KEY, r);
        engine.addPlugin(r);
        return r;
    }

    /**
     * Keep effect id on ship s for at least duration more seconds. The Effect instance
     * passed the first time is the one used; later calls only extend the timer.
     */
    public static void maintain(ShipAPI s, String id, float duration, Effect effect) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || s == null) return;
        SW_Refresh r = get(engine);
        String k = id + "@" + System.identityHashCode(s);
        Entry e = r.entries.get(k);
        if (e == null) {
            e = new Entry(s, effect, duration);
            r.entries.put(k, e);
            effect.apply(s);
        } else {
            e.left = Math.max(e.left, duration);
        }
    }

    /** True if effect id is currently active on s. */
    public static boolean isActive(ShipAPI s, String id) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || s == null) return false;
        Object o = engine.getCustomData().get(KEY);
        return o instanceof SW_Refresh
                && ((SW_Refresh) o).entries.containsKey(id + "@" + System.identityHashCode(s));
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;
        Iterator<Entry> it = entries.values().iterator();
        while (it.hasNext()) {
            Entry e = it.next();
            e.left -= amount;
            boolean gone = !engine.isEntityInPlay(e.ship) || !e.ship.isAlive();
            if (e.left <= 0f || gone) {
                e.effect.unapply(e.ship);
                it.remove();
                continue;
            }
            e.effect.every(e.ship, amount);
        }
    }
}
