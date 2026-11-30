package exora.science;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ResearchBenchBlock extends Block {
    private static final MapCodec<ResearchBenchBlock> CODEC = simpleCodec(ResearchBenchBlock::new);

    private static final VoxelShape SHAPE = Shapes.or(box(0, 10, 0, 16, 16, 16), box(1, 2, 1, 15, 4, 15),
            box(0, 0, 0, 3, 10, 3), box(13, 0, 0, 16, 10, 3), box(0, 0, 13, 3, 10, 16), box(13, 0, 13, 16, 10, 16));

    public ResearchBenchBlock(Properties properties) { super(properties); }

    @Override
    protected MapCodec<ResearchBenchBlock> codec() { return CODEC; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return SHAPE; }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
                    new ResearchBenchMenu(id, inventory, ContainerLevelAccess.create(level, pos)), getName()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
