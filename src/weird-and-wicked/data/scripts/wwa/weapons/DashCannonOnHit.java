package data.scripts.wwa.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import data.scripts.wwa.plugins.SW_Refresh;
import data.scripts.wwa.plugins.SW_Util;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;

/**
 * Phase-Shear Dash Cannon. A hit (shield or hull) makes the target lunge along its OWN
 * facing, not along the shot: a ship flying at you lunges into you, a ship turning away
 * lunges away. Speed added depends on hull size. For LOCK seconds it can't steer or
 * throttle. A hit also has DISRUPT_CHANCE to jam its phase cloak for DISRUPT_COOLDOWN
 * seconds. Phased ships are hit too (see DashCannonOnFire), always jammed, and knocked
 * out of phase.
 */
public class DashCannonOnHit implements OnHitEffectPlugin {

    public static final float FIGHTER = 500f, FRIGATE = 450f, DESTROYER = 350f, CRUISER = 250f, CAPITAL = 150f;
    public static final float LOCK = 1f;
    public static final float DISRUPT_CHANCE = 0.25f;
    public static final float DISRUPT_COOLDOWN = 3f;
    private static final String KEY = "sw_dash_lock";
    private static final Color SHEAR = new Color(190, 90, 255, 255);

    static final SW_Refresh.Effect LOCKED = new SW_Refresh.Effect() {
        @Override public void apply(ShipAPI s) {}
        @Override public void unapply(ShipAPI s) {}
        @Override
        public void every(ShipAPI s, float amount) {
            s.blockCommandForOneFrame(ShipCommand.TURN_LEFT);
            s.blockCommandForOneFrame(ShipCommand.TURN_RIGHT);
            s.blockCommandForOneFrame(ShipCommand.ACCELERATE);
            s.blockCommandForOneFrame(ShipCommand.ACCELERATE_BACKWARDS);
            s.blockCommandForOneFrame(ShipCommand.DECELERATE);
            s.blockCommandForOneFrame(ShipCommand.STRAFE_LEFT);
            s.blockCommandForOneFrame(ShipCommand.STRAFE_RIGHT);
            s.setJitter(KEY, new Color(190, 90, 255, 90), 0.8f, 4, 6f);
        }
    };

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI result, CombatEngineAPI engine) {
        if (target instanceof ShipAPI) apply(engine, (ShipAPI) target, point, false);
    }

    /** The dash and phase jam, shared with the phased-ship hit in DashCannonOnFire. */
    static void apply(CombatEngineAPI engine, ShipAPI ship, Vector2f point, boolean forceJam) {
        if (ship.getParentStation() != null) ship = ship.getParentStation();
        if (!SW_Util.isLive(ship)) return;

        ShipSystemAPI cloak = ship.getPhaseCloak();
        if (cloak != null && (forceJam || Math.random() < DISRUPT_CHANCE)) {
            if (cloak.isActive()) cloak.deactivate();
            cloak.setCooldownRemaining(Math.max(cloak.getCooldownRemaining(), DISRUPT_COOLDOWN));
            engine.addFloatingText(point, "Phase coil jammed", 20f, SHEAR, ship, 0.5f, 1f);
        }

        if (!SW_Util.isMovable(ship)) return;
        float dv = SW_Util.bySize(ship, FIGHTER, FRIGATE, DESTROYER, CRUISER, CAPITAL);
        Vector2f dir = SW_Util.dir(ship.getFacing());
        ship.getVelocity().x += dir.x * dv;
        ship.getVelocity().y += dir.y * dv;
        SW_Refresh.maintain(ship, KEY, LOCK, LOCKED);
        engine.spawnExplosion(point, ship.getVelocity(), SHEAR, 70f, 0.4f);
        Global.getSoundPlayer().playSound("system_phase_skimmer", 1.1f, 1f, ship.getLocation(), ship.getVelocity());
    }
}
