package exora.energy;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

/** A machine port for bounded, server-side work from a sustained mechanical drive. */
public interface RotaryReceiver {
    boolean acceptsRotary(Direction port);

    /** Attempts to deliver one work unit. The receiver owns its demand, cadence, and job state. */
    boolean receiveRotaryWork(Direction port);

    Component rotaryStatus();
}
