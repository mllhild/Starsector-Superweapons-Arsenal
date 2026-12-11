package data.scripts.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.DamagingProjectileAPI;
import com.fs.starfarer.api.combat.MutableShipStatsAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.lazywizard.lazylib.MathUtils;
import org.lazywizard.lazylib.combat.CombatUtils;
import org.lwjgl.util.vector.Vector2f;

/**
 * Rift wakes. A tracked bolt drops a wake node every SPACING units it flies. Each node is a
 * NODE_RADIUS circle that lasts NODE_LIFE seconds. Any ship or fighter inside at least one
 * node, friend or foe, has its top speed x SPEED_MULT and acceleration/deceleration x
 * ACCEL_MULT. Overlapping wakes don't stack.
 */
public class SW_RiftWakeManager extends BaseEveryFrameCombatPlugin {

    public static final float SPACING = 70f;
    public static final float NODE_RADIUS = 100f;
    public static final float NODE_LIFE = 6f;
    public static final float SPEED_MULT = 0.5f;
    public static final float ACCEL_MULT = 0.3f;

    private static final String KEY = "sw_riftwake_manager";
    private static final String MOD = "sw_riftwake";
    private static final Color WAKE = new Color(120, 20, 50, 255);

    private static final class Node {
        final Vector2f loc;
        float life = NODE_LIFE;
        Node(Vector2f loc) { this.loc = loc; }
    }

    private static final class Bolt {
        final DamagingProjectileAPI proj;
        final Vector2f last;
        Bolt(DamagingProjectileAPI proj) {
            this.proj = proj;
            this.last = new Vector2f(proj.getLocation());
        }
    }

    private final List<Node> nodes = new ArrayList<>();
    private final List<Bolt> bolts = new ArrayList<>();
    private final Set<ShipAPI> slowed = new HashSet<>();
    private float fx = 0f;

    private static SW_RiftWakeManager get(CombatEngineAPI engine) {
        Object o = engine.getCustomData().get(KEY);
        if (o instanceof SW_RiftWakeManager) return (SW_RiftWakeManager) o;
        SW_RiftWakeManager m = new SW_RiftWakeManager();
        engine.getCustomData().put(KEY, m);
        engine.addPlugin(m);
        return m;
    }

    public static void track(DamagingProjectileAPI proj) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null) return;
        SW_RiftWakeManager m = get(engine);
        m.bolts.add(new Bolt(proj));
        m.nodes.add(new Node(new Vector2f(proj.getLocation())));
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
            float d = MathUtils.getDistance(b.last, now);
            while (d >= SPACING) {
                Vector2f dir = Vector2f.sub(now, b.last, null);
                dir.scale(SPACING / d);
                Vector2f.add(b.last, dir, b.last);
                nodes.add(new Node(new Vector2f(b.last)));
                d -= SPACING;
            }
            if (!alive) bi.remove();
        }

        Set<ShipAPI> inside = new HashSet<>();
        Iterator<Node> ni = nodes.iterator();
        while (ni.hasNext()) {
            Node n = ni.next();
            n.life -= amount;
            if (n.life <= 0f) {
                ni.remove();
                continue;
            }
            for (ShipAPI s : CombatUtils.getShipsWithinRange(n.loc, NODE_RADIUS)) {
                if (SW_Util.isLive(s)) inside.add(s);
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
            engine.maintainStatusForPlayerShip(MOD, "graphics/icons/hullsys/temporal_shell.png", "Rift wake",
                    "-" + Math.round((1f - SPEED_MULT) * 100f) + "% top speed", true);
        }

        fx += amount;
        if (fx > 0.1f) {
            fx = 0f;
            for (Node n : nodes) {
                if (Math.random() > 0.5) continue;
                float a = Math.min(1f, n.life / 1.5f);
                engine.addNegativeNebulaParticle(MathUtils.getRandomPointInCircle(n.loc, NODE_RADIUS * 0.7f),
                        new Vector2f(), NODE_RADIUS * 1.1f, 1.3f, 0.2f, 0.3f, 1f,
                        new Color(60, 200, 160, (int) (60 * a)));
                engine.addNebulaParticle(MathUtils.getRandomPointInCircle(n.loc, NODE_RADIUS * 0.6f),
                        new Vector2f(), NODE_RADIUS * 0.8f, 1.2f, 0.2f, 0.3f, 1f,
                        new Color(WAKE.getRed(), WAKE.getGreen(), WAKE.getBlue(), (int) (70 * a)));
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
