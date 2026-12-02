package exora.energy;

import java.util.Locale;

public enum GeneratorCondition {
    EMPTY, READY, BURNING, PAUSED, ASH_BLOCKED, RESERVE_FULL, OUTPUT, CIRCUIT_LIMIT, NO_DESTINATION;

    public String translationKey() { return "generator.exora." + name().toLowerCase(Locale.ROOT); }
}
