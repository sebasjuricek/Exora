package exora.energy;

/**
 * A block that accepts steam, such as a steam engine or a relief valve.
 */
public interface SteamSink {
    int steamRoom();

    /** Adds up to {@code amount} mB; the returned amount was actually accepted. */
    int fillSteam(int amount, boolean simulate);
}
