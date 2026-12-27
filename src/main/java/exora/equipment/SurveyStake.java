package exora.equipment;

import com.mojang.serialization.MapCodec;
import exora.worlds.Reserves;
import exora.worlds.Reserves.Site;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class SurveyStake extends Block implements EntityBlock {
    private static final IntegerProperty BEARING = IntegerProperty.create("bearing", 0, 7);
    SurveyStake(Properties p) { super(p); }
    @Override
    protected MapCodec<SurveyStake> codec() {
        return simpleCodec(SurveyStake::new);
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(BEARING);
    }
    @Override
    protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return box(5, 0, 5, 11, 16, 11);
    }
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Marker(pos, state);
    }
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!(placer instanceof Player p) || level.isClientSide
                || !(level.getBlockEntity(pos) instanceof Marker marker))
            return;
        for (var item : p.getInventory().items)
            if (copy(level, pos, state, marker, item, p)) return;
        copy(level, pos, state, marker, p.getOffhandItem(), p);
    }
    private boolean copy(Level level, BlockPos pos, BlockState state, Marker marker, ItemStack scanner, Player player) {
        if (!scanner.is(SurveyKit.SCANNER.get()) || !ScannerItem.data(scanner).contains("pin")) return false;
        var reserves = Reserves.of((ServerLevel) level);
        marker.pin = ScannerItem.resolve(reserves, ScannerItem.data(scanner));
        if (marker.pin == null) return false;
        marker.setChanged();
        level.setBlockAndUpdate(pos, state.setValue(BEARING, ScannerItem.bearing(pos, marker.pin)));
        player.displayClientMessage(marker.label(), true);
        return true;
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos pos, Player p, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Marker marker)
            p.displayClientMessage(marker.label(), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    public static final class Marker extends BlockEntity {
        private Site pin;
        Marker(BlockPos pos, BlockState state) { super(SurveyKit.MARKER.get(), pos, state); }
        Component label() {
            return pin == null
                    ? Component.translatable("survey.exora.none")
                    : ScannerItem.pin(pin).copy().append(" · " + Math.round(pin.distance(worldPosition)) + " m");
        }
        @Override
        protected void saveAdditional(CompoundTag n, HolderLookup.Provider r) {
            if (pin != null) n.put("pin", pin.tag());
        }
        @Override
        protected void loadAdditional(CompoundTag n, HolderLookup.Provider r) {
            pin = n.contains("pin") ? Site.read(n.getCompound("pin")) : null;
        }
    }
}
