package exora.energy;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * The loaded conductor index for one dimension. The index is rebuilt from block positions after a
 * placement, a break or a chunk load and merged again on split, so no run ever borrows a stored
 * balance from another run.
 */
public final class CableNetworks {
    /** Upper bound on a single run in the first release. */
    public static final int MAX_CONDUCTORS = 256;

    private static final Map<ResourceKey<Level>, CableNetworks> INSTANCES = new HashMap<>();

    private final ServerLevel level;
    private final Set<BlockPos> conductors = new HashSet<>();
    private final Set<BlockPos> bridges = new HashSet<>();
    private final List<CableSegment> segments = new ArrayList<>();
    private final Map<BlockPos, CableSegment> membership = new HashMap<>();
    private boolean dirty = true;

    private CableNetworks(ServerLevel level) {
        this.level = level;
    }

    public static CableNetworks of(ServerLevel level) {
        return INSTANCES.computeIfAbsent(level.dimension(), key -> new CableNetworks(level));
    }

    public static void forget(ServerLevel level) {
        INSTANCES.remove(level.dimension());
    }

    public void trackCable(BlockPos pos) {
        if (conductors.add(pos.immutable())) dirty = true;
    }

    public void untrackCable(BlockPos pos) {
        if (conductors.remove(pos)) dirty = true;
    }

    public void markDirty(BlockPos pos) {
        dirty = true;
    }

    public void trackBridge(BlockPos pos) {
        if (bridges.add(pos.immutable())) dirty = true;
    }

    public void untrackBridge(BlockPos pos) {
        if (bridges.remove(pos)) dirty = true;
    }

    public CableSegment segmentAt(BlockPos pos) {
        if (dirty) rebuild();
        return membership.get(pos);
    }

    public boolean hasContent() {
        return !conductors.isEmpty() || !bridges.isEmpty();
    }

    public void tick() {
        if (!hasContent()) return;
        if (dirty) rebuild();
        long now = level.getGameTime();
        for (CableSegment segment : segments) segment.transfer(level, now);
        for (BlockPos pos : bridges) {
            if (level.getBlockEntity(pos) instanceof BridgeEntity bridge) bridge.bridgeTick(level, this, now);
        }
    }

    private void rebuild() {
        segments.clear();
        membership.clear();
        Set<BlockPos> visited = new HashSet<>();
        for (BlockPos start : conductors) {
            if (visited.contains(start) || !level.isLoaded(start)) continue;
            CableSegment segment = flood(start, visited);
            segments.add(segment);
            for (BlockPos member : segment.members()) membership.put(member, segment);
        }
        dirty = false;
    }

    private CableSegment flood(BlockPos start, Set<BlockPos> visited) {
        Set<BlockPos> members = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start.immutable());
        visited.add(start);
        int capacity = Integer.MAX_VALUE;
        boolean truncated = false;
        while (!queue.isEmpty()) {
            if (members.size() >= MAX_CONDUCTORS) {
                truncated = true;
                break;
            }
            BlockPos pos = queue.poll();
            members.add(pos);
            if (level.getBlockState(pos).getBlock() instanceof CableBlock cable) {
                capacity = Math.min(capacity, cable.tier().transfer());
            }
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (!conductors.contains(next) || visited.contains(next) || !level.isLoaded(next)) continue;
                visited.add(next);
                queue.add(next);
            }
        }
        return new CableSegment(members, capacity == Integer.MAX_VALUE ? CableTier.LOCAL.transfer() : capacity,
                truncated);
    }
}
