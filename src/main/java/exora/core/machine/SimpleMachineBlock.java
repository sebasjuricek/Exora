package exora.core.machine;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The block for every machine panel. The machine supplies its entity factory, so a new powered
 * machine needs its entity and its layout rather than another block implementation.
 */
public final class SimpleMachineBlock extends AbstractMachineBlock {
    private final BiFunction<BlockPos, BlockState, BlockEntity> factory;

    public SimpleMachineBlock(MachineKind kind, BiFunction<BlockPos, BlockState, BlockEntity> factory,
            Properties properties) {
        super(kind, properties);
        this.factory = factory;
    }

    @Override
    protected AbstractMachineBlock createMachineBlock(Properties properties) {
        return new SimpleMachineBlock(kind(), factory, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return factory.apply(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (tickLevel, pos, tickState, entity) -> {
            if (entity instanceof AbstractMachineEntity machine) machine.serverTick();
        };
    }
}
