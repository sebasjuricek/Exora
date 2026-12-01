package exora.energy;

/**
 * A block that takes part in the local water and steam plumbing. Pipe models use it to show which
 * faces actually carry a fitting.
 */
public interface PipeEndpoint {
    boolean connectsPipe(net.minecraft.core.Direction side);
}
