package exora.industry;

import static exora.core.LoadedBlocks.loadedState;
import static exora.industry.FoundryMachines.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

import exora.core.Exora;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

/** Numbered cells read left to right from outside, bottom first, front plane before back. */
@EventBusSubscriber(modid = Exora.MOD_ID)
final class FurnaceStructure {
    static final int HATCH = 1, CONTROL = 2, INLET = 3, SLAG = 6;
    static final int UNLOADED = 12, CONFLICT = 25;
    private static final Map<ServerLevel, Revision> REVISIONS = new WeakHashMap<>();
    private static final class Revision { long value; }

    private final BlockPos origin;
    private Direction front;
    private Revision revision;
    private long checked = -1;
    private long retryAt;
    private int fault;
    private boolean recovery;

    FurnaceStructure(BlockPos origin) { this.origin = origin; }

    static void invalidate(Level level) {
        if (level instanceof ServerLevel server) {
            Revision revision = REVISIONS.get(server);
            if (revision != null) revision.value++;
        }
    }

    @SubscribeEvent public static void load(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel server) invalidate(server);
    }

    @SubscribeEvent public static void unload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel server) invalidate(server);
    }

    int check(ServerLevel level, Direction facing) {
        if (revision == null) revision = REVISIONS.computeIfAbsent(level, ignored -> new Revision());
        // Chunk load events can precede publication through getChunkNow.
        if (front != facing || checked != revision.value
                || (fault > UNLOADED && fault < CONFLICT && level.getGameTime() >= retryAt)) {
            front = facing;
            checked = revision.value;
            fault = missing(level, origin, front);
            retryAt = level.getGameTime() + 20;
            if (fault == 0 && overlaps(level)) fault = CONFLICT;
            recovery = fault == 0 && loadedState(level, cell(origin, front, SLAG)).is(ITEM_PORT.get());
        }
        return fault;
    }

    boolean recovery() { return recovery; }

    private static BlockPos cell(BlockPos origin, Direction front, int index) {
        int i = index - 1;
        return origin.relative(front.getClockWise(), 1 - i % 3).above(i / 3 % 2).relative(front.getOpposite(), i / 6);
    }

    private static int missing(ServerLevel level, BlockPos pos, Direction front) {
        for (int i = 1; i <= 12; i++) {
            if (i == CONTROL) continue;
            BlockState state = loadedState(level, cell(pos, front, i));
            if (state == null) return UNLOADED + i;
            boolean valid = switch (i) {
                case HATCH -> aligned(state, front, true);
                case INLET -> aligned(state, front, false);
                case SLAG -> state.is(REFRACTORY_CASING.get()) || aligned(state, front, false);
                default -> state.is(REFRACTORY_CASING.get());
            };
            if (!valid) return i;
        }
        return 0;
    }

    private static boolean aligned(BlockState state, Direction front, boolean hatch) {
        return state.is(hatch ? FUEL_HATCH.get() : ITEM_PORT.get()) && state.getValue(HORIZONTAL_FACING) == front;
    }

    // Even a back wall cannot serve two chambers. Only inspect potential neighbours on a change.
    private boolean overlaps(ServerLevel level) {
        var chamber = bounds(origin, front);
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(2, 1, 2))) {
            if (pos.equals(origin)) continue;
            var state = loadedState(level, pos);
            if (state == null || !state.is(FURNACE_CONTROLLER.get())) continue;
            Direction other = state.getValue(HORIZONTAL_FACING);
            if (chamber.intersects(bounds(pos, other)) && missing(level, pos, other) == 0) return true;
        }
        return false;
    }

    private static BoundingBox bounds(BlockPos pos, Direction front) {
        return BoundingBox.fromCorners(cell(pos, front, HATCH), cell(pos, front, 12));
    }
}
