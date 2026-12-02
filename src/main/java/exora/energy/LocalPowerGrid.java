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

/** Stateless conductors route between loaded endpoints. Only devices own stored FE. */
@EventBusSubscriber(modid = Exora.MOD_ID)
public final class LocalPowerGrid {
    public static final int RATE = 32;
    public static final int REINFORCED_RATE = 128;
    public static final int LIMIT = 256;
    private static final Map<ServerLevel, LocalPowerGrid> LEVELS = new WeakHashMap<>();

    private final Map<BlockPos, Integer> used = new HashMap<>();
    private final List<BlockPos> sources = new ArrayList<>();
    private long tick = Long.MIN_VALUE;
    private boolean routing;

    interface Source {
        void distribute(ServerLevel level);
    }

    private LocalPowerGrid() {}

    private static LocalPowerGrid grid(ServerLevel level) {
        var grid = LEVELS.computeIfAbsent(level, ignored -> new LocalPowerGrid());
        if (grid.tick != level.getGameTime()) {
            grid.tick = level.getGameTime();
            grid.used.clear();
        }
        return grid;
    }

    static void scheduleSource(ServerLevel level, BlockPos pos) {
        grid(level).sources.add(pos);
    }

    @SubscribeEvent
    public static void afterMachines(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var grid = LEVELS.get(level);
        if (grid == null || grid.sources.isEmpty()) return;
        // Stable order, with a different first producer every tick.
        grid.sources.sort(BlockPos::compareTo);
        int count = grid.sources.size();
        int start = Math.floorMod(level.getGameTime(), count);
        for (int i = 0; i < count; i++) {
            BlockPos pos = grid.sources.get((start + i) % count);
            if (loadedState(level, pos) != null && level.getBlockEntity(pos) instanceof Source source)
                source.distribute(level);
        }
        grid.sources.clear();
    }

    static int deliver(IEnergyStorage source, IEnergyStorage receiver, int limit) {
        if (receiver == null || !receiver.canReceive()) return 0;
        int budget = source.extractEnergy(limit, true);
        int delivered = 0;
        while (budget > 0) {
            int offered = receiver.receiveEnergy(budget, true);
            if (offered <= 0) break;
            int accepted = receiver.receiveEnergy(offered, false);
            if (accepted <= 0) break;
            delivered += source.extractEnergy(accepted, false);
            budget -= accepted;
        }
        return delivered;
    }

