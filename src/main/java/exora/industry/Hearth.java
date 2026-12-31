package exora.industry;

/** Quantized, public face of the installed wall. No slots, recipes or components on the chunk wire. */
public final class Hearth {
    private Hearth() {}

    public static final int STEP = 31, FORMED = 32, UPPER = 64, STEEL = 128, SLAG = 256, HOLD = 512, BOUND = 1024;

    static int step(int spent, int cost) {
        return spent == 0 ? 0 : Math.min(5, 1 + (int) (20L * spent / cost));
    }

    public static float lift(int face) {
        int step = face & STEP;
        return step == 0 ? 0 : step <= 4 ? 1 + step : 6.25F;
    }
}
