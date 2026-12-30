package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamageType;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Slowing wakes. A tracked shot drops a wake node every SPACING units it flies, once it is
 * armDistance from where it was fired (so the firing ship isn't caught in its own wake).
 * Each node is a circle that lasts a while. Any ship or fighter inside at least one node,
 * friend or foe, has its top speed x SPEED_MULT and acceleration/deceleration x ACCEL_MULT.
 * Overlapping wakes don't stack.
 *
 * A Style sets a node's size, life and colors, and optionally an EMP zap: every EMP_TICK
 * seconds each enemy (of the shot's side) inside a node of that style takes one EMP arc.
 * Used by the Rift Wake torpedoes (crimson) and the Static Wake rockets (blue, short, EMP).
 */
public class SW_RiftWakeManager extends BaseEveryFrameCombatPlugin {

    public static final float SPACING = 70f;
    public static final float SPEED_MULT = 0.5f;
    public static final float ACCEL_MULT = 0.3f;
    public static final float EMP_TICK = 0.5f;

    /** How one kind of wake looks and what it does besides slowing. */
    public static final class Style {
        public final float radius, life, emp;
        public final Color wake, negative, arcFringe, arcCore;

        public Style(float radius, float life, float emp, Color wake, Color negative, Color arcFringe, Color arcCore) {
            this.radius = radius;
            this.life = life;
            this.emp = emp;
            this.wake = wake;
            this.negative = negative;
            this.arcFringe = arcFringe;
            this.arcCore = arcCore;
        }

        public Style withRadius(float r, float l) {
            return new Style(r, l, emp, wake, negative, arcFringe, arcCore);
        }

        public Style withEmp(float e) {
            return new Style(radius, life, e, wake, negative, arcFringe, arcCore);
        }
    }

    /** Rift Wake: crimson seam of abyssal space, 6 s, no EMP. Radius 150 (was 100; 50% wider, issue #24). */
    public static final Style RIFT = new Style(150f, 6f, 0f,
            new Color(120, 20, 50, 255), new Color(60, 200, 160, 255), null, null);
    /** Static Wake: blue crackling wake, short, zaps enemies with EMP (set per rocket size). */
    public static final Style STATIC = new Style(80f, 1.5f, 0f,
            new Color(60, 140, 255, 255), new Color(200, 120, 20, 255),
            new Color(90, 200, 255, 255), new Color(230, 250, 255, 255));

    private static final String KEY = "sw_riftwake_manager";
    private static final String MOD = "sw_riftwake";

    private static final class Node {
        final Vector2f loc;
        final Style style;
        final int owner;
        final ShipAPI source;
        float life;
        Node(Vector2f loc, Style style, int owner, ShipAPI source) {
            this.loc = loc;
            this.style = style;
            this.owner = owner;
            this.source = source;
            this.life = style.life;
        }
    }

    private static final class Bolt {
        final DamagingProjectileAPI proj;
        final Style style;
        final ShipAPI source;
        final Vector2f launch;
        final float armDistance;
        Vector2f last;
        Bolt(DamagingProjectileAPI proj, Style style, ShipAPI source, float armDistance) {
            this.proj = proj;
            this.style = style;
            this.source = source;
            this.launch = new Vector2f(proj.getLocation());
            this.armDistance = armDistance;
        }
    }

    private final List<Node> nodes = new ArrayList<>();
    private final List<Bolt> bolts = new ArrayList<>();
    private final Set<ShipAPI> slowed = new HashSet<>();
    private float fx = 0f;
    private float empTimer = 0f;

    private static SW_RiftWakeManager get(CombatEngineAPI engine) {
        Object o = engine.getCustomData().get(KEY);
        if (o instanceof SW_RiftWakeManager) return (SW_RiftWakeManager) o;
        SW_RiftWakeManager m = new SW_RiftWakeManager();
        engine.getCustomData().put(KEY, m);
        engine.addPlugin(m);
        return m;
    }

    /** Old behaviour: rift wake from the muzzle on. */
    public static void track(DamagingProjectileAPI proj) {
        track(proj, RIFT, proj.getSource(), 0f);
    }

    /** Wake behind proj in the given style, starting armDistance from the launch point. */
    public static void track(DamagingProjectileAPI proj, Style style, ShipAPI source, float armDistance) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null) return;
        SW_RiftWakeManager m = get(engine);
        Bolt b = new Bolt(proj, style, source, armDistance);
        m.bolts.add(b);
        if (armDistance <= 0f) {
            b.last = new Vector2f(proj.getLocation());
            m.nodes.add(new Node(new Vector2f(b.last), style, proj.getOwner(), source));
        }
    }

    /** A single stationary wake patch, e.g. where a Rift Wake torpedo hit. */
    public static void addPatch(Vector2f loc, Style style, int owner, ShipAPI source) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null) return;
        get(engine).nodes.add(new Node(new Vector2f(loc), style, owner, source));
    }

    /** True once the shot has flown past its arming distance and is laying wake. */
    public static boolean isLaying(DamagingProjectileAPI proj) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null) return false;
        Object o = engine.getCustomData().get(KEY);
        if (!(o instanceof SW_RiftWakeManager)) return false;
        for (Bolt b : ((SW_RiftWakeManager) o).bolts) {
            if (b.proj == proj) return b.last != null;
        }
        return false;
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;

        Iterator<Bolt> bi = bolts.iterator();
        while (bi.hasNext()) {
            Bolt b = bi.next();
            boolean alive = engine.isEntityInPlay(b.proj) && !b.proj.didDamage() && !b.proj.isFading();
            Vector2f now = b.proj.getLocation();
            if (b.last == null) {
                if (MathUtils.getDistance(b.launch, now) >= b.armDistance) {
                    b.last = new Vector2f(now);
                    nodes.add(new Node(new Vector2f(now), b.style, b.proj.getOwner(), b.source));
                }
            } else {
                float d = MathUtils.getDistance(b.last, now);
                while (d >= SPACING) {
                    Vector2f dir = Vector2f.sub(now, b.last, null);
                    dir.scale(SPACING / d);
                    Vector2f.add(b.last, dir, b.last);
                    nodes.add(new Node(new Vector2f(b.last), b.style, b.proj.getOwner(), b.source));
                    d -= SPACING;
                }
            }
            if (!alive) bi.remove();
        }

        empTimer += amount;
        boolean zap = empTimer >= EMP_TICK;
        if (zap) empTimer -= EMP_TICK;
        Map<ShipAPI, Node> toZap = zap ? new HashMap<ShipAPI, Node>() : null;

        Set<ShipAPI> inside = new HashSet<>();
        Iterator<Node> ni = nodes.iterator();
        while (ni.hasNext()) {
            Node n = ni.next();
            n.life -= amount;
            if (n.life <= 0f) {
                ni.remove();
                continue;
            }
            for (ShipAPI s : CombatUtils.getShipsWithinRange(n.loc, n.style.radius)) {
                if (!SW_Util.isLive(s)) continue;
                inside.add(s);
                if (zap && n.style.emp > 0f && s.getOwner() != n.owner && s.getOwner() != 100 && !s.isPhased()) {
                    Node prev = toZap.get(s);
                    if (prev == null || prev.style.emp < n.style.emp) toZap.put(s, n);
                }
            }
        }

        if (toZap != null) {
            for (Map.Entry<ShipAPI, Node> e : toZap.entrySet()) {
                Node n = e.getValue();
                Vector2f from = MathUtils.getRandomPointInCircle(n.loc, n.style.radius * 0.5f);
                engine.spawnEmpArc(n.source, from, null, e.getKey(), DamageType.ENERGY, 0f, n.style.emp,
                        n.style.radius * 4f, "shock_repeater_emp_impact", 5f, n.style.arcFringe, n.style.arcCore);
            }
        }

        for (ShipAPI s : new ArrayList<>(slowed)) {
            if (!inside.contains(s)) {
                unapply(s);
                slowed.remove(s);
            }
        }
        for (ShipAPI s : inside) {
            if (slowed.add(s)) apply(s);
        }
        ShipAPI player = engine.getPlayerShip();
        if (player != null && slowed.contains(player)) {
            engine.maintainStatusForPlayerShip(MOD, "graphics/icons/hullsys/temporal_shell.png", "Wake",
                    "-" + Math.round((1f - SPEED_MULT) * 100f) + "% top speed", true);
        }

        fx += amount;
        if (fx > 0.1f) {
            fx = 0f;
            for (Node n : nodes) {
                if (Math.random() > 0.5) continue;
                float a = Math.min(1f, n.life / Math.min(1.5f, n.style.life * 0.5f));
                float r = n.style.radius;
                Color neg = n.style.negative;
                Color w = n.style.wake;
                engine.addNegativeNebulaParticle(MathUtils.getRandomPointInCircle(n.loc, r * 0.7f),
                        new Vector2f(), r * 1.1f, 1.3f, 0.2f, 0.3f, 1f,
                        new Color(neg.getRed(), neg.getGreen(), neg.getBlue(), (int) (60 * a)));
                engine.addNebulaParticle(MathUtils.getRandomPointInCircle(n.loc, r * 0.6f),
                        new Vector2f(), r * 0.8f, 1.2f, 0.2f, 0.3f, 1f,
                        new Color(w.getRed(), w.getGreen(), w.getBlue(), (int) (70 * a)));
                if (n.style.arcFringe != null && Math.random() < 0.3) {
                    Vector2f p1 = MathUtils.getRandomPointInCircle(n.loc, r * 0.8f);
                    Vector2f p2 = MathUtils.getRandomPointInCircle(n.loc, r * 0.8f);
                    engine.spawnEmpArcVisual(p1, null, p2, null, 3f, n.style.arcFringe, n.style.arcCore);
                }
            }
        }

        if (nodes.isEmpty() && bolts.isEmpty() && slowed.isEmpty()) {
            engine.getCustomData().remove(KEY);
            engine.removePlugin(this);
        }
    }

    private static void apply(ShipAPI s) {
        MutableShipStatsAPI st = s.getMutableStats();
        st.getMaxSpeed().modifyMult(MOD, SPEED_MULT);
        st.getAcceleration().modifyMult(MOD, ACCEL_MULT);
        st.getDeceleration().modifyMult(MOD, ACCEL_MULT);
    }

    private static void unapply(ShipAPI s) {
        MutableShipStatsAPI st = s.getMutableStats();
        st.getMaxSpeed().unmodify(MOD);
        st.getAcceleration().unmodify(MOD);
        st.getDeceleration().unmodify(MOD);
    }
}
