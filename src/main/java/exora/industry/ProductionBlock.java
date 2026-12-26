package exora.industry;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import exora.core.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ProductionBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public enum Kind implements StringRepresentable {
        FURNACE("electric_furnace", 20, MachineMenu.Layout.FURNACE),
        MILL("wire_mill", 16, MachineMenu.Layout.MILL),
        BENCH("electronics_workbench", 16, MachineMenu.Layout.BENCH),
        CRUSHER("ore_crusher", 24, MachineMenu.Layout.CRUSHER);

        static final com.mojang.serialization.Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private final String id;
        private final int rate;
        private final MachineMenu.Layout layout;

        Kind(String id, int rate, MachineMenu.Layout layout) {
            this.id = id;
            this.rate = rate;
            this.layout = layout;
        }
        @Override public String getSerializedName() { return id; }
        public int rate() { return rate; }
        public MachineMenu.Layout layout() { return layout; }
    }

    private static final MapCodec<ProductionBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Kind.CODEC.fieldOf("machine").forGetter(ProductionBlock::kind),
            propertiesCodec()).apply(instance, ProductionBlock::new));
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape MILL = Shapes.or(box(0, 0, 0, 16, 4, 16), box(1, 4, 1, 15, 13, 15));
    private static final VoxelShape BENCH_X = Shapes.or(box(0, 0, 1, 16, 10, 15), box(10, 10, 1, 16, 15, 15));
    private static final VoxelShape BENCH_Z = Shapes.or(box(1, 0, 0, 15, 10, 16), box(1, 10, 10, 15, 15, 16));
    private final Kind kind;

    ProductionBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    public Kind kind() { return kind; }
    @Override protected MapCodec<ProductionBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING, LIT); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (kind) {
            case FURNACE, CRUSHER -> Shapes.block();
            case MILL -> MILL;
            case BENCH -> switch (state.getValue(FACING)) {
                case NORTH -> BENCH_Z;
                case WEST -> BENCH_X;
                case EAST -> Shapes.or(box(0, 0, 1, 16, 10, 15), box(0, 10, 1, 6, 15, 15));
                default -> Shapes.or(box(1, 0, 0, 15, 10, 16), box(1, 10, 0, 15, 15, 6));
            };
        };
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new ProductionEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != ProductionMachines.ENTITY.get() ? null
                : (world, pos, current, entity) -> ((ProductionEntity) entity).run((ServerLevel) world, current);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ProductionEntity machine) player.openMenu(machine);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (replacement.is(this) && state.getValue(FACING) != replacement.getValue(FACING))
            level.invalidateCapabilities(pos);
        if (!level.isClientSide && !replacement.is(this) && level.getBlockEntity(pos) instanceof ProductionEntity machine)
            machine.dropContents();
        super.onRemove(state, level, pos, replacement, moved);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ProductionEntity machine ? machine.signal() : 0;
    }
}
