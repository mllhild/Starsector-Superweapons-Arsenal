package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import org.lazywizard.lazylib.combat.entities.SimpleEntity;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import org.dark.shaders.distortion.RippleDistortion;
import org.dark.shaders.distortion.DistortionShader;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import org.lazywizard.lazylib.combat.CombatUtils;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import org.lazywizard.lazylib.VectorUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

import java.util.ArrayList;
import java.awt.Color;
import java.util.List;
import java.lang.Math;
import java.util.*;

public class SW_ClusterDetonator extends BaseEveryFrameCombatPlugin {
	
	private static final float SEARCH_RANGE = 400f;
	//The Supernova charge only splits after this long. It flies at 450 instead of 750, so this went
	//from 1 s to 1.7 s to keep the same arming distance (about 750 units).
	public static final float SUPERNOVA_ARM_TIME = 1.7f;
	private static final Color COLOR1 = new Color(100, 100, 225, 95);
    private static final Color COLOR2 = new Color(100, 100, 250, 115);
    private static final Color COLOR3 = new Color(220, 120, 40, 70);
    private static final Color COLOR4 = new Color(255, 180, 60, 125);
    private static final Vector2f ZERO = new Vector2f();
	
    @Override
    public void advance(float amount, List events) {
		CombatEngineAPI engine = Global.getCombatEngine();
		
		if (engine.isPaused()) {return;}
		
		
		//The Cluster Torpedo's mines are vanilla mines now (SW_ClusterMines); only the Supernova is handled here.

		//Supernova handler
		for(MissileAPI Nova : engine.getMissiles()){
			if (Nova.getWeapon() != null && Nova.getWeapon().getSpec() != null)
			if (Nova.getSource() != null && Nova.getHitpoints() > 0f && Nova.getWeapon().getSpec().hasTag("supernova") && Nova.getElapsed() > SUPERNOVA_ARM_TIME){
				
				Vector2f point2 = Nova.getLocation();
				boolean Empty = true;
				
				RippleDistortion ripple = new RippleDistortion(point2, ZERO);
					ripple.setSize(1000f);
					ripple.setIntensity(200f);
					ripple.setFrameRate(30f);
					ripple.fadeInSize(0.8f);
					ripple.fadeOutIntensity(0.5f);
				
				
				//Proximity search:
				for (ShipAPI Target : CombatUtils.getShipsWithinRange(point2, SEARCH_RANGE))
					if (Target.isAlive() && !Target.isFighter() && !Target.isAlly() && Target.getOriginalOwner() != Nova.getSource().getOriginalOwner())
						Empty = false;
				
				
				if (!Empty){
					
					//kill self
					engine.applyDamage(Nova , point2, 15000, DamageType.FRAGMENTATION, 0f, false, false, Nova.getSource(), true);
					
					//split
					for (float x = 0f; x < 20f; x++){
						engine.spawnProjectile(null, null, "sw_phalanx_single", point2 , Nova.getFacing() + 18f * x , null);
					}
					
					//Aesthetic
					engine.spawnExplosion(point2, ZERO, COLOR3, 1000f, 1.5f);
					engine.spawnExplosion(point2, ZERO, COLOR4, 650f, 0.7f);
					Global.getSoundPlayer().playUISound("Supernova_Explode", 1f, 1f);
					DistortionShader.addDistortion(ripple);
					
					for (int f = 0; f < 6; f++){
				
						float Offset = 300f;
						float RotationAmount = 60 * f + (float) Math.random() * 25f;
				
						Vector2f Loc = new Vector2f(point2.x + Offset, point2.y);
						Loc = VectorUtils.rotateAroundPivot(Loc, point2, RotationAmount, Loc);
				
						Vector2f targetOffset = MathUtils.getRandomPointOnCircumference(Loc, 130f);
				
						engine.spawnEmpArc(Nova.getSource(), Loc , null, new SimpleEntity(targetOffset), 
							DamageType.ENERGY, 
							0f,
							0f, 
							100000f,
							null,
							50f,
							COLOR2,
							COLOR2.brighter());
					}
				}
			}
		}
	}
}

