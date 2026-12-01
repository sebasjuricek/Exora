package exora.energy;

/**
 * A block that holds steam and lets a pipe take it. Steam is Exora's own buffered gas: it has fixed
 * units and capacity, and it is never placed in the world as a block.
 */
public interface SteamSource {
    int steamStored();

    /** Removes up to {@code amount} mB; the returned amount was actually removed. */
    int drainSteam(int amount, boolean simulate);
}
