package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.FluxTrackerAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;

/**
 * Flux Bleed Autocannon: every shell that hits a shield turns up to CONVERT of the
 * target's soft flux into hard flux, so it can't be dissipated with the shield up.
 * Nothing extra on armor, hull, or a ship that is overloaded or venting.
 */
public class FluxBleedOnHit implements OnHitEffectPlugin {

    public static final float CONVERT = 60f;
    private static final Color BLEED = new Color(255, 140, 60, 255);

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI result, CombatEngineAPI engine) {
        if (!shieldHit || !(target instanceof ShipAPI)) return;
        FluxTrackerAPI flux = ((ShipAPI) target).getFluxTracker();
        if (flux.isOverloadedOrVenting()) return;
        float soft = flux.getCurrFlux() - flux.getHardFlux();
        float amount = Math.min(CONVERT, soft);
        if (amount <= 0f) return;
        flux.setHardFlux(flux.getHardFlux() + amount);
        engine.addHitParticle(point, target.getVelocity(), 25f, 1f, 0.2f, BLEED);
    }
}
