package exora.energy;

/**
 * The three devices that sit between two cable runs. A switch and a fuse decide whether energy
 * crosses an axis; a meter reports what crossed it.
 */
public enum BridgeKind {
    METER("power_meter", 128),
    SWITCH("disconnect_switch", 128),
    FUSE("fuse_box", 32);

    private final String id;
    private final int transfer;

    BridgeKind(String id, int transfer) {
        this.id = id;
        this.transfer = transfer;
    }

    public String id() {
        return id;
    }

    public int transfer() {
        return transfer;
    }
}
