package exora.logistics;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import exora.core.LoadedBlocks;
import exora.industry.FoundryEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class HandlingBlock extends HorizontalDirectionalBlock implements EntityBlock {
    enum Kind implements StringRepresentable {
        BELT("belt_conveyor"), GATE("filter_gate"), CRATE("buffer_crate"), CONTROLLER("industrial_controller");

        static final com.mojang.serialization.Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
        private final String id;
        Kind(String id) { this.id = id; }
        @Override public String getSerializedName() { return id; }
    }

    private static final MapCodec<HandlingBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Kind.CODEC.fieldOf("kind").forGetter(block -> block.kind), propertiesCodec()).apply(instance, HandlingBlock::create));
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape DECK = box(0, 0, 0, 16, 10, 16);
    private final Kind kind;

    public static final BooleanProperty RESERVED = BooleanProperty.create("reserved");

    static HandlingBlock create(Kind kind, Properties properties) {
        return kind == Kind.CRATE ? new Crate(properties) : new HandlingBlock(kind, properties);
    }

    private static final class Crate extends HandlingBlock {
        Crate(Properties properties) {
            super(Kind.CRATE, properties);
            registerDefaultState(defaultBlockState().setValue(RESERVED, false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(RESERVED);
        }
    }

    private HandlingBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    private boolean transport() { return kind == Kind.BELT || kind == Kind.GATE; }
    @Override protected MapCodec<HandlingBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction aim = context.getHorizontalDirection();
        return defaultBlockState().setValue(FACING, transport() ? aim : aim.getOpposite());
    }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }
    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return transport() ? DECK : Shapes.block();
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (kind) {
            case BELT, GATE -> new ConveyorEntity(pos, state);
            case CRATE -> new BufferCrateEntity(pos, state);
            case CONTROLLER -> null;
        };
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != Handling.CONVEYOR.get() ? null
                : (world, pos, current, entity) -> ((ConveyorEntity) entity).run((ServerLevel) world);
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isSpectator()) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!transport() || held.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ConveyorEntity belt)
            belt.use(player, held);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            if (kind == Kind.CONTROLLER) inspect(server, pos, state, player);
            else if (server.getBlockEntity(pos) instanceof BufferCrateEntity crate) crate.use(player);
            else if (server.getBlockEntity(pos) instanceof ConveyorEntity belt) belt.use(player, ItemStack.EMPTY);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static void click(Level level, BlockPos pos, boolean set) {
        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.35F, set ? 0.7F : 1.1F);
    }

    // Local, read-only totals. A hold uses each neighbor's ordinary redstone interlock.
    private static void inspect(ServerLevel server, BlockPos pos, BlockState state, Player player) {
        if (player.isShiftKeyDown()) {
            state = state.cycle(LIT);
            server.setBlockAndUpdate(pos, state);
            server.playSound(null, pos, Handling.HOLD.get(), SoundSource.BLOCKS, .4F, state.getValue(LIT) ? .88F : 1.16F);
        }
        var mode = Component.translatable(state.getValue(LIT) ? "handling.exora.hold" : "handling.exora.run");
        var counts = totals(server, pos);
        player.displayClientMessage(Component.translatable("handling.exora.controller", mode, counts.machines,
                counts.batches, counts.used, counts.slots), true);
    }

    record Totals(int machines, long batches, int used, int slots) {}

    static Totals totals(ServerLevel server, BlockPos pos) {
        int machines = 0, used = 0, slots = 0;
        long batches = 0;
        for (Direction side : Direction.values()) {
            BlockPos adjacent = pos.relative(side);
            if (LoadedBlocks.loadedState(server, adjacent) == null) continue;
            var entity = server.getBlockEntity(adjacent);
            if (entity instanceof FoundryEntity machine) {
                machines++;
                batches += machine.completedBatches();
            } else if (entity instanceof BufferCrateEntity crate) {
                slots += crate.getContainerSize();
                for (int i = 0; i < crate.getContainerSize(); i++) if (!crate.getItem(i).isEmpty()) used++;
            }
        }
        return new Totals(machines, batches, used, slots);
    }

    @Override protected boolean isSignalSource(BlockState state) { return kind == Kind.CONTROLLER; }
    @Override protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return kind == Kind.CONTROLLER && state.getValue(LIT) ? 15 : 0;
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return kind != Kind.CONTROLLER; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        var entity = level.getBlockEntity(pos);
        if (entity instanceof BufferCrateEntity crate) return AbstractContainerMenu.getRedstoneSignalFromContainer(crate);
        return entity instanceof ConveyorEntity belt && !belt.cargo().isEmpty() ? 15 : 0;
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (!level.isClientSide && !replacement.is(this)) {
            var entity = level.getBlockEntity(pos);
            if (entity instanceof BufferCrateEntity crate) Containers.dropContents(level, pos, crate);
            else if (entity instanceof ConveyorEntity belt) belt.dropContents();
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, replacement, moved);
    }
}
