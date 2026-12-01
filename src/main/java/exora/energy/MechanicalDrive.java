package exora.energy;

/**
 * A machine that can push mechanical work into a dynamo, such as the Steam Engine.
 */
public interface MechanicalDrive {
    boolean isDriving();

    /** @return how much of the work offered to this tick the drive could use. */
    int offerWork(int available);
}
