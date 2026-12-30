package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.loading.DamagingExplosionSpec;
import com.fs.starfarer.api.combat.CollisionClass;
import com.fs.starfarer.api.combat.DamageType;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;
import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Damage for piercing projectiles (Electromagnetic Railgun, Light Spear shards, Z950 Flash).
 *
 * Damage is dealt by distance travelled, not per frame: a projectile deals 100% of its current
 * damage (60% for the Railgun) for every DAMAGE_DISTANCE units it travels, in ticks spaced at least TICK_DISTANCE apart.
 * The old version ticked every frame, so it dealt more damage at higher frame rates
 * (about 20% more at 144 FPS than at 60). The numbers below reproduce the old 60 FPS damage.
 */
public class SW_PiercingProjectileBehaviour extends BaseEveryFrameCombatPlugin {

	private static final Color COLOR = new Color(255, 255, 255, 0);
	private static final float DAMAGE_DISTANCE = 150f;	//Full damage is dealt every 150 units travelled (matches the tooltips).
	private static final float TICK_DISTANCE = 50f;		//Minimum distance between two damage ticks.
	private static final float RAILGUN_FRACTION = 0.6f;	//Electromagnetic Railgun deals 60% of its damage every DAMAGE_DISTANCE (issue #24).

	private final Map<DamagingProjectileAPI, Vector2f> lastPosition = new HashMap<>();
	private final Map<DamagingProjectileAPI, Float> travelled = new HashMap<>();

    @Override
    public void advance(float amount, List events) {
		CombatEngineAPI engine = Global.getCombatEngine();
		if (engine == null || engine.isPaused()) {return;}

		//Forget projectiles that are gone.
		for (Iterator<DamagingProjectileAPI> it = lastPosition.keySet().iterator(); it.hasNext();){
			DamagingProjectileAPI Proj = it.next();
			if (Proj.isExpired() || Proj.isFading() || !engine.isEntityInPlay(Proj)){
				it.remove();
				travelled.remove(Proj);
			}
		}

		for (DamagingProjectileAPI Proj : engine.getProjectiles()){
			if (Proj == null || Proj.getCollisionClass() != CollisionClass.NONE || Proj.getWeapon() == null
					|| Proj.getWeapon().getSpec() == null || Proj.isFading())
				continue;

			boolean railgun = Proj.getWeapon().getSpec().hasTag("sw_railgun");
			boolean lightspear = Proj.getWeapon().getSpec().hasTag("sw_lightspear");
			boolean flash = Proj.getWeapon().getSpec().hasTag("sw_flash");
			if (!railgun && !lightspear && !flash)
				continue;

			Vector2f point = Proj.getLocation();
			Vector2f last = lastPosition.get(Proj);
			if (last == null){
				lastPosition.put(Proj, new Vector2f(point));
				travelled.put(Proj, 0f);
				continue;
			}
			float distance = travelled.get(Proj) + MathUtils.getDistance(last, point);
			last.set(point);
			if (distance < TICK_DISTANCE){
				travelled.put(Proj, distance);
				continue;
			}
			travelled.put(Proj, 0f);

			float Impact = Proj.getDamageAmount() * (distance / DAMAGE_DISTANCE);

			//Electromagnetic Railgun
			if (railgun){
				DamagingExplosionSpec PierceEffect = CalculateDamage(Impact * RAILGUN_FRACTION, 20f);
				PierceEffect.setDamageType(DamageType.ENERGY);
				engine.spawnDamagingExplosion(PierceEffect, Proj.getSource(), point, false);
			}
			//Light Spear shards
			if (lightspear){
				DamagingExplosionSpec PierceEffect = CalculateDamage(Impact, 15f);
				PierceEffect.setDamageType(DamageType.ENERGY);
				engine.spawnDamagingExplosion(PierceEffect, Proj.getSource(), point, true);
			}
			//Z950 Flash: every damage type at once
			if (flash){
				DamageType[] types = {DamageType.ENERGY, DamageType.KINETIC, DamageType.HIGH_EXPLOSIVE, DamageType.FRAGMENTATION};
				for (DamageType type : types){
					DamagingExplosionSpec PierceEffect = CalculateDamage(Impact, 30f);
					PierceEffect.setDamageType(type);
					engine.spawnDamagingExplosion(PierceEffect, Proj.getSource(), point, false);
				}
			}
		}
	}

	public DamagingExplosionSpec CalculateDamage(float Impact, float AoE){
		DamagingExplosionSpec DamageSpec = new DamagingExplosionSpec(
			0.05f,				//duration
			AoE * 1.5f,			//radius
			AoE, 				//coreRadius
			Impact,				//maxDamage
			Impact,				//minDamage
			CollisionClass.HITS_SHIPS_AND_ASTEROIDS,	//collisionClass
			CollisionClass.PROJECTILE_FF,				//collisionClassByFighter
			12f,				//particleSizeMin,
			20f,				//particleSizeRange
			0.5f,				//particleDuration
			10, 				//particleCount
			COLOR,
			COLOR);
		DamageSpec.setShowGraphic(false);
		return DamageSpec;
	}
}
