package exora.energy;

/**
 * Cable ratings. A connected run moves at most the rating of its narrowest cable per tick, which is
 * what the Power Meter and the machine readouts report.
 */
public enum CableTier {
    LOCAL("local_cable", 32),
    REINFORCED("reinforced_cable", 128);

    private final String id;
    private final int transfer;

    CableTier(String id, int transfer) {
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
