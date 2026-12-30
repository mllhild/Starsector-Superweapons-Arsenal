package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.BeamAPI;
import com.fs.starfarer.api.combat.BeamEffectPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI.WeaponSize;
import data.scripts.wwa.plugins.SW_HeatManager;

/**
 * Thermal Lance Array (small and medium): while the beam is on a ship it builds heat on
 * that ship (SW_HeatManager): HEAT_SMALL or HEAT_MEDIUM stacks per second of contact.
 */
public class ThermalLanceBeamEffect implements BeamEffectPlugin {

    public static final float HEAT_SMALL = 3f;
    public static final float HEAT_MEDIUM = 6f;

    @Override
    public void advance(float amount, CombatEngineAPI engine, BeamAPI beam) {
        if (engine.isPaused() || beam.getBrightness() < 0.99f) return;
        if (!(beam.getDamageTarget() instanceof ShipAPI)) return;
        ShipAPI target = (ShipAPI) beam.getDamageTarget();
        if (!target.isAlive() || target.isHulk()) return;
        float rate = beam.getWeapon().getSize() == WeaponSize.SMALL ? HEAT_SMALL : HEAT_MEDIUM;
        SW_HeatManager.addHeat(target, rate * amount);
    }
}
