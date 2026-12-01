package exora.energy;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

/**
 * One connected run of cables. A run holds no charge: every tick it moves energy from the devices
 * that offer it to the devices that ask for it, bounded by the narrowest cable in the run.
 */
public final class CableSegment {
    /** One accessible face of the run. {@code access} is the face of the neighbour that touches us. */
    public record Endpoint(BlockPos pos, Direction access) {}

    private final Set<BlockPos> members;
    private final int capacity;
    private final boolean truncated;
    private List<Endpoint> endpoints = List.of();

    CableSegment(Set<BlockPos> members, int capacity, boolean truncated) {
        this.members = Set.copyOf(members);
        this.capacity = capacity;
        this.truncated = truncated;
    }

    public Set<BlockPos> members() {
        return members;
    }

    public int capacity() {
        return capacity;
    }

    public boolean isTruncated() {
        return truncated;
    }

    public List<Endpoint> endpoints() {
        return endpoints;
    }

    public boolean contains(BlockPos pos) {
        return members.contains(pos);
    }

    private void resolveEndpoints(ServerLevel level) {
        List<Endpoint> found = new ArrayList<>();
        for (BlockPos member : members) {
            for (Direction direction : Direction.values()) {
                BlockPos neighbour = member.relative(direction);
                if (members.contains(neighbour) || !level.isLoaded(neighbour)) continue;
                found.add(new Endpoint(neighbour, direction.getOpposite()));
            }
        }
        endpoints = found;
    }

    /** @return the energy actually delivered to a receiver during this pass. */
    public int transfer(ServerLevel level, long tick) {
        if (truncated) return 0;
        resolveEndpoints(level);
        if (endpoints.isEmpty()) return 0;
        return EnergyFlow.transfer(level, endpoints, endpoints, capacity, tick);
    }
}
