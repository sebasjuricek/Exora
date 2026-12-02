package exora.industry;

import java.util.Locale;

public enum ProcessingCondition {
    EMPTY, READY, WORKING, LIMITED, NO_POWER, BLOCKED, PAUSED, OUTPUT, INVALID, CIRCUIT_LIMIT;

    public String translationKey() { return "processing.exora." + name().toLowerCase(Locale.ROOT); }
}
