package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.ArrayList;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Hungering Anchor rift.
 *  - Every ship and fighter within RADIUS, friend or foe, is pulled toward the center:
 *    PULL_FORCE / mass, at most MAX_ACCEL, full strength at the center and PULL_EDGE of it
 *    at the edge. Stations and modules are not moved.
 *  - Within FEED_RADIUS, every TICK seconds: DPS energy and EMP_PS EMP damage per second,
 *    ignoring shields' arc (it hits the hull side nearest the center).
 *  - The firing ship is repaired by LEECH of the energy damage dealt to enemy ships.
 */
public class SW_HungeringAnchor extends SW_AreaField {

    public static final float RADIUS = 900f;
    public static final float FEED_RADIUS = 300f;
    public static final float DURATION = 8f;
    public static final float PULL_FORCE = 60000f;
    public static final float MAX_ACCEL = 300f;
    public static final float PULL_EDGE = 0.3f;
    public static final float DPS = 300f;
    public static final float EMP_PS = 150f;
    public static final float TICK = 0.5f;
    public static final float LEECH = 1f;

    private static final String KEY = "sw_hungering_anchor";
    private static final Color MAW = new Color(150, 20, 40, 255);
    private static final Color EMBER = new Color(255, 40, 30, 255);
    private static final Color HEART = new Color(255, 120, 90, 255);

    private float tick = 0f;
    private float fx = 0f;

    public SW_HungeringAnchor(DamagingProjectileAPI proj, ShipAPI source, Vector2f aim) {
        super(proj, source, aim);
    }

    @Override protected float radius() { return RADIUS; }
    @Override protected float duration() { return DURATION; }
    @Override protected String countKey() { return KEY; }
    @Override protected void apply(ShipAPI s) {}
    @Override protected void unapply(ShipAPI s) {}

    @Override
    protected void whileInside(CombatEngineAPI engine, ShipAPI s, float amount) {
        if (!SW_Util.isMovable(s)) return;
        Vector2f to = Vector2f.sub(center, s.getLocation(), null);
        float d = to.length();
        if (d < 30f) return;
        float falloff = 1f - (1f - PULL_EDGE) * Math.min(1f, d / RADIUS);
        SW_Util.pull(s, to, PULL_FORCE * falloff, MAX_ACCEL * falloff, amount);
    }

    @Override
    protected boolean afterBurst(CombatEngineAPI engine, float amount) {
        boolean keep = super.afterBurst(engine, amount);
        if (!keep) return false;
        tick += amount;
        if (tick >= TICK) {
            tick -= TICK;
            float healed = 0f;
            for (ShipAPI s : new ArrayList<>(affected)) {
                if (!SW_Util.isLive(s)) continue;
                if (MathUtils.getDistance(s, center) > FEED_RADIUS) continue;
                Vector2f toCenter = Vector2f.sub(center, s.getLocation(), null);
                if (toCenter.lengthSquared() > 1f) toCenter.normalise();
                float r = s.getCollisionRadius() * 0.5f;
                Vector2f p = new Vector2f(s.getLocation().x + toCenter.x * r, s.getLocation().y + toCenter.y * r);
                engine.applyDamage(s, p, DPS * TICK, DamageType.ENERGY, EMP_PS * TICK, true, false, source);
                if (source != null && s.getOwner() != source.getOwner() && !s.isFighter()) healed += DPS * TICK * LEECH;
                engine.addNegativeParticle(p, s.getVelocity(), 50f, 0.6f, 0.4f, MAW);
                engine.addHitParticle(p, s.getVelocity(), 70f, 1f, 0.3f, EMBER);
            }
            if (healed > 0f && SW_Util.isLive(source)) {
                source.setHitpoints(Math.min(source.getMaxHitpoints(), source.getHitpoints() + healed));
            }
        }
        return true;
    }

    @Override
    protected String[] playerStatus() {
        return new String[]{"graphics/icons/hullsys/temporal_shell.png", "Hungering Anchor", "being pulled in"};
    }

    @Override
    protected void onOpen(CombatEngineAPI engine) {
        engine.spawnExplosion(center, new Vector2f(), MAW, 200f, 1f);
        engine.addHitParticle(center, new Vector2f(), FEED_RADIUS * 3f, 1f, 0.6f, EMBER);
        Global.getSoundPlayer().playSound("rifttorpedo_explosion", 0.8f, 1f, center, new Vector2f());
    }

    @Override
    protected void draw(CombatEngineAPI engine, float amount, float fade) {
        Global.getSoundPlayer().playLoop("rifttorpedo_loop", proj, 0.7f, fade, center, new Vector2f());
        fx += amount;
        while (fx > 0.03f) {
            fx -= 0.03f;
            Vector2f p = MathUtils.getPointOnCircumference(center, RADIUS * MathUtils.getRandomNumberInRange(0.3f, 1f),
                    (float) Math.random() * 360f);
            Vector2f v = new Vector2f((center.x - p.x) * 0.8f, (center.y - p.y) * 0.8f);
            engine.addNegativeNebulaParticle(p, v, 70f, 1.3f, 0.2f, 0.3f, 1.1f, new Color(60, 220, 200, (int) (50 * fade)));
            // Bright red embers streaming into the maw, so the pull reads at a glance.
            engine.addSmoothParticle(p, v, MathUtils.getRandomNumberInRange(12f, 24f), fade, 1.1f, EMBER);
            if (Math.random() < 0.25) {
                engine.addNegativeSwirlyNebulaParticle(center, new Vector2f(), FEED_RADIUS * 0.8f, 1.2f, 0.1f, 0.3f, 0.6f,
                        new Color(40, 255, 220, (int) (60 * fade)));
                engine.addSwirlyNebulaParticle(center, new Vector2f(), FEED_RADIUS * 1.1f, 1.3f, 0.1f, 0.3f, 0.8f,
                        new Color(255, 30, 20, (int) (90 * fade)), true);
            }
        }
        // Glowing red heart and a faint rim at the edge of the pull.
        if (Math.random() < amount * 10f) {
            engine.addHitParticle(center, new Vector2f(), FEED_RADIUS * 1.2f, 0.8f * fade, 0.3f, HEART);
        }
        if (Math.random() < amount * 30f) {
            Vector2f q = MathUtils.getPointOnCircumference(center, RADIUS, (float) Math.random() * 360f);
            engine.addSmoothParticle(q, new Vector2f(), 30f, 0.6f * fade, 0.8f, MAW);
        }
    }
}
