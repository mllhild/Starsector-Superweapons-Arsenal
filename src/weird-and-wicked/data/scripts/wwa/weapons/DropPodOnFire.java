package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_DropPodPlugin;
import data.scripts.wwa.plugins.SW_Util;

/**
 * Drop pod launchers. The Squadron Drop Pod always carries a Talon wing, the Derelict Drop
 * Capsule a Domain Explorarium Picket drone, and the Remnant Drop Capsule a Glimmer.
 */
public class DropPodOnFire implements OnFireEffectPlugin {

    /** Fighter wing for the Squadron Drop Pod: always Talons. */
    public static final String[] WINGS = { "talon_wing" };
    /** Derelict Drop Capsule (weapon id kept as sw_droppod_frigate for old saves): a Picket. */
    public static final String DERELICT = "picket_Assault";
    /** Remnant Drop Capsule: a Glimmer. */
    public static final String REMNANT = "glimmer_Assault";

    public static final float WING_LIFETIME = 45f;
    public static final float FRIGATE_LIFETIME = 60f;
    public static final float REMNANT_LIFETIME = 90f;
    /** Combat readiness the dropped frigates start with. */
    public static final float FRIGATE_CR = 0.6f;

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        ShipAPI ship = weapon.getShip();
        String id;
        float life, cr;
        if ("sw_droppod_remnant".equals(weapon.getId())) {
            id = REMNANT; life = REMNANT_LIFETIME; cr = FRIGATE_CR;
        } else if ("sw_droppod_frigate".equals(weapon.getId())) {
            id = DERELICT; life = FRIGATE_LIFETIME; cr = FRIGATE_CR;
        } else {
            id = WINGS[(int) (Math.random() * WINGS.length)]; life = WING_LIFETIME; cr = -1f;
        }
        engine.addPlugin(new SW_DropPodPlugin(proj, ship, SW_Util.aimPoint(engine, ship), id, life, cr));
    }
}