    public static IEnergyStorage endpoint(ServerLevel level, BlockPos pos, Direction face) {
        BlockState state = loadedState(level, pos);
        return state == null || state.isAir() ? null : level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, face);
    }

    private static int conductorRate(BlockState state) {
        if (state == null) return 0;
        if (state.is(ElectricalBlocks.LOCAL_CABLE.get())) return RATE;
        if (state.is(ElectricalBlocks.REINFORCED_CABLE.get()) || state.is(ElectricalBlocks.POWER_METER.get()))
            return REINFORCED_RATE;
        return 0;
    }

    private static boolean allowsFace(BlockState state, Direction face) {
        return !state.is(ElectricalBlocks.POWER_METER.get()) || SupplyBlock.onMeterAxis(state, face);
    }

    private static BlockState loadedState(ServerLevel level, BlockPos pos) {
        var chunk = level.getChunkSource().getChunkNow(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return chunk == null ? null : chunk.getBlockState(pos);
    }

    static IEnergyStorage port(ServerLevel level, BlockPos pos, Direction side) {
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

    public static boolean exceedsLimit(ServerLevel level, BlockPos cable) {
        return conductorRate(loadedState(level, cable)) > 0 && discover(level, cable, Map.of()) == null;
    }

    /** Native producers push after machine ticks. Consumers pull only from third-party supplies. */
    public static int pullExternal(ServerLevel level, BlockPos machine, Direction side, int amount) {
        BlockPos neighbor = machine.relative(side);
        Direction face = side.getOpposite();
        BlockState state = loadedState(level, neighbor);
        if (state == null) return 0;
        if (conductorRate(state) > 0) return grid(level).route(level, neighbor, face, amount, false, false, true);
        if (level.getBlockEntity(neighbor) instanceof Source) return 0;
        IEnergyStorage source = endpoint(level, neighbor, face);
        return source == null || !source.canExtract() ? 0 : source.extractEnergy(source.extractEnergy(amount, true), false);
    }

    /** Report the meter's local conductor rating even when no energy is flowing. */
    static int meterLineRate(ServerLevel level, BlockPos pos, Direction dial) {
        int rate = REINFORCED_RATE;
        Direction face = dial.getClockWise();
        for (Direction side : List.of(face, face.getOpposite())) {
            BlockState neighbor = loadedState(level, pos.relative(side));
            int adjacentRate = conductorRate(neighbor);
            if (adjacentRate > 0 && allowsFace(neighbor, side.getOpposite())) rate = Math.min(rate, adjacentRate);
        }
        return rate;
    }

    static boolean hasReceiver(ServerLevel level, BlockPos pos, Direction face) {
        var port = endpoint(level, pos, face);
        if (port == null || !port.canReceive()) return false;
        if (conductorRate(loadedState(level, pos)) == 0) return true;
        var segment = discover(level, pos, Map.of());
        BlockPos source = pos.relative(face);
        return segment != null && segment.boundaries.stream().anyMatch(boundary -> {
            if (boundary.device.equals(source)) return false;
            var device = endpoint(level, boundary.device, boundary.face);
            return device != null && device.canReceive();
        });
    }

    private record Boundary(BlockPos cable, BlockPos device, Direction face) {}
    private record Node(BlockPos parent, int rate) {}
    private record Segment(Map<BlockPos, Node> nodes, List<Boundary> boundaries) {}

    private static Segment discover(ServerLevel level, BlockPos root, Map<BlockPos, Integer> throughput) {
        Map<BlockPos, Node> nodes = new HashMap<>();
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        List<Boundary> boundaries = new ArrayList<>();
        pending.add(root);
        nodes.put(root, new Node(null, conductorRate(loadedState(level, root))));
        while (!pending.isEmpty()) {
            BlockPos pos = pending.removeFirst();
            BlockState state = loadedState(level, pos);
            for (Direction direction : Direction.values()) {
                if (!allowsFace(state, direction)) continue;
                BlockPos neighbor = pos.relative(direction);
                BlockState neighborState = loadedState(level, neighbor);
                if (neighborState == null || neighborState.isAir()) continue;
                int rate = conductorRate(neighborState);
                Direction face = direction.getOpposite();
                if (rate == 0) {
                    boundaries.add(new Boundary(pos, neighbor, face));
                    continue;
                }
                if (nodes.containsKey(neighbor) || !allowsFace(neighborState, face)
                        || throughput.getOrDefault(neighbor, 0) >= rate) continue;
                nodes.put(neighbor, new Node(pos, rate));
                if (nodes.size() > LIMIT) return null;
                pending.addLast(neighbor);
            }
        }
        return new Segment(nodes, boundaries);
    }

    private int route(ServerLevel level, BlockPos root, Direction side, int amount, boolean simulate, boolean push,
            boolean externalOnly) {
        if (amount <= 0 || routing) return 0;
        BlockState state = loadedState(level, root);
        if (conductorRate(state) <= used.getOrDefault(root, 0) || !allowsFace(state, side)) return 0;
        // Check the full loaded topology even when a bottleneck would hide an oversized component.
        Segment segment = discover(level, root, Map.of());
        if (segment == null) return 0;
        if (segment.nodes.entrySet().stream().anyMatch(e -> used.getOrDefault(e.getKey(), 0) >= e.getValue().rate))
            segment = discover(level, root, used);
        if (segment == null || segment.boundaries.isEmpty()) return 0;

        routing = true;
        try {
            BlockPos caller = root.relative(side);
            List<Connection> connections = new ArrayList<>();
            for (Boundary boundary : segment.boundaries) {
                if (boundary.device.equals(caller)
                        || (externalOnly && level.getBlockEntity(boundary.device) instanceof Source)) continue;
                IEnergyStorage device = endpoint(level, boundary.device, boundary.face);
                if (device != null && (push ? device.canReceive() : device.canExtract()))
                    connections.add(new Connection(boundary, device));
            }
            int count = connections.size();
            if (count == 0) return 0;
            int start = Math.floorMod(tick + root.asLong(), count);
            for (int i = 0; i < count; i++) {
                Connection connection = connections.get((start + i) % count);
                int available = amount;
                for (BlockPos p = connection.boundary.cable; p != null; p = segment.nodes.get(p).parent) {
                    available = Math.min(available, segment.nodes.get(p).rate - used.getOrDefault(p, 0));
                }
                if (available <= 0) continue;
                IEnergyStorage device = connection.device;
                // One route per transaction keeps simulation and commit equivalent.
                int offered = push ? device.receiveEnergy(available, true) : device.extractEnergy(available, true);
                if (offered <= 0) continue;
                if (simulate) return offered;
                int accepted = push ? device.receiveEnergy(offered, false) : device.extractEnergy(offered, false);
                if (accepted <= 0) continue;
                commitRoute(level, segment, connection.boundary, caller, accepted, push);
                return accepted;
            }
            return 0;
        } finally {
            routing = false;
        }
    }

    private void commitRoute(ServerLevel level, Segment segment, Boundary boundary, BlockPos caller,
            int accepted, boolean push) {
        BlockPos downstream = boundary.device;
        for (BlockPos p = boundary.cable; p != null; p = segment.nodes.get(p).parent) {
            used.merge(p, accepted, Integer::sum);
            if (level.getBlockEntity(p) instanceof PowerMeterEntity meter) {
                BlockPos parent = segment.nodes.get(p).parent;
                meter.record(accepted, push ? downstream : parent == null ? caller : parent);
            }
            downstream = p;
        }
    }

    private record Connection(Boundary boundary, IEnergyStorage device) {}
}
