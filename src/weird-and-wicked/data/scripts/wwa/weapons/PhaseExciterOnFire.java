package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_PhaseExciterField;
import data.scripts.wwa.plugins.SW_Util;

/** Phase Exciter: the charge bursts into an excitation field at the aim point. */
public class PhaseExciterOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        ShipAPI ship = weapon.getShip();
        engine.addPlugin(new SW_PhaseExciterField(proj, ship, SW_Util.aimPoint(engine, ship)));
    }
}
