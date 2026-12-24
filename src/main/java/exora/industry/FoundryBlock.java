package exora.industry;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;

public final class FoundryBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final MapCodec<FoundryBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            FoundryKind.CODEC.fieldOf("machine").forGetter(FoundryBlock::kind),
            propertiesCodec()).apply(instance, FoundryBlock::new));
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final FoundryKind kind;

    FoundryBlock(FoundryKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    public FoundryKind kind() { return kind; }
    @Override protected MapCodec<FoundryBlock> codec() { return CODEC; }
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

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new FoundryEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != FoundryMachines.ENTITY.get() ? null
                : (world, pos, current, entity) -> ((FoundryEntity) entity).run((ServerLevel) world, current);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof FoundryEntity machine) {
            if (machine.suspended()) player.displayClientMessage(Component.translatable("foundry.exora.suspended"), true);
            else if (machine.accessible(player)) player.openMenu(machine);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        var drops = super.getDrops(state, params);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof FoundryEntity machine
                && machine.suspended()) {
            for (var drop : drops) {
                if (drop.is(asItem())) {
                    machine.saveToItem(drop, params.getLevel().registryAccess());
                    break;
                }
            }
        }
        return drops;
    }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!old.is(this) || state.getValue(FACING) != old.getValue(FACING)) {
            if (kind == FoundryKind.FURNACE) FurnaceStructure.invalidate(level);
            level.invalidateCapabilities(pos);
        }
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!next.is(this)) {
            if (kind == FoundryKind.FURNACE) FurnaceStructure.invalidate(level);
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof FoundryEntity machine) machine.dismantle();
        }
        super.onRemove(state, level, pos, next, moved);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FoundryEntity machine ? machine.signal() : 0;
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        Direction front = state.getValue(FACING);
        double x = pos.getX() + 0.5 + front.getStepX() * 0.52;
        double z = pos.getZ() + 0.5 + front.getStepZ() * 0.52;
        if (kind == FoundryKind.FURNACE) {
            level.addParticle(ParticleTypes.SMOKE, x, pos.getY() + 0.72, z, 0, 0.04, 0);
            if (random.nextInt(6) == 0)
                level.playLocalSound(x, pos.getY(), z, SoundEvents.BLASTFURNACE_FIRE_CRACKLE,
                        SoundSource.BLOCKS, 0.45F, 0.8F, false);
        } else if (random.nextBoolean()) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, pos.getY() + 0.68, z,
                    front.getStepX() * 0.04, 0.03, front.getStepZ() * 0.04);
        }
    }
}
