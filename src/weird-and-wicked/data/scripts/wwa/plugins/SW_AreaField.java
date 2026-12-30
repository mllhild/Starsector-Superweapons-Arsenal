package data.scripts.wwa.plugins;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * A shot that bursts into a circular field for a fixed time. Every ship inside, friend or
 * foe, fighters included, gets the subclass's effect. Overlapping fields of the same kind
 * don't stack: a per-ship counter (keyed by countKey()) makes sure the effect is applied
 * once and removed when the ship has left the last field.
 */
public abstract class SW_AreaField extends SW_BurstTracker {

    protected Vector2f center;
    protected float elapsed = 0f;
    protected final Set<ShipAPI> affected = new HashSet<>();

    protected SW_AreaField(DamagingProjectileAPI proj, ShipAPI source, Vector2f aim) {
        super(proj, source, aim);
    }

    protected abstract float radius();
    protected abstract float duration();
    protected abstract String countKey();
    /** Applied when a ship enters the first field of this kind. */
    protected abstract void apply(ShipAPI s);
    /** Removed when a ship leaves the last field of this kind. */
    protected abstract void unapply(ShipAPI s);
    /** Called every frame for every ship inside. */
    protected void whileInside(CombatEngineAPI engine, ShipAPI s, float amount) {}
    /** Status line for the player ship, or null. */
    protected abstract String[] playerStatus();
    protected abstract void draw(CombatEngineAPI engine, float amount, float fade);
    protected void onOpen(CombatEngineAPI engine) {}

    @Override
    protected boolean onBurst(CombatEngineAPI engine, Burst why, Vector2f loc) {
        center = loc;
        onOpen(engine);
        return true;
    }

    @Override
    protected boolean afterBurst(CombatEngineAPI engine, float amount) {
        elapsed += amount;
        if (elapsed >= duration()) {
            for (ShipAPI s : affected) leave(s);
            affected.clear();
            return false;
        }

        Set<ShipAPI> inside = new HashSet<>();
        for (ShipAPI s : CombatUtils.getShipsWithinRange(center, radius())) {
            if (SW_Util.isLive(s)) inside.add(s);
        }
        for (ShipAPI s : new ArrayList<>(affected)) {
            if (!inside.contains(s)) {
                leave(s);
                affected.remove(s);
            }
        }
        for (ShipAPI s : inside) {
            if (affected.add(s)) {
                if (SW_Util.addCount(s, countKey(), 1) == 1) apply(s);
            }
            whileInside(engine, s, amount);
        }

        ShipAPI player = engine.getPlayerShip();
        String[] status = playerStatus();
        if (player != null && status != null && affected.contains(player)) {
            engine.maintainStatusForPlayerShip(countKey(), status[0], status[1], status[2], true);
        }

        float fade = Math.min(1f, Math.min(elapsed / 0.75f, (duration() - elapsed) / 2f));
        draw(engine, amount, Math.max(0f, fade));
        return true;
    }

    private void leave(ShipAPI s) {
        if (SW_Util.addCount(s, countKey(), -1) == 0) unapply(s);
    }
}
