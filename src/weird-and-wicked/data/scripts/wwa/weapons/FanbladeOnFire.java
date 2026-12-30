package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_FanbladePlugin;

/** Fanblade flak missile and torpedo: hands each shot to SW_FanbladePlugin. */
public class FanbladeOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        if ("sw_fanblade_torp".equals(weapon.getId())) {
            engine.addPlugin(new SW_FanbladePlugin(proj, weapon.getShip(), SW_FanbladePlugin.TORP_CONE_RANGE,
                    SW_FanbladePlugin.TORP_CONE_HALF_ANGLE, SW_FanbladePlugin.TORP_FUSE_RANGE, SW_FanbladePlugin.TORP_CONE_DAMAGE));
        } else {
            engine.addPlugin(new SW_FanbladePlugin(proj, weapon.getShip()));
        }
    }
}
