package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Gravitic anchor. Opens where the bolt hits (or where it runs out of range). Every ship
 * inside, friend or foe, fighters included: acceleration and deceleration x ACCEL_MULT,
 * turning x TURN_MULT, top speed x SPEED_MULT, and it takes KIN_HE_TAKEN_MULT damage from
 * kinetic and high explosive hits.
 */
public class SW_AnchorField extends SW_AreaField {

    public static final float RADIUS = 300f;
    public static final float DURATION = 6f;
    public static final float ACCEL_MULT = 0.3f;
    public static final float TURN_MULT = 0.4f;
    public static final float SPEED_MULT = 0.8f;
    public static final float KIN_HE_TAKEN_MULT = 1.2f;

    private static final String KEY = "sw_anchor_field";
    private static final Color GRAV = new Color(110, 150, 255, 255);

    private float fx = 0f;

    public SW_AnchorField(DamagingProjectileAPI proj, ShipAPI source) {
        super(proj, source, null);
    }

    @Override protected float radius() { return RADIUS; }
    @Override protected float duration() { return DURATION; }
    @Override protected String countKey() { return KEY; }

    @Override
    protected void apply(ShipAPI s) {
        MutableShipStatsAPI st = s.getMutableStats();
        st.getAcceleration().modifyMult(KEY, ACCEL_MULT);
        st.getDeceleration().modifyMult(KEY, ACCEL_MULT);
        st.getMaxTurnRate().modifyMult(KEY, TURN_MULT);
        st.getTurnAcceleration().modifyMult(KEY, TURN_MULT);
        st.getMaxSpeed().modifyMult(KEY, SPEED_MULT);
        st.getKineticDamageTakenMult().modifyMult(KEY, KIN_HE_TAKEN_MULT);
        st.getHighExplosiveDamageTakenMult().modifyMult(KEY, KIN_HE_TAKEN_MULT);
    }

    @Override
    protected void unapply(ShipAPI s) {
        MutableShipStatsAPI st = s.getMutableStats();
        st.getAcceleration().unmodify(KEY);
        st.getDeceleration().unmodify(KEY);
        st.getMaxTurnRate().unmodify(KEY);
        st.getTurnAcceleration().unmodify(KEY);
        st.getMaxSpeed().unmodify(KEY);
        st.getKineticDamageTakenMult().unmodify(KEY);
        st.getHighExplosiveDamageTakenMult().unmodify(KEY);
    }

    @Override
    protected String[] playerStatus() {
        return new String[]{"graphics/icons/hullsys/temporal_shell.png", "Gravitic anchor",
                "-70% acceleration, +20% kinetic and HE damage taken"};
    }

    @Override
    protected void onOpen(CombatEngineAPI engine) {
        engine.spawnExplosion(center, new Vector2f(), GRAV, RADIUS * 0.4f, 0.6f);
        Global.getSoundPlayer().playSound("realitydisruptor_emp_impact", 0.7f, 1f, center, new Vector2f());
    }

    @Override
    protected void draw(CombatEngineAPI engine, float amount, float fade) {
        fx += amount;
        while (fx > 0.06f) {
            fx -= 0.06f;
            // Particles drift inward, so the anchor visibly "sucks".
            Vector2f p = MathUtils.getPointOnCircumference(center, RADIUS * MathUtils.getRandomNumberInRange(0.6f, 1f),
                    (float) Math.random() * 360f);
            Vector2f v = new Vector2f((center.x - p.x) * 0.6f, (center.y - p.y) * 0.6f);
            engine.addNebulaParticle(p, v, 60f, 1.2f, 0.2f, 0.3f, 1.2f, new Color(80, 110, 220, (int) (90 * fade)));
        }
    }
}
