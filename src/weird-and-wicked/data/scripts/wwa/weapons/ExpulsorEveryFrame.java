package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_TenebrousCloudPlugin;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.lwjgl.util.vector.Vector2f;

/**
 * Tenebrous Expulsor: hands every canister it fires to SW_TenebrousCloudPlugin.
 *
 * A player-piloted ship sets the burst point with the mouse cursor. An AI ship aims it
 * at its current target. Either way the canister also bursts if it hits something,
 * is shot down, or runs out of fuel.
 */
public class ExpulsorEveryFrame implements EveryFrameWeaponEffectPlugin {

    private final Set<MissileAPI> seen = new HashSet<>();

    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (engine.isPaused()) return;
        ShipAPI ship = weapon.getShip();
        if (ship == null) return;

        Iterator<MissileAPI> it = seen.iterator();
        while (it.hasNext()) {
            if (!engine.isEntityInPlay(it.next())) it.remove();
        }

        for (MissileAPI p : engine.getMissiles()) {
            if (p.getWeapon() != weapon || seen.contains(p)) continue;
            seen.add(p);

            Vector2f aim = null;
            if (ship == engine.getPlayerShip() && !engine.isUIAutopilotOn() && ship.getMouseTarget() != null) {
                aim = new Vector2f(ship.getMouseTarget());
            } else if (ship.getShipTarget() != null) {
                aim = new Vector2f(ship.getShipTarget().getLocation());
            }
            engine.addPlugin(new SW_TenebrousCloudPlugin(p, ship, aim));
        }
    }
}
