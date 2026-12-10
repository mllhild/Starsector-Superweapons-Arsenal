package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.plugins.SW_SkipchargePlugin;

/** Skipcharge torpedo: hands every torpedo to SW_SkipchargePlugin. */
public class SkipchargeOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        if (proj instanceof MissileAPI) engine.addPlugin(new SW_SkipchargePlugin((MissileAPI) proj, weapon.getShip()));
    }
}
