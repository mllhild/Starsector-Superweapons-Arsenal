package data.scripts.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import org.lwjgl.util.vector.Vector2f;

/**
 * XC-T61 Cluster Torpedo impact: no mines, instead a blast with IMPACT_DAMAGE_MULT times the
 * torpedo's damage in IMPACT_RADIUS_MULT times the normal radius.
 */
public class ClusterTorpedoOnHit implements OnHitEffectPlugin {

    public static final float IMPACT_DAMAGE_MULT = 2f;
    public static final float IMPACT_RADIUS_MULT = 1.5f;

    @Override
    public void onHit(DamagingProjectileAPI projectile, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI damageResult, CombatEngineAPI engine) {
        if (target == null || point == null) return;
        ShipAPI source = projectile.getSource();
        ClusterTorpedoOnFire.blast(engine, source, point, projectile.getDamageAmount() * IMPACT_DAMAGE_MULT,
                ClusterTorpedoOnFire.BLAST_RADIUS * IMPACT_RADIUS_MULT, ClusterTorpedoOnFire.BLAST_CORE * IMPACT_RADIUS_MULT);
    }
}
