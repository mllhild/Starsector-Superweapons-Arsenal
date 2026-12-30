package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_PhaseMinefieldPlugin;
import data.scripts.wwa.plugins.SW_Util;

/** Phase mine layer: the pod seeds a minefield in phase space at the aim point. */
public class PhaseMinesOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        ShipAPI ship = weapon.getShip();
        engine.addPlugin(new SW_PhaseMinefieldPlugin(proj, ship, SW_Util.aimPoint(engine, ship)));
    }
}
