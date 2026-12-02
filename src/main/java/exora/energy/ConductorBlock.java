package exora.energy;

/** A block that participates in the stateless local FE grid at a fixed per-block rate. */
public interface ConductorBlock {
    int transferRate();
}
