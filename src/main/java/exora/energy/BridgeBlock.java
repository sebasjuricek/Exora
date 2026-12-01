package exora.energy;

import com.mojang.serialization.MapCodec;
import exora.materials.ElectricalMaterials;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A two-sided electrical fitting. The arrow on the face points at the load: energy enters from the
 * opposite segment and leaves toward the face the player aimed.
 */
public final class BridgeBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final VoxelShape NORTH = box(4, 4, 8, 12, 12, 16);
    private static final VoxelShape SOUTH = box(4, 4, 0, 12, 12, 8);
    private static final VoxelShape EAST = box(0, 4, 4, 8, 12, 12);
    private static final VoxelShape WEST = box(8, 4, 4, 16, 12, 12);

    private final BridgeKind kind;
    private final MapCodec<BridgeBlock> codec;

    public BridgeBlock(BridgeKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        this.codec = simpleCodec(properties1 -> new BridgeBlock(kind, properties1));
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(OPEN, kind != BridgeKind.SWITCH));
    }

    public BridgeKind kind() {
        return kind;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, facing)
                .setValue(OPEN, kind != BridgeKind.SWITCH);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            default -> WEST;
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BridgeEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BridgeEntity bridge) {
            switch (kind) {
                case SWITCH -> {
                    BlockState updated = state.cycle(OPEN);
                    level.setBlock(pos, updated, Block.UPDATE_ALL);
                    level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.4F,
                            updated.getValue(OPEN) ? 0.7F : 0.5F);
                    player.displayClientMessage(Component.translatable(
                            updated.getValue(OPEN) ? "bridge.exora.switch.closed" : "bridge.exora.switch.open"), true);
                }
                case FUSE -> {
                    if (bridge.isTripped()) {
                        ItemStack held = player.getMainHandItem();
                        if (held.is(ElectricalMaterials.FUSE_CARTRIDGE.get())) {
                            bridge.resetFuse();
                            if (!player.isCreative()) held.shrink(1);
                            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.2F);
                            player.displayClientMessage(Component.translatable("bridge.exora.fuse.reset"), true);
                        } else {
                            player.displayClientMessage(Component.translatable("bridge.exora.fuse.needs_cartridge"), true);
                        }
                    } else {
                        player.displayClientMessage(bridge.describe(), true);
                    }
                }
                default -> player.displayClientMessage(bridge.describe(), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return kind == BridgeKind.METER;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (kind != BridgeKind.METER || !(level.getBlockEntity(pos) instanceof BridgeEntity bridge)) return 0;
        int transfer = Math.max(1, bridge.limit());
        return Math.min(15, bridge.lastTransfer() * 15 / transfer);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moved) {
        super.onPlace(state, level, pos, oldState, moved);
        if (!oldState.is(this) && level instanceof ServerLevel server) {
            CableNetworks.of(server).markDirty(pos);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!state.is(replacement.getBlock()) && level instanceof ServerLevel server) {
            CableNetworks.of(server).markDirty(pos);
        }
        super.onRemove(state, level, pos, replacement, moved);
    }
}
