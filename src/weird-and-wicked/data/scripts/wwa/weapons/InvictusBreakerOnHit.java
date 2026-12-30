package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import data.scripts.wwa.plugins.SW_InvictusBreakerBlast;
import org.lwjgl.util.vector.Vector2f;

/**
 * Invictus Breaker: a Reaper-style torpedo (4000 HE, from weapon_data.csv) whose warhead
 * plants a second charge when it hits armor or hull. One second later that charge goes off
 * where it was planted (it moves with the ship) for another SW_InvictusBreakerBlast.DAMAGE
 * HE damage plus SW_InvictusBreakerBlast.HULL_FRACTION of the target's maximum hull.
 * Shield hits only get the normal torpedo damage.
 */
public class InvictusBreakerOnHit implements OnHitEffectPlugin {

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI damageResult, CombatEngineAPI engine) {
        if (shieldHit || !(target instanceof ShipAPI) || point == null) return;
        ShipAPI ship = (ShipAPI) target;
        if (!ship.isAlive() || ship.isHulk()) return;
        engine.addPlugin(new SW_InvictusBreakerBlast(ship, proj.getSource(), point));
    }
}
