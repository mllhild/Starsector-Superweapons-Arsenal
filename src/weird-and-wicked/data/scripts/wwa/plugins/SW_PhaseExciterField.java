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
 * Phase excitation field. Every ship inside, friend or foe:
 *  - phase cloak cooldown x COOLDOWN_MULT,
 *  - phase cloak activation and upkeep flux cost x COST_MULT.
 *  - while phased: top speed x PHASED_SPEED_MULT.
 * Phased ships inside visibly shimmer so you can see who is paying for it. The field hums
 * and crackles with purple lightning while it lasts.
 */
public class SW_PhaseExciterField extends SW_AreaField {

    public static final float RADIUS = 600f;
    public static final float DURATION = 20f;
    public static final float COOLDOWN_MULT = 3f;
    public static final float COST_MULT = 2.5f;
    public static final float PHASED_SPEED_MULT = 0.6f;

    private static final String KEY = "sw_phase_exciter";
    private static final Color GLOW = new Color(200, 120, 255, 255);
    private static final Color JITTER = new Color(220, 140, 255, 120);
    private static final Color ARC_FRINGE = new Color(170, 80, 255, 255);
    private static final Color ARC_CORE = new Color(240, 210, 255, 255);
    private static final String SPEED_KEY = "sw_phase_exciter_speed";

    private float fx = 0f;
    private float arc = 0f;

    public SW_PhaseExciterField(DamagingProjectileAPI proj, ShipAPI source, Vector2f aim) {
        super(proj, source, aim);
    }

    @Override protected float radius() { return RADIUS; }
    @Override protected float duration() { return DURATION; }
    @Override protected String countKey() { return KEY; }

    @Override
    protected void apply(ShipAPI s) {
        MutableShipStatsAPI st = s.getMutableStats();
        st.getPhaseCloakCooldownBonus().modifyMult(KEY, COOLDOWN_MULT);
        st.getPhaseCloakActivationCostBonus().modifyMult(KEY, COST_MULT);
        st.getPhaseCloakUpkeepCostBonus().modifyMult(KEY, COST_MULT);
    }

    @Override
    protected void unapply(ShipAPI s) {
        MutableShipStatsAPI st = s.getMutableStats();
        st.getPhaseCloakCooldownBonus().unmodify(KEY);
        st.getPhaseCloakActivationCostBonus().unmodify(KEY);
        st.getPhaseCloakUpkeepCostBonus().unmodify(KEY);
        st.getMaxSpeed().unmodify(SPEED_KEY);
    }

    @Override
    protected void whileInside(CombatEngineAPI engine, ShipAPI s, float amount) {
        if (s.isPhased()) {
            s.setJitter(this, JITTER, 1f, 3, 8f);
            s.getMutableStats().getMaxSpeed().modifyMult(SPEED_KEY, PHASED_SPEED_MULT);
        } else {
            s.getMutableStats().getMaxSpeed().unmodify(SPEED_KEY);
        }
    }

    @Override
    protected String[] playerStatus() {
        return new String[]{"graphics/icons/hullsys/phase_cloak.png", "Phase excitation",
                "phase cooldown x" + (int) COOLDOWN_MULT + ", phase flux cost x" + COST_MULT
                        + ", -" + Math.round((1f - PHASED_SPEED_MULT) * 100f) + "% speed while phased"};
    }

    @Override
    protected void onOpen(CombatEngineAPI engine) {
        engine.spawnExplosion(center, new Vector2f(), GLOW, RADIUS * 0.4f, 1f);
        Global.getSoundPlayer().playSound("system_phase_cloak_activate", 0.7f, 1f, center, new Vector2f());
    }

    @Override
    protected void draw(CombatEngineAPI engine, float amount, float fade) {
        Global.getSoundPlayer().playLoop("system_temporalshell_loop", proj, 0.6f, 0.8f * fade, center, new Vector2f());
        arc += amount;
        if (arc > 0.25f) {
            arc = 0f;
            int n = 1 + (int) (Math.random() * 2);
            for (int i = 0; i < n; i++) {
                Vector2f a = MathUtils.getRandomPointInCircle(center, RADIUS * 0.95f);
                Vector2f b = MathUtils.getRandomPointInCircle(a, RADIUS * 0.5f);
                if (MathUtils.getDistance(center, b) > RADIUS) b = MathUtils.getRandomPointInCircle(center, RADIUS * 0.5f);
                engine.spawnEmpArcVisual(a, null, b, null, MathUtils.getRandomNumberInRange(6f, 14f), ARC_FRINGE, ARC_CORE);
            }
            if (Math.random() < 0.5) {
                Global.getSoundPlayer().playSound("shock_repeater_emp_impact", MathUtils.getRandomNumberInRange(0.7f, 1f),
                        0.5f * fade, MathUtils.getRandomPointInCircle(center, RADIUS * 0.8f), new Vector2f());
            }
        }
        fx += amount;
        while (fx > 0.08f) {
            fx -= 0.08f;
            Vector2f p = MathUtils.getRandomPointOnCircumference(center, RADIUS * MathUtils.getRandomNumberInRange(0.85f, 1f));
            engine.addSmoothParticle(p, new Vector2f(), MathUtils.getRandomNumberInRange(20f, 45f), 0.7f * fade, 0.6f, GLOW);
            Vector2f q = MathUtils.getRandomPointInCircle(center, RADIUS * 0.9f);
            engine.addNebulaParticle(q, new Vector2f(), 120f, 1.5f, 0.2f, 0.4f, 1.2f, new Color(120, 60, 180, (int) (50 * fade)));
        }
    }
}
