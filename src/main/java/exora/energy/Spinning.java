package exora.energy;

/**
 * A block entity that turns something visible while it does real work. The renderer derives the
 * angle from the level clock so the client needs no per-tick packet.
 */
public interface Spinning {
    /** @return the current rotor angle in degrees. */
    float spinAngle(float partialTick);

    boolean isSpinning();
}
