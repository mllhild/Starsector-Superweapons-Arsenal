package data.scripts.wwa.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnFireEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import java.util.List;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Phase-Shear Dash Cannon: normal projectiles pass through phased ships, this one doesn't.
 * While the bolt flies, any phased ship of another side whose hull it enters is hit: it is
 * pulled out of phase, takes the bolt's damage, and gets the dash (DashCannonOnHit).
 */
public class DashCannonOnFire implements OnFireEffectPlugin {

    @Override
    public void onFire(final DamagingProjectileAPI proj, WeaponAPI weapon, CombatEngineAPI engine) {
        engine.addPlugin(new BaseEveryFrameCombatPlugin() {
            @Override
            public void advance(float amount, List events) {
                CombatEngineAPI e = Global.getCombatEngine();
                if (e.isPaused()) return;
                if (!e.isEntityInPlay(proj) || proj.didDamage() || proj.isFading()) {
                    e.removePlugin(this);
                    return;
                }
                for (ShipAPI s : CombatUtils.getShipsWithinRange(proj.getLocation(), 50f)) {
                    if (!s.isPhased() || s.getOwner() == proj.getOwner() || !s.isAlive()) continue;
                    if (!CollisionUtils.isPointWithinBounds(proj.getLocation(), s)) continue;
                    Vector2f p = new Vector2f(proj.getLocation());
                    if (s.getPhaseCloak() != null && s.getPhaseCloak().isActive()) s.getPhaseCloak().deactivate();
                    s.setPhased(false);
                    e.applyDamage(s, p, proj.getDamageAmount(), DamageType.ENERGY, 0f, true, false, proj.getSource());
                    DashCannonOnHit.apply(e, s, p, true);
                    e.removeEntity(proj);
                    e.removePlugin(this);
                    return;
                }
            }
        });
    }
}
