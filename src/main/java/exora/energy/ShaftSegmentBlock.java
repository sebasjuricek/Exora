package exora.energy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ShaftSegmentBlock extends RotatedPillarBlock {
    private static final MapCodec<ShaftSegmentBlock> CODEC = simpleCodec(ShaftSegmentBlock::new);
    private static final VoxelShape X = Shapes.or(box(0, 6, 6, 16, 10, 10), box(6, 5, 5, 10, 11, 11));
    private static final VoxelShape Y = Shapes.or(box(6, 0, 6, 10, 16, 10), box(5, 6, 5, 11, 10, 11));
    private static final VoxelShape Z = Shapes.or(box(6, 6, 0, 10, 10, 16), box(5, 5, 6, 11, 11, 10));

    public ShaftSegmentBlock(Properties properties) { super(properties); }

    @Override
    public MapCodec<ShaftSegmentBlock> codec() { return CODEC; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(AXIS)) {
            case X -> X;
            case Y -> Y;
            case Z -> Z;
        };
    }
}
