package exora.core.machine;

import exora.energy.EnergyPort;
import exora.energy.EnergyStore;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared machine state: a sided inventory, an electrical buffer, a work counter and the status the
 * menu reports. Everything here is owned by the logical server; the client only receives the menu
 * snapshot and the displayed stock.
 */
public abstract class AbstractMachineEntity extends BlockEntity
        implements WorldlyContainer, MachineContainer, EnergyPort {
    private final MachineKind kind;
    private final NonNullList<ItemStack> items;
    private final EnergyStore energy;
    private final int[] inputSlots;
    private final int[] outputSlots;
    protected int progress;

    protected AbstractMachineEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineKind kind,
            int capacity, int maxReceive, int maxExtract) {
        super(type, pos, state);
        this.kind = kind;
        this.items = NonNullList.withSize(kind.slotCount(), ItemStack.EMPTY);
        this.energy = new EnergyStore(capacity, maxReceive, maxExtract).onChange(this::energyChanged);
        List<Integer> inputs = new ArrayList<>();
        List<Integer> outputs = new ArrayList<>();
        for (int slot = 0; slot < kind.slotCount(); slot++) {
            (kind.isOutput(slot) ? outputs : inputs).add(slot);
        }
        this.inputSlots = inputs.stream().mapToInt(Integer::intValue).toArray();
        this.outputSlots = outputs.stream().mapToInt(Integer::intValue).toArray();
    }

    public MachineKind kind() {
        return kind;
    }

    public EnergyStore energy() {
        return energy;
    }

    @Override
    public int energyStored() {
        return energy.getEnergyStored();
    }

    @Override
    public int energyCapacity() {
        return energy.getMaxEnergyStored();
    }

    @Override
    public int progress() {
        return progress;
    }

    /** @return the work the current job needs; machines without a job cycle report none. */
    @Override
    public int required() {
        return 0;
    }

    /** @return whether a neighbour block holds new work back without clearing an active job. */
    public boolean paused() {
        return level != null && level.hasNeighborSignal(worldPosition);
    }

    public void serverTick() {
        if (level == null || level.isClientSide || paused()) return;
        tickMachine();
    }

    protected abstract void tickMachine();

    protected abstract MachineStatus resolveStatus();

    @Override
    public MachineStatus status() {
        if (paused()) return MachineStatus.PAUSED;
        return resolveStatus();
    }

    /** Machines may override to accept stock; output slots always refuse placement. */
    @Override
    public boolean canPlaceIn(int slot, ItemStack stack) {
        return !kind.isOutput(slot);
    }

    @Override
    public boolean connectsEnergy(Direction side) {
        return true;
    }

    protected void energyChanged() {
        setChanged();
    }

    protected void inventoryChanged() {
        setChanged();
    }

    protected void dropContents() {
        if (level != null) Containers.dropContents(level, worldPosition, items);
        clearContent();
    }

    protected void dropItem(ItemStack stack) {
        if (level != null && !stack.isEmpty()) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Progress", progress);
        saveMachine(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.clear();
        ContainerHelper.loadAllItems(tag, items, registries);
        energy.setEnergy(tag.getInt("Energy"));
        progress = tag.getInt("Progress");
        loadMachine(tag, registries);
    }

    protected void saveMachine(CompoundTag tag, HolderLookup.Provider registries) {}

    protected void loadMachine(CompoundTag tag, HolderLookup.Provider registries) {}

    // WorldlyContainer: inputs from any face but the bottom, outputs only from the bottom.
    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? outputSlots : inputSlots;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return canPlaceIn(slot, stack);
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side != Direction.DOWN && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.DOWN && kind.isOutput(slot);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        inventoryChanged();
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack taken = ContainerHelper.removeItem(items, slot, count);
        if (!taken.isEmpty()) inventoryChanged();
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        items.clear();
        inventoryChanged();
    }
}
