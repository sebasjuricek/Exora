package exora.industry;

import com.mojang.serialization.MapCodec;
import exora.core.LoadedBlocks;
import exora.energy.*;
import exora.materials.Petroleum;
import java.util.Locale;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static exora.energy.FluidPipeBlock.Connection;

public final class WorksSection extends HorizontalDirectionalBlock implements FluidPipeBlock.Terminal {
    /** Offsets looking at the front. Unique roles give a reversible, inventory-free link to C. */
    public enum Role implements StringRepresentable {
        FREE(0, 0, 0),
        OUT(-2, 0, 0),
        DRIVE(-1, 0, 0),
        BED(1, 0, 0),
        HEAD(2, 0, 0),
        CRANK(-2, 1, 0),
        POST(0, 1, 0),
        ROD(2, 1, 0),
        TAIL(-2, 2, 0),
        LINK(-1, 2, 0),
        HUB(0, 2, 0),
        ARM(1, 2, 0),
        NOSE(2, 2, 0),
        IN(-1, 0, 0),
        HEAT(1, 0, 0),
        A(-1, 0, 1),
        BACK(0, 0, 1),
        B(1, 0, 1),
        BOILER(-1, 1, 0),
        POT(0, 1, 0),
        HOOD(1, 1, 0),
        RISER(-1, 1, 1),
        CAP(0, 1, 1),
        RETURN(1, 1, 1);
        public final int x, y, z;
        Role(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
        public BlockPos at(BlockPos origin, Direction f, int sign) {
            return origin.relative(f.getCounterClockWise(), x * sign).above(y * sign).relative(f, -z * sign);
        }
        public boolean pump() { return ordinal() > 0 && ordinal() < IN.ordinal(); }
        public Direction side(Direction f) {
            return switch (this) {
                case OUT -> f.getClockWise();
                case A, B -> f.getOpposite();
                default -> f;
            };
        }
        public int tank() {
            return switch (this) {
                case OUT, IN -> 0;
                case A -> 1;
                case B -> 2;
                default -> -1;
            };
        }
        boolean matches(BlockState state, Direction f) {
            return state != null && state.is(this == HEAT ? FieldWorks.HEATER.get() : FieldWorks.SECTION.get())
                    && state.getValue(FACING) == f;
        }
    }
    public static final EnumProperty<Role> ROLE = EnumProperty.create("role", Role.class);
    WorksSection(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(ROLE, Role.FREE));
    }
    @Override
    protected MapCodec<WorksSection> codec() {
        return simpleCodec(WorksSection::new);
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, ROLE);
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }
    @Override
    protected BlockState rotate(BlockState s, Rotation r) {
        return s.setValue(FACING, r.rotate(s.getValue(FACING)));
    }
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        var role = state.getValue(ROLE);
        if (!role.pump() || role.y == 0) return Shapes.block();
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? box(0, 0, 2, 16, 16, 14)
                                                                    : box(2, 0, 0, 14, 16, 16);
    }
    static FieldUnit owner(Level l, BlockPos pos, BlockState state) {
        Role role = state.getValue(ROLE);
        if (role == Role.FREE || !(l instanceof ServerLevel server)) return null;
        var f = state.getValue(FACING);
        var target = role.at(pos, f, -1);
        return LoadedBlocks.loadedState(server, target) != null && server.getBlockEntity(target) instanceof FieldUnit u
                        && u.owns(role, f)
                ? u
                : null;
    }
    @Override
    public Connection connection(BlockState s, Direction face, Fluid fluid) {
        Role role = s.getValue(ROLE);
        if (role.tank() < 0 || role.side(s.getValue(FACING)) != face
                || Petroleum.values()[role.tank()].fluid() != fluid)
            return Connection.NONE;
        return role == Role.IN ? Connection.INPUT : Connection.OUTPUT;
    }
    @Override
    protected ItemInteractionResult useItemOn(ItemStack item, BlockState s, Level l, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (!item.isEmpty() && !item.is(FieldWorks.CAN.get()))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (item.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        var unit = owner(l, pos, s);
        if (unit != null) unit.direct(player, item, s.getValue(ROLE), hit.getDirection());
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        var unit = owner(l, pos, s);
        if (unit != null) unit.inspect(p, s.getValue(ROLE));
        return s.getValue(ROLE) == Role.FREE ? InteractionResult.PASS : InteractionResult.sidedSuccess(l.isClientSide);
    }

    static void changed(Level level, BlockPos pos) {
        if (level instanceof ServerLevel server) {
            FieldPlan.changed(server, ChunkPos.asLong(pos));
            FluidRoutes.invalidate(server);
            server.invalidateCapabilities(pos);
        }
    }
    @Override
    protected void onPlace(BlockState state, Level l, BlockPos pos, BlockState old, boolean moved) {
        changed(l, pos);
    }
    @Override
    protected void onRemove(BlockState state, Level l, BlockPos pos, BlockState next, boolean moved) {
        changed(l, pos);
        super.onRemove(state, l, pos, next, moved);
    }
}
