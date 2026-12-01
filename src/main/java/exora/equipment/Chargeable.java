package exora.equipment;

/**
 * An item that carries charge in its own data, so machines and docks can decide whether a slot
 * accepts it without reading item tags.
 */
public interface Chargeable {
    /** @return the original capacity listed for this piece. */
    int capacity();

    /** @return whether this piece loses capacity as it wears. */
    default boolean wears() {
        return true;
    }

    /** @return the FE one successful powered action costs. */
    default int actionCost() {
        return 20;
    }
}
