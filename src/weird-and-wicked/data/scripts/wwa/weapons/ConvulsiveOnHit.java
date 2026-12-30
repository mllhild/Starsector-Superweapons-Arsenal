package data.scripts.wwa.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import data.scripts.wwa.plugins.SW_Refresh;
import data.scripts.wwa.plugins.SW_Util;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;

/**
 * Convulsive Pulse: the hit ship (any side) is thrown along the slug's line of travel,
 * as if it had used a Convulsive Lunge it didn't ask for. Speed added depends on hull size
 * (fighter, frigate, destroyer, cruiser, capital); half on shields. For SEIZE seconds the
 * ship can't use its engines to fight the throw. No effect on stations or modules.
 */
public class ConvulsiveOnHit implements OnHitEffectPlugin {

    public static final float FIGHTER = 600f, FRIGATE = 500f, DESTROYER = 350f, CRUISER = 220f, CAPITAL = 120f;
    public static final float SHIELD_MULT = 0.5f;
    public static final float SEIZE = 1f;
    private static final String KEY = "sw_convulsive_seize";
    private static final Color RIFT = new Color(200, 40, 70, 255);

    static final SW_Refresh.Effect SEIZED = new SW_Refresh.Effect() {
        @Override public void apply(ShipAPI s) {}
        @Override public void unapply(ShipAPI s) {}
        @Override
        public void every(ShipAPI s, float amount) {
            s.blockCommandForOneFrame(ShipCommand.ACCELERATE);
            s.blockCommandForOneFrame(ShipCommand.ACCELERATE_BACKWARDS);
            s.blockCommandForOneFrame(ShipCommand.DECELERATE);
            s.blockCommandForOneFrame(ShipCommand.STRAFE_LEFT);
            s.blockCommandForOneFrame(ShipCommand.STRAFE_RIGHT);
            s.setJitter(KEY, new Color(200, 40, 70, 80), 0.7f, 3, 5f);
        }
    };

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI result, CombatEngineAPI engine) {
        if (!(target instanceof ShipAPI)) return;
        ShipAPI ship = (ShipAPI) target;
        if (!SW_Util.isMovable(ship)) return;
        float dv = SW_Util.bySize(ship, FIGHTER, FRIGATE, DESTROYER, CRUISER, CAPITAL);
        if (shieldHit) dv *= SHIELD_MULT;
        Vector2f dir = SW_Util.dir(proj.getFacing());
        ship.getVelocity().x += dir.x * dv;
        ship.getVelocity().y += dir.y * dv;
        SW_Refresh.maintain(ship, KEY, SEIZE, SEIZED);
        engine.spawnExplosion(point, ship.getVelocity(), RIFT, 60f, 0.4f);
        Global.getSoundPlayer().playSound("system_convulsive_lunge", 1.2f, 0.8f, point, ship.getVelocity());
    }
}
