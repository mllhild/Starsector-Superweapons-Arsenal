package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_TransitRamPlugin;

/** Transit Ram: the "shot" is only a trigger. Firing throws the ship forward. */
public class TransitRamOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        engine.removeEntity(proj);
        ShipAPI ship = weapon.getShip();
        if (ship == null || !ship.isAlive()) return;
        SW_TransitRamPlugin.start(engine, ship);
    }
}
