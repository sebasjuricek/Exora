package exora.energy;

import static exora.core.LoadedBlocks.loadedState;

import exora.core.Exora;
import exora.energy.FluidPipeBlock.Connection;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

@EventBusSubscriber(modid = Exora.MOD_ID)
public final class FluidRoutes {
    public static final int BATCH_TICKS = 4;
    // Default for existing water and steam runs. Each node owns its actual limit.
    static final int RATE = 100;
    static final int LIMIT = 128;
    private static final int MAX_CACHED_ROOTS = 256;
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Map<ServerLevel, FluidRoutes> LEVELS = new WeakHashMap<>();

    private record Boundary(BlockPos device, Direction face, BlockPos pipe) {}
    private record Node(BlockPos parent, int rate) {}
    private record Segment(Map<BlockPos, Node> nodes, List<Boundary> loads, List<Boundary> valves, BlockPos edge,
            BlockPos overflow, Map<ChunkPos, Boolean> availability) {
        // FULL access may disappear before ChunkEvent.Unload, or return without a new event.
        // Check one bit per touched chunk, including the frontier, before reusing a discovery.
        boolean current(ServerLevel level) {
            for (var entry : availability.entrySet()) {
                var pos = entry.getKey();
                if ((level.getChunkSource().getChunkNow(pos.x, pos.z) != null) != entry.getValue()) return false;
            }
            return true;
        }
    }

    public record Inspection(int nodes, BlockPos boundary, boolean edge, boolean oversized) {}

    /** Inspect only the known span. An unavailable continuation is not evidence of a remote tank. */
    public static Inspection inspect(ServerLevel level, BlockPos source, Direction side, Fluid grade) {
        var root = source.relative(side);
        var state = loadedState(level, root);
        if (state == null) return new Inspection(0, root, true, false);
        if (!(state.getBlock() instanceof FluidPipeBlock pipe) || pipe.medium() != grade)
            return new Inspection(0, terminalAt(level, root, side.getOpposite(), grade) ? root : null, false, false);
        var segment = of(level).segment(level, root, pipe);
        if (segment.overflow != null) return new Inspection(LIMIT + 1, segment.overflow, false, true);
        var target = segment.loads.stream().filter(t -> !t.device.equals(source)).findFirst();
        return new Inspection(segment.nodes.size(), target.map(Boundary::device).orElse(segment.edge),
                target.isEmpty() && segment.edge != null, false);
    }

    private static boolean terminalAt(ServerLevel l, BlockPos p, Direction side, Fluid fluid) {
        var state = loadedState(l, p);
        if (state == null || state.isAir() || state.getBlock() instanceof FluidPipeBlock) return false;
        return state.getBlock() instanceof FluidPipeBlock.Terminal t
                ? t.connection(state, side, fluid) == Connection.INPUT
                : endpoint(l, p, side) != null;
    }

    private Segment segment(ServerLevel level, BlockPos root, FluidPipeBlock pipe) {
        var cached = routes.get(root);
        if (cached != null && cached.current(level)) return cached;
        if (cached == null && routes.size() >= MAX_CACHED_ROOTS) routes.clear();
        long version = revision;
        var found = discover(level, root, pipe);
        if (version == revision) routes.put(root.immutable(), found);
        return found;
    }

    private final Map<BlockPos, Segment> routes = new HashMap<>();
    private final Map<BlockPos, Integer> used = new HashMap<>();
    private long tick = Long.MIN_VALUE;
    private boolean routing;
    private long revision;

    private static FluidRoutes of(ServerLevel level) {
        FluidRoutes grid = LEVELS.computeIfAbsent(level, ignored -> new FluidRoutes());
        if (grid.tick != level.getGameTime()) {
            grid.used.clear();
            grid.tick = level.getGameTime();
        }
        return grid;
    }

    public static void invalidate(ServerLevel level) {
        var grid = LEVELS.get(level);
        if (grid != null) {
            grid.revision++;
            grid.routes.clear();
        }
    }

