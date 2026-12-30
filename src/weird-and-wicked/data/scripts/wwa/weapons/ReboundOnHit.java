package data.scripts.wwa.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import java.awt.Color;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.VectorUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Rebound Driver: a slug that hits a shield ricochets off it instead of being destroyed.
 * The new slug leaves at the mirror angle (reflected about the shield's surface normal),
 * with DAMAGE_KEEP of the damage, up to MAX_BOUNCES times. If another ship (any side)
 * sits within MAGNET degrees of the bounce, the slug bends toward it, so in a crowd it
 * tends to find a second target. Hits on armor or hull end the slug as normal.
 */
public class ReboundOnHit implements OnHitEffectPlugin {

    public static final int MAX_BOUNCES = 3;
    public static final float DAMAGE_KEEP = 0.7f;
    public static final float MAGNET = 20f;
    public static final float MAGNET_RANGE = 900f;
    private static final String BOUNCE_KEY = "sw_rebound_bounces";
    private static final Color SPARK = new Color(200, 230, 255, 255);

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI result, CombatEngineAPI engine) {
        if (!shieldHit || !(target instanceof ShipAPI)) return;
        ShipAPI ship = (ShipAPI) target;
        Object b = proj.getCustomData().get(BOUNCE_KEY);
        int bounces = b instanceof Integer ? (Integer) b : 0;
        if (bounces >= MAX_BOUNCES) return;

        Vector2f center = ship.getShield() != null ? ship.getShield().getLocation() : ship.getLocation();
        Vector2f n = Vector2f.sub(point, center, null);
        if (n.lengthSquared() < 0.01f) return;
        n.normalise();
        Vector2f d = SW_DirOf(proj.getFacing());
        float dot = Vector2f.dot(d, n);
        Vector2f r = new Vector2f(d.x - 2f * dot * n.x, d.y - 2f * dot * n.y);
        float angle = VectorUtils.getFacing(r);

        // Bend toward a ship near the new heading.
        Vector2f from = new Vector2f(point.x + n.x * 20f, point.y + n.y * 20f);
        ShipAPI best = null;
        float bestDiff = MAGNET;
        for (ShipAPI s : engine.getShips()) {
            if (s == ship || !s.isAlive() || s.isHulk() || s.isPhased()) continue;
            if (MathUtils.getDistance(from, s.getLocation()) > MAGNET_RANGE) continue;
            float diff = Math.abs(MathUtils.getShortestRotation(angle, VectorUtils.getAngle(from, s.getLocation())));
            if (diff < bestDiff) {
                bestDiff = diff;
                best = s;
            }
        }
        if (best != null) angle = VectorUtils.getAngle(from, best.getLocation());

        Object o = engine.spawnProjectile(proj.getSource(), proj.getWeapon(), "sw_rebound", from, angle, null);
        if (!(o instanceof DamagingProjectileAPI)) return;
        DamagingProjectileAPI p = (DamagingProjectileAPI) o;
        p.setDamageAmount(proj.getDamageAmount() * DAMAGE_KEEP);
        p.setCustomData(BOUNCE_KEY, bounces + 1);
        engine.addHitParticle(point, ship.getVelocity(), 45f, 1f, 0.15f, SPARK);
        Global.getSoundPlayer().playSound("hit_shield_heavy_gun", 1.3f, 0.6f, point, ship.getVelocity());
    }

    private static Vector2f SW_DirOf(float facing) {
        double a = Math.toRadians(facing);
        return new Vector2f((float) Math.cos(a), (float) Math.sin(a));
    }
}
