package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.plugins.SW_DropPodPlugin;
import data.scripts.plugins.SW_Util;

/**
 * Drop pod launchers. The medium launcher carries a fighter wing, the large one a whole
 * frigate. Which one comes out is rolled from a fixed list of common vanilla designs.
 */
public class DropPodOnFire implements OnFireEffectPlugin {

    /** Fighter wings for the Squadron Drop Pod. */
    public static final String[] WINGS = {
            "talon_wing", "broadsword_wing", "warthog_wing", "thunder_wing", "xyphos_wing",
            "dagger_wing", "piranha_wing", "gladius_wing", "claw_wing", "wasp_wing",
    };
    /** Frigate variants for the Frigate Drop Capsule. */
    public static final String[] FRIGATES = {
            "lasher_Assault", "wolf_Assault", "hound_Standard", "centurion_Assault", "cerberus_Standard",
            "kite_Interceptor", "vigilance_Standard", "brawler_Assault", "tempest_Attack", "scarab_Experimental",
            "monitor_Escort", "omen_PD",
    };

    public static final float WING_LIFETIME = 45f;
    public static final float FRIGATE_LIFETIME = 60f;
    /** Combat readiness the dropped frigates start with. */
    public static final float FRIGATE_CR = 0.6f;

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        ShipAPI ship = weapon.getShip();
        boolean frigate = weapon.getSize() == WeaponAPI.WeaponSize.LARGE;
        String[] pool = frigate ? FRIGATES : WINGS;
        String id = pool[(int) (Math.random() * pool.length)];
        engine.addPlugin(new SW_DropPodPlugin(proj, ship, SW_Util.aimPoint(engine, ship), id,
                frigate ? FRIGATE_LIFETIME : WING_LIFETIME, frigate ? FRIGATE_CR : -1f));
    }
}
