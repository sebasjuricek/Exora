package exora.energy;

import net.minecraft.server.level.ServerLevel;

/** A device that pushes its own reserve into adjacent conductors after machine ticks. */
public interface PowerProducer {
    void pushPower(ServerLevel level);
}
