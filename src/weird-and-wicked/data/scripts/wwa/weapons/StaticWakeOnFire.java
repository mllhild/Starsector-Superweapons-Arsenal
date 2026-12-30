package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_RiftWakeManager;
import data.scripts.wwa.plugins.SW_StaticWakePlugin;

/**
 * Static Wake rockets (small, medium, large): every rocket drags a field of static behind
 * it that zaps enemy missiles and fighters it passes and scrambles enemy ships' gunnery.
 * The field gets wider with the mount size.
 *
 * The rocket also leaves a short-lived blue wake (SW_RiftWakeManager.STATIC) that slows
 * everything in it like a Rift Wake and zaps enemies inside with WAKE_EMP_FRACTION of the
 * rocket's EMP every half second. The wake starts clear of the firing ship.
 */
public class StaticWakeOnFire implements OnFireEffectPlugin {

    public static final float WAKE_EMP_FRACTION = 0.3f;

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        float radius, damage, emp;
        switch (weapon.getSize()) {
            case SMALL:
                radius = 250f; damage = 40f; emp = 150f;
                break;
            case MEDIUM:
                radius = 320f; damage = 60f; emp = 250f;
                break;
            default:
                radius = 420f; damage = 80f; emp = 350f;
                break;
        }
        engine.addPlugin(new SW_StaticWakePlugin(proj, weapon.getShip(), radius, damage, emp));
        float arm = weapon.getShip() != null ? weapon.getShip().getCollisionRadius() + 50f : 100f;
        SW_RiftWakeManager.track(proj, SW_RiftWakeManager.STATIC.withEmp(emp * WAKE_EMP_FRACTION),
                weapon.getShip(), arm);
    }
}
