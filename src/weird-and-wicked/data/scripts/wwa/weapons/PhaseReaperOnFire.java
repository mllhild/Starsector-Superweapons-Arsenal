package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.WeaponAPI;
import data.scripts.wwa.plugins.SW_SkipchargePlugin;

/**
 * Phase Reaper torpedo: a vanilla Reaper (4000 HE, unguided) that flickers in and out of
 * phase as it flies, using the Skipcharge's phase skipping. While phased it passes through
 * shields, ships and point defense. In normal space it hits like a Reaper; if it drops out
 * of phase inside an enemy hull it detonates there for its full damage, ignoring shields.
 */
public class PhaseReaperOnFire implements OnFireEffectPlugin {

    public static final float PHASED_TIME = 1f;
    public static final float REAL_TIME = 1f;

    @Override
    public void onFire(DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        if (!(proj instanceof MissileAPI)) return;
        engine.addPlugin(new SW_SkipchargePlugin((MissileAPI) proj, weapon.getShip(),
                PHASED_TIME, REAL_TIME, proj.getDamageAmount()));
    }
}
