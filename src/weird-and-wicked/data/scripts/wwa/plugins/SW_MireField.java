package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import com.fs.starfarer.api.combat.ShipSystemAPI;
import java.awt.Color;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Mire field. Every ship inside, friend or foe, fighters included:
 *  - top speed x SPEED_MULT, acceleration and deceleration x ACCEL_MULT, turning x TURN_MULT;
 *  - its ship system can't be used if it is a movement system (anything vanilla tags
 *    "movement": burn drives, plasma jets, phase skimmers, maneuvering jets, lunges...),
 *    and an active one is cut off.
 */
public class SW_MireField extends SW_AreaField {

    public static final float RADIUS = 650f;
    public static final float DURATION = 12f;
    public static final float SPEED_MULT = 0.5f;
    public static final float ACCEL_MULT = 0.35f;
    public static final float TURN_MULT = 0.6f;

    private static final String KEY = "sw_mire_field";
    private static final Color MUD = new Color(90, 140, 90, 255);

    private static final Color RIM = new Color(150, 230, 120, 255);
    private static final Color SLOWED = new Color(120, 200, 90, 90);

    private float fx = 0f;
    private float rim = 0f;

    public SW_MireField(DamagingProjectileAPI proj, ShipAPI source, Vector2f aim) {
        super(proj, source, aim);
    }

    @Override protected float radius() { return RADIUS; }
    @Override protected float duration() { return DURATION; }
    @Override protected String countKey() { return KEY; }

    @Override
    protected void apply(ShipAPI s) {
        MutableShipStatsAPI st = s.getMutableStats();
        st.getMaxSpeed().modifyMult(KEY, SPEED_MULT);
        st.getAcceleration().modifyMult(KEY, ACCEL_MULT);
        st.getDeceleration().modifyMult(KEY, ACCEL_MULT);
        st.getMaxTurnRate().modifyMult(KEY, TURN_MULT);
        st.getTurnAcceleration().modifyMult(KEY, TURN_MULT);
    }

    @Override
    protected void unapply(ShipAPI s) {
        MutableShipStatsAPI st = s.getMutableStats();
        st.getMaxSpeed().unmodify(KEY);
        st.getAcceleration().unmodify(KEY);
        st.getDeceleration().unmodify(KEY);
        st.getMaxTurnRate().unmodify(KEY);
        st.getTurnAcceleration().unmodify(KEY);
    }

    public static boolean isMovementSystem(ShipSystemAPI sys) {
        return sys != null && sys.getSpecAPI() != null && sys.getSpecAPI().hasTag("movement");
    }

    @Override
    protected void whileInside(CombatEngineAPI engine, ShipAPI s, float amount) {
        // Tint everything that is stuck in the mire so it's obvious who is slowed.
        s.setJitterUnder(this, SLOWED, 1f, 3, s.getCollisionRadius() * 0.1f + 4f);
        ShipSystemAPI sys = s.getSystem();
        if (!isMovementSystem(sys)) return;
        s.blockCommandForOneFrame(ShipCommand.USE_SYSTEM);
        if (sys.isActive()) sys.deactivate();
    }

    @Override
    protected String[] playerStatus() {
        return new String[]{"graphics/icons/hullsys/temporal_shell.png", "Mire field",
                "-" + Math.round((1f - SPEED_MULT) * 100f) + "% top speed, movement systems locked"};
    }

    @Override
    protected void onOpen(CombatEngineAPI engine) {
        engine.spawnExplosion(center, new Vector2f(), MUD, RADIUS * 0.35f, 1f);
        Global.getSoundPlayer().playSound("WWA_Blackhole_Stabilize", 0.8f, 0.8f, center, new Vector2f());
    }

    @Override
    protected void draw(CombatEngineAPI engine, float amount, float fade) {
        // Murky fill.
        fx += amount;
        while (fx > 0.05f) {
            fx -= 0.05f;
            Vector2f p = MathUtils.getRandomPointInCircle(center, RADIUS * 0.9f);
            engine.addNebulaParticle(p, MathUtils.getRandomPointInCircle(new Vector2f(), 10f), 200f, 1.4f, 0.2f, 0.4f, 2f,
                    new Color(70, 120, 60, (int) (100 * fade)));
            if (Math.random() < 0.4) {
                engine.addNegativeNebulaParticle(MathUtils.getRandomPointInCircle(center, RADIUS * 0.8f), new Vector2f(),
                        160f, 1.3f, 0.2f, 0.4f, 1.5f, new Color(120, 60, 140, (int) (50 * fade)));
            }
        }
        // Bright rim so the edge of the slow area is easy to read.
        rim += amount;
        while (rim > 0.02f) {
            rim -= 0.02f;
            Vector2f p = MathUtils.getPointOnCircumference(center, RADIUS, (float) Math.random() * 360f);
            Vector2f drift = Vector2f.sub(center, p, null);
            drift.scale(0.03f);
            engine.addSmoothParticle(p, drift, MathUtils.getRandomNumberInRange(25f, 45f), 0.8f * fade, 1f, RIM);
        }
    }
}
