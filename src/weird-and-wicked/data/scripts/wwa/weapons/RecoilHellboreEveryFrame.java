package data.scripts.wwa.weapons;

/**
 * Neoferric Recoil Hellbore: a vanilla Hellbore Cannon with the Octocoil's recoil, but the
 * whole kick of an eight-shell Octocoil burst goes into its single shot. Same push, same
 * spin rules and the same halved turn rate while it fires; see OctocoilEveryFrame.
 */
public class RecoilHellboreEveryFrame extends OctocoilEveryFrame {

    /** Shells in one Octocoil burst. */
    public static final int OCTOCOIL_BURST = 8;

    public RecoilHellboreEveryFrame() {
        super(IMPULSE_PER_SHOT * OCTOCOIL_BURST, MAX_SPIN_PER_SHOT * OCTOCOIL_BURST, "sw_recoilhellbore_");
    }
}
