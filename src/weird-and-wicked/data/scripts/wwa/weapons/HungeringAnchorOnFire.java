package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_HungeringAnchor;
import data.scripts.wwa.plugins.SW_Util;

/** Hungering Anchor: bursts into a pulling rift at the aim point, on impact, or when shot down. */
public class HungeringAnchorOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        ShipAPI ship = weapon.getShip();
        engine.addPlugin(new SW_HungeringAnchor(proj, ship, SW_Util.aimPoint(engine, ship)));
    }
}
