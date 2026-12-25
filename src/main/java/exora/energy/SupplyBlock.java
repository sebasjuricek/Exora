package exora.energy;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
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

public final class SupplyBlock extends HorizontalDirectionalBlock implements EntityBlock, LocalPowerGrid.Conductor {
    private static final MapCodec<SupplyBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            com.mojang.serialization.Codec.BOOL.fieldOf("meter").forGetter(block -> block.meter),
            com.mojang.serialization.Codec.intRange(1, Integer.MAX_VALUE)
                    .optionalFieldOf("rate", LocalPowerGrid.REINFORCED_RATE).forGetter(block -> block.rate),
            propertiesCodec()).apply(instance, SupplyBlock::new));
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape METER_X = Shapes.or(box(0, 0, 2, 16, 3, 14), box(1, 3, 3, 15, 14, 13), box(0, 5, 5, 16, 11, 11));
    private static final VoxelShape METER_Z = Shapes.or(box(2, 0, 0, 14, 3, 16), box(3, 3, 1, 13, 14, 15), box(5, 5, 0, 11, 11, 16));
    private static final VoxelShape GENERATOR = Shapes.or(box(0, 0, 0, 16, 3, 16), box(1, 3, 0, 15, 15, 16));

    private final boolean meter;
    private final int rate;

    @Override public int lineRate(BlockState state) { return meter ? rate : 0; }
    @Override public boolean connectsPower(BlockState state, Direction side) { return meter && onMeterAxis(state, side); }

    SupplyBlock(boolean meter, Properties properties) {
        this(meter, LocalPowerGrid.REINFORCED_RATE, properties);
    }

    SupplyBlock(boolean meter, int rate, Properties properties) {
        super(properties);
        if (rate <= 0) throw new IllegalArgumentException("Invalid meter rate");
        this.rate = rate;
        this.meter = meter;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    static boolean onMeterAxis(BlockState state, Direction side) {
        return side != null && side.getAxis() != state.getValue(FACING).getAxis() && side.getAxis().isHorizontal();
    }

    @Override protected MapCodec<SupplyBlock> codec() { return CODEC; }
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
        return !meter ? GENERATOR : state.getValue(FACING).getAxis() == Direction.Axis.Z ? METER_X : METER_Z;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return meter ? new PowerMeterEntity(pos, state) : new CoalGeneratorEntity(pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        if (type == ElectricalBlocks.GENERATOR_ENTITY.get())
            return (world, pos, current, entity) -> ((CoalGeneratorEntity) entity).run((ServerLevel) world, current);
        if (type == ElectricalBlocks.METER_ENTITY.get())
            return (world, pos, current, entity) -> ((PowerMeterEntity) entity).run(world, current);
        return null;
    }

    @Override public void animateTick(BlockState state, Level world, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (meter || !state.getValue(LIT) || random.nextInt(5) != 0) return;
        Direction facing = state.getValue(FACING);
        var flue = net.minecraft.world.phys.Vec3.atCenterOf(pos)
                .relative(facing.getOpposite(), .24).relative(facing.getClockWise(), .28);
        world.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE,
                flue.x, pos.getY() + 1.015, flue.z, 0, .035, 0);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MenuProvider menu) player.openMenu(menu);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (replacement.is(this) && state.getValue(FACING) != replacement.getValue(FACING))
            level.invalidateCapabilities(pos);
        if (!level.isClientSide && !replacement.is(this) && level.getBlockEntity(pos) instanceof CoalGeneratorEntity generator)
            generator.dropContents();
        super.onRemove(state, level, pos, replacement, moved);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return !meter; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof CoalGeneratorEntity generator ? generator.signal() : 0;
    }
}
