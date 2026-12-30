package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_SkipchargePlugin;

/**
 * Skipcharge torpedo: a medium-mount Phase Reaper. Unguided Reaper torpedoes that skip in and
 * out of phase (SW_SkipchargePlugin, 1 s phased / 1 s in normal space). Dropping out of phase
 * inside an enemy hull detonates the full warhead there, ignoring shields.
 */
public class SkipchargeOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        if (proj instanceof MissileAPI) engine.addPlugin(new SW_SkipchargePlugin((MissileAPI) proj, weapon.getShip(),
                SW_SkipchargePlugin.PHASED_TIME, SW_SkipchargePlugin.REAL_TIME, proj.getDamageAmount()));
    }
}
