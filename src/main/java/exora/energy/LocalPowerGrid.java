package exora.energy;

import exora.core.Exora;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Stateless conductors route between loaded endpoints. Only devices own stored FE.
 * Every conductor has its own per-block budget, so a mixed run is limited by its narrowest segment.
 */
@EventBusSubscriber(modid = Exora.MOD_ID)
public final class LocalPowerGrid {
    /** Baseline local-cable rate. Block-specific capacities are exposed through {@link ConductorBlock}. */
    public static final int RATE = 32;
    public static final int LIMIT = 256;
    private static final Map<ServerLevel, LocalPowerGrid> LEVELS = new WeakHashMap<>();

    private final Map<BlockPos, Integer> used = new HashMap<>();
    private final List<BlockPos> producers = new ArrayList<>();
    private long tick = Long.MIN_VALUE;
    private boolean routing;

    private LocalPowerGrid() {}

    private static LocalPowerGrid grid(ServerLevel level) {
        var grid = LEVELS.computeIfAbsent(level, ignored -> new LocalPowerGrid());
        if (grid.tick != level.getGameTime()) {
            grid.tick = level.getGameTime();
            grid.used.clear();
        }
        return grid;
    }

    static void scheduleProducer(ServerLevel level, BlockPos pos) {
        var grid = grid(level);
        if (!grid.producers.contains(pos)) grid.producers.add(pos);
    }

    @SubscribeEvent
    public static void afterMachines(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var grid = LEVELS.get(level);
        if (grid == null || grid.producers.isEmpty()) return;
        // Stable order, with a different first producer every tick.
        grid.producers.sort(BlockPos::compareTo);
        int count = grid.producers.size();
        int start = Math.floorMod(level.getGameTime(), count);
        for (int i = 0; i < count; i++) {
            BlockPos pos = grid.producers.get((start + i) % count);
            if (loadedState(level, pos) != null && level.getBlockEntity(pos) instanceof PowerProducer producer)
                producer.pushPower(level);
        }
        grid.producers.clear();
    }

