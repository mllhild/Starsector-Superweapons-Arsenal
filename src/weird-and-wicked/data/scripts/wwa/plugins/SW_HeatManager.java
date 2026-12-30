package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Heat from the Thermal Lance Array. Heat is counted in stacks, up to MAX_STACKS. Each
 * stack gives the ship +PER_STACK shield damage taken (worse shield efficiency) and
 * +PER_STACK flux cost on all its weapons. Heat starts to drop DECAY_DELAY seconds after
 * the last beam left the ship, at DECAY stacks per second.
 */
public class SW_HeatManager extends BaseEveryFrameCombatPlugin {

    public static final float MAX_STACKS = 20f;
    public static final float PER_STACK = 0.015f;
    public static final float DECAY_DELAY = 1.5f;
    public static final float DECAY = 3f;

    private static final String KEY = "sw_heat_manager";
    private static final String MOD = "sw_thermal_heat";
    private static final Color HOT = new Color(255, 120, 40, 255);

    private static final class Heat {
        float stacks = 0f;
        float sinceHeated = 0f;
    }

    private final Map<ShipAPI, Heat> heat = new LinkedHashMap<>();

    private static SW_HeatManager get(CombatEngineAPI engine) {
        Object o = engine.getCustomData().get(KEY);
        if (o instanceof SW_HeatManager) return (SW_HeatManager) o;
        SW_HeatManager m = new SW_HeatManager();
        engine.getCustomData().put(KEY, m);
        engine.addPlugin(m);
        return m;
    }

    public static void addHeat(ShipAPI s, float stacks) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null) return;
        Heat h = get(engine).heat.computeIfAbsent(s, k -> new Heat());
        h.stacks = Math.min(MAX_STACKS, h.stacks + stacks);
        h.sinceHeated = 0f;
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;
        Iterator<Map.Entry<ShipAPI, Heat>> it = heat.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<ShipAPI, Heat> e = it.next();
            ShipAPI s = e.getKey();
            Heat h = e.getValue();
            h.sinceHeated += amount;
            if (h.sinceHeated > DECAY_DELAY) h.stacks -= DECAY * amount;
            MutableShipStatsAPI st = s.getMutableStats();
            if (h.stacks <= 0f || !engine.isEntityInPlay(s) || !s.isAlive()) {
                st.getShieldDamageTakenMult().unmodify(MOD);
                st.getBallisticWeaponFluxCostMod().unmodify(MOD);
                st.getEnergyWeaponFluxCostMod().unmodify(MOD);
                st.getMissileWeaponFluxCostMod().unmodify(MOD);
                it.remove();
                continue;
            }
            int stacks = (int) Math.ceil(h.stacks);
            float pct = stacks * PER_STACK * 100f;
            st.getShieldDamageTakenMult().modifyMult(MOD, 1f + stacks * PER_STACK);
            st.getBallisticWeaponFluxCostMod().modifyPercent(MOD, pct);
            st.getEnergyWeaponFluxCostMod().modifyPercent(MOD, pct);
            st.getMissileWeaponFluxCostMod().modifyPercent(MOD, pct);

            float level = h.stacks / MAX_STACKS;
            s.setJitterUnder(MOD, new Color(255, 100, 30, (int) (120 * level)), level, 3, 4f + 8f * level);
            if (s == engine.getPlayerShip()) {
                engine.maintainStatusForPlayerShip(MOD, "graphics/icons/hullsys/high_energy_focus.png",
                        "Thermal stress (" + stacks + ")",
                        "+" + Math.round(pct) + "% shield damage taken and weapon flux cost", true);
            }
        }
    }

    public static Color color() {
        return HOT;
    }
}
