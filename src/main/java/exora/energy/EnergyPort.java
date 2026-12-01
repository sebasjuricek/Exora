package exora.energy;

import net.minecraft.core.Direction;

/**
 * A block that advertises an electrical face for cable models and for connection checks. A port is
 * purely presentational: the actual transfer still goes through the NeoForge energy capability.
 */
public interface EnergyPort {
    boolean connectsEnergy(Direction side);
}