    @SubscribeEvent public static void chunkLoaded(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel server) invalidate(server);
    }

    @SubscribeEvent public static void chunkUnloaded(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel server) invalidate(server);
    }

    public static boolean onBatch(ServerLevel server, BlockPos pos) {
        return Math.floorMod(server.getGameTime() + pos.hashCode(), BATCH_TICKS) == 0;
    }

    static IFluidHandler endpoint(ServerLevel level, BlockPos pos, Direction side) {
        var state = loadedState(level, pos);
        return state == null || state.isAir() ? null : level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
    }

    static boolean terminal(ServerLevel level, BlockPos pos, Direction side, FluidPipeBlock pipe) {
        var state = loadedState(level, pos);
        if (state == null || state.isAir()) return false;
        if (state.getBlock() instanceof FluidPipeBlock other) return other.medium() == pipe.medium();
        if (state.getBlock() instanceof FluidPipeBlock.Terminal machine)
            return machine.connection(state, side, pipe.medium()) != Connection.NONE;
        return endpoint(level, pos, side) != null;
    }

    static int accept(ServerLevel level, BlockPos source, Direction output, Fluid fluid, int quantity, IFluidHandler.FluidAction action) {
        IFluidHandler target = endpoint(level, source.relative(output), output.getOpposite());
        return target == null ? 0 : Math.clamp(target.fill(new FluidStack(fluid, quantity), action), 0, quantity);
    }

    public static IFluidHandler pipePort(ServerLevel level, BlockPos pos, Direction side, FluidPipeBlock pipe) {
        if (side == null) return null;
        return new InputPort(pipe.medium(), pipe.rate()) {
            @Override public int fill(FluidStack fluid, FluidAction action) {
                var state = loadedState(level, pos);
                if (fluid.isEmpty() || !isFluidValid(0, fluid) || state == null
                        || !state.is(pipe)) return 0;
                return of(level).route(level, pos, side, pipe, fluid, action);
            }
        };
    }

    static int acceptOverflow(ServerLevel level, BlockPos pos, int quantity, int rate, IFluidHandler.FluidAction action) {
        var grid = of(level);
        int amount = Math.clamp(quantity, 0, Math.max(0, rate - grid.used.getOrDefault(pos, 0)));
        if (action.execute() && amount > 0) grid.used.merge(pos, amount, Integer::sum);
        return amount;
    }

    private int route(ServerLevel level, BlockPos root, Direction origin, FluidPipeBlock pipe,
            FluidStack fluid, IFluidHandler.FluidAction action) {
        if (routing || used.getOrDefault(root, 0) >= pipe.rate()) return 0;
        routing = true;
        try {
            long version = revision;
            Segment segment = segment(level, root, pipe);
            if (segment.overflow != null || version != revision) return 0;
            BlockPos source = root.relative(origin);
            int remaining = Math.min(fluid.getAmount(), pipe.rate() - used.getOrDefault(root, 0));
            // Simulation tracks hypothetical shared pipe usage without reserving live capacity.
            var budget = action.execute() ? used : new HashMap<BlockPos, Integer>();
            int accepted = fill(level, source, segment, segment.loads, fluid, remaining, action, budget, version);
            return accepted + fill(level, source, segment, segment.valves, fluid, remaining - accepted, action, budget, version);
        } finally {
            routing = false;
        }
    }

    private int fill(ServerLevel level, BlockPos source, Segment segment, List<Boundary> targets, FluidStack fluid, int limit,
            IFluidHandler.FluidAction action, Map<BlockPos, Integer> budget, long version) {
        if (limit <= 0 || targets.isEmpty()) return 0;
        // A source that touches the same segment can be discovered as a boundary.
        // Exclude it before rotating so it does not give the next sink an extra turn.
        int count = targets.size();
        if (count == 1 && targets.getFirst().device.equals(source)) return 0;
        var destinations = count == 1 ? targets : targets.stream().filter(target -> !target.device.equals(source)).toList();
        count = destinations.size();
        if (count == 0) return 0;
        int first = Math.floorMod(level.getGameTime() / BATCH_TICKS, count);
        int total = 0;
        for (int index = 0; index < count && total < limit; index++) {
            // A capability may rebuild or sever the line while taking a partial offer.
            // Retain the committed prefix, never visit the remaining sinks through the old path.
            if (revision != version) break;
            var target = destinations.get((first + index) % count);
            int offer = limit - total;
            for (BlockPos path = target.pipe; path != null; path = segment.nodes.get(path).parent) {
                int usedHere = used.getOrDefault(path, 0) + (action.simulate() ? budget.getOrDefault(path, 0) : 0);
                offer = Math.min(offer, segment.nodes.get(path).rate - usedHere);
            }
            if (offer <= 0) continue;
            var handler = endpoint(level, target.device, target.face);
            if (revision != version) break;
            if (handler == null) continue;
            int amount = Math.clamp(handler.fill(fluid.copyWithAmount(offer), action), 0, offer);
            if (amount <= 0) continue;
            total += amount;
            for (BlockPos path = target.pipe; path != null; path = segment.nodes.get(path).parent)
                budget.merge(path, amount, Integer::sum);
        }
        return total;
    }

    private static Segment discover(ServerLevel level, BlockPos root, FluidPipeBlock pipe) {
        var pending = new ArrayDeque<BlockPos>();
        var nodes = new HashMap<BlockPos, Node>();
        var loads = new ArrayList<Boundary>();
        var valves = new ArrayList<Boundary>();
        var availability = new HashMap<ChunkPos, Boolean>();
        availability.put(new ChunkPos(root), true);
        BlockPos edge = null;
        pending.add(root);
        nodes.put(root, new Node(null, pipe.rate()));
        while (!pending.isEmpty()) {
            BlockPos pos = pending.removeFirst();
            for (Direction side : DIRECTIONS) {
                BlockPos neighbor = pos.relative(side);
                if (nodes.containsKey(neighbor)) continue;
                var state = loadedState(level, neighbor);
                availability.putIfAbsent(new ChunkPos(neighbor), state != null);
                if (state == null) {
                    if (edge == null
                            && (nodes.get(pos).parent == null
                                    || pos.relative(side.getOpposite()).equals(nodes.get(pos).parent)
                                    || loadedState(level, pos)
                                            .getValue(
                                                    net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(
                                                            side))))
                        edge = neighbor;
                    continue;
                }
                if (state.isAir()) continue;
                if (state.getBlock() instanceof FluidPipeBlock next) {
                    if (next.medium() != pipe.medium()) continue;
                    if (nodes.size() == LIMIT)
                        return new Segment(Map.of(), List.of(), List.of(), null, neighbor, availability);
                    nodes.put(neighbor, new Node(pos, next.rate()));
                    pending.add(neighbor);
                } else {
                    Direction face = side.getOpposite();
                    var connection = state.getBlock() instanceof FluidPipeBlock.Terminal terminal
                            ? terminal.connection(state, face, pipe.medium())
                            : endpoint(level, neighbor, face) == null ? Connection.NONE
                                                                      : Connection.INPUT;
                    if (connection == Connection.INPUT || connection == Connection.OVERFLOW) {
                        var list = connection == Connection.OVERFLOW ? valves : loads;
                        list.add(new Boundary(neighbor, face, pos));
                    }
                }
            }
        }
        return new Segment(nodes, loads, valves, edge, null, availability);
    }

    abstract static class InputPort implements IFluidHandler {
        private final Fluid expected;
        private final int rate;
        InputPort(Fluid expected, int rate) { this.expected = expected; this.rate = rate; }
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int tank) { return FluidStack.EMPTY; }
        @Override public int getTankCapacity(int tank) { return rate; }
        @Override public boolean isFluidValid(int tank, FluidStack stack) {
            return stack.getFluid() == expected && stack.getComponentsPatch().isEmpty();
        }
        @Override public FluidStack drain(int amount, FluidAction action) { return FluidStack.EMPTY; }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
    }
}
