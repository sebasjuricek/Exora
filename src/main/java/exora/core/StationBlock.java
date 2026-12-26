package exora.core;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

@net.neoforged.fml.common.EventBusSubscriber(modid = Exora.MOD_ID)
public final class StationBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public enum Kind implements StringRepresentable {
        FACTORY_DESK, DATA_CABLE, FOLIO_RACK, VEHICLE_WORKS, SECURITY_GATE, WATCH_POST, PULSE_SENTRY, COMMAND_POST, PATROL_DOCK;
        public String getSerializedName() { return name().toLowerCase(Locale.ROOT); }
        boolean bus() { return this == FACTORY_DESK || this == DATA_CABLE || this == FOLIO_RACK; }
    }

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final MapCodec<StationBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            StringRepresentable.fromEnum(Kind::values).fieldOf("type").forGetter(b -> b.kind),
            propertiesCodec()).apply(i, StationBlock::new));
    public final Kind kind;

    public StationBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override protected MapCodec<StationBlock> codec() { return CODEC; }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return rotate(s, m.getRotation(s.getValue(FACING))); }

    @Override public Station newBlockEntity(BlockPos pos, BlockState state) {
        if (kind.bus()) return new exora.computing.FactoryNode(pos, state);
        if (kind == Kind.VEHICLE_WORKS) return new exora.vehicles.VehicleWorks(pos, state);
        return new exora.security.Outpost(pos, state);
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState s, LivingEntity placer, ItemStack stack) {
        if (placer instanceof Player && level.getBlockEntity(pos) instanceof Station station) {
            station.owner = placer.getUUID();
            var charge = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            if (charge != null) station.power.restore(charge.copyTag().getInt("ExoraBuffer"));
            station.setChanged();
        }
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> type) {
        if (level.isClientSide || kind == Kind.DATA_CABLE || kind == Kind.FOLIO_RACK) return null;
        return (world, pos, state, be) -> {
            if ((world.getGameTime() + pos.asLong()) % 10 == 0 && be instanceof Station station)
                station.pulse((ServerLevel) world);
        };
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level l, BlockPos pos, Player p, BlockHitResult hit) {
        if (!l.isClientSide && l.getBlockEntity(pos) instanceof Station station && station.accessible(p))
            station.use(p, p.getMainHandItem());
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @net.neoforged.bus.api.SubscribeEvent
    public static void protect(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event) {
        if (event.getState().getBlock() instanceof StationBlock
                && event.getLevel().getBlockEntity(event.getPos()) instanceof Station station
                && station.owner != null && !station.owns(event.getPlayer()) && !event.getPlayer().hasPermissions(2))
            event.setCanceled(true);
    }

    @Override protected java.util.List<ItemStack> getDrops(BlockState state,
            net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        var drops = super.getDrops(state, params);
        if (params.getOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.BLOCK_ENTITY)
                instanceof Station station && station.power.getEnergyStored() > 0) {
            for (var item : drops) if (item.is(asItem())) {
                var charge = new net.minecraft.nbt.CompoundTag();
                charge.putInt("ExoraBuffer", station.power.getEnergyStored());
                item.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA,
                        net.minecraft.world.item.component.CustomData.of(charge));
                break;
            }
        }
        return drops;
    }

    @Override protected void onRemove(BlockState s, Level l, BlockPos pos, BlockState next, boolean moved) {
        if (!next.is(this) && !l.isClientSide && l.getBlockEntity(pos) instanceof Station station) station.dismantle();
        super.onRemove(s, l, pos, next, moved);
    }

    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext ctx) {
        return switch (kind) {
            case DATA_CABLE -> box(4,4,4,12,12,12);
            case SECURITY_GATE -> s.getValue(LIT) ? box(0,0,0,16,1,16) : box(0,0,0,16,16,16);
            case WATCH_POST -> box(3,0,3,13,16,13);
            case PATROL_DOCK -> box(0,0,0,16,3,16);
            default -> Shapes.block();
        };
    }

    @Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext ctx) {
        if (kind == Kind.SECURITY_GATE && !s.getValue(LIT)) return box(0,0,0,16,24,16);
        return getShape(s, l, pos, ctx);
    }

    @Override protected boolean isSignalSource(BlockState s) { return kind == Kind.WATCH_POST; }
    @Override protected int getSignal(BlockState s, BlockGetter l, BlockPos pos, Direction side) {
        return isSignalSource(s) && s.getValue(LIT) ? 15 : 0;
    }
}
