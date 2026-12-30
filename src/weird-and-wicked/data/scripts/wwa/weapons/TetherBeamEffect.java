package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.BeamAPI;
import com.fs.starfarer.api.combat.BeamEffectPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import data.scripts.wwa.plugins.SW_Refresh;
import data.scripts.wwa.plugins.SW_Util;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;

/**
 * Abyssal Tether. While the beam holds a ship (shield or hull, any side):
 *  - the target is pulled toward the firing ship with PULL_FORCE / its mass (at most
 *    MAX_ACCEL units/s^2), and the firing ship is pulled toward the target with
 *    SELF_SHARE of that force, so a light ship tethering a heavy one gets dragged in;
 *  - the target's top speed and turning are cut to SLOW_MULT.
 * The beam breaks like any beam: overload, venting, phase, or leaving range.
 */
public class TetherBeamEffect implements BeamEffectPlugin {

    public static final float PULL_FORCE = 60000f;
    public static final float MAX_ACCEL = 300f;
    public static final float SELF_SHARE = 0.35f;
    public static final float SLOW_MULT = 0.6f;
    private static final String KEY = "sw_tether_slow";
    private static final Color TENDRIL = new Color(160, 30, 60, 255);

    private static final SW_Refresh.Effect SLOW = new SW_Refresh.Effect() {
        @Override
        public void apply(ShipAPI s) {
            MutableShipStatsAPI st = s.getMutableStats();
            st.getMaxSpeed().modifyMult(KEY, SLOW_MULT);
            st.getMaxTurnRate().modifyMult(KEY, SLOW_MULT);
            st.getTurnAcceleration().modifyMult(KEY, SLOW_MULT);
        }

        @Override
        public void unapply(ShipAPI s) {
            MutableShipStatsAPI st = s.getMutableStats();
            st.getMaxSpeed().unmodify(KEY);
            st.getMaxTurnRate().unmodify(KEY);
            st.getTurnAcceleration().unmodify(KEY);
        }

        @Override
        public void every(ShipAPI s, float amount) {
            s.setJitterUnder(KEY, new Color(160, 30, 60, 90), 0.6f, 2, 6f);
        }
    };

    @Override
    public void advance(float amount, CombatEngineAPI engine, BeamAPI beam) {
        if (engine.isPaused() || beam.getBrightness() < 0.99f) return;
        if (!(beam.getDamageTarget() instanceof ShipAPI)) return;
        ShipAPI target = (ShipAPI) beam.getDamageTarget();
        ShipAPI source = beam.getSource();
        if (source == null || !SW_Util.isLive(target)) return;
        if (target.getParentStation() != null) target = target.getParentStation();

        SW_Refresh.maintain(target, KEY, 0.25f, SLOW);

        Vector2f toSource = Vector2f.sub(source.getLocation(), target.getLocation(), null);
        if (SW_Util.isMovable(target)) SW_Util.pull(target, toSource, PULL_FORCE, MAX_ACCEL, amount);
        if (SW_Util.isMovable(source)) {
            Vector2f toTarget = new Vector2f(-toSource.x, -toSource.y);
            SW_Util.pull(source, toTarget, PULL_FORCE * SELF_SHARE, MAX_ACCEL, amount);
        }

        if (Math.random() < amount * 8f) {
            engine.addNegativeParticle(beam.getTo(), target.getVelocity(), 40f, 0.5f, 0.4f, TENDRIL);
        }
    }
}
