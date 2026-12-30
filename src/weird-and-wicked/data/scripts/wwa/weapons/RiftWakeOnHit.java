package data.scripts.wwa.weapons;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.OnHitEffectPlugin;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.ApplyDamageResultAPI;
import data.scripts.wwa.plugins.SW_RiftWakeManager;
import data.scripts.wwa.plugins.SW_Util;
import java.awt.Color;
import org.lwjgl.util.vector.Vector2f;

/**
 * Rift Wake torpedo hit on a ship: leaves a PATCH_RADIUS wake patch for PATCH_LIFE seconds
 * where it hit (slows like the trail), and the rift snaps shut around the ship in one burst
 * of ARCS EMP arcs that come at it from every side, BURST_EMP EMP damage in total.
 */
public class RiftWakeOnHit implements OnHitEffectPlugin {

    public static final float PATCH_RADIUS = 220f;
    public static final float PATCH_LIFE = 5f;
    public static final int ARCS = 8;
    public static final float BURST_EMP = 1000f;

    private static final Color FRINGE = new Color(255, 40, 90, 255);
    private static final Color CORE = new Color(255, 220, 230, 255);

    @Override
    public void onHit(DamagingProjectileAPI proj, CombatEntityAPI target, Vector2f point, boolean shieldHit,
                      ApplyDamageResultAPI result, CombatEngineAPI engine) {
        if (!(target instanceof ShipAPI)) return;
        ShipAPI ship = (ShipAPI) target;
        SW_RiftWakeManager.addPatch(point, SW_RiftWakeManager.RIFT.withRadius(PATCH_RADIUS, PATCH_LIFE),
                proj.getOwner(), proj.getSource());

        float r = ship.getCollisionRadius() + 60f;
        float start = (float) Math.random() * 360f;
        for (int i = 0; i < ARCS; i++) {
            Vector2f d = SW_Util.dir(start + i * 360f / ARCS);
            Vector2f from = new Vector2f(ship.getLocation().x + d.x * r, ship.getLocation().y + d.y * r);
            engine.spawnEmpArc(proj.getSource(), from, null, ship, DamageType.ENERGY, 0f, BURST_EMP / ARCS,
                    r * 3f, null, 8f, FRINGE, CORE);
        }
        Global.getSoundPlayer().playSound("realitydisruptor_emp_impact", 1f, 1f, point, ship.getVelocity());
    }
}
