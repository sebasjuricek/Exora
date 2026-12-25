package exora.energy;

import static exora.core.LoadedBlocks.loadedState;

import exora.core.Exora;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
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
    public static final int INDUSTRIAL_RATE = 256;

    private static boolean disconnect(BlockState state) {
        return state.is(UtilityBlocks.SWITCH.get()) || state.is(UtilityBlocks.BREAKER.get());
    }
    public static final int LIMIT = 256;
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Map<ServerLevel, LocalPowerGrid> LEVELS = new WeakHashMap<>();

    private Map<BlockPos, Integer> used = new HashMap<>();
    private Map<BlockPos, Integer> previous = new HashMap<>();
    private final List<BlockPos> sources = new ArrayList<>();
    private final List<BlockPos> fuses = new ArrayList<>();
    private long tick = Long.MIN_VALUE;
    private boolean routing;

    /** Each block declares its own shared bidirectional budget. Zero disconnects a face or device. */
    public interface Conductor {
        int lineRate(BlockState state);
        default boolean connectsPower(BlockState state, Direction face) { return true; }
    }

    public interface Source {
        void distribute(ServerLevel level);
        default boolean backup() { return false; }
    }

    private LocalPowerGrid() {}

    private static LocalPowerGrid grid(ServerLevel level) {
        var grid = LEVELS.computeIfAbsent(level, ignored -> new LocalPowerGrid());
        long now = level.getGameTime();
        if (grid.tick != now) {
            var recycle = grid.previous;
            grid.previous = grid.used;
            grid.used = recycle;
            grid.used.clear();
            if (grid.tick != now - 1) grid.previous.clear();
            grid.tick = now;
        }
        return grid;
    }

    public static void scheduleSource(ServerLevel level, BlockPos pos) {
        grid(level).sources.add(pos);
    }

    static void scheduleFuse(ServerLevel level, BlockPos pos) {
        grid(level).fuses.add(pos);
    }

    @SubscribeEvent
    public static void afterMachines(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        var grid = LEVELS.get(level);
        if (grid == null) return;
        grid.fuses.sort(BlockPos::compareTo);
        for (BlockPos pos : grid.fuses)
            if (loadedState(level, pos) != null && level.getBlockEntity(pos) instanceof FuseBoxEntity fuse)
                fuse.inspectDemand(level);
        grid.fuses.clear();
        if (grid.sources.isEmpty()) return;
        // Stable order, with a different first producer every tick.
        grid.sources.sort(BlockPos::compareTo);
        int count = grid.sources.size();
        int start = Math.floorMod(level.getGameTime(), count);
        List<Source> backup = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            BlockPos pos = grid.sources.get((start + i) % count);
            if (loadedState(level, pos) != null && level.getBlockEntity(pos) instanceof Source source) {
                if (source.backup()) backup.add(source);
                else source.distribute(level);
            }
        }
        for (Source source : backup) source.distribute(level);
        grid.sources.clear();
    }

    // A routed commit already simulates the chosen endpoint. Avoid a second full discovery
    // for each native push, without changing the simulation contract for foreign devices.
    private interface LinePort extends IEnergyStorage {}

    static int deliver(IEnergyStorage source, IEnergyStorage receiver, int limit) {
        if (receiver == null || !receiver.canReceive()) return 0;
        int budget = source.extractEnergy(limit, true);
        int delivered = 0;
        while (budget > 0) {
            int offered = receiver instanceof LinePort ? budget : receiver.receiveEnergy(budget, true);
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

    public static boolean physicalTerminal(ServerLevel level, BlockPos pos, Direction face) {
        BlockState state = loadedState(level, pos);
        if (state != null && (disconnect(state) || state.is(UtilityBlocks.FUSE_BOX.get())))
            return UtilityBlock.onAxis(state, face);
        if (state != null && state.is(ElectricalBlocks.STATUS_INDICATOR.get()))
            return face == state.getValue(StatusIndicatorBlock.FACING).getOpposite();
        return endpoint(level, pos, face) != null;
    }

    private static int conductorRate(BlockState state) {
        if (state == null) return 0;
        if (state.getBlock() instanceof Conductor line) return line.lineRate(state);
        if (disconnect(state) || state.is(UtilityBlocks.FUSE_BOX.get()))
            return state.getValue(UtilityBlock.OPEN) ? 0 : state.is(UtilityBlocks.BREAKER.get()) ? INDUSTRIAL_RATE : REINFORCED_RATE;
        return 0;
    }

    private static int conductorRate(ServerLevel level, BlockPos pos, BlockState state) {
        int rate = conductorRate(state);
        return rate > 0 && state.is(UtilityBlocks.FUSE_BOX.get()) && level.getBlockEntity(pos) instanceof FuseBoxEntity fuse
                ? fuse.limit() : rate;
    }

    private static boolean allowsFace(BlockState state, Direction face) {
        if (state.getBlock() instanceof Conductor line) return line.connectsPower(state, face);
        return !(disconnect(state) || state.is(UtilityBlocks.FUSE_BOX.get()))
                || UtilityBlock.onAxis(state, face);
    }

    public static IEnergyStorage port(ServerLevel level, BlockPos pos, Direction side) {
        BlockState original = loadedState(level, pos);
        if (original == null) return null;
        return new LinePort() {
            private boolean present() {
                var state = loadedState(level, pos);
                return state != null && state.is(original.getBlock());
            }
            @Override public int receiveEnergy(int amount, boolean simulate) {
                if (!present()) return 0;
                return grid(level).route(level, pos, side, amount, simulate, true, false);
            }

            @Override public int extractEnergy(int amount, boolean simulate) {
                if (!present()) return 0;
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
        if (amount <= 0) return 0;
        BlockPos neighbor = machine.relative(side);
        Direction face = side.getOpposite();
        BlockState state = loadedState(level, neighbor);
        if (state == null) return 0;
        if (conductorRate(state) > 0) {
            var grid = grid(level);
            int total = 0;
            // A route commits against one source. Continue while another source can cover the remaining demand.
            while (total < amount) {
                int drawn = grid.route(level, neighbor, face, amount - total, false, false, true);
                if (drawn == 0) break;
                total += drawn;
            }
            return total;
        }
        if (level.getBlockEntity(neighbor) instanceof Source) return 0;
        IEnergyStorage source = endpoint(level, neighbor, face);
        return source == null || !source.canExtract() ? 0 : source.extractEnergy(source.extractEnergy(amount, true), false);
    }

    /** Report the meter's local conductor rating even when no energy is flowing. */
    static int meterLineRate(ServerLevel level, BlockPos pos, Direction dial) {
        int rate = conductorRate(loadedState(level, pos));
        Direction face = dial.getClockWise();
        for (Direction side : List.of(face, face.getOpposite())) {
            BlockState neighbor = loadedState(level, pos.relative(side));
            int adjacentRate = conductorRate(level, pos.relative(side), neighbor);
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

    public static Component inspect(ServerLevel level, BlockPos pos, Direction side) {
        BlockState state = loadedState(level, pos);
        if (state == null) return null;
        if (disconnect(state))
            return Component.translatable(state.getValue(UtilityBlock.OPEN) ? "utility.exora.switch.open" : "utility.exora.switch.closed");
        if (level.getBlockEntity(pos) instanceof FuseBoxEntity fuse)
            return Component.translatable(fuse.tripped() ? "utility.exora.probe.tripped" : fuse.open()
                    ? "utility.exora.probe.no_fuse" : "utility.exora.probe.fuse", fuse.limit());
        if (level.getBlockEntity(pos) instanceof PowerMeterEntity meter)
            return Component.translatable("utility.exora.probe.meter", meter.measured(), meter.lastReading());
        int rate = conductorRate(level, pos, state);
        if (rate > 0) {
            if (exceedsLimit(level, pos)) return Component.translatable("meter.exora.limit_fault");
            return Component.translatable("utility.exora.probe.line", grid(level).previous.getOrDefault(pos, 0), rate);
        }
        IEnergyStorage port = endpoint(level, pos, side);
        if (port == null) return null;
        return Component.translatable("utility.exora.probe.device", port.getEnergyStored(), port.getMaxEnergyStored(),
                port.canReceive() ? port.receiveEnergy(Integer.MAX_VALUE, true) : 0,
                port.canExtract() ? port.extractEnergy(Integer.MAX_VALUE, true) : 0);
    }

    static int branchDemand(ServerLevel level, BlockPos fuse, Direction side, int stopAt) {
        var boundary = probeSide(level, fuse, side);
        int demand = 0;
        Set<BlockPos> seen = new HashSet<>();
        for (Boundary endpoint : boundary) {
            if (seen.contains(endpoint.device)) continue;
            IEnergyStorage device = endpoint(level, endpoint.device, endpoint.face);
            if (device == null || !device.canReceive()) continue;
            int request = device.receiveEnergy(stopAt - demand, true);
            if (request <= 0) continue;
            seen.add(endpoint.device);
            demand += request;
            if (demand >= stopAt) break;
        }
        return demand;
    }

    static boolean hasSupply(ServerLevel level, BlockPos probe, Direction side) {
        for (Boundary connection : probeSide(level, probe, side)) {
            IEnergyStorage device = endpoint(level, connection.device, connection.face);
            if (device != null && device.canExtract() && device.extractEnergy(1, true) > 0) return true;
        }
        return false;
    }

    private static List<Boundary> probeSide(ServerLevel level, BlockPos probe, Direction side) {
        BlockPos neighbor = probe.relative(side);
        BlockState state = loadedState(level, neighbor);
        if (state == null || state.isAir()) return List.of();
        Direction face = side.getOpposite();
        if (conductorRate(state) <= 0) return List.of(new Boundary(probe, neighbor, face));
        if (!allowsFace(state, face)) return List.of();
        Segment segment = discover(level, neighbor, Map.of(), probe);
        return segment == null ? List.of() : segment.boundaries;
    }

    private record Boundary(BlockPos cable, BlockPos device, Direction face) {}
    private record Node(BlockPos parent, int rate) {}
    private record Segment(Map<BlockPos, Node> nodes, List<Boundary> boundaries) {}

    private static Segment discover(ServerLevel level, BlockPos root, Map<BlockPos, Integer> throughput) {
        return discover(level, root, throughput, null);
    }

    private static Segment discover(ServerLevel level, BlockPos root, Map<BlockPos, Integer> throughput, BlockPos excluded) {
        Map<BlockPos, Node> nodes = new HashMap<>();
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        List<Boundary> boundaries = new ArrayList<>();
        pending.add(root);
        nodes.put(root, new Node(null, conductorRate(level, root, loadedState(level, root))));
        while (!pending.isEmpty()) {
            BlockPos pos = pending.removeFirst();
            BlockState state = loadedState(level, pos);
            for (Direction direction : DIRECTIONS) {
                if (!allowsFace(state, direction)) continue;
                BlockPos neighbor = pos.relative(direction);
                if (neighbor.equals(excluded) || nodes.containsKey(neighbor)) continue;
                BlockState neighborState = loadedState(level, neighbor);
                if (neighborState == null || neighborState.isAir()) continue;
                int rate = conductorRate(level, neighbor, neighborState);
                Direction face = direction.getOpposite();
                if (rate == 0) {
                    boundaries.add(new Boundary(pos, neighbor, face));
                    continue;
                }
                if (!allowsFace(neighborState, face)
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
        if (conductorRate(level, root, state) <= used.getOrDefault(root, 0) || !allowsFace(state, side)) return 0;
        // Check the full loaded topology even when a bottleneck would hide an oversized component.
        Segment segment = discover(level, root, Map.of());
        if (segment == null) return 0;
        if (!used.isEmpty() && segment.nodes.entrySet().stream().anyMatch(e -> used.getOrDefault(e.getKey(), 0) >= e.getValue().rate))
            segment = discover(level, root, used);
        if (segment == null || segment.boundaries.isEmpty()) return 0;

        routing = true;
        try {
            BlockPos caller = root.relative(side);
            List<Connection> connections = new ArrayList<>();
            for (Boundary boundary : segment.boundaries) {
                if (boundary.device.equals(caller) || loadedState(level, boundary.device) == null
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
            BlockPos parent = segment.nodes.get(p).parent;
            BlockPos towards = push ? downstream : parent == null ? caller : parent;
            BlockEntity instrument = level.getBlockEntity(p);
            if (instrument instanceof PowerMeterEntity meter) meter.record(accepted, towards);
            if (instrument instanceof FuseBoxEntity fuse) fuse.recordFlow(towards);
            downstream = p;
        }
    }

    private record Connection(Boundary boundary, IEnergyStorage device) {}
}
