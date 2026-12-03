package exora.energy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

public final class WorkLightMarker extends Block implements EntityBlock {
    public static final int DURATION = 400;
    public static final DirectionProperty FACE = BlockStateProperties.FACING;
    private static final MapCodec<WorkLightMarker> CODEC = simpleCodec(WorkLightMarker::new);

    WorkLightMarker(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACE, net.minecraft.core.Direction.UP));
    }
    @Override protected MapCodec<WorkLightMarker> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACE); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Expiry(pos, state); }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        if (!previous.is(this) && level instanceof ServerLevel server) server.scheduleTick(pos, this, DURATION);
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        // A scheduled tick from a previous beacon could still be queued at this position.
        if (level.getBlockEntity(pos) instanceof Expiry beacon && beacon.until > level.getGameTime()) {
            level.scheduleTick(pos, this, (int) Math.min(DURATION, beacon.until - level.getGameTime()));
            return;
        }
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }

    @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state,
            net.minecraft.world.level.BlockGetter level, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return switch (state.getValue(FACE)) {
            case UP -> box(5, 0, 5, 11, 4, 11);
            case DOWN -> box(5, 12, 5, 11, 16, 11);
            case NORTH -> box(5, 5, 12, 11, 11, 16);
            case SOUTH -> box(5, 5, 0, 11, 11, 4);
            case EAST -> box(0, 5, 5, 4, 11, 11);
            case WEST -> box(12, 5, 5, 16, 11, 11);
        };
    }

    public static final class Expiry extends BlockEntity {
        private long until;

        public Expiry(BlockPos pos, BlockState state) { super(UtilityBlocks.WORK_LIGHT_ENTITY.get(), pos, state); }
        public void start(ServerLevel level) {
            until = level.getGameTime() + DURATION;
            setChanged();
        }
        @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.putLong("Until", until);
        }
        @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            until = tag.getLong("Until");
        }
    }
}
