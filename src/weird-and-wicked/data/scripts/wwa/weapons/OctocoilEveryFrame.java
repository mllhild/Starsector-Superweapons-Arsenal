package data.scripts.wwa.weapons;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.EveryFrameWeaponEffectPlugin;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.WeaponAPI;
import java.awt.Color;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Neoferric Octocoil: every shell kicks the firing ship backwards.
 *
 * The kick is a fixed impulse (mass x speed), the same on every hull. Dividing it by the
 * ship's mass means a light destroyer is shoved hard and a capital barely notices.
 * Mounts that sit off the ship's centre also give it a spin. Turn rate is halved
 * while the burst is firing.
 */
public class OctocoilEveryFrame implements EveryFrameWeaponEffectPlugin {

    /** Impulse per shell. Speed change per shell = IMPULSE_PER_SHOT / ship mass. */
    public static final float IMPULSE_PER_SHOT = 18000f;
    /** Cap on the spin a single shell can add, in degrees per second. */
    public static final float MAX_SPIN_PER_SHOT = 9f;
    /** Turn rate and turn acceleration multiplier while the burst is firing. */
    public static final float TURN_MULT_WHILE_FIRING = 0.5f;

    private static final Color KICK_COLOR = new Color(255, 170, 90, 255);

    private final float impulsePerShot;
    private final float maxSpinPerShot;
    private final String idPrefix;
    private final Set<DamagingProjectileAPI> seen = new HashSet<>();

    public OctocoilEveryFrame() {
        this(IMPULSE_PER_SHOT, MAX_SPIN_PER_SHOT, "sw_octocoil_");
    }

    /** For variants that kick harder or softer per shot (see RecoilHellboreEveryFrame). */
    protected OctocoilEveryFrame(float impulsePerShot, float maxSpinPerShot, String idPrefix) {
        this.impulsePerShot = impulsePerShot;
        this.maxSpinPerShot = maxSpinPerShot;
        this.idPrefix = idPrefix;
    }
    private String modId = null;
    private boolean turnModified = false;

    @Override
    public void advance(float amount, CombatEngineAPI engine, WeaponAPI weapon) {
        if (engine.isPaused()) return;
        ShipAPI ship = weapon.getShip();
        if (ship == null) return;

        if (modId == null) {
            String slot = weapon.getSlot() != null ? weapon.getSlot().getId() : Integer.toHexString(System.identityHashCode(weapon));
            modId = idPrefix + slot;
        }

        // Halve turning while the burst is going off.
        MutableShipStatsAPI stats = ship.getMutableStats();
        if (weapon.isFiring() && ship.isAlive()) {
            stats.getMaxTurnRate().modifyMult(modId, TURN_MULT_WHILE_FIRING);
            stats.getTurnAcceleration().modifyMult(modId, TURN_MULT_WHILE_FIRING);
            turnModified = true;
        } else if (turnModified) {
            stats.getMaxTurnRate().unmodify(modId);
            stats.getTurnAcceleration().unmodify(modId);
            turnModified = false;
        }

        // Find shells fired since last frame. Forget shells that are gone.
        Iterator<DamagingProjectileAPI> it = seen.iterator();
        while (it.hasNext()) {
            if (!engine.isEntityInPlay(it.next())) it.remove();
        }
        for (DamagingProjectileAPI p : engine.getProjectiles()) {
            if (p.getWeapon() != weapon || seen.contains(p)) continue;
            seen.add(p);
            applyRecoil(engine, ship, weapon);
        }
    }

    private void applyRecoil(CombatEngineAPI engine, ShipAPI ship, WeaponAPI weapon) {
        // Modules of a station can't move on their own.
        if (!ship.isAlive() || ship.isStationModule()) return;

        float mass = Math.max(ship.getMass(), 50f);
        double rad = Math.toRadians(weapon.getCurrAngle() + 180f);
        float dx = (float) Math.cos(rad);
        float dy = (float) Math.sin(rad);

        // Linear kick, opposite to where the barrel points.
        float dv = impulsePerShot / mass;
        Vector2f vel = ship.getVelocity();
        vel.x += dx * dv;
        vel.y += dy * dv;

        // Spin from an off-centre mount: torque = r x F, inertia ~ 0.5 * m * R^2.
        Vector2f r = Vector2f.sub(weapon.getLocation(), ship.getLocation(), null);
        float torque = (r.x * dy - r.y * dx) * impulsePerShot;
        float radius = Math.max(ship.getCollisionRadius(), 30f);
        float inertia = 0.5f * mass * radius * radius;
        float spin = (float) Math.toDegrees(torque / inertia);
        spin = Math.max(-maxSpinPerShot, Math.min(maxSpinPerShot, spin));
        ship.setAngularVelocity(ship.getAngularVelocity() + spin);

        // Small puff of exhaust at the breech, blown backwards.
        Vector2f puffVel = new Vector2f(dx * 120f + ship.getVelocity().x, dy * 120f + ship.getVelocity().y);
        for (int i = 0; i < 3; i++) {
            Vector2f jitter = MathUtils.getRandomPointInCircle(puffVel, 40f);
            engine.addHitParticle(weapon.getLocation(), jitter, MathUtils.getRandomNumberInRange(6f, 12f), 1f, 0.3f, KICK_COLOR);
        }
    }
}
