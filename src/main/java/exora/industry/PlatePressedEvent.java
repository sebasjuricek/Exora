package exora.industry;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.Event;

/** Published once a researched blank-to-plate job has deposited its full output. */
public final class PlatePressedEvent extends Event {
    private final ServerLevel level;
    private final UUID operator;

    public PlatePressedEvent(ServerLevel level, UUID operator) {
        this.level = level;
        this.operator = operator;
    }

    public ServerLevel level() { return level; }
    public UUID operator() { return operator; }
}
