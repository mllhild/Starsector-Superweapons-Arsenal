package data.scripts.wwa.plugins;

import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.Global;
import java.awt.Color;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Follows one Static Wake rocket. Every PULSE seconds it zaps everything hostile within
 * its radius, each target at most once per rocket:
 *  - enemy missiles: fragmentation damage and an engine flameout (they drift and stop guiding);
 *  - enemy fighters: an EMP arc with fragmentation and EMP damage, and an engine flameout;
 *  - enemy ships: scrambled targeting for SCRAMBLE_TIME seconds (weapons turn slower,
 *    recoil and spread are worse).
 * Allies are never affected.
 */
public class SW_StaticWakePlugin extends BaseEveryFrameCombatPlugin {

    public static final float PULSE = 0.2f;
    public static final float SCRAMBLE_TIME = 3f;
    public static final float SCRAMBLE_TURN_MULT = 0.5f;
    public static final float SCRAMBLE_RECOIL_MULT = 2f;

    private static final Color FRINGE = new Color(90, 200, 255, 255);
    private static final Color CORE = new Color(230, 250, 255, 255);

    private final DamagingProjectileAPI rocket;
    private final ShipAPI source;
    private final float radius, damage, emp;
    private final Set<CombatEntityAPI> zapped = new HashSet<>();
    private float timer = 0f;

    public SW_StaticWakePlugin(DamagingProjectileAPI rocket, ShipAPI source, float radius, float damage, float emp) {
        this.rocket = rocket;
        this.source = source;
        this.radius = radius;
        this.damage = damage;
        this.emp = emp;
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;
        if (!engine.isEntityInPlay(rocket) || rocket.didDamage() || rocket.isFading()) {
            engine.removePlugin(this);
            return;
        }
        timer += amount;
        if (timer < PULSE) return;
        timer -= PULSE;

        Vector2f at = rocket.getLocation();
        int side = rocket.getOwner();

        for (MissileAPI m : CombatUtils.getMissilesWithinRange(at, radius)) {
            if (m == rocket || m.getOwner() == side || zapped.contains(m)) continue;
            zapped.add(m);
            engine.spawnEmpArcVisual(at, rocket, m.getLocation(), m, 6f, FRINGE, CORE);
            engine.applyDamage(m, m.getLocation(), damage, DamageType.FRAGMENTATION, 0f, false, false, source, false);
            m.flameOut();
        }

        for (ShipAPI s : CombatUtils.getShipsWithinRange(at, radius)) {
            if (s.getOwner() == side || !SW_Util.isLive(s) || s.isPhased() || zapped.contains(s)) continue;
            zapped.add(s);
            if (s.isFighter()) {
                engine.spawnEmpArc(source, at, rocket, s, DamageType.FRAGMENTATION, damage, emp,
                        radius * 2f, "tachyon_lance_emp_impact", 8f, FRINGE, CORE);
                if (s.getEngineController() != null) s.getEngineController().forceFlameout();
            } else {
                engine.spawnEmpArcVisual(at, rocket, s.getLocation(), s, 10f, FRINGE, CORE);
                engine.addPlugin(new Scramble(s));
            }
        }

        Vector2f p = MathUtils.getRandomPointInCircle(at, radius * 0.6f);
        engine.addHitParticle(p, rocket.getVelocity(), 15f, 0.8f, 0.2f, FRINGE);
    }

    /** Scrambled targeting on one ship. Re-hits only refresh the timer. */
    private static class Scramble extends BaseEveryFrameCombatPlugin {
        private static final String KEY = "sw_static_scramble";
        private final ShipAPI ship;
        private float left = SCRAMBLE_TIME;

        Scramble(ShipAPI ship) {
            this.ship = ship;
            if (SW_Util.addCount(ship, KEY, 1) == 1) {
                MutableShipStatsAPI st = ship.getMutableStats();
                st.getWeaponTurnRateBonus().modifyMult(KEY, SCRAMBLE_TURN_MULT);
                st.getBeamWeaponTurnRateBonus().modifyMult(KEY, SCRAMBLE_TURN_MULT);
                st.getMaxRecoilMult().modifyMult(KEY, SCRAMBLE_RECOIL_MULT);
                st.getRecoilPerShotMult().modifyMult(KEY, SCRAMBLE_RECOIL_MULT);
            }
        }

        @Override
        public void advance(float amount, List events) {
            CombatEngineAPI engine = Global.getCombatEngine();
            if (engine.isPaused()) return;
            left -= amount;
            if (ship == engine.getPlayerShip()) {
                engine.maintainStatusForPlayerShip(KEY, "graphics/icons/hullsys/emp_emitter.png",
                        "Targeting scrambled", "weapons turn slower, more recoil", true);
            }
            if (left > 0f) return;
            if (SW_Util.addCount(ship, KEY, -1) == 0) {
                MutableShipStatsAPI st = ship.getMutableStats();
                st.getWeaponTurnRateBonus().unmodify(KEY);
                st.getBeamWeaponTurnRateBonus().unmodify(KEY);
                st.getMaxRecoilMult().unmodify(KEY);
                st.getRecoilPerShotMult().unmodify(KEY);
            }
            engine.removePlugin(this);
        }
    }
}
