package exora.industry;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

import exora.core.LoadedBlocks;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/** Aisle coordinates, numbered as on the installed controller. Back rows first for safe access. */
public record FurnacePlan(BlockPos anchor, Direction front, boolean slag) {
    public static final int REVISION = 1;
    public static final int HATCH = 1, CONTROL = 2, INLET = 3, SLAG = 6, SIZE = 12;
    public static final List<Integer> ORDER = List.of(7, 8, 9, 1, 2, 3, 10, 11, 12, 4, 5, 6);

    public FurnacePlan {
        if (!front.getAxis().isHorizontal()) throw new IllegalArgumentException("Horizontal front required");
        anchor = anchor.immutable();
    }

    public enum Part {
        CASING(FoundryMachines.REFRACTORY_CASING), HATCH(FoundryMachines.FUEL_HATCH),
        CONTROL(FoundryMachines.FURNACE_CONTROLLER), PORT(FoundryMachines.ITEM_PORT);

        private final Supplier<? extends Block> block;
        Part(Supplier<? extends Block> block) { this.block = block; }
        public Block block() { return block.get(); }
        public ItemStack item() { return new ItemStack(block()); }
        public boolean accepts(ItemStack stack) {
            return stack.is(block().asItem()) && stack.getComponentsPatch().isEmpty();
        }
        public int inventory(Player player) {
            int count = 0;
            for (var stack : player.getInventory().items) if (accepts(stack)) count += stack.getCount();
            return count;
        }
    }

    public enum Fault { READY, MISSING, TURN, WRONG, BLOCKED, UNKNOWN, CONFLICT, DENIED, SUPPORT, OCCUPIED,
        MATERIAL, POWER, REACH, STALE, STOP, LINKED, COMPLETE }

    public static int layer(int id) { return (id-1)/3%2 + 1; }
    public static boolean includes(int layer, int id) { return layer == 0 || layer == layer(id); }

    public BlockPos pos(int id) {
        if (id < 1 || id > SIZE) throw new IllegalArgumentException("Invalid cell");
        return anchor.relative(front.getClockWise(), 1 - (id-1)%3)
                .above(layer(id)-1).relative(front.getOpposite(), (id-1)/6);
    }

    public Part part(int id) {
        return switch (id) {
            case HATCH -> Part.HATCH;
            case CONTROL -> Part.CONTROL;
            case INLET -> Part.PORT;
            case SLAG -> slag ? Part.PORT : Part.CASING;
            default -> Part.CASING;
        };
    }

    public BlockState expected(int id) {
        var state = part(id).block().defaultBlockState();
        return state.hasProperty(HORIZONTAL_FACING) ? state.setValue(HORIZONTAL_FACING, front) : state;
    }

    public static BlockState loaded(Level level, BlockPos pos) {
        if (level instanceof ServerLevel server) return LoadedBlocks.loadedState(server, pos);
        return level.hasChunkAt(pos) ? level.getBlockState(pos) : null;
    }

    public Fault inspect(Level level, int id) {
        var pos = pos(id);
        if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)) return Fault.DENIED;
        var state = loaded(level, pos);
        if (state == null) return Fault.UNKNOWN;
        if (state.isAir()) return Fault.MISSING;
        if (state.is(part(id).block()))
            return aligned(state, front) ? Fault.READY : Fault.TURN;
        for (var part : Part.values()) if (state.is(part.block())) return Fault.WRONG;
        return Fault.BLOCKED;
    }

    public static boolean aligned(BlockState state, Direction front) {
        return !state.hasProperty(HORIZONTAL_FACING) || state.getValue(HORIZONTAL_FACING) == front;
    }

    /** Existing controllers infer the variant from cell six. A pin never grants formation. */
    boolean matches(int id, BlockState state) {
        if (id == SLAG) return state.is(Part.CASING.block()) || state.is(Part.PORT.block()) && aligned(state, front);
        return state.is(part(id).block()) && aligned(state, front);
    }

    BoundingBox bounds() { return BoundingBox.fromCorners(pos(HATCH), pos(SIZE)); }

    /** One bit per shared cell. Only a complete neighbour owns a wall. */
    public int conflicts(Level level) {
        var bounds = bounds();
        int mask = 0;
        for (var pos : BlockPos.betweenClosed(anchor.offset(-2, -1, -2), anchor.offset(2, 1, 2))) {
            if (pos.equals(anchor)) continue;
            var state = loaded(level, pos);
            if (state == null || !state.is(Part.CONTROL.block())) continue;
            var other = new FurnacePlan(pos, state.getValue(HORIZONTAL_FACING), false);
            var wall = other.bounds();
            if (!bounds.intersects(wall) || other.firstFault(level) != 0) continue;
            for (int i = 1; i <= SIZE; i++) if (wall.isInside(pos(i))) mask |= 1 << i;
        }
        return mask;
    }

    int firstFault(Level level) {
        for (int i = 1; i <= SIZE; i++) {
            if (i == CONTROL) continue;
            var state = loaded(level, pos(i));
            if (state == null) return SIZE + i;
            if (!matches(i, state)) return i;
        }
        return 0;
    }

    /** Returns zero for a completed selection. Manual placements are picked up on every pass. */
    public int next(Level level, int layer) {
        for (int id : ORDER)
            if (includes(layer, id) && inspect(level, id) != Fault.READY) return id;
        return 0;
    }
}