    public static IEnergyStorage endpoint(ServerLevel level, BlockPos pos, Direction face) {
        BlockState state = loadedState(level, pos);
        return state == null || state.isAir() ? null : level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, face);
    }

    public static boolean isConductor(ServerLevel level, BlockPos pos) {
        BlockState state = loadedState(level, pos);
        return state != null && state.getBlock() instanceof ConductorBlock;
    }

    /** Retained for callers that specifically mean "a conductor block"; tiers share the same routing. */
    public static boolean isCable(ServerLevel level, BlockPos pos) { return isConductor(level, pos); }

    private static int capacity(ServerLevel level, BlockPos pos) {
        BlockState state = loadedState(level, pos);
        return state != null && state.getBlock() instanceof ConductorBlock conductor ? conductor.transferRate() : 0;
    }

    private static BlockState loadedState(ServerLevel level, BlockPos pos) {
        var chunk = level.getChunkSource().getChunkNow(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return chunk == null ? null : chunk.getBlockState(pos);
    }

    static IEnergyStorage port(ServerLevel level, BlockPos pos, Direction side) {
        if (!connects(loadedState(level, pos), side)) return null;
        return new IEnergyStorage() {
            @Override public int receiveEnergy(int amount, boolean simulate) {
                return grid(level).route(level, pos, side, amount, simulate, true, false);
            }

            @Override public int extractEnergy(int amount, boolean simulate) {
                return grid(level).route(level, pos, side, amount, simulate, false, false);
            }

            @Override public int getEnergyStored() { return 0; }
            @Override public int getMaxEnergyStored() { return 0; }
            @Override public boolean canExtract() { return true; }
            @Override public boolean canReceive() { return true; }
        };
    }

    private static boolean connects(BlockState state, Direction side) {
        return state != null && state.getBlock() instanceof ConductorBlock conductor && conductor.connects(state, side);
    }

    public static boolean exceedsLimit(ServerLevel level, BlockPos cable) {
        return isConductor(level, cable) && discover(level, cable, false, Map.of()) == null;
    }

    /** Native producers push after machine ticks. Machines pull only from third-party supplies. */
    public static int pullExternal(ServerLevel level, BlockPos machine, Direction side, int amount) {
        BlockPos neighbor = machine.relative(side);
        Direction face = side.getOpposite();
        if (isConductor(level, neighbor)) return grid(level).route(level, neighbor, face, amount, false, false, true);
        if (loadedState(level, neighbor) == null || level.getBlockEntity(neighbor) instanceof PowerProducer) return 0;
        IEnergyStorage source = endpoint(level, neighbor, face);
        return source == null || !source.canExtract() ? 0 : source.extractEnergy(source.extractEnergy(amount, true), false);
    }

    private record Boundary(BlockPos cable, BlockPos device, Direction face) {}
    private record Segment(Map<BlockPos, BlockPos> upstream, List<Boundary> boundaries) {}

    private static Segment discover(ServerLevel level, BlockPos root, boolean skipSaturated,
            Map<BlockPos, Integer> throughput) {
        Map<BlockPos, BlockPos> upstream = new HashMap<>();
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        List<Boundary> boundaries = new ArrayList<>();
        pending.add(root);
        upstream.put(root, null);
        while (!pending.isEmpty()) {
            BlockPos pos = pending.removeFirst();
            BlockState state = loadedState(level, pos);
            for (Direction direction : Direction.values()) {
                if (!connects(state, direction)) continue;
                BlockPos neighbor = pos.relative(direction);
                BlockState neighborState = loadedState(level, neighbor);
                if (neighborState == null || neighborState.isAir()) continue;
                if (!(neighborState.getBlock() instanceof ConductorBlock)) {
                    boundaries.add(new Boundary(pos, neighbor, direction.getOpposite()));
                    continue;
                }
                if (!connects(neighborState, direction.getOpposite())
                        || upstream.containsKey(neighbor) || (skipSaturated
                        && throughput.getOrDefault(neighbor, 0) >= capacity(level, neighbor))) continue;
                upstream.put(neighbor, pos);
                if (upstream.size() > LIMIT) return null;
                pending.addLast(neighbor);
            }
        }
        return new Segment(upstream, boundaries);
    }

    private int route(ServerLevel level, BlockPos root, Direction side, int amount, boolean simulate, boolean push,
            boolean externalOnly) {
        int rootCapacity = capacity(level, root);
        if (amount <= 0 || routing || used.getOrDefault(root, 0) >= rootCapacity
                || !connects(loadedState(level, root), side)) return 0;
        // Check the full topology even when a bottleneck would hide an oversized component.
        Segment segment = discover(level, root, false, used);
        if (segment == null) return 0;
        if (!used.isEmpty() && segment.upstream.keySet().stream()
                .anyMatch(pos -> used.getOrDefault(pos, 0) >= capacity(level, pos)))
            segment = discover(level, root, true, used);
        if (segment == null || segment.boundaries.isEmpty()) return 0;

        routing = true;
        try {
            BlockPos caller = root.relative(side);
            List<Connection> connections = new ArrayList<>();
            for (Boundary boundary : segment.boundaries) {
                if (boundary.device.equals(caller)
                        || (externalOnly && level.getBlockEntity(boundary.device) instanceof PowerProducer)) continue;
                IEnergyStorage device = endpoint(level, boundary.device, boundary.face);
                if (device != null && (push ? device.canReceive() : device.canExtract()))
                    connections.add(new Connection(boundary.cable, boundary.face.getOpposite(), device));
            }
            int count = connections.size();
            if (count == 0) return 0;
            int start = Math.floorMod(tick + root.asLong(), count);
            for (int i = 0; i < count; i++) {
                Connection connection = connections.get((start + i) % count);
                int available = amount;
                for (BlockPos p = connection.cable; p != null; p = segment.upstream.get(p)) {
                    available = Math.min(available, capacity(level, p) - used.getOrDefault(p, 0));
                }
                if (available <= 0) continue;
                IEnergyStorage device = connection.device;
                // One route per FE transaction keeps simulations and committed transfers equivalent,
                // including devices that expose the same underlying store on multiple faces.
                int offered = push ? device.receiveEnergy(available, true) : device.extractEnergy(available, true);
                if (offered <= 0) continue;
                if (simulate) return offered;
                int accepted = push ? device.receiveEnergy(offered, false) : device.extractEnergy(offered, false);
                if (accepted <= 0) continue;
                Direction fromBoundary = connection.side;
                for (BlockPos p = connection.cable; p != null; ) {
                    BlockPos parent = segment.upstream.get(p);
                    used.merge(p, accepted, Integer::sum);
                    if (level.getBlockEntity(p) instanceof PowerMeterEntity meter) {
                        Direction fromRoot = parent == null ? side : faceToward(p, parent);
                        meter.record(accepted, push ? fromRoot : fromBoundary);
                    }
                    if (parent != null) fromBoundary = faceToward(parent, p);
                    p = parent;
                }
                return accepted;
            }
            return 0;
        } finally {
            routing = false;
        }
    }

    private static Direction faceToward(BlockPos from, BlockPos to) {
        return Direction.getNearest(to.getX() - from.getX(), to.getY() - from.getY(), to.getZ() - from.getZ());
    }

    private record Connection(BlockPos cable, Direction side, IEnergyStorage device) {}
}
