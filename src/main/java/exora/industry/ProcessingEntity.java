package exora.industry;

import exora.energy.LocalPowerGrid;
import exora.energy.PowerBuffer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/** Shared powered process: reserve one input set, spend FE, then commit one result. */
public abstract class ProcessingEntity extends BlockEntity {
    public static final int MAX_ENERGY = 32767;

    protected record Match(ItemStack result, int energy, int[] inputs) {}
    private record Job(List<ItemStack> inputs, ItemStack result, int needed) {}

    private final ProcessingKind kind;
    protected final ItemStackHandler slots;
    private final IItemHandler feed;
    private final RangedWrapper output;
    private final PowerBuffer energy;
    private Job job;
    private int spent;
    private int runningRate;
    private int selected;
    private boolean loading;

    protected ProcessingEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ProcessingKind kind) {
        super(type, pos, state);
        this.kind = kind;
        this.slots = new ItemStackHandler(kind.inputCount() + 1) {
            @Override public boolean isItemValid(int slot, ItemStack stack) {
                return slot < kind.inputCount() && !stack.isEmpty() && accepts(slot, stack);
            }
            @Override protected void onContentsChanged(int slot) { inventoryChanged(); }
        };
        this.feed = new RangedWrapper(slots, 0, kind.inputCount()) {
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        };
        this.output = new RangedWrapper(slots, kind.inputCount(), kind.inputCount() + 1) {
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        };
        this.energy = new PowerBuffer(kind.capacity(), kind.rate(), 0,
                () -> level == null ? 0L : level.getGameTime(), this::markProgressChanged);
    }

    public ProcessingKind kind() { return kind; }
    public ItemStackHandler slots() { return slots; }
    IItemHandler feedPort() { return feed; }
    RangedWrapper outputPort() { return output; }

    protected abstract boolean accepts(int slot, ItemStack stack);
    protected abstract List<Match> matches();

    protected Match findMatch() {
        List<Match> all = matches();
        return all.isEmpty() ? null : all.get(Math.floorMod(selected, all.size()));
    }

    public int matchCount() { return matches().size(); }
    public int selected() {
        int count = matchCount();
        return count == 0 ? 0 : Math.floorMod(selected, count);
    }

    public void cycleRecipe(int delta) {
        if (job != null) return;
        int count = matchCount();
        if (count == 0) return;
        selected = Math.floorMod(selected + delta, count);
        setChanged();
    }

    public int cost() {
        if (job != null) return job.needed;
        Match match = findMatch();
        return match == null ? 0 : match.energy;
    }

    ItemStack preview() {
        if (job != null) return job.result.copy();
        Match match = findMatch();
        return match == null ? ItemStack.EMPTY : match.result.copy();
    }

    void inventoryChanged() { if (!loading) setChanged(); }

    public int spent() { return spent; }
    public int needed() { return job == null ? 0 : job.needed; }
    public int stored() { return energy.getEnergyStored(); }
    public int signal() {
        ItemStack out = slots.getStackInSlot(kind.inputCount());
        return out.isEmpty() ? 0 : 1 + 14 * out.getCount() / out.getMaxStackSize();
    }

    private Direction rear() { return getBlockState().getValue(ProcessingBlock.FACING).getOpposite(); }
    IEnergyStorage energyPort(Direction side) { return side == rear() ? rearPort : null; }

    private final IEnergyStorage rearPort = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) {
            return energy.receiveEnergy(Math.min(amount, demand()), simulate);
        }
        @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return stored(); }
        @Override public int getMaxEnergyStored() { return kind.capacity(); }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return true; }
    };

    private int demand() {
        if (job != null) return hasRoom(job.result) ? Math.max(0, job.needed - spent - stored()) : 0;
        Match match = findMatch();
        return match != null && !paused() && hasRoom(match.result) ? Math.max(0, match.energy - stored()) : 0;
    }

    public ProcessingCondition condition() {
        if (job == null) {
            if (!hasAnyInput()) return signal() > 0 ? ProcessingCondition.OUTPUT : ProcessingCondition.EMPTY;
            Match match = findMatch();
            if (match == null) return ProcessingCondition.INVALID;
            if (paused()) return ProcessingCondition.PAUSED;
            if (!hasRoom(match.result)) return ProcessingCondition.BLOCKED;
        } else if (!hasRoom(job.result)) return ProcessingCondition.BLOCKED;
        if (runningRate == kind.rate()) return ProcessingCondition.WORKING;
        if (runningRate > 0) return ProcessingCondition.LIMITED;
        if (stored() > 0) return ProcessingCondition.READY;
        if (level instanceof ServerLevel server && LocalPowerGrid.exceedsLimit(server, worldPosition.relative(rear())))
            return ProcessingCondition.CIRCUIT_LIMIT;
        return ProcessingCondition.NO_POWER;
    }

    private boolean paused() { return level != null && level.hasNeighborSignal(worldPosition); }
    private boolean hasAnyInput() {
        for (int slot = 0; slot < kind.inputCount(); slot++) if (!slots.getStackInSlot(slot).isEmpty()) return true;
        return false;
    }
    private boolean hasRoom(ItemStack result) {
        ItemStack out = slots.getStackInSlot(kind.inputCount());
        return (out.isEmpty() || ItemStack.isSameItemSameComponents(out, result))
                && out.getCount() + result.getCount() <= Math.min(slots.getSlotLimit(kind.inputCount()), result.getMaxStackSize());
    }

    void run(ServerLevel server, BlockState state) {
        runningRate = 0;
        process(server);
        boolean active = runningRate > 0;
        if (state.getValue(ProcessingBlock.LIT) != active)
            server.setBlock(worldPosition, state.setValue(ProcessingBlock.LIT, active), Block.UPDATE_CLIENTS);
    }

    private void process(ServerLevel server) {
        if (job == null) {
            if (paused()) return;
            Match match = findMatch();
            if (match == null || !hasRoom(match.result)) return;
            pullIfNeeded(server);
            if (stored() == 0) return;
            List<ItemStack> reserved = new ArrayList<>(match.inputs.length);
            for (int slot : match.inputs) reserved.add(slots.getStackInSlot(slot).copyWithCount(1));
            job = new Job(List.copyOf(reserved), match.result.copy(), match.energy);
            for (int slot : match.inputs) slots.extractItem(slot, 1, false);
        } else {
            if (!hasRoom(job.result)) return;
            pullIfNeeded(server);
        }

        runningRate = energy.spend(Math.min(kind.rate(), job.needed - spent));
        spent += runningRate;
        if (spent < job.needed) return;
        ItemStack out = slots.getStackInSlot(kind.inputCount());
        slots.setStackInSlot(kind.inputCount(), job.result.copyWithCount(out.getCount() + job.result.getCount()));
        job = null;
        spent = 0;
    }

    private void pullIfNeeded(ServerLevel server) {
        if (stored() >= kind.rate()) return;
        int room = rearPort.receiveEnergy(kind.rate() - stored(), true);
        if (room > 0) energy.receiveEnergy(LocalPowerGrid.pullExternal(server, worldPosition, rear(), room), false);
    }

    private void markProgressChanged() {
        if (level instanceof ServerLevel server) server.blockEntityChanged(worldPosition);
    }

    void dropContents() {
        for (int slot = 0; slot < slots.getSlots(); slot++) drop(slots.getStackInSlot(slot));
        if (job != null) for (ItemStack stack : job.inputs) drop(stack);
    }

    private void drop(ItemStack stack) {
        if (!stack.isEmpty())
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack.copy());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", slots.serializeNBT(registries));
        tag.putInt("Energy", stored());
        tag.putInt("Selected", selected);
        if (job == null) return;
        CompoundTag active = new CompoundTag();
        ListTag inputs = new ListTag();
        for (ItemStack stack : job.inputs) inputs.add(stack.saveOptional(registries));
        active.put("Inputs", inputs);
        active.put("Result", job.result.saveOptional(registries));
        active.putInt("Needed", job.needed);
        active.putInt("Spent", spent);
        tag.put("Job", active);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loading = true;
        try { slots.deserializeNBT(registries, tag.getCompound("Inventory")); }
        finally { loading = false; }
        energy.restore(tag.getInt("Energy"));
        selected = Math.max(0, tag.getInt("Selected"));
        CompoundTag active = tag.getCompound("Job");
        ListTag inputsTag = active.getList("Inputs", Tag.TAG_COMPOUND);
        List<ItemStack> inputs = new ArrayList<>();
        for (int i = 0; i < inputsTag.size(); i++) {
            ItemStack stack = ItemStack.parseOptional(registries, inputsTag.getCompound(i));
            if (!stack.isEmpty()) inputs.add(stack.copyWithCount(1));
        }
        ItemStack result = ItemStack.parseOptional(registries, active.getCompound("Result"));
        int needed = active.getInt("Needed");
        job = inputs.isEmpty() || result.isEmpty() || needed < 1 || needed > MAX_ENERGY
                ? null : new Job(List.copyOf(inputs), result, needed);
        spent = job == null ? 0 : Math.clamp(active.getInt("Spent"), 0, needed);
    }
}
