package exora.energy;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class PowerMeterBlock extends Block implements EntityBlock {
    private static final MapCodec<PowerMeterBlock> CODEC = simpleCodec(PowerMeterBlock::new);

    public PowerMeterBlock(Properties properties) { super(properties); }

    @Override
    protected MapCodec<PowerMeterBlock> codec() { return CODEC; }

    @Override
    public MeterEntity newBlockEntity(BlockPos pos, BlockState state) { return new MeterEntity(pos, state); }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        return stack.isEmpty() ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MeterEntity meter)
            player.displayClientMessage(meter.status(), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static final class MeterEntity extends BlockEntity {
        private long observed = -20;
        private int reading;

        private MeterEntity(BlockPos pos, BlockState state) {
            super(WorkshopGrid.METER_ENTITY.get(), pos, state);
        }

        void observe(long tick, int amount) {
            reading = observed == tick ? reading + amount : amount;
            observed = tick;
            setChanged();
        }

        private Component status() {
            if (reading == 0) return Component.translatable("grid.exora.meter_idle");
            if (level != null && level.getGameTime() - observed <= 8)
                return Component.translatable("grid.exora.meter_flow", reading);
            return Component.translatable("grid.exora.meter_last", reading);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            reading = Math.max(0, tag.getInt("LastReading"));
            observed = tag.contains("ObservedAt") ? tag.getLong("ObservedAt") : -20;
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            if (reading > 0) {
                tag.putInt("LastReading", reading);
                tag.putLong("ObservedAt", observed);
            }
        }
    }
}
