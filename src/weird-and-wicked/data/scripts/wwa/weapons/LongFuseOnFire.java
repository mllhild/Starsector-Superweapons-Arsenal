package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_LongFusePlugin;
import data.scripts.wwa.plugins.SW_Util;

/** Long Fuse siege rocket: sets the fuse distance at launch. */
public class LongFuseOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        ShipAPI ship = weapon.getShip();
        engine.addPlugin(new SW_LongFusePlugin(proj, ship, SW_Util.aimPoint(engine, ship), weapon.getRange()));
    }
}
