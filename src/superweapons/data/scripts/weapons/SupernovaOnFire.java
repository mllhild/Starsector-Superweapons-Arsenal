package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.plugins.SW_SupernovaPlugin;

/** Dweller's Star (formerly XC-T45 Supernova Launcher): hands each charge to SW_SupernovaPlugin. */
public class SupernovaOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        engine.addPlugin(new SW_SupernovaPlugin(proj, weapon.getShip()));
    }
}
