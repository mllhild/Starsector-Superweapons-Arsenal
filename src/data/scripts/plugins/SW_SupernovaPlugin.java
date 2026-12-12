package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.DamageDealtModifier;
import data.scripts.weapons.SupernovaOnHit;
import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * XC-T45 Supernova charge. No proximity fuse and no arming time: it flies straight and
 * goes off when it hits something, when it is shot down, or at the end of its range.
 *
 * The detonation:
 *  - the splash (SupernovaOnHit.splash);
 *  - SHARDS slow Phalanx charges (sw_phalanx_single) thrown out in a ring;
 *  - a shockwave that grows at WAVE_SPEED out to WAVE_RANGE. Every enemy ship it reaches
 *    takes one hit of energy and EMP damage on the side facing the blast, WAVE_DAMAGE /
 *    WAVE_EMP at the centre, falling linearly to WAVE_MIN_FRACTION of that at the edge.
 *
 * Stations and station modules take STATION_DAMAGE_MULT of every part of it, the charge's
 * own impact and the shards included (a damage listener on the firing ship).
 */
public class SW_SupernovaPlugin extends SW_BurstTracker {

    public static final int SHARDS = 20;
    public static final String SHARD_WEAPON = "sw_phalanx_single";
    public static final float WAVE_SPEED = 450f;
    public static final float WAVE_RANGE = 5000f;
    public static final float WAVE_DAMAGE = 2000f;
    public static final float WAVE_EMP = 2000f;
    public static final float WAVE_MIN_FRACTION = 0.1f;
    public static final float STATION_DAMAGE_MULT = 0.5f;

    private static final String SPLASHED = "sw_nova_splashed";
    private static final String NOVA = "sw_supernova_part";
    private static final String LISTENER = "sw_supernova_listener";
    private static final Color WAVE = new Color(255, 170, 60, 255);
    private static final Color WAVE_DIM = new Color(255, 120, 40, 255);

    private final Set<ShipAPI> waveHit = new HashSet<>();
    private float waveRadius = 0f;
    private float fx = 0f;

    public SW_SupernovaPlugin(DamagingProjectileAPI proj, ShipAPI source) {
        super(proj, source, null);
        proj.setCustomData(NOVA, true);
        addListener(source);
    }

    /** SupernovaOnHit already did the splash for this charge. */
    public static void markHit(DamagingProjectileAPI proj) {
        proj.setCustomData(SPLASHED, true);
    }

    @Override
    protected boolean onBurst(CombatEngineAPI engine, Burst why, Vector2f loc) {
        if (!proj.getCustomData().containsKey(SPLASHED)) {
            SupernovaOnHit.splash(engine, source, loc, proj.getDamageAmount(), null);
        }
        if (engine.isEntityInPlay(proj) && why != Burst.HIT) engine.removeEntity(proj);
        center = new Vector2f(loc);

        float start = (float) Math.random() * 360f;
        for (int i = 0; i < SHARDS; i++) {
            Object o = engine.spawnProjectile(source, null, SHARD_WEAPON, loc, start + i * 360f / SHARDS, null);
            if (o instanceof DamagingProjectileAPI) ((DamagingProjectileAPI) o).setCustomData(NOVA, true);
        }
        Global.getSoundPlayer().playUISound("Supernova_Explode", 1f, 1f);
        return true;
    }

    private Vector2f center;

    @Override
    protected boolean afterBurst(CombatEngineAPI engine, float amount) {
        waveRadius += WAVE_SPEED * amount;
        if (waveRadius > WAVE_RANGE) return false;
        float strength = 1f - (1f - WAVE_MIN_FRACTION) * (waveRadius / WAVE_RANGE);
        int side = source != null ? source.getOwner() : proj.getOwner();

        for (ShipAPI s : engine.getShips()) {
            if (!SW_Util.isLive(s) || s.getOwner() == side || s.getOwner() == 100 || waveHit.contains(s)) continue;
            if (MathUtils.getDistance(s, center) > waveRadius) continue;
            waveHit.add(s);
            if (s.isPhased()) continue;
            Vector2f at = CollisionUtils.getNearestPointOnBounds(center, s);
            if (at == null) at = new Vector2f(s.getLocation());
            float mult = strength * ((s.isStation() || s.isStationModule()) ? STATION_DAMAGE_MULT : 1f);
            engine.applyDamage(s, at, WAVE_DAMAGE * mult, DamageType.ENERGY, WAVE_EMP * mult, false, false, source, true);
            engine.addHitParticle(at, s.getVelocity(), 80f + 120f * strength, 1f, 0.3f, WAVE);
        }

        // Ring of embers on the wave front, thinning out as it weakens.
        fx += amount;
        if (fx > 0.05f) {
            fx = 0f;
            int n = Math.min(90, 12 + (int) (waveRadius / 60f));
            float off = (float) Math.random() * 360f;
            Color c = new Color(WAVE_DIM.getRed(), WAVE_DIM.getGreen(), WAVE_DIM.getBlue(), (int) (60 + 195 * strength));
            for (int i = 0; i < n; i++) {
                Vector2f p = MathUtils.getPointOnCircumference(center, waveRadius, off + i * 360f / n);
                Vector2f v = Vector2f.sub(p, center, null);
                if (v.lengthSquared() > 1f) v.scale(WAVE_SPEED / v.length());
                engine.addSmoothParticle(p, v, 40f + 60f * strength, strength, 0.35f, c);
            }
        }
        return true;
    }

    private static void addListener(ShipAPI source) {
        if (source == null || source.getCustomData().containsKey(LISTENER)) return;
        source.setCustomData(LISTENER, true);
        source.addListener(new StationDamage());
    }

    /** Stations take less from the charge and its shards. */
    private static class StationDamage implements DamageDealtModifier {
        @Override
        public String modifyDamageDealt(Object param, CombatEntityAPI target, DamageAPI damage, Vector2f point, boolean shieldHit) {
            if (!(param instanceof DamagingProjectileAPI) || !(target instanceof ShipAPI)) return null;
            ShipAPI s = (ShipAPI) target;
            if (!s.isStation() && !s.isStationModule()) return null;
            if (!((DamagingProjectileAPI) param).getCustomData().containsKey(NOVA)) return null;
            damage.getModifier().modifyMult(LISTENER, STATION_DAMAGE_MULT);
            return LISTENER;
        }
    }
}
