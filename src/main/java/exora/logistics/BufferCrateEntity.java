package exora.logistics;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

final class BufferCrateEntity extends BaseContainerBlockEntity {
    private NonNullList<ItemStack> items = NonNullList.withSize(18, ItemStack.EMPTY);
    private boolean keepOne;

    // The reserve applies only to automation. The menu always exposes the real last item.
    final IItemHandler port = new InvWrapper(this) {
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            int available = getItem(slot).getCount() - (keepOne ? 1 : 0);
            return amount <= 0 || available <= 0 || isRemoved() ? ItemStack.EMPTY
                    : super.extractItem(slot, Math.min(amount, available), simulate);
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return isRemoved() ? stack : super.insertItem(slot, stack, simulate);
        }
    };

    BufferCrateEntity(BlockPos pos, BlockState state) { super(Handling.CRATE.get(), pos, state); }

    void use(Player player) {
        if (!player.isShiftKeyDown()) {
            if (player.openMenu(this).isPresent())
                level.playSound(null, worldPosition, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.35F, 0.86F);
        } else if (canOpen(player)) {
            keepOne = !keepOne;
            setChanged();
            HandlingBlock.click(level, worldPosition, keepOne);
            player.displayClientMessage(Component.translatable(keepOne ?
                    "handling.exora.reserve_on" : "handling.exora.reserve_off"), true);
        }
    }

    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
    @Override public Component getDisplayName() {
        return keepOne ? Component.translatable("handling.exora.reserve_title", getName()) : getName();
    }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new ChestMenu(MenuType.GENERIC_9x2, id, inventory, this, 2);
    }
    @Override public int getContainerSize() { return items.size(); }
    @Override protected NonNullList<ItemStack> getItems() { return items; }
    @Override protected void setItems(NonNullList<ItemStack> items) { this.items = items; }

    @Override public void onLoad() {
        super.onLoad();
        // Old worlds store KeepOne in the inventory record alone.
        indicators();
    }

    @Override public void setChanged() {
        super.setChanged();
        indicators();
    }

    private void indicators() {
        if (level == null || level.isClientSide || isRemoved() || level.getBlockEntity(worldPosition) != this) return;
        boolean full = AbstractContainerMenu.getRedstoneSignalFromContainer(this) == 15;
        BlockState state = getBlockState();
        var next = state.setValue(HandlingBlock.LIT, full).setValue(HandlingBlock.RESERVED, keepOne);
        if (next != state) level.setBlock(worldPosition, next, Block.UPDATE_CLIENTS);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putBoolean("KeepOne", keepOne);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
        keepOne = tag.getBoolean("KeepOne");
    }
}
