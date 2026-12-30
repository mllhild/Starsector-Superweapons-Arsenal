package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import data.scripts.wwa.plugins.SW_Util;
import org.lwjgl.util.vector.Vector2f;

/**
 * Neoferric Octocoil and Recoil Hellbore shells: what they hit is shoved along the shell's
 * flight path with TARGET_FRACTION of the impulse that kicked the firing ship. Same rule as
 * the recoil: a fixed impulse divided by the target's mass, so frigates are knocked around
 * and capitals barely move. Stations and their modules are never moved.
 */
public class RecoilPushOnHit implements OnHitEffectPlugin {

    public static final float TARGET_FRACTION = 0.5f;

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI result, CombatEngineAPI engine) {
        if (!(target instanceof ShipAPI)) return;
        ShipAPI ship = (ShipAPI) target;
        if (!SW_Util.isMovable(ship)) return;

        float impulse = OctocoilEveryFrame.IMPULSE_PER_SHOT;
        if (proj.getWeapon() != null && "sw_recoilhellbore".equals(proj.getWeapon().getId())) {
            impulse *= RecoilHellboreEveryFrame.OCTOCOIL_BURST;
        }
        float dv = impulse * TARGET_FRACTION / Math.max(ship.getMass(), 50f);
        Vector2f dir = SW_Util.dir(proj.getFacing());
        ship.getVelocity().x += dir.x * dv;
        ship.getVelocity().y += dir.y * dv;
    }
}
