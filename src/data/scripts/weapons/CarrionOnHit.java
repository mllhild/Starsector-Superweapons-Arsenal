package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import data.scripts.plugins.SW_CarrionCascade;
import org.lwjgl.util.vector.Vector2f;

/**
 * Carrion Cascade (the torpedo and every copy of it a wreck releases): when a hit on a ship
 * kills it, the wreck ruptures and releases a new swarm of copies (SW_CarrionCascade).
 */
public class CarrionOnHit implements OnHitEffectPlugin {

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI result, CombatEngineAPI engine) {
        if (!(target instanceof ShipAPI)) return;
        ShipAPI ship = (ShipAPI) target;
        if (ship.isFighter() || ship.isStation() || ship.isStationModule()) return;
        int gen = SW_CarrionCascade.generationOf(proj);
        engine.addPlugin(new SW_CarrionCascade(proj.getSource(), ship, gen + 1, proj.getDamageAmount()));
    }
}
