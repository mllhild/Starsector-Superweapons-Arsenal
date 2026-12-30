package data.scripts.weapons;

import java.util.ArrayList;
import java.util.List;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import org.dark.shaders.distortion.RippleDistortion;
import org.dark.shaders.distortion.DistortionShader;
import org.lazywizard.lazylib.combat.entities.SimpleEntity;
import java.awt.Color;
import java.util.*;
import org.lazywizard.lazylib.VectorUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Dweller's Star (formerly XC-T45 Supernova) charge hitting something. The splash is shared with SW_SupernovaPlugin,
 * which also handles the detonation at the end of the charge's flight, the slow shards and
 * the expanding shockwave.
 */
public class SupernovaOnHit implements OnHitEffectPlugin {

    private static final float SPLASH_RANGE = 350f;
		    private static final Color COLOR1 = new Color(200, 20, 50, 70);
    private static final Color COLOR2 = new Color(255, 60, 80, 125);
    private static final Vector2f ZERO = new Vector2f();


    @Override
    public void onHit(DamagingProjectileAPI projectile,
            CombatEntityAPI target,
            Vector2f point,
            boolean shieldHit,
            ApplyDamageResultAPI damageResult,
            CombatEngineAPI engine)
	{
        if (target == null || point == null || target instanceof MissileAPI) {
            return;
        }
		splash(engine, projectile.getSource(), point, projectile.getDamageAmount(), target);
		data.scripts.plugins.SW_SupernovaPlugin.markHit(projectile);
    }

	/**
	 * The charge's splash: every other ship within SPLASH_RANGE takes the charge's damage as five
	 * energy arcs (stations and station modules half of it), every missile in range (other than
	 * Supernova charges) takes it outright. directTarget is the ship the charge hit, if any.
	 */
	public static void splash(CombatEngineAPI engine, ShipAPI source, Vector2f point, float DAMAGE, CombatEntityAPI directTarget) {
		for (MissileAPI Missile : CombatUtils.getMissilesWithinRange(point, SPLASH_RANGE)) {
			if (Missile.getWeapon() != null && Missile.getWeapon().getSpec() != null
					&& Missile.getWeapon().getSpec().hasTag("supernova")) continue;
			engine.applyDamage(Missile, point, DAMAGE, DamageType.ENERGY, 0f, false, false, source, true);
		}

		for (ShipAPI Starget : CombatUtils.getShipsWithinRange(point, SPLASH_RANGE)) {
			if (Starget == directTarget) continue;
			float perArc = DAMAGE / 5f;
			if (Starget.isStation() || Starget.isStationModule()) perArc *= data.scripts.plugins.SW_SupernovaPlugin.STATION_DAMAGE_MULT;
			// Shrouded Dwellers are fed instead of hurt; the firing ship is repaired by part of the damage to enemies.
			perArc = data.scripts.plugins.SW_SupernovaPlugin.feed(source, Starget, perArc * 5f) / 5f;
			if (perArc <= 0f) continue;
			for (int i = 0; i < 5; i++){
				engine.spawnEmpArc(source, point, Starget, Starget,
					DamageType.ENERGY,
					perArc,
					0f, // emp
					100000f, // max range
					"Phalanx_Explode",
					0f, // thickness
					COLOR1,
					COLOR1.brighter());
			}
		}

		RippleDistortion ripple = new RippleDistortion(point, ZERO);
		ripple.setSize(1000f);
		ripple.setIntensity(200f);
		ripple.setFrameRate(30f);
		ripple.fadeInSize(0.8f);
		ripple.fadeOutIntensity(0.5f);

		engine.spawnExplosion(point, ZERO, COLOR1, 1000f, 1.5f);
		engine.spawnExplosion(point, ZERO, COLOR2, 650f, 0.7f);
		Global.getSoundPlayer().playSound("Phalanx_Explode", 1f, 1f, point, ZERO);
		DistortionShader.addDistortion(ripple);

		for (int i = 0; i < 6; i++){
			float RotationAmount = 60 * i + (float) Math.random() * 25f;
			Vector2f Loc = new Vector2f(point.x + 300f, point.y);
			Loc = VectorUtils.rotateAroundPivot(Loc, point, RotationAmount, Loc);
			Vector2f targetOffset = MathUtils.getRandomPointOnCircumference(Loc, 130f);
			engine.spawnEmpArc(source, Loc , null, new SimpleEntity(targetOffset),
				DamageType.ENERGY, 0f, 0f, 100000f, null, 50f, COLOR2, COLOR2.brighter());
		}
	}
}
