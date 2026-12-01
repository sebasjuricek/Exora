package exora.energy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.PushReaction;

/**
 * The steam source of a small works. Fill it with buckets or a pump, stoke it with coal, connect a
 * Steam Pipe or mount an engine directly, and it turns water into steam while it is hot.
 */
public final class BoilerBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final MapCodec<BoilerBlock> CODEC = simpleCodec(BoilerBlock::new);

    public BoilerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<BoilerBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BoilerEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (tickLevel, pos, tickState, entity) -> {
            if (entity instanceof BoilerEntity boiler) boiler.serverTick();
        };
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        if (player.isSpectator() || !(level.getBlockEntity(pos) instanceof BoilerEntity boiler)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (held.is(Items.WATER_BUCKET)) {
            if (boiler.addWater(BoilerEntity.bucketAmount()) > 0) {
                if (!player.isCreative()) player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.6F, 1.0F);
            } else {
                player.displayClientMessage(Component.translatable("boiler.exora.full_water"), true);
            }
            return ItemInteractionResult.SUCCESS;
        }
        if (GeneratorFuels.isFuel(held)) {
            if (boiler.addFuel(held)) {
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 0.8F);
                player.displayClientMessage(Component.translatable("boiler.exora.fuel_loaded"), true);
            } else {
                player.displayClientMessage(Component.translatable("boiler.exora.fuel_busy"), true);
            }
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            net.minecraft.world.phys.BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BoilerEntity boiler) {
            if (player.isShiftKeyDown()) {
                int vented = boiler.drainSteam(BoilerEntity.STEAM_CAPACITY, false);
                player.displayClientMessage(Component.translatable("boiler.exora.vented", vented), true);
                if (vented > 0) level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 0.6F);
            } else {
                player.displayClientMessage(Component.translatable("boiler.exora.status",
                        boiler.waterAmount(), BoilerEntity.WATER_CAPACITY,
                        boiler.steam(), BoilerEntity.STEAM_CAPACITY,
                        boiler.isHot() ? Component.translatable("boiler.exora.hot")
                                : Component.translatable("boiler.exora.cold")), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!state.is(replacement.getBlock())) {
            level.invalidateCapabilities(pos);
        }
        super.onRemove(state, level, pos, replacement, moved);
    }

    static Properties boilerProperties() {
        return Properties.of().mapColor(net.minecraft.world.level.material.MapColor.METAL).strength(3.0F)
                .sound(net.minecraft.world.level.block.SoundType.METAL).noOcclusion()
                .requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK);
    }
}
