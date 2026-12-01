package exora.core.machine;

/**
 * The headline a machine reports about its current job. Every state names the reason a player can
 * act on; the player-facing text carries the same meaning as the status light and the gauge.
 */
public enum MachineStatus {
    /** No job is loaded and the machine has nothing to show. */
    IDLE,
    /** Stock is present and the machine is waiting to start. */
    READY,
    /** The machine is doing accepted work. */
    WORKING,
    /** The buffer cannot cover the next step. */
    NO_POWER,
    /** Finished or inbound stock has nowhere to go. */
    OUTPUT_BLOCKED,
    /** Local redstone holds new work. */
    PAUSED,
    /** The loaded stock has no recipe for this machine. */
    INVALID_INPUT,
    /** A multiservice machine is missing a tool or consumable. */
    MISSING_TOOL,
    /** The machine finished an action that needs collecting. */
    COMPLETE;

    public String translationKey() {
        return "machine.exora.status." + name().toLowerCase(java.util.Locale.ROOT);
    }

    public static MachineStatus byIndex(int index) {
        MachineStatus[] values = values();
        return index >= 0 && index < values.length ? values[index] : IDLE;
    }
}
