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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

@EventBusSubscriber(modid = Exora.MOD_ID)
public final class FluidRoutes {
    static final int BATCH_TICKS = 4;
    static final int RATE = 100;
    static final int LIMIT = 128;
    private static final int MAX_CACHED_ROOTS = 256;
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Map<ServerLevel, FluidRoutes> LEVELS = new WeakHashMap<>();

    private record Boundary(BlockPos device, Direction face, BlockPos pipe) {}
    private record Segment(Map<BlockPos, BlockPos> parent, List<Boundary> loads, List<Boundary> valves) {}

    private final Map<BlockPos, Segment> routes = new HashMap<>();
    private final Map<BlockPos, Integer> used = new HashMap<>();
    private long tick = Long.MIN_VALUE;
    private boolean routing;

    private static FluidRoutes of(ServerLevel level) {
        FluidRoutes grid = LEVELS.computeIfAbsent(level, ignored -> new FluidRoutes());
        if (grid.tick != level.getGameTime()) {
            grid.used.clear();
            grid.tick = level.getGameTime();
        }
        return grid;
    }

    static void invalidate(ServerLevel level) {
        var grid = LEVELS.get(level);
        if (grid != null) grid.routes.clear();
    }

    @SubscribeEvent public static void chunkLoaded(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel server) invalidate(server);
    }

    @SubscribeEvent public static void chunkUnloaded(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel server) invalidate(server);
    }

    static BlockState loaded(ServerLevel level, BlockPos pos) {
        var chunk = level.getChunkSource().getChunkNow(
                SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return chunk == null ? null : chunk.getBlockState(pos);
    }

    static boolean onBatch(ServerLevel server, BlockPos pos) {
        return Math.floorMod(server.getGameTime() + pos.hashCode(), BATCH_TICKS) == 0;
    }

    static IFluidHandler endpoint(ServerLevel level, BlockPos pos, Direction side) {
        var state = loaded(level, pos);
        return state == null || state.isAir() ? null : level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
    }

    static boolean terminal(ServerLevel level, BlockPos pos, Direction side, FluidPipeBlock pipe) {
        var state = loaded(level, pos);
        if (state == null || state.isAir()) return false;
        if (state.getBlock() instanceof FluidPipeBlock other) return other == pipe;
        if (state.getBlock() instanceof SteamMachineBlock machine) return machine.connects(state, side, pipe.steam());
        return endpoint(level, pos, side) != null;
    }

    static int accept(ServerLevel level, BlockPos source, Direction output, Fluid fluid, int quantity, IFluidHandler.FluidAction action) {
        IFluidHandler target = endpoint(level, source.relative(output), output.getOpposite());
        return target == null ? 0 : Math.clamp(target.fill(new FluidStack(fluid, quantity), action), 0, quantity);
    }

    static IFluidHandler pipePort(ServerLevel level, BlockPos pos, Direction side, boolean steam) {
        return new InputPort(steam ? SteamWorks.STEAM.get() : Fluids.WATER) {
            @Override public int fill(FluidStack fluid, FluidAction action) {
                var state = loaded(level, pos);
                if (fluid.isEmpty() || !isFluidValid(0, fluid) || state == null
                        || !(state.getBlock() instanceof FluidPipeBlock pipe) || pipe.steam() != steam) return 0;
                return of(level).route(level, pos, side, pipe, fluid, action);
            }
        };
    }

    static IFluidHandler valvePort(ServerLevel level, BlockPos pos) {
        return new InputPort(SteamWorks.STEAM.get()) {
            @Override public int fill(FluidStack fluid, FluidAction action) {
                var state = loaded(level, pos);
                if (fluid.isEmpty() || !isFluidValid(0, fluid) || state == null || !state.is(SteamWorks.RELIEF_VALVE.get())
                        || !state.getValue(SteamMachineBlock.OPEN) || level.hasNeighborSignal(pos)) return 0;
                var grid = of(level);
                int amount = Math.min(fluid.getAmount(), RATE - grid.used.getOrDefault(pos, 0));
                if (action.execute() && amount > 0) {
                    grid.used.merge(pos, amount, Integer::sum);
                    if (!state.getValue(SteamMachineBlock.LIT)) {
                        level.setBlock(pos, state.setValue(SteamMachineBlock.LIT, true), Block.UPDATE_CLIENTS);
                        level.scheduleTick(pos, state.getBlock(), 7);
                    }
                }
                return amount;
            }
        };
    }

    private int route(ServerLevel level, BlockPos root, Direction origin, FluidPipeBlock pipe,
            FluidStack fluid, IFluidHandler.FluidAction action) {
        if (routing || used.getOrDefault(root, 0) >= RATE) return 0;
        if (!routes.containsKey(root) && routes.size() >= MAX_CACHED_ROOTS) routes.clear();
        if (!routes.containsKey(root)) routes.put(root, discover(level, root, pipe));
        Segment segment = routes.get(root);
        if (segment == null) return 0;
        routing = true;
        try {
            BlockPos source = root.relative(origin);
            int remaining = Math.min(fluid.getAmount(), RATE - used.getOrDefault(root, 0));
            // Simulation tracks hypothetical shared pipe usage without reserving live capacity.
            var budget = action.execute() ? used : new HashMap<BlockPos, Integer>();
            int accepted = fill(level, source, segment, segment.loads, fluid, remaining, action, budget);
            return accepted + fill(level, source, segment, segment.valves, fluid, remaining - accepted, action, budget);
        } finally {
            routing = false;
        }
    }

    private int fill(ServerLevel level, BlockPos source, Segment segment, List<Boundary> targets, FluidStack fluid, int limit,
            IFluidHandler.FluidAction action, Map<BlockPos, Integer> budget) {
        if (limit <= 0 || targets.isEmpty()) return 0;
        // A source that touches the same segment can be discovered as a boundary.
        // Exclude it before rotating so it does not give the next sink an extra turn.
        var destinations = targets.stream().filter(target -> !target.device.equals(source)).toList();
        int count = destinations.size();
        if (count == 0) return 0;
        int first = Math.floorMod(level.getGameTime() / BATCH_TICKS, count);
        int total = 0;
        for (int index = 0; index < count && total < limit; index++) {
            var target = destinations.get((first + index) % count);
            int offer = limit - total;
            for (BlockPos path = target.pipe; path != null; path = segment.parent.get(path)) {
                int usedHere = used.getOrDefault(path, 0) + (action.simulate() ? budget.getOrDefault(path, 0) : 0);
                offer = Math.min(offer, RATE - usedHere);
            }
            if (offer <= 0) continue;
            var handler = endpoint(level, target.device, target.face);
            if (handler == null) continue;
            int amount = Math.clamp(handler.fill(fluid.copyWithAmount(offer), action), 0, offer);
            if (amount <= 0) continue;
            total += amount;
            for (BlockPos path = target.pipe; path != null; path = segment.parent.get(path))
                budget.merge(path, amount, Integer::sum);
        }
        return total;
    }

    private static Segment discover(ServerLevel level, BlockPos root, FluidPipeBlock pipe) {
        var pending = new ArrayDeque<BlockPos>();
        var parent = new HashMap<BlockPos, BlockPos>();
        var loads = new ArrayList<Boundary>();
        var valves = new ArrayList<Boundary>();
        pending.add(root);
        parent.put(root, null);
        while (!pending.isEmpty()) {
            BlockPos pos = pending.removeFirst();
            for (Direction side : DIRECTIONS) {
                BlockPos neighbor = pos.relative(side);
                if (parent.containsKey(neighbor)) continue;
                var state = loaded(level, neighbor);
                if (state == null || state.isAir()) continue;
                if (state.is(pipe)) {
                    if (parent.size() == LIMIT) return null;
                    parent.put(neighbor, pos);
                    pending.add(neighbor);
                } else {
                    Direction face = side.getOpposite();
                    // An outlet joins the visible pipe without taking a turn as a destination.
                    boolean receives = state.getBlock() instanceof SteamMachineBlock machine
                            ? machine.receivesPipedFluid(state, face, pipe.steam()) : terminal(level, neighbor, face, pipe);
                    if (receives) {
                        var list = state.is(SteamWorks.RELIEF_VALVE.get()) ? valves : loads;
                        list.add(new Boundary(neighbor, face, pos));
                    }
                }
            }
        }
        return new Segment(parent, loads, valves);
    }

    private abstract static class InputPort implements IFluidHandler {
        private final Fluid expected;
        InputPort(Fluid expected) { this.expected = expected; }
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int tank) { return FluidStack.EMPTY; }
        @Override public int getTankCapacity(int tank) { return RATE; }
        @Override public boolean isFluidValid(int tank, FluidStack stack) {
            return stack.getFluid() == expected && stack.getComponentsPatch().isEmpty();
        }
        @Override public FluidStack drain(int amount, FluidAction action) { return FluidStack.EMPTY; }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
    }
}
