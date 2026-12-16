package exora.industry;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import exora.core.MachineMenu;
import exora.energy.FluidPipeBlock;
import exora.materials.Petroleum;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static exora.energy.FluidPipeBlock.Connection;

@net.neoforged.fml.common.EventBusSubscriber(modid = "exora")
public class FieldBlock extends HorizontalDirectionalBlock implements EntityBlock, FluidPipeBlock.Terminal {
    public enum Kind implements StringRepresentable {
        PUMP("pumpjack"),
        STILL("field_still"),
        ENGINE("field_engine"),
        TANK("storage_tank"),
        MILL("grease_mill"),
        STATION("transfer_station"),
        STOP("stop_valve"),
        CHECK("check_valve"),
        PRIORITY("priority_valve"),
        METER("flow_meter"),
        CROSS("line_crossing"),
        SWITCH("tank_switch"),
        SEPARATOR("separator"),
        DRESSER("gas_dresser"),
        GAS_ENGINE("gas_engine"),
        DRUM("blend_drum"),
        PROCESSOR("materials_processor"),
        SILO("storage_silo"),
        TOWER("fractionating_tower"),
        MOTOR("motor_generator"),
        DEPOT("fuel_service_port"),
        CONVERTER("residue_converter"),
        DIESEL("station_diesel"),
        GOVERNOR("load_governor"),
        TURBINE("gas_turbine_hall"),
        RELAY("reserve_relay");

        public boolean sensor() { return this == SWITCH || this == RELAY; }

        public boolean process() {
            return this == CONVERTER || this == SEPARATOR || this == DRESSER || this == TOWER || this == DRUM || this == PROCESSOR;
        }
        public boolean generator() {
            return this == ENGINE || this == GAS_ENGINE || this == MOTOR || this == DIESEL || this == TURBINE;
        }
        public boolean storage() { return this == TANK || this == SILO; }

