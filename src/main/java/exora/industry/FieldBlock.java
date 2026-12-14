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
import static exora.energy.FluidPipeBlock.Connection;

@net.neoforged.fml.common.EventBusSubscriber(modid = "exora")
public final class FieldBlock extends HorizontalDirectionalBlock implements EntityBlock, FluidPipeBlock.Terminal {
    public enum Kind implements StringRepresentable {
        PUMP("pumpjack"),
        STILL("field_still"),
        ENGINE("field_engine"),
        TANK("storage_tank");
        public final String id;
        Kind(String id) { this.id = id; }
        @Override
        public String getSerializedName() {
            return id;
        }
        MachineMenu.Layout layout() { return this == STILL ? MachineMenu.Layout.STILL : MachineMenu.Layout.FIELD; }
    }
    public static final EnumProperty<Petroleum> MEDIUM = EnumProperty.create("medium", Petroleum.class);
    private static final MapCodec<FieldBlock> CODEC = RecordCodecBuilder.mapCodec(i
            -> i.group(StringRepresentable.fromEnum(Kind::values).fieldOf("kind").forGetter(b -> b.kind),
                        propertiesCodec())
                    .apply(i, FieldBlock::new));
    public final Kind kind;
    FieldBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(MEDIUM, Petroleum.CRUDE));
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
        if (!l.isClientSide && l.getBlockEntity(pos) instanceof FieldUnit unit) unit.open(p);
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
    protected boolean hasAnalogOutputSignal(BlockState s) {
        return kind == Kind.TANK;
    }
    @Override
    protected int getAnalogOutputSignal(BlockState s, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FieldUnit u ? u.signal() : 0;
    }
}
