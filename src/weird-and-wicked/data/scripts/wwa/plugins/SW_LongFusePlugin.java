package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.loading.DamagingExplosionSpec;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;

/**
 * Long Fuse siege rocket. The fuse is set at launch to the distance of the aim point
 * (clamped between MIN_FUSE and the weapon's range). The warhead only arms when it has
 * flown exactly that far, and then it detonates on the spot: a huge high explosive blast
 * that hits everything in range, friend, foe and the launcher alike.
 *
 * If the rocket hits anything before that it is a dud and does nothing. If it is shot down
 * it does nothing. It has no guidance at all.
 */
public class SW_LongFusePlugin extends SW_BurstTracker {

    public static final float MIN_FUSE = 500f;
    public static final float BLAST_RADIUS = 500f;
    public static final float CORE_RADIUS = 250f;
    public static final float MAX_DAMAGE = 5000f;
    public static final float MIN_DAMAGE = 1500f;

    private static final Color FLASH = new Color(255, 190, 120, 255);
    private static final Color SMOKE = new Color(255, 120, 60, 255);
    private static final Color DUD = new Color(200, 200, 200, 255);

    public SW_LongFusePlugin(DamagingProjectileAPI proj, ShipAPI source, Vector2f aim, float range) {
        super(proj, source, aim);
        float fuse = burstDistance > 0f ? burstDistance : range;
        burstDistance = Math.max(MIN_FUSE, Math.min(range, fuse));
    }

    @Override
    protected boolean onBurst(CombatEngineAPI engine, Burst why, Vector2f loc) {
        if (why != Burst.AIM_REACHED) {
            String text = why == Burst.HIT ? "Dud" : "Fuse lost";
            engine.addFloatingText(loc, text, 26f, DUD, null, 0.5f, 1.5f);
            engine.addSmokeParticle(loc, new Vector2f(), 60f, 0.6f, 1.5f, DUD);
            return false;
        }

        DamagingExplosionSpec spec = new DamagingExplosionSpec(0.3f, BLAST_RADIUS, CORE_RADIUS, MAX_DAMAGE, MIN_DAMAGE,
                CollisionClass.PROJECTILE_FF, CollisionClass.PROJECTILE_FIGHTER,
                6f, 6f, 2f, 150, FLASH, SMOKE);
        spec.setDamageType(DamageType.HIGH_EXPLOSIVE);
        spec.setUseDetailedExplosion(true);
        engine.spawnDamagingExplosion(spec, source, loc, true);
        engine.spawnExplosion(loc, new Vector2f(), FLASH, BLAST_RADIUS * 2f, 1.5f);
        Global.getSoundPlayer().playSound("WWA_Supernova_Explode", 1f, 1f, loc, new Vector2f());
        return false;
    }
}
