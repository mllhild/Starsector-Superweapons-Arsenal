package data.scripts.wwa.plugins;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.combat.BaseEveryFrameCombatPlugin;
import com.fs.starfarer.api.combat.CombatEngineAPI;
import com.fs.starfarer.api.combat.CombatEntityAPI;
import com.fs.starfarer.api.combat.GuidedMissileAI;
import com.fs.starfarer.api.combat.MissileAIPlugin;
import com.fs.starfarer.api.combat.MissileAPI;
import com.fs.starfarer.api.combat.ShipAPI;
import com.fs.starfarer.api.combat.ShipCommand;
import com.fs.starfarer.api.graphics.SpriteAPI;
import java.awt.Color;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.lazywizard.lazylib.MathUtils;
import org.magiclib.util.MagicRender;
import org.lwjgl.util.vector.Vector2f;

/**
 * Mirror-Image decoy.
 *
 * The decoy flies forward for BOOST_TIME seconds, then matches the firing ship's velocity so
 * it keeps formation as a "mirror image" off to the side. It is drawn as a faint copy of the
 * firing ship. Every enemy guided missile that comes within LURE_RANGE rolls once: with
 * LURE_CHANCE it switches its target to the decoy. Enemy point defense shoots at it like any
 * missile, which is half the point. The decoy itself does no damage.
 */
public class SW_DecoyPlugin extends BaseEveryFrameCombatPlugin {

    public static final float LURE_RANGE = 1200f;
    public static final float LURE_CHANCE = 0.6f;
    public static final float BOOST_TIME = 1.2f;

    private final MissileAPI decoy;
    private final ShipAPI source;
    private final Set<MissileAPI> rolled = new HashSet<>();
    private SpriteAPI ghost;
    private float t = 0f;

    public SW_DecoyPlugin(MissileAPI decoy, ShipAPI source) {
        this.decoy = decoy;
        this.source = source;
        decoy.setMissileAI(new DecoyAI());
        if (source != null && source.getHullSpec() != null) {
            try {
                ghost = Global.getSettings().getSprite(source.getHullSpec().getSpriteName());
            } catch (RuntimeException ignored) {
                ghost = null;
            }
        }
    }

    private final class DecoyAI implements MissileAIPlugin, GuidedMissileAI {
        @Override
        public void advance(float amount) {
            if (t < BOOST_TIME || source == null || !source.isAlive()) {
                decoy.giveCommand(ShipCommand.ACCELERATE);
                return;
            }
            // Drift with the firing ship: steer the velocity toward the ship's velocity.
            Vector2f want = source.getVelocity();
            Vector2f v = decoy.getVelocity();
            float k = Math.min(1f, amount * 1.5f);
            v.x += (want.x - v.x) * k;
            v.y += (want.y - v.y) * k;
            float diff = MathUtils.getShortestRotation(decoy.getFacing(), source.getFacing());
            decoy.setAngularVelocity(diff * 2f);
        }

        @Override public CombatEntityAPI getTarget() { return null; }
        @Override public void setTarget(CombatEntityAPI target) {}
    }

    @Override
    public void advance(float amount, List events) {
        CombatEngineAPI engine = Global.getCombatEngine();
        if (engine == null || engine.isPaused()) return;
        if (!engine.isEntityInPlay(decoy) || decoy.getHitpoints() <= 0f || decoy.isFading()) {
            engine.removePlugin(this);
            return;
        }
        t += amount;

        for (MissileAPI m : engine.getMissiles()) {
            if (m == decoy || m.getOwner() == decoy.getOwner() || rolled.contains(m)) continue;
            if (!(m.getMissileAI() instanceof GuidedMissileAI)) continue;
            if (MathUtils.getDistance(m.getLocation(), decoy.getLocation()) > LURE_RANGE) continue;
            rolled.add(m);
            if (Math.random() < LURE_CHANCE) {
                ((GuidedMissileAI) m.getMissileAI()).setTarget(decoy);
            }
        }

        if (ghost != null) {
            float fade = Math.min(1f, t / 0.5f);
            float flicker = 0.75f + 0.25f * (float) Math.sin(t * 9f);
            MagicRender.singleframe(ghost, new Vector2f(decoy.getLocation()),
                    new Vector2f(ghost.getWidth(), ghost.getHeight()), decoy.getFacing() - 90f,
                    new Color(150, 200, 255, (int) (110 * fade * flicker)), true);
        }
    }
}
