package exora.industry;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

public class FoundryBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final MapCodec<FoundryBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            FoundryKind.CODEC.fieldOf("machine").forGetter(FoundryBlock::kind),
            propertiesCodec()).apply(instance, FoundryBlock::create));
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final FoundryKind kind;

    public static final BooleanProperty CLAMPED = BooleanProperty.create("clamped");

    static FoundryBlock create(FoundryKind kind, Properties properties) {
        return kind == FoundryKind.LATHE ? new Lathe(properties) : new FoundryBlock(kind, properties);
    }

    /** A stopped, paid cut still occupies the bed. Only empty lathes bake the parked mechanism. */
    private static final class Lathe extends FoundryBlock {
        Lathe(Properties properties) {
            super(FoundryKind.LATHE, properties);
            registerDefaultState(defaultBlockState().setValue(CLAMPED, false));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(CLAMPED);
        }
    }

    private FoundryBlock(FoundryKind kind, Properties properties) {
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
            level.addParticle(ParticleTypes.SMOKE, x + front.getStepX() * .16, pos.getY() + 1.76,
                    z + front.getStepZ() * .16, 0, .04, 0);
        } else if (kind == FoundryKind.LATHE) {
            if (level.getBlockEntity(pos) instanceof FoundryEntity machine && machine.turning() != null) {
                var tool = machine.toolPose(0, true);
                if (!tool.contact() || !machine.cutting()) return;
                double along = (tool.feed() - 3) / 16;
                double depth = (2.25 - tool.plunge()) / 16;
                var axis = front.getClockWise();
                level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.IRON_NUGGET)),
                        pos.getX() + .5 + axis.getStepX() * along + front.getStepX() * depth,
                        pos.getY() + 11.0 / 16, pos.getZ() + .5 + axis.getStepZ() * along + front.getStepZ() * depth,
                        .045 * front.getStepX(), .025, .045 * front.getStepZ());
            }
        } else if (random.nextBoolean()) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, pos.getY() + 0.68, z,
                    front.getStepX() * 0.04, 0.03, front.getStepZ() * 0.04);
        }
    }
}
