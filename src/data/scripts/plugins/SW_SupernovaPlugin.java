package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.DamageAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.listeners.DamageDealtModifier;
import com.fs.starfarer.api.impl.combat.dweller.DwellerShroud;
import com.fs.starfarer.api.impl.combat.threat.RoilingSwarmEffect;
import com.fs.starfarer.api.util.Misc;
import data.scripts.weapons.SupernovaOnHit;
import java.awt.Color;
import java.util.HashSet;
import java.util.Set;
import org.lazywizard.lazylib.CollisionUtils;
import org.lazywizard.lazylib.MathUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Dweller's Star (weapon id sw_supernova, kept for saves). A captive piece of a Shrouded
 * Dweller's core, fired as a charge. No proximity fuse and no arming time: it flies straight
 * and goes off when it hits something, when it is shot down, or at the end of its range.
 *
 * In flight:
 *  - it leaves the launcher at SPEED_START and slows down linearly with distance to
 *    SPEED_END at max range, so it looks heavy;
 *  - it is wrapped in a roiling Dweller shroud (the vanilla Shrouded Dweller swarm pieces)
 *    that grows as it flies and pulses, with flickering arcs and darkness, so it looks unstable;
 *  - it pulls every ship and fighter within PULL_RADIUS toward itself (not the firing ship).
 *    This is mostly for show: heavy ships barely move.
 *
 * The detonation:
 *  - the Hungering Anchor's rift opening (crimson burst, rift torpedo explosion sound);
 *  - the splash (SupernovaOnHit.splash);
 *  - SHARDS slow Phalanx charges (sw_phalanx_single) thrown out in a ring;
 *  - a shockwave that grows at WAVE_SPEED out to WAVE_RANGE. Every enemy ship it reaches
 *    takes one hit of energy and EMP damage on the side facing the blast, WAVE_DAMAGE /
 *    WAVE_EMP at the centre, falling linearly to WAVE_MIN_FRACTION of that at the edge;
 *  - a lingering field of FIELD_RADIUS for FIELD_TIME seconds: every enemy ship inside takes
 *    FIELD_DPS energy damage per second (in FIELD_TICK steps) on the side facing the centre.
 *
 * Healing: the firing ship is repaired by HEAL_FRACTION of the damage every part of the
 * weapon deals to enemy ships (nominal damage, before armor). Shrouded Dweller ships
 * (dweller_hullmod) take no damage from any part of it and are repaired by that damage instead.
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

    public static final float SPEED_START = 700f;
    public static final float SPEED_END = 120f;
    public static final float DEFAULT_RANGE = 1600f;

    public static final float PULL_RADIUS = 700f;
    public static final float PULL_FORCE = 40000f;
    public static final float PULL_MAX_ACCEL = 200f;
    public static final float PULL_EDGE = 0.2f;

    public static final float FIELD_RADIUS = 1000f;
    public static final float FIELD_DPS = 500f;
    public static final float FIELD_TIME = 10f;
    public static final float FIELD_TICK = 0.5f;

    public static final float HEAL_FRACTION = 0.1f;
    public static final String DWELLER_HULLMOD = "dweller_hullmod";

    private static final String SPLASHED = "sw_nova_splashed";
    private static final String NOVA = "sw_supernova_part";
    private static final String LISTENER = "sw_supernova_listener";
    private static final Color WAVE = new Color(255, 40, 60, 255);
    private static final Color WAVE_DIM = new Color(170, 20, 50, 255);
    // Hungering Anchor colors.
    private static final Color MAW = new Color(150, 20, 40, 255);
    private static final Color EMBER = new Color(255, 40, 30, 255);
    private static final Color HEART = new Color(255, 120, 90, 255);
    private static final Color ARC_FRINGE = new Color(200, 0, 40, 255);
    private static final Color ARC_CORE = new Color(255, 200, 210, 255);
    private static final Color HEAL = new Color(120, 255, 140, 255);

    private final Set<ShipAPI> waveHit = new HashSet<>();
    private final float range;
    private RoilingSwarmEffect shroud;
    private Vector2f center;
    private float waveRadius = 0f;
    private boolean waveDone = false;
    private float fieldTime = 0f;
    private float fieldTick = 0f;
    private float flight = 0f;
    private float fx = 0f;
    private float fieldFx = 0f;

    public SW_SupernovaPlugin(DamagingProjectileAPI proj, ShipAPI source) {
        super(proj, source, null);
        float r = proj.getWeapon() != null ? proj.getWeapon().getRange() : DEFAULT_RANGE;
        this.range = r > 0f ? r : DEFAULT_RANGE;
        this.burstDistance = this.range;
        proj.setCustomData(NOVA, true);
        addListener(source);
        if (proj instanceof MissileAPI) shroud = makeShroud((MissileAPI) proj);
    }

    /** SupernovaOnHit already did the splash for this charge. */
    public static void markHit(DamagingProjectileAPI proj) {
        proj.setCustomData(SPLASHED, true);
    }

    /** Shrouded Dweller ships are immune to the Dweller's Star and are fed by it instead. */
    public static boolean isDweller(ShipAPI s) {
        return s != null && s.getVariant() != null && s.getVariant().hasHullMod(DWELLER_HULLMOD);
    }

    /** Repair a ship's hull by amount (capped at its maximum). */
    public static void heal(ShipAPI s, float amount) {
        if (!SW_Util.isLive(s) || amount <= 0f) return;
        s.setHitpoints(Math.min(s.getMaxHitpoints(), s.getHitpoints() + amount));
    }

    /**
     * Book-keeping for damage this weapon is about to deal to target: returns the damage that
     * should actually be applied (0 for a Shrouded Dweller, which is healed by it instead) and
     * repairs the firing ship by HEAL_FRACTION of damage dealt to enemies.
     */
    public static float feed(ShipAPI source, ShipAPI target, float damage) {
        if (target == null) return damage;
        if (isDweller(target)) {
            heal(target, damage);
            return 0f;
        }
        if (source != null && target.getOwner() != source.getOwner() && target.getOwner() != 100) {
            heal(source, damage * HEAL_FRACTION);
        }
        return damage;
    }

    // ---------------------------------------------------------------- flight

    private static RoilingSwarmEffect makeShroud(MissileAPI m) {
        try {
            RoilingSwarmEffect.RoilingSwarmParams p = new RoilingSwarmEffect.RoilingSwarmParams();
            p.spriteCat = "dweller";
            p.spriteKey = "dweller_pieces";
            p.despawnSound = null;
            p.baseDur = 1f;
            p.durRange = 2f;
            p.memberRespawnRate = 100f;
            p.memberExchangeClass = null;
            p.flockingClass = null;
            p.maxSpeed = SPEED_START + 300f;
            p.baseSpriteSize = 60f;
            p.maxTurnRate = 120f;
            p.flashCoreRadiusMult = 0f;
            p.flashRadius = 90f;
            p.renderFlashOnSameLayer = true;
            p.flashRateMult = 0.25f;
            p.flashFrequency = 17f;
            p.numToFlash = 2;
            p.flashProbability = 1f;
            p.swarmLeadsByFractionOfVelocity = 0f;
            p.color = DwellerShroud.SHROUD_COLOR;
            p.flashFringeColor = DwellerShroud.SHROUD_GLOW_COLOR;
            p.flashCoreColor = Misc.setBrightness(p.color, 255);
            p.maxOffset = 30f;
            p.initialMembers = 30;
            p.baseMembersToMaintain = 30;
            return new RoilingSwarmEffect(m, p);
        } catch (Throwable t) {
            // Visual only: never let a missing sprite or API change break the weapon.
            Global.getLogger(SW_SupernovaPlugin.class).warn("Dweller's Star: could not create shroud", t);
            return null;
        }
    }

    @Override
    protected void whileFlying(CombatEngineAPI engine, float amount) {
        flight += amount;
        float frac = Math.min(1f, MathUtils.getDistance(launch, proj.getLocation()) / range);

        // Heavy: fast out of the launcher, slowing to a crawl at max range.
        float speed = SPEED_START + (SPEED_END - SPEED_START) * frac;
        Vector2f dir = SW_Util.dir(proj.getFacing());
        proj.getVelocity().set(dir.x * speed, dir.y * speed);

        Vector2f loc = proj.getLocation();

        // Gravity: everything nearby is dragged toward the charge (show of weight).
        for (ShipAPI s : engine.getShips()) {
            if (s == source || !SW_Util.isMovable(s) || s.isPhased()) continue;
            Vector2f to = Vector2f.sub(loc, s.getLocation(), null);
            float d = to.length();
            if (d > PULL_RADIUS || d < 30f) continue;
            float falloff = 1f - (1f - PULL_EDGE) * (d / PULL_RADIUS);
            SW_Util.pull(s, to, PULL_FORCE * falloff, PULL_MAX_ACCEL * falloff, amount);
        }

        // Unstable, growing, pulsing shroud.
        float grow = 0.3f + 0.7f * frac;
        float pulse = 1f + 0.25f * (float) Math.sin(flight * 7f) + 0.1f * (float) Math.sin(flight * 17.3f);
        if (shroud != null) {
            RoilingSwarmEffect.RoilingSwarmParams p = shroud.getParams();
            p.maxOffset = (30f + 110f * grow) * (1f + 0.15f * (float) Math.sin(flight * 9f));
            p.baseSpriteSize = 60f * (0.8f + 0.6f * grow) * pulse;
            p.baseMembersToMaintain = Math.round(30f + 60f * grow);
        }
        if (proj instanceof MissileAPI) {
            MissileAPI m = (MissileAPI) proj;
            m.setJitter(this, new Color(255, 30, 60, 80), 0.5f + 0.5f * grow, 3, 3f + 8f * grow * pulse);
            m.setGlowRadius(110f * (0.8f + 0.8f * grow) * pulse);
        }

        fx += amount;
        while (fx > 0.04f) {
            fx -= 0.04f;
            float r = (40f + 110f * grow);
            engine.addNegativeNebulaParticle(MathUtils.getRandomPointInCircle(loc, r * 0.6f), new Vector2f(proj.getVelocity()),
                    r * 0.9f, 1.5f, 0.3f, 0f, 0.6f, new Color(60, 220, 200, 70));
            engine.addSwirlyNebulaParticle(loc, new Vector2f(proj.getVelocity()), r * 0.8f * pulse, 1.4f, 0.1f, 0.3f, 0.4f,
                    new Color(255, 30, 20, 60), true);
            if (Math.random() < 0.3) {
                engine.addHitParticle(loc, proj.getVelocity(), r * 1.4f * pulse, 0.6f, 0.15f, HEART);
            }
            if (Math.random() < 0.2 + 0.3 * grow) {
                Vector2f to = MathUtils.getRandomPointOnCircumference(loc, r * MathUtils.getRandomNumberInRange(0.8f, 1.6f));
                engine.spawnEmpArcVisual(loc, proj, to, null, 6f + 10f * grow, ARC_FRINGE, ARC_CORE);
            }
        }
        Global.getSoundPlayer().playLoop("rifttorpedo_loop", proj, 0.8f, 0.6f + 0.4f * grow, loc, proj.getVelocity());
    }

    // ---------------------------------------------------------------- detonation

    @Override
    protected boolean onBurst(CombatEngineAPI engine, Burst why, Vector2f loc) {
        if (!proj.getCustomData().containsKey(SPLASHED)) {
            SupernovaOnHit.splash(engine, source, loc, proj.getDamageAmount(), null);
        }
        if (engine.isEntityInPlay(proj) && why != Burst.HIT) engine.removeEntity(proj);
        if (shroud != null) shroud.setForceDespawn(true);
        center = new Vector2f(loc);

        float start = (float) Math.random() * 360f;
        for (int i = 0; i < SHARDS; i++) {
            Object o = engine.spawnProjectile(source, null, SHARD_WEAPON, loc, start + i * 360f / SHARDS, null);
            if (o instanceof DamagingProjectileAPI) ((DamagingProjectileAPI) o).setCustomData(NOVA, true);
        }

        // The Hungering Anchor's rift opening, scaled up.
        engine.spawnExplosion(center, new Vector2f(), MAW, 600f, 1.5f);
        engine.addHitParticle(center, new Vector2f(), 1200f, 1f, 0.8f, EMBER);
        engine.addHitParticle(center, new Vector2f(), 500f, 1f, 0.5f, HEART);
        Global.getSoundPlayer().playSound("rifttorpedo_explosion", 0.6f, 1.5f, center, new Vector2f());
        Global.getSoundPlayer().playSound("riftcascade_rift", 0.7f, 1f, center, new Vector2f());
        return true;
    }

    @Override
    protected boolean afterBurst(CombatEngineAPI engine, float amount) {
        int side = source != null ? source.getOwner() : proj.getOwner();
        if (!waveDone) advanceWave(engine, amount, side);
        boolean fieldOn = fieldTime < FIELD_TIME;
        if (fieldOn) advanceField(engine, amount, side);
        return !waveDone || fieldOn;
    }

    private void advanceWave(CombatEngineAPI engine, float amount, int side) {
        waveRadius += WAVE_SPEED * amount;
        if (waveRadius > WAVE_RANGE) {
            waveDone = true;
            return;
        }
        float strength = 1f - (1f - WAVE_MIN_FRACTION) * (waveRadius / WAVE_RANGE);

        for (ShipAPI s : engine.getShips()) {
            if (!SW_Util.isLive(s) || s.getOwner() == side || s.getOwner() == 100 || waveHit.contains(s)) continue;
            if (MathUtils.getDistance(s, center) > waveRadius) continue;
            waveHit.add(s);
            if (s.isPhased()) continue;
            Vector2f at = CollisionUtils.getNearestPointOnBounds(center, s);
            if (at == null) at = new Vector2f(s.getLocation());
            float mult = strength * ((s.isStation() || s.isStationModule()) ? STATION_DAMAGE_MULT : 1f);
            float dmg = feed(source, s, WAVE_DAMAGE * mult);
            if (dmg > 0f) {
                engine.applyDamage(s, at, dmg, DamageType.ENERGY, WAVE_EMP * mult, false, false, source, true);
                engine.addHitParticle(at, s.getVelocity(), 80f + 120f * strength, 1f, 0.3f, WAVE);
            } else {
                engine.addHitParticle(at, s.getVelocity(), 80f + 120f * strength, 1f, 0.3f, HEAL);
            }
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
    }

    private void advanceField(CombatEngineAPI engine, float amount, int side) {
        fieldTime += amount;
        fieldTick += amount;
        float fade = Math.min(1f, (FIELD_TIME - fieldTime) / 1.5f);

        if (fieldTick >= FIELD_TICK) {
            fieldTick -= FIELD_TICK;
            for (ShipAPI s : engine.getShips()) {
                if (!SW_Util.isLive(s) || s.getOwner() == side || s.getOwner() == 100 || s.isPhased()) continue;
                if (MathUtils.getDistance(s, center) > FIELD_RADIUS) continue;
                Vector2f at = CollisionUtils.getNearestPointOnBounds(center, s);
                if (at == null) at = new Vector2f(s.getLocation());
                float mult = (s.isStation() || s.isStationModule()) ? STATION_DAMAGE_MULT : 1f;
                float dmg = feed(source, s, FIELD_DPS * FIELD_TICK * mult);
                if (dmg > 0f) {
                    engine.applyDamage(s, at, dmg, DamageType.ENERGY, 0f, false, false, source, false);
                    engine.addNegativeParticle(at, s.getVelocity(), 50f, 0.6f, 0.4f, MAW);
                    engine.addHitParticle(at, s.getVelocity(), 70f, 1f, 0.3f, EMBER);
                } else {
                    engine.addHitParticle(at, s.getVelocity(), 70f, 1f, 0.3f, HEAL);
                }
            }
        }

        // Hungering Anchor style rift, spread over the whole field.
        Global.getSoundPlayer().playLoop("rifttorpedo_loop", this, 0.6f, 0.9f * fade, center, new Vector2f());
        fieldFx += amount;
        while (fieldFx > 0.03f) {
            fieldFx -= 0.03f;
            Vector2f p = MathUtils.getPointOnCircumference(center, FIELD_RADIUS * MathUtils.getRandomNumberInRange(0.2f, 1f),
                    (float) Math.random() * 360f);
            Vector2f v = new Vector2f((center.x - p.x) * 0.3f, (center.y - p.y) * 0.3f);
            engine.addNegativeNebulaParticle(p, v, 150f, 1.3f, 0.2f, 0.3f, 1.5f, new Color(60, 220, 200, (int) (45 * fade)));
            engine.addSmoothParticle(p, v, MathUtils.getRandomNumberInRange(12f, 24f), fade, 1.5f, EMBER);
            if (Math.random() < 0.25) {
                Vector2f q = MathUtils.getRandomPointInCircle(center, FIELD_RADIUS * 0.6f);
                engine.addNegativeSwirlyNebulaParticle(q, new Vector2f(), 350f, 1.2f, 0.1f, 0.3f, 1f,
                        new Color(40, 255, 220, (int) (50 * fade)));
                engine.addSwirlyNebulaParticle(q, new Vector2f(), 450f, 1.3f, 0.1f, 0.3f, 1.2f,
                        new Color(255, 30, 20, (int) (70 * fade)), true);
            }
        }
        if (Math.random() < amount * 30f) {
            Vector2f q = MathUtils.getPointOnCircumference(center, FIELD_RADIUS, (float) Math.random() * 360f);
            engine.addSmoothParticle(q, new Vector2f(), 40f, 0.6f * fade, 0.8f, MAW);
        }
        if (Math.random() < amount * 4f) {
            engine.addHitParticle(center, new Vector2f(), 400f, 0.7f * fade, 0.4f, HEART);
        }
    }

    // ---------------------------------------------------------------- listener

    private static void addListener(ShipAPI source) {
        if (source == null || source.getCustomData().containsKey(LISTENER)) return;
        source.setCustomData(LISTENER, true);
        source.addListener(new NovaDamage());
    }

    /**
     * Charge impact and shards: stations take less, Shrouded Dwellers take none and are fed,
     * and the firing ship is repaired by HEAL_FRACTION of damage to enemies.
     */
    private static class NovaDamage implements DamageDealtModifier {
        @Override
        public String modifyDamageDealt(Object param, CombatEntityAPI target, DamageAPI damage, Vector2f point, boolean shieldHit) {
            if (!(param instanceof DamagingProjectileAPI) || !(target instanceof ShipAPI)) return null;
            DamagingProjectileAPI p = (DamagingProjectileAPI) param;
            if (!p.getCustomData().containsKey(NOVA)) return null;
            ShipAPI s = (ShipAPI) target;
            if (isDweller(s)) {
                feed(p.getSource(), s, damage.getDamage());
                damage.getModifier().modifyMult(LISTENER, 0f);
                return LISTENER;
            }
            boolean station = s.isStation() || s.isStationModule();
            feed(p.getSource(), s, damage.getDamage() * (station ? STATION_DAMAGE_MULT : 1f));
            if (!station) return null;
            damage.getModifier().modifyMult(LISTENER, STATION_DAMAGE_MULT);
            return LISTENER;
        }
    }
}
