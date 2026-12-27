package exora.energy;

import static exora.core.LoadedBlocks.loadedState;

import com.mojang.serialization.MapCodec;
import exora.industry.ElectricPressBlock;
import exora.industry.ProductionBlock;
import exora.industry.FoundryBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A local readout of the signal at the rear terminal. */
public final class StatusIndicatorBlock extends HorizontalDirectionalBlock {
    private static final MapCodec<StatusIndicatorBlock> CODEC = simpleCodec(StatusIndicatorBlock::new);
    static final BooleanProperty LIT = BlockStateProperties.LIT;
    static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class);

    private static final VoxelShape FOOT = box(1, 0, 1, 15, 2, 15);
    private static final VoxelShape CASE = box(2, 2, 2, 14, 13, 14);
    private static final VoxelShape NORTH = Shapes.or(FOOT, CASE, box(3, 3, 0, 13, 12, 2), box(5, 5, 14, 11, 11, 16));
    private static final VoxelShape EAST = Shapes.or(FOOT, CASE, box(14, 3, 3, 16, 12, 13), box(0, 5, 5, 2, 11, 11));
    private static final VoxelShape SOUTH = Shapes.or(FOOT, CASE, box(3, 3, 14, 13, 12, 16), box(5, 5, 0, 11, 11, 2));
    private static final VoxelShape WEST = Shapes.or(FOOT, CASE, box(0, 3, 3, 2, 12, 13), box(14, 5, 5, 16, 11, 11));

    public enum Mode implements StringRepresentable {
        POWER("power", 8), MACHINE("machine", 2), REDSTONE("redstone", 8);

        private final String name;
        private final int interval;

        Mode(String name, int interval) {
            this.name = name;
            this.interval = interval;
        }

        @Override public String getSerializedName() { return name; }
    }

    StatusIndicatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(MODE, Mode.POWER).setValue(LIT, false));
    }

    @Override protected MapCodec<StatusIndicatorBlock> codec() { return CODEC; }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MODE, LIT);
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

    @Override protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> NORTH;
        };
    }

    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState previous, boolean moved) {
        if (!previous.is(this) && level instanceof ServerLevel server) server.scheduleTick(pos, this, 1);
    }

    @Override protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from,
            boolean moved) {
        if (state.getValue(MODE) == Mode.REDSTONE && level instanceof ServerLevel server) {
            BlockState updated = sample(server, pos, state);
            if (updated != state) server.setBlock(pos, updated, Block.UPDATE_CLIENTS);
        }
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState updated = sample(level, pos, state);
        if (updated != state) level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, this, state.getValue(MODE).interval);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (player.isSpectator() || !player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            if (!level.mayInteract(player, pos) || loadedState(server, pos) != state) return InteractionResult.FAIL;
            BlockState selected = player.isShiftKeyDown() || !player.mayBuild() ? state : state.cycle(MODE);
            if (selected != state) ElectricalSound.play(server, pos, ElectricalSound.SELECTOR, .32f);
            Direction rear = state.getValue(FACING).getOpposite();
            BlockState updated = sample(server, pos, selected);
            if (updated != state) server.setBlock(pos, updated, Block.UPDATE_CLIENTS);
            player.displayClientMessage(Component.translatable("indicator.exora.reading",
                    Component.translatable("indicator.exora.mode." + updated.getValue(MODE).getSerializedName()),
                    Component.translatable(loadedState(server, pos.relative(rear)) == null ? "indicator.exora.unloaded"
                            : updated.getValue(LIT) ? "indicator.exora.on" : "indicator.exora.off"),
                    Component.translatable("plan.exora." + rear.getName())), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static BlockState sample(ServerLevel level, BlockPos pos, BlockState state) {
        Direction rear = state.getValue(FACING).getOpposite();
        BlockPos target = pos.relative(rear);
        BlockState input = loadedState(level, target);
        boolean lit = input != null && switch (state.getValue(MODE)) {
            case POWER -> LocalPowerGrid.hasSupply(level, pos, rear);
            case MACHINE -> machineRunning(level, target, input);
            case REDSTONE -> exora.core.LoadedBlocks.hasSignal(level, target, rear);
        };
        return state.setValue(LIT, lit);
    }

    private static boolean machineRunning(ServerLevel level, BlockPos target, BlockState input) {
        return switch (input.getBlock()) {
            case DynamoBlock ignored -> level.getBlockEntity(target) instanceof DynamoEntity dynamo && dynamo.output() > 0;
            case UtilityBlock utility -> (utility.kind() == UtilityBlock.Kind.BANK || utility.kind() == UtilityBlock.Kind.DOCK)
                    && input.getValue(LIT);
            case SteamMachineBlock machine -> machine.kind() != SteamMachineBlock.Kind.VALVE && input.getValue(LIT);
            case ElectricPressBlock ignored -> input.getValue(LIT);
            case ProductionBlock ignored -> input.getValue(LIT);
            case FoundryBlock ignored -> input.getValue(LIT);
            case SupplyBlock ignored -> input.getValue(LIT);
            default -> false;
        };
    }
}