        public boolean inline() {
            return this == STOP || this == CHECK || this == PRIORITY || this == METER || this == CROSS;
        }
        public boolean gathering() { return this == MILL || this == STATION || inline() || sensor(); }
        public boolean powered() {
            return this == MILL || this == STATION || this == PUMP || this == STILL || process();
        }
        public final String id;
        Kind(String id) { this.id = id; }
        @Override
        public String getSerializedName() {
            return id;
        }
        MachineMenu.Layout layout() {
            return switch (this) {
                case MILL -> MachineMenu.Layout.GREASE_MILL;
                case SWITCH, RELAY -> MachineMenu.Layout.SWITCH;
                case STILL, TOWER -> MachineMenu.Layout.STILL;
                case PROCESSOR -> MachineMenu.Layout.MOLD;
                case GOVERNOR -> MachineMenu.Layout.GOVERNOR;
                case CONVERTER -> MachineMenu.Layout.CONVERTER;
                case DRUM -> MachineMenu.Layout.DRUM;
                case TURBINE, DIESEL, MOTOR, DEPOT, SEPARATOR, DRESSER, GAS_ENGINE, SILO -> MachineMenu.Layout.GAS;
                default -> gathering() ? MachineMenu.Layout.LINE : MachineMenu.Layout.FIELD;
            };
        }
    }
    public static final EnumProperty<Petroleum> MEDIUM = EnumProperty.create("medium", Petroleum.class);
    private static final MapCodec<FieldBlock> CODEC = RecordCodecBuilder.mapCodec(i
            -> i.group(StringRepresentable.fromEnum(Kind::values).fieldOf("kind").forGetter(b -> b.kind),
                        propertiesCodec())
                    .apply(i, FieldBlock::make));
    static final EnumProperty<Petroleum> SECOND = EnumProperty.create("across", Petroleum.class);
    private static final class Crossing extends FieldBlock {
        Crossing(Properties p) { super(Kind.CROSS, p); }
        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            super.createBlockStateDefinition(b);
            b.add(SECOND);
        }
    }
    static FieldBlock make(Kind k, Properties p) { return k == Kind.CROSS ? new Crossing(p) : new FieldBlock(k, p); }
    private static final VoxelShape THROUGH_Z = box(4, 4, 0, 12, 12, 16), THROUGH_X = box(0, 4, 4, 16, 12, 12);
    private static final VoxelShape HOUSING = box(4, 4, 5, 12, 16, 11), TRANSVERSE = box(5, 4, 4, 11, 16, 12);
    private static final VoxelShape TALL_Z = Shapes.or(THROUGH_Z, HOUSING), TALL_X = Shapes.or(THROUGH_X, TRANSVERSE);
    private static final VoxelShape BRIDGE = Shapes.or(THROUGH_Z, THROUGH_X, box(3, 10, 3, 13, 16, 13));
    private static final VoxelShape TEE = Shapes.or(THROUGH_Z, THROUGH_X, box(4, 6, 4, 12, 13, 12));
    private static final VoxelShape SENSOR = box(3, 2, 3, 13, 14, 13);

    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        boolean z = s.getValue(FACING).getAxis() == Direction.Axis.Z;
        return switch (kind) {
            case STOP, METER -> z ? TALL_Z : TALL_X;
            case CROSS -> BRIDGE;
            case PRIORITY -> TEE;
            case SWITCH, RELAY -> SENSOR;
            case CHECK -> z ? THROUGH_Z : THROUGH_X;
            default -> super.getShape(s, level, pos, ctx);
        };
    }
    public final Kind kind;
    FieldBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        var defaults = defaultBlockState().setValue(MEDIUM, kind == Kind.MILL ? Petroleum.BOTTOMS : Petroleum.CRUDE);
        registerDefaultState(kind == Kind.CROSS ? defaults.setValue(SECOND, Petroleum.CRUDE) : defaults);
    }
    @Override
    protected MapCodec<FieldBlock> codec() {
        return CODEC;
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, MEDIUM);
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }
    @Override
    protected BlockState rotate(BlockState s, Rotation r) {
        return s.setValue(FACING, r.rotate(s.getValue(FACING)));
    }
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FieldUnit(pos, state);
    }
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide || t != FieldWorks.ENTITY.get()
                ? null
                : (world, pos, state, unit) -> ((FieldUnit) unit).tick((ServerLevel) world);
    }
    @Override
    public Connection connection(BlockState s, Direction side, Fluid fluid) {
        var f = s.getValue(FACING);
        if (kind.process()) return GasProcess.connection(kind, s, side, fluid);
        if (kind == Kind.DEPOT && side == f.getOpposite() && fluid == Petroleum.MOTOR.fluid()) return Connection.INPUT;
        if (kind.gathering()) return Gathering.connection(kind, s, side, fluid);
        if (kind == Kind.ENGINE && side == f.getClockWise() && fluid == Petroleum.FIELD.fluid())
            return Connection.INPUT;
        if (kind == Kind.TANK && fluid == s.getValue(MEDIUM).fluid()) {
            if (side == f) return Connection.OUTPUT;
            if (side == f.getOpposite()) return Connection.INPUT;
        }
        return Connection.NONE;
    }
    @Override
    protected ItemInteractionResult useItemOn(ItemStack item, BlockState s, Level l, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (!item.isEmpty() && !item.is(FieldWorks.CAN.get()))
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (item.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (l.getBlockEntity(pos) instanceof FieldUnit unit && !l.isClientSide)
            unit.direct(player, item, null, hit.getDirection());
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (!l.isClientSide && l.getBlockEntity(pos) instanceof FieldUnit unit) {
            if (kind == Kind.STOP && !p.isShiftKeyDown() && !unit.review && unit.control(p, unit.read(2) * 8))
                l.playSound(null, pos, net.minecraft.sounds.SoundEvents.LEVER_CLICK,
                        net.minecraft.sounds.SoundSource.BLOCKS, .35f, unit.held ? .65f : 1f);
            else
                unit.open(p);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override
    public void setPlacedBy(Level l, BlockPos pos, BlockState s, LivingEntity placer, ItemStack stack) {
        if (!l.isClientSide && l.getBlockEntity(pos) instanceof FieldUnit u) u.placed(placer, stack);
    }
    @Override
    protected void onPlace(BlockState s, Level l, BlockPos pos, BlockState old, boolean moved) {
        WorksSection.changed(l, pos);
    }
    @Override
    protected void onRemove(BlockState s, Level l, BlockPos pos, BlockState next, boolean moved) {
        if (!next.is(this) && !l.isClientSide && l.getBlockEntity(pos) instanceof FieldUnit unit) unit.release();
        WorksSection.changed(l, pos);
        super.onRemove(s, l, pos, next, moved);
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void protect(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent e) {
        if (e.getState().getBlock() instanceof FieldBlock
                && e.getLevel().getBlockEntity(e.getPos()) instanceof FieldUnit u && !u.permitted(e.getPlayer()))
            e.setCanceled(true);
    }
    @Override
    protected List<ItemStack> getDrops(BlockState s, LootParams.Builder params) {
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof FieldUnit unit)
            return List.of(unit.recoveryDrop());
        return List.of(new ItemStack(this));
    }
    @Override
    protected boolean isSignalSource(BlockState s) {
        return kind.sensor();
    }
    @Override
    protected int getSignal(BlockState s, BlockGetter l, BlockPos p, Direction side) {
        return kind.sensor() && side == s.getValue(FACING).getOpposite()
                        && l.getBlockEntity(p) instanceof FieldUnit u && u.line.call()
                ? 15
                : 0;
    }
    @Override
    protected boolean hasAnalogOutputSignal(BlockState s) {
        return kind.storage();
    }
    @Override
    protected int getAnalogOutputSignal(BlockState s, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FieldUnit u ? u.signal() : 0;
    }
}
