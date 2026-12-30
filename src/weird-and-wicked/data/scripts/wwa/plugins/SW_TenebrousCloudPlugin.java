package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * One Tenebrous Expulsor canister and the cloud it leaves behind.
 *
 * Phase 1: follow the canister until it hits something, is shot down, runs out of fuel,
 * or reaches the aim point. Phase 2: a cloud at that spot for DURATION seconds.
 *
 * Every ship inside the cloud, friend or foe, fighters included, gets reduced ballistic
 * and energy weapon range and reduced sensor (sight) range, and takes a little energy
 * damage over time. Missiles inside also take the damage. Overlapping clouds don't stack:
 * a ship is either inside some cloud or not (counted in the ship's custom data).
 */
public class SW_TenebrousCloudPlugin extends BaseEveryFrameCombatPlugin {

    public static final float RADIUS = 700f;
    public static final float DURATION = 15f;
    /** Multiplier on ballistic and energy weapon range inside the cloud. */
    public static final float WEAPON_RANGE_MULT = 0.7f;
    /** Multiplier on sight radius (combat sensor range) inside the cloud. */
    public static final float SIGHT_MULT = 0.5f;
    public static final float DAMAGE_PER_SECOND = 50f;
    private static final float TICK = 0.5f;

    private static final String MOD_ID = "sw_tenebrous_cloud";
    private static final String COUNT_KEY = "sw_tenebrous_cloud_count";
    private static final String STATUS_ICON = "graphics/icons/hullsys/temporal_shell.png";

    private static final Color INK = new Color(18, 8, 26, 255);
    private static final Color BURST = new Color(110, 40, 150, 255);
    private static final Color FLICKER = new Color(255, 40, 60, 255);
    private static final Vector2f ZERO = new Vector2f();

    private final MissileAPI canister;
    private final ShipAPI source;
    private final Vector2f aim;
    private final Vector2f launch;
    private final Vector2f lastLoc;

    private Vector2f center = null;
    private float elapsed = 0f;
    private float tickTimer = 0f;
    private float fxTimer = 0f;
    private final Set<ShipAPI> affected = new HashSet<>();

    public SW_TenebrousCloudPlugin(MissileAPI canister, ShipAPI source, Vector2f aim) {
        this.canister = canister;
        this.source = source;
        this.aim = aim;
        this.launch = new Vector2f(canister.getLocation());
        this.lastLoc = new Vector2f(canister.getLocation());
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;

        if (center == null) {
            followCanister(engine);
            return;
        }

        elapsed += amount;
        if (elapsed >= DURATION) {
            for (ShipAPI s : affected) leave(s);
            affected.clear();
            engine.removePlugin(this);
            return;
        }

        updateAffected(engine);
        dealDamage(engine, amount);
        drawCloud(engine, amount);
    }

    // ------------------------------------------------------------ phase 1

    private void followCanister(CombatEngineAPI engine) {
        boolean inPlay = engine.isEntityInPlay(canister);
        if (inPlay) lastLoc.set(canister.getLocation());

        boolean burst = !inPlay
                || canister.didDamage()
                || canister.isFading()
                || canister.getHitpoints() <= 0f;
        if (!burst && aim != null) {
            burst = MathUtils.getDistance(launch, lastLoc) >= MathUtils.getDistance(launch, aim);
        }
        if (!burst) return;

        if (inPlay) engine.removeEntity(canister);
        center = new Vector2f(lastLoc);
        engine.spawnExplosion(center, ZERO, BURST, RADIUS * 0.5f, 1.5f);
        Global.getSoundPlayer().playSound("WWA_Blackhole_Implode", 0.6f, 0.8f, center, ZERO);
    }

    // ------------------------------------------------------------ phase 2

    private void updateAffected(CombatEngineAPI engine) {
        Set<ShipAPI> inside = new HashSet<>();
        for (ShipAPI s : CombatUtils.getShipsWithinRange(center, RADIUS)) {
            if (s.isHulk() || !s.isAlive()) continue;
            inside.add(s);
        }
        for (ShipAPI s : new ArrayList<>(affected)) {
            if (!inside.contains(s)) {
                leave(s);
                affected.remove(s);
            }
        }
        for (ShipAPI s : inside) {
            if (affected.add(s)) enter(s);
        }
        ShipAPI player = engine.getPlayerShip();
        if (player != null && affected.contains(player)) {
            engine.maintainStatusForPlayerShip(MOD_ID, STATUS_ICON, "Tenebrous cloud",
                    "-" + Math.round((1f - WEAPON_RANGE_MULT) * 100f) + "% weapon range, -"
                            + Math.round((1f - SIGHT_MULT) * 100f) + "% sensor range", true);
        }
    }

    private static void enter(ShipAPI s) {
        Map<String, Object> data = s.getCustomData();
        int count = data.get(COUNT_KEY) instanceof Integer ? (Integer) data.get(COUNT_KEY) : 0;
        s.setCustomData(COUNT_KEY, count + 1);
        if (count == 0) {
            MutableShipStatsAPI stats = s.getMutableStats();
            stats.getBallisticWeaponRangeBonus().modifyMult(MOD_ID, WEAPON_RANGE_MULT);
            stats.getEnergyWeaponRangeBonus().modifyMult(MOD_ID, WEAPON_RANGE_MULT);
            stats.getSightRadiusMod().modifyMult(MOD_ID, SIGHT_MULT);
        }
    }

    private static void leave(ShipAPI s) {
        Map<String, Object> data = s.getCustomData();
        int count = data.get(COUNT_KEY) instanceof Integer ? (Integer) data.get(COUNT_KEY) : 0;
        count = Math.max(0, count - 1);
        s.setCustomData(COUNT_KEY, count);
        if (count == 0) {
            MutableShipStatsAPI stats = s.getMutableStats();
            stats.getBallisticWeaponRangeBonus().unmodify(MOD_ID);
            stats.getEnergyWeaponRangeBonus().unmodify(MOD_ID);
            stats.getSightRadiusMod().unmodify(MOD_ID);
        }
    }

    private void dealDamage(CombatEngineAPI engine, float amount) {
        tickTimer += amount;
        if (tickTimer < TICK) return;
        tickTimer -= TICK;
        float dmg = DAMAGE_PER_SECOND * TICK;

        for (ShipAPI s : affected) {
            if (s.isPhased()) continue;
            // Hit the side of the ship that faces the middle of the cloud, so shields facing it block.
            Vector2f dir = Vector2f.sub(center, s.getLocation(), null);
            if (dir.lengthSquared() > 1f) dir.normalise();
            dir.scale(s.getCollisionRadius() * 0.5f);
            Vector2f point = Vector2f.add(s.getLocation(), dir, null);
            engine.applyDamage(s, point, dmg, DamageType.ENERGY, 0f, false, true, source, false);
        }
        for (MissileAPI m : CombatUtils.getMissilesWithinRange(center, RADIUS)) {
            engine.applyDamage(m, m.getLocation(), dmg, DamageType.ENERGY, 0f, false, true, source, false);
        }
    }

    private void drawCloud(CombatEngineAPI engine, float amount) {
        float fade = Math.min(1f, Math.min(elapsed / 1f, (DURATION - elapsed) / 2f));
        fxTimer += amount;
        while (fxTimer >= 0.06f) {
            fxTimer -= 0.06f;
            Vector2f p = MathUtils.getRandomPointInCircle(center, RADIUS * 0.85f);
            Vector2f drift = MathUtils.getRandomPointInCircle(ZERO, 25f);
            engine.addSmokeParticle(p, drift, MathUtils.getRandomNumberInRange(200f, 350f), 0.85f * fade, 2.5f, INK);
            if (Math.random() < 0.15) {
                Vector2f f = MathUtils.getRandomPointInCircle(center, RADIUS * 0.8f);
                engine.addHitParticle(f, ZERO, MathUtils.getRandomNumberInRange(40f, 90f), fade, 0.15f, FLICKER);
            }
        }
    }
}
