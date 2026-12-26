package exora.energy;

import com.mojang.serialization.MapCodec;
import exora.core.LoadedBlocks;
import net.minecraft.world.level.material.FluidState;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import exora.core.MachineMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class UtilityBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public enum Kind implements StringRepresentable {
        BANK("battery_bank", MachineMenu.Layout.BANK), DOCK("charging_dock", MachineMenu.Layout.DOCK),
        FUSE_BOX("fuse_box", MachineMenu.Layout.FUSE), SWITCH("disconnect_switch", null);

        static final com.mojang.serialization.Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private final String id;
        private final MachineMenu.Layout layout;
        Kind(String id, MachineMenu.Layout layout) { this.id = id; this.layout = layout; }
        @Override public String getSerializedName() { return id; }
        MachineMenu.Layout layout() { return layout; }
    }

    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final IntegerProperty CHARGE_LEVEL = IntegerProperty.create("charge_level", 0, 4);
    public static final BooleanProperty REVERSED = BooleanProperty.create("reversed");
    private static final MapCodec<UtilityBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Kind.CODEC.fieldOf("device").forGetter(UtilityBlock::kind), propertiesCodec()).apply(instance, UtilityBlock::new));

    private static final VoxelShape BANK_SHAPE = box(0, 0, 0, 16, 16, 16);
    private static final VoxelShape DOCK_SHAPE = box(1, 0, 1, 15, 11, 15);
    private static final VoxelShape SWITCH_X = Shapes.or(box(0, 0, 3, 16, 3, 13), box(0, 3, 4, 16, 11, 11));
    private static final VoxelShape SWITCH_Z = Shapes.or(box(3, 0, 0, 13, 3, 16), box(4, 3, 0, 11, 11, 16));
    private static final VoxelShape FUSE_X = Shapes.or(box(0, 0, 2, 16, 3, 14), box(1, 3, 3, 15, 14, 13));
    private static final VoxelShape FUSE_Z = Shapes.or(box(2, 0, 0, 14, 3, 16), box(3, 3, 1, 13, 14, 15));
    private final Kind kind;

    UtilityBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false)
                .setValue(REVERSED, false).setValue(CHARGE_LEVEL, 0).setValue(OPEN, kind == Kind.SWITCH || kind == Kind.FUSE_BOX));
    }

    public Kind kind() { return kind; }
    @Override protected MapCodec<UtilityBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, LIT, REVERSED, CHARGE_LEVEL);
    }

    /** The top band means full. The first band includes any nonzero charge. */
    static int gauge(int stored, int capacity) {
        if (stored <= 0 || capacity <= 0) return 0;
        return stored >= capacity ? 4 : Math.max(1, (int) (4L * stored / capacity));
    }

    /** Relative to a player facing the front panel. */
    public static Direction left(BlockState state) { return state.getValue(FACING).getClockWise(); }
    public static boolean onAxis(BlockState state, Direction side) {
        return side == left(state) || side == left(state).getOpposite();
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
        if (mirror != Mirror.NONE && (kind == Kind.BANK || kind == Kind.FUSE_BOX)) mirrored = mirrored.cycle(REVERSED);
        return mirrored;
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean x = left(state).getAxis() == Direction.Axis.X;
        return switch (kind) {
            case BANK -> state.is(UtilityBlocks.BANK_II.get()) ? box(0, 0, 0, 16, 15, 16) : BANK_SHAPE;
            case DOCK -> DOCK_SHAPE;
            case SWITCH -> {
                if (state.is(UtilityBlocks.BREAKER.get())) yield x
                        ? Shapes.or(box(0, 0, 3, 16, 3, 13), box(1, 3, 5, 15, 12, 11))
                        : Shapes.or(box(3, 0, 0, 13, 3, 16), box(5, 3, 1, 11, 12, 15));
                var base = x ? SWITCH_X : SWITCH_Z;
                if (!state.getValue(OPEN)) yield base;
                yield Shapes.or(base, switch (state.getValue(FACING)) {
                    case NORTH -> box(3, 10, 4, 5, 16, 7);
                    case SOUTH -> box(11, 10, 9, 13, 16, 12);
                    case EAST -> box(9, 10, 3, 12, 16, 5);
                    default -> box(4, 10, 11, 7, 16, 13);
                });
            }
            case FUSE_BOX -> x ? FUSE_X : FUSE_Z;
        };
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (kind) {
            case BANK -> new BatteryBankEntity(pos, state);
            case DOCK -> new ChargingDockEntity(pos, state);
            case FUSE_BOX -> new FuseBoxEntity(pos, state);
            case SWITCH -> null;
        };
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || kind == Kind.SWITCH) return null;
        return (world, pos, current, entity) -> ((UtilityDevice) entity).run((ServerLevel) world);
    }

    static void updateConnection(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_ALL);
        level.invalidateCapabilities(pos);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            if (!player.isAlive() || !server.mayInteract(player, pos) || !player.canInteractWithBlock(pos, 4)
                    || LoadedBlocks.loadedState(server, pos) != state) return InteractionResult.FAIL;
            if (kind == Kind.SWITCH) {
                boolean opening = !state.getValue(OPEN);
                if (state.is(UtilityBlocks.BREAKER.get())) {
                    // LIT records the manual run request even while a redstone hold isolates the feeder.
                    state = state.cycle(LIT);
                    opening = !state.getValue(LIT) || LoadedBlocks.hasNeighborSignal((ServerLevel)level,pos);
                }
                if (state.is(UtilityBlocks.SWITCH.get())) {
                    int step = state.getValue(CHARGE_LEVEL);
                    state = state.setValue(CHARGE_LEVEL, step == 0 ? (opening ? 1 : 3) : step);
                    server.scheduleTick(pos, this, 1);
                    ElectricalSound.play(server, pos, ElectricalSound.KNIFE, .42f);
                } else {
                    level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.32F, opening ? .75F : 1F);
                }
                updateConnection(level, pos, state.setValue(OPEN, opening));
                player.displayClientMessage(Component.translatable(opening && state.getValue(LIT) ? "utility.exora.breaker.hold" : opening ? "utility.exora.switch.open" : "utility.exora.switch.closed"), true);
            } else if (level.getBlockEntity(pos) instanceof UtilityDevice device && device.accessible(player)) {
                player.openMenu(device);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // OPEN breaks the circuit immediately. Only the blade travels through the intermediate poses.
    @Override protected void tick(BlockState state, ServerLevel server, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!state.is(UtilityBlocks.SWITCH.get()) || state.getValue(CHARGE_LEVEL) == 0) return;
        int step = Math.floorMod(state.getValue(CHARGE_LEVEL) + (state.getValue(OPEN) ? 1 : -1), 4);
        server.setBlock(pos, state.setValue(CHARGE_LEVEL, step), Block.UPDATE_CLIENTS);
        if (step != 0) server.scheduleTick(pos, this, 1);
    }

    @Override protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor,
            BlockPos from, boolean moved) {
        if (level instanceof ServerLevel server && state.is(UtilityBlocks.BREAKER.get()) && state.getValue(LIT)) {
            boolean hold = LoadedBlocks.hasNeighborSignal(server, pos);
            if (state.getValue(OPEN) != hold) updateConnection(level, pos, state.setValue(OPEN, hold));
        }
    }

    @Override public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
            boolean harvest, FluidState fluid) {
        if (state.is(UtilityBlocks.BANK_II.get()) && !player.isCreative()
                && level.getBlockEntity(pos) instanceof BatteryBankEntity bank && bank.stored() > 0) {
            player.displayClientMessage(Component.translatable("utility.exora.bank.drain_first", bank.stored()), true);
            return false;
        }
        return super.onDestroyedByPlayer(state, level, pos, player, harvest, fluid);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!replacement.is(this)) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof UtilityDevice device) device.dropContents();
            level.invalidateCapabilities(pos);
        }
        super.onRemove(state, level, pos, replacement, moved);
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return kind != Kind.SWITCH; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof UtilityDevice device ? device.signal() : 0;
    }
}
