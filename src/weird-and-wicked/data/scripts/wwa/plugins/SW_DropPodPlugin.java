package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatFleetManagerAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.util.vector.Vector2f;

/**
 * One drop pod. When it reaches the aim point, hits something or runs out of fuel it
 * unpacks a fighter wing or frigate for the launching ship's side. If it is shot down the
 * cargo is lost. The cargo only lasts LIFETIME seconds, then its crew scuttle it (it is
 * removed in a flash, it does not leave a wreck and is never part of your fleet).
 */
public class SW_DropPodPlugin extends SW_BurstTracker {

    public static final String TAG = "sw_drop_pod_temp";

    private static final Color FLASH = new Color(140, 220, 255, 255);
    private static final Color WARN = new Color(255, 200, 80, 255);

    private final String cargoId;
    private final float lifetime;
    private final float cr;
    private final List<ShipAPI> cargo = new ArrayList<>();
    private float alive = 0f;

    public SW_DropPodPlugin(DamagingProjectileAPI proj, ShipAPI source, Vector2f aim, String cargoId, float lifetime, float cr) {
        super(proj, source, aim);
        this.cargoId = cargoId;
        this.lifetime = lifetime;
        this.cr = cr;
    }

    @Override
    protected boolean onBurst(CombatEngineAPI engine, Burst why, Vector2f loc) {
        if (why == Burst.SHOT_DOWN || source == null) {
            engine.addFloatingText(loc, "Pod lost", 24f, WARN, null, 0.5f, 1f);
            return false;
        }
        CombatFleetManagerAPI fm = engine.getFleetManager(source.getOwner());
        boolean suppress = fm.isSuppressDeploymentMessages();
        fm.setSuppressDeploymentMessages(true);
        ShipAPI spawned;
        try {
            spawned = fm.spawnShipOrWing(cargoId, loc, lastFacing, 0f);
        } finally {
            fm.setSuppressDeploymentMessages(suppress);
        }
        if (spawned == null) return false;

        if (spawned.isFighter() && spawned.getWing() != null) {
            cargo.addAll(spawned.getWing().getWingMembers());
        }
        if (!cargo.contains(spawned)) cargo.add(spawned);
        for (ShipAPI s : cargo) {
            s.addTag(TAG);
            if (cr >= 0f) s.setCurrentCR(cr);
        }

        engine.spawnExplosion(loc, new Vector2f(), FLASH, 200f, 0.6f);
        engine.addFloatingText(loc, spawned.getHullSpec().getHullName() + " deployed", 24f, FLASH, spawned, 0.5f, 1.5f);
        Global.getSoundPlayer().playSound("system_phase_teleporter", 1.2f, 0.8f, loc, new Vector2f());
        return true;
    }

    @Override
    protected boolean afterBurst(CombatEngineAPI engine, float amount) {
        alive += amount;
        boolean any = false;
        for (ShipAPI s : cargo) {
            if (!SW_Util.isLive(s) || !engine.isEntityInPlay(s)) continue;
            any = true;
            if (lifetime - alive < 5f) s.setJitter(this, WARN, 0.5f, 3, 5f);
        }
        if (!any) return false;
        if (alive < lifetime) return true;

        for (ShipAPI s : cargo) {
            if (!SW_Util.isLive(s) || !engine.isEntityInPlay(s)) continue;
            engine.spawnExplosion(s.getLocation(), s.getVelocity(), FLASH, s.getCollisionRadius() * 2f, 0.6f);
            engine.removeEntity(s);
        }
        return false;
    }
}
