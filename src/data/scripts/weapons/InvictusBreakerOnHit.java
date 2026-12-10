package data.scripts.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.ArmorGridAPI;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import data.scripts.plugins.SW_MiniSingularityPlugin;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;

/**
 * Invictus Breaker: the warhead does nothing to shields. On armor or hull it deals damage
 * scaled to the target's own armor and hull, times a hull-size multiplier, so it is
 * devastating against capitals and nearly useless against frigates and fighters.
 *
 *  - Armor still standing at the impact cell: strips a share of every nearby armor cell's
 *    maximum (anti-armor), plus ARMOR_HIT_HULL_FRACTION of max hull as HE damage.
 *  - Armor already gone at the impact cell: HULL_HIT_FRACTION of max hull as HE damage.
 *
 * Every impact that touches armor or hull also opens a short-lived mini singularity.
 */
public class InvictusBreakerOnHit implements OnHitEffectPlugin {

    public static final float ARMOR_STRIP_FRACTION = 0.6f;
    public static final int ARMOR_STRIP_CELLS = 2;
    public static final float ARMOR_HIT_HULL_FRACTION = 0.05f;
    public static final float HULL_HIT_FRACTION = 0.12f;
    /** Below this fraction of its maximum the impact cell counts as "no armor left". */
    public static final float BARE_HULL_ARMOR_FRACTION = 0.15f;
    /** Extra multiplier against anything with "invictus" in its hull id. */
    public static final float INVICTUS_MULT = 2f;

    private static final Color TEXT = new Color(255, 200, 90, 255);

    public static float sizeMult(ShipAPI s) {
        if (s.isFighter()) return 0f;
        switch (s.getHullSize()) {
            case FRIGATE: return 0.15f;
            case DESTROYER: return 0.35f;
            case CRUISER: return 0.7f;
            case CAPITAL_SHIP: return 1f;
            default: return 0f;
        }
    }

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI damageResult, CombatEngineAPI engine) {
        if (shieldHit || !(target instanceof ShipAPI)) return;
        ShipAPI ship = (ShipAPI) target;
        if (!ship.isAlive() || ship.isHulk()) return;

        float mult = sizeMult(ship);
        String hullId = ship.getHullSpec().getBaseHullId();
        boolean invictus = hullId != null && hullId.toLowerCase().contains("invictus");
        if (invictus) mult *= INVICTUS_MULT;

        SW_MiniSingularityPlugin.spawn(engine, point, proj.getSource());
        if (mult <= 0f) return;

        ArmorGridAPI grid = ship.getArmorGrid();
        int[] cell = grid.getCellAtLocation(point);
        boolean armorLeft = cell != null
                && grid.getArmorFraction(cell[0], cell[1]) > BARE_HULL_ARMOR_FRACTION;

        float hullDamage;
        if (armorLeft) {
            float maxCell = grid.getMaxArmorInCell();
            float[][] g = grid.getGrid();
            for (int dx = -ARMOR_STRIP_CELLS; dx <= ARMOR_STRIP_CELLS; dx++) {
                for (int dy = -ARMOR_STRIP_CELLS; dy <= ARMOR_STRIP_CELLS; dy++) {
                    int x = cell[0] + dx, y = cell[1] + dy;
                    if (x < 0 || y < 0 || x >= g.length || y >= g[0].length) continue;
                    int ring = Math.max(Math.abs(dx), Math.abs(dy));
                    float falloff = ring == 0 ? 1f : (ring == 1 ? 0.75f : 0.5f);
                    float strip = maxCell * ARMOR_STRIP_FRACTION * mult * falloff;
                    grid.setArmorValue(x, y, Math.max(0f, grid.getArmorValue(x, y) - strip));
                }
            }
            ship.syncWithArmorGridState();
            hullDamage = ship.getMaxHitpoints() * ARMOR_HIT_HULL_FRACTION * mult;
        } else {
            hullDamage = ship.getMaxHitpoints() * HULL_HIT_FRACTION * mult;
        }
        engine.applyDamage(ship, point, hullDamage, DamageType.HIGH_EXPLOSIVE, 0f, true, false, proj.getSource(), true);

        if (invictus) {
            engine.addFloatingText(point, "INVICTUS", 40f, TEXT, ship, 1f, 2f);
            Global.getSoundPlayer().playSound("Blackhole_Implode", 0.8f, 1.2f, point, ship.getVelocity());
        }
    }
}
