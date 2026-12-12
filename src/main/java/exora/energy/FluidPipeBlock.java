package exora.energy;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public final class FluidPipeBlock extends PipeBlock {
    private static final MapCodec<FluidPipeBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.mapEither(BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid"), Codec.BOOL.fieldOf("steam"))
                    .<Supplier<? extends Fluid>>xmap(key -> key.map(value -> () -> value,
                            steam -> steam ? SteamWorks.STEAM : () -> Fluids.WATER), supplier -> Either.left(supplier.get()))
                    .forGetter(pipe -> pipe.medium),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("rate", FluidRoutes.RATE).forGetter(FluidPipeBlock::rate),
            propertiesCodec()).apply(instance, FluidPipeBlock::new));

    /** A machine can show output fittings without becoming a destination. */
    public enum Connection { NONE, INPUT, OUTPUT, OVERFLOW }
    public interface Terminal {
        Connection connection(BlockState state, Direction face, Fluid fluid);
    }

    private final Supplier<? extends Fluid> medium;
    private final int rate;

    public FluidPipeBlock(Supplier<? extends Fluid> medium, int rate, Properties properties) {
        super(0.1875F, properties);
        if (rate <= 0) throw new IllegalArgumentException("Invalid pipe rate");
        this.medium = medium;
        this.rate = rate;
        BlockState state = stateDefinition.any();
        for (var property : PROPERTY_BY_DIRECTION.values()) state = state.setValue(property, false);
        registerDefaultState(state);
    }

    Fluid medium() { return medium.get(); }
    int rate() { return rate; }
    @Override protected MapCodec<FluidPipeBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        PROPERTY_BY_DIRECTION.values().forEach(builder::add);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return context.getLevel() instanceof ServerLevel server
                ? connected(defaultBlockState(), server, context.getClickedPos()) : defaultBlockState();
    }

    private BlockState connected(BlockState state, ServerLevel server, BlockPos pos) {
        for (Direction side : Direction.values())
            state = state.setValue(PROPERTY_BY_DIRECTION.get(side), FluidRoutes.terminal(server, pos.relative(side), side.getOpposite(), this));
        return state;
    }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        if (!previous.is(this) && level instanceof ServerLevel server) {
            FluidRoutes.invalidate(server);
            server.scheduleTick(pos, this, 1);
        }
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!replacement.is(this) && level instanceof ServerLevel server) FluidRoutes.invalidate(server);
        super.onRemove(state, level, pos, replacement, moved);
    }

    @Override protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from, boolean moved) {
        if (level instanceof ServerLevel server) {
            FluidRoutes.invalidate(server);
            server.scheduleTick(pos, this, 1);
        }
    }

    @Override protected void tick(BlockState state, ServerLevel server, BlockPos pos, RandomSource random) {
        BlockState next = connected(state, server, pos);
        if (next != state) server.setBlock(pos, next, Block.UPDATE_CLIENTS);
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        BlockState result = state;
        for (Direction side : Direction.values())
            result = result.setValue(PROPERTY_BY_DIRECTION.get(rotation.rotate(side)), state.getValue(PROPERTY_BY_DIRECTION.get(side)));
        return result;
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState result = state;
        for (Direction side : Direction.values())
            result = result.setValue(PROPERTY_BY_DIRECTION.get(mirror.mirror(side)), state.getValue(PROPERTY_BY_DIRECTION.get(side)));
        return result;
    }
}
