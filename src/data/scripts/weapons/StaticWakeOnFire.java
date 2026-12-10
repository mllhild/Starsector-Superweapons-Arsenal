package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.plugins.SW_StaticWakePlugin;

/**
 * Static Wake rockets (small, medium, large): every rocket drags a field of static behind
 * it that zaps enemy missiles and fighters it passes and scrambles enemy ships' gunnery.
 * The field gets wider with the mount size.
 */
public class StaticWakeOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        float radius, damage, emp;
        switch (weapon.getSize()) {
            case SMALL:
                radius = 130f; damage = 40f; emp = 150f;
                break;
            case MEDIUM:
                radius = 200f; damage = 60f; emp = 250f;
                break;
            default:
                radius = 300f; damage = 80f; emp = 350f;
                break;
        }
        engine.addPlugin(new SW_StaticWakePlugin(proj, weapon.getShip(), radius, damage, emp));
    }
}
