package exora.energy;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import exora.core.LoadedBlocks;
import exora.core.MachineMenu;
import exora.energy.FluidPipeBlock.Connection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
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
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SteamMachineBlock extends HorizontalDirectionalBlock implements EntityBlock, FluidPipeBlock.Terminal {
    enum Kind implements StringRepresentable {
        BOILER("steam_boiler", MachineMenu.Layout.BOILER), ENGINE("steam_engine", MachineMenu.Layout.ENGINE),
        PUMP("electric_pump", MachineMenu.Layout.PUMP),
        WATER_TANK("water_storage_tank", MachineMenu.Layout.WATER_TANK), VALVE("relief_valve", null);

        private final String id;
        private final MachineMenu.Layout layout;
        Kind(String id, MachineMenu.Layout layout) { this.id = id; this.layout = layout; }
        @Override public String getSerializedName() { return id; }
        MachineMenu.Layout layout() { return layout; }
    }

    private static final MapCodec<SteamMachineBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            StringRepresentable.fromEnum(Kind::values).fieldOf("device").forGetter(SteamMachineBlock::kind),
            propertiesCodec()).apply(instance, SteamMachineBlock::new));
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final VoxelShape PUMP_SHAPE = Shapes.or(box(0, 0, 0, 16, 3, 16), box(2, 3, 2, 14, 13, 14),
            box(5, 13, 5, 11, 16, 11));
    private static final VoxelShape VALVE_SHAPE = Shapes.or(box(4, 0, 4, 12, 3, 12), box(3, 3, 3, 13, 15, 13));
    private static final VoxelShape BOILER_SHAPE = Shapes.or(box(0, 0, 0, 16, 4, 16), box(1, 4, 1, 15, 14, 15),
            box(4, 14, 4, 12, 16, 12));
    private static final VoxelShape TANK_SHAPE = Shapes.or(box(1, 2, 1, 15, 14, 15), box(2, 1, 2, 14, 3, 14),
            box(5, 0, 5, 11, 2, 11), box(3, 14, 3, 13, 15, 13));
    private final Kind kind;

    SteamMachineBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false).setValue(OPEN, false));
    }

    Kind kind() { return kind; }
    @Override protected MapCodec<SteamMachineBlock> codec() { return CODEC; }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT, OPEN);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }
    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override public Connection connection(BlockState state, Direction face, Fluid fluid) {
        boolean rear = face == state.getValue(FACING).getOpposite();
        if (fluid == Fluids.WATER) {
            if (rear && (kind == Kind.BOILER || kind == Kind.WATER_TANK)) return Connection.INPUT;
            if ((kind == Kind.PUMP && face == Direction.UP) || (kind == Kind.WATER_TANK && face == Direction.DOWN))
                return Connection.OUTPUT;
        } else if (fluid == SteamWorks.STEAM.get()) {
            if (kind == Kind.BOILER && face == Direction.UP) return Connection.OUTPUT;
            if (kind == Kind.ENGINE && face == Direction.UP) return Connection.INPUT;
            if (kind == Kind.VALVE && rear) return Connection.OVERFLOW;
        }
        return Connection.NONE;
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (kind) {
            case BOILER -> BOILER_SHAPE;
            case ENGINE -> Shapes.block();
            case WATER_TANK -> TANK_SHAPE;
            case PUMP -> PUMP_SHAPE;
            case VALVE -> VALVE_SHAPE;
        };
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (kind) {
            case BOILER -> new BoilerEntity(pos, state);
            case ENGINE -> new SteamEngineEntity(pos, state);
            case PUMP -> new ElectricPumpEntity(pos, state);
            case WATER_TANK -> new WaterStorageTankEntity(pos, state);
            case VALVE -> null;
        };
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || kind == Kind.VALVE) return null;
        return (world, pos, blockState, entity) -> {
            if (entity instanceof SteamMachineEntity machine) machine.run((ServerLevel) world, blockState);
        };
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        boolean filling = stack.is(Items.WATER_BUCKET);
        boolean draining = kind == Kind.WATER_TANK && stack.is(Items.BUCKET);
        if (player.isSpectator() || (kind != Kind.BOILER && kind != Kind.WATER_TANK) || (!filling && !draining))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level instanceof ServerLevel server) {
            if (!server.mayInteract(player, pos) || player.getItemInHand(hand) != stack || stack.isEmpty())
                return ItemInteractionResult.FAIL;
            var entity = level.getBlockEntity(pos);
            boolean transferred = entity instanceof BoilerEntity boiler && filling && boiler.addBucket();
            if (entity instanceof WaterStorageTankEntity tank) transferred = tank.transferBucket(filling);
            if (transferred) {
                var result = new ItemStack(filling ? Items.BUCKET : Items.WATER_BUCKET);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, result));
                server.playSound(null, pos, filling ? SoundEvents.BUCKET_EMPTY : SoundEvents.BUCKET_FILL,
                        SoundSource.BLOCKS, 0.75F, 1F);
            } else {
                player.displayClientMessage(Component.translatable(
                        filling ? "steam.exora.bucket_full" : "steam.exora.bucket_empty"), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            if (!server.mayInteract(player, pos) || server.getBlockState(pos) != state) return InteractionResult.FAIL;
            if (kind == Kind.VALVE) {
                boolean open = state.getValue(OPEN);
                if (!player.isShiftKeyDown()) {
                    open = !open;
                    level.setBlock(pos, state.setValue(OPEN, open).setValue(LIT, false), Block.UPDATE_CLIENTS);
                    level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.45F, open ? 0.8F : 1.05F);
                }
                boolean locked = LoadedBlocks.hasNeighborSignal(server, pos);
                String label = !open ? "closed" : locked ? "locked"
                        : player.isShiftKeyDown() && state.getValue(LIT) ? "venting" : "open";
                player.displayClientMessage(Component.translatable("steam.exora.valve." + label), true);
            } else if (level.getBlockEntity(pos) instanceof SteamMachineEntity machine) {
                player.openMenu(machine);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moved) {
        if (level instanceof ServerLevel server) {
            if (!replacement.is(this)) {
                if (level.getBlockEntity(pos) instanceof SteamMachineEntity machine) machine.dropContents();
                FluidRoutes.invalidate(server);
            } else if (replacement.getValue(FACING) != state.getValue(FACING)) {
                server.invalidateCapabilities(pos);
                FluidRoutes.invalidate(server);
            }
        }
        super.onRemove(state, level, pos, replacement, moved);
    }

    @Override protected void tick(BlockState state, ServerLevel server, BlockPos pos, RandomSource random) {
        if (kind == Kind.VALVE && state.getValue(LIT))
            server.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_CLIENTS);
    }

    @Override public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (kind == Kind.BOILER && state.getValue(LIT) && random.nextInt(4) == 0) {
            Direction face = state.getValue(FACING);
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5 + face.getStepX() * 0.46,
                    pos.getY() + 0.26, pos.getZ() + 0.5 + face.getStepZ() * 0.46, 0, 0.015, 0);
        }
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) { return kind != Kind.VALVE; }
    @Override protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SteamMachineEntity machine ? machine.signal() : 0;
    }
}
