package exora.industry;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.Event;

/** A circuit was committed after a qualifying run on an Exora grid. */
public final class CircuitProductionEvent extends Event {
    private final ServerLevel level;
    private final UUID operator;

    public CircuitProductionEvent(ServerLevel level, UUID operator) {
        this.level = level;
        this.operator = operator;
    }

    public ServerLevel level() { return level; }
    public UUID operator() { return operator; }
}
