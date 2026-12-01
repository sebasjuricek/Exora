package exora.industry;

import exora.core.machine.AbstractMachineEntity;
import exora.core.machine.MachineStatus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The shared work cycle of the powered machines: reserve the inputs once, spend FE until the job's
 * full cost is covered, then commit every output together or wait for room.
 */
public abstract class ProcessingMachineEntity extends AbstractMachineEntity {
    /** Energy spent per tick while a job runs; also the machine's peak draw. */
    private final int rate;

    protected record Job(List<ItemStack> reserved, List<ItemStack> results, int total) {}

    private Job job;

    protected ProcessingMachineEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
            exora.core.machine.MachineKind kind, int capacity, int rate) {
        super(type, pos, state, kind, capacity, rate, 0);
        this.rate = rate;
    }

    public int rate() {
        return rate;
    }

    protected Job job() {
        return job;
    }

    protected void beginJob(List<ItemStack> reserved, List<ItemStack> results, int total) {
        job = new Job(List.copyOf(reserved), List.copyOf(results), Math.max(1, total));
        progress = 0;
        setChanged();
    }

    @Override
    public int required() {
        return job == null ? 0 : job.total();
    }

    @Override
    protected void tickMachine() {
        if (job == null) {
            startJob();
            if (job == null) return;
        }
        if (!hasOutputRoom()) return;
        int remaining = job.total() - progress;
        if (remaining <= 0) {
            commit();
            return;
        }
        int spend = Math.min(rate, Math.min(remaining, energy().getEnergyStored()));
        if (spend <= 0) return;
        energy().drainInternal(spend);
        progress += spend;
        setChanged();
        if (progress >= job.total()) commit();
    }

    /** Called when no job is active; reserve stock and set the job or leave it empty. */
    protected abstract void startJob();

    private void commit() {
        if (!hasOutputRoom()) return;
        List<Integer> outputs = outputSlots();
        for (int index = 0; index < job.results().size() && index < outputs.size(); index++) {
            ItemStack result = job.results().get(index);
            ItemStack current = getItem(outputs.get(index));
            if (current.isEmpty()) {
                setItem(outputs.get(index), result.copy());
            } else if (ItemStack.isSameItemSameComponents(current, result)
                    && current.getCount() + result.getCount() <= current.getMaxStackSize()) {
                current.grow(result.getCount());
                setChanged();
            }
        }
        job = null;
        progress = 0;
        setChanged();
    }

    protected boolean hasOutputRoom() {
        if (job == null) return false;
        List<Integer> outputs = outputSlots();
        if (job.results().size() > outputs.size()) return false;
        for (int index = 0; index < job.results().size(); index++) {
            ItemStack result = job.results().get(index);
            ItemStack current = getItem(outputs.get(index));
            if (current.isEmpty()) continue;
            if (!ItemStack.isSameItemSameComponents(current, result)) return false;
            if (current.getCount() + result.getCount() > current.getMaxStackSize()) return false;
        }
        return true;
    }

    protected List<Integer> outputSlots() {
        List<Integer> outputs = new ArrayList<>();
        for (int slot = 0; slot < kind().slotCount(); slot++) {
            if (kind().isOutput(slot)) outputs.add(slot);
        }
        return outputs;
    }

    /** @return whether {@code result} would fit in {@code slot} without displacing other stock. */
    protected boolean hasRoomFor(int slot, ItemStack result) {
        ItemStack current = getItem(slot);
        if (current.isEmpty()) return true;
        return ItemStack.isSameItemSameComponents(current, result)
                && current.getCount() + result.getCount() <= current.getMaxStackSize();
    }

    @Override
    protected MachineStatus resolveStatus() {
        if (job != null) {
            if (!hasOutputRoom()) return MachineStatus.OUTPUT_BLOCKED;
            return energy().isEmpty() ? MachineStatus.NO_POWER : MachineStatus.WORKING;
        }
        return idleStatus();
    }

    /** @return the status to report when no job is reserved. */
    protected abstract MachineStatus idleStatus();

    @Override
    public boolean canCancel() {
        return job != null;
    }

    @Override
    public void cancel(net.minecraft.world.entity.player.Player player) {
        if (job == null) return;
        for (ItemStack stack : job.reserved()) {
            if (!player.getInventory().add(stack)) player.drop(stack, false);
        }
        job = null;
        progress = 0;
        setChanged();
    }

    @Override
    protected void dropContents() {
        if (job != null) {
            for (ItemStack stack : job.reserved()) dropItem(stack);
            job = null;
            progress = 0;
        }
        super.dropContents();
    }

    @Override
    protected void saveMachine(CompoundTag tag, HolderLookup.Provider registries) {
        if (job == null) return;
        CompoundTag active = new CompoundTag();
        active.put("Reserved", writeStacks(job.reserved(), registries));
        active.put("Results", writeStacks(job.results(), registries));
        active.putInt("Total", job.total());
        tag.put("Job", active);
    }

    @Override
    protected void loadMachine(CompoundTag tag, HolderLookup.Provider registries) {
        job = null;
        progress = 0;
        if (!tag.contains("Job")) return;
        CompoundTag active = tag.getCompound("Job");
        job = new Job(readStacks(active.getList("Reserved", Tag.TAG_COMPOUND), registries),
                readStacks(active.getList("Results", Tag.TAG_COMPOUND), registries), active.getInt("Total"));
        progress = tag.getInt("Progress");
    }

    private static ListTag writeStacks(List<ItemStack> stacks, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (ItemStack stack : stacks) list.add(stack.save(registries));
        return list;
    }

    private static List<ItemStack> readStacks(ListTag list, HolderLookup.Provider registries) {
        List<ItemStack> stacks = new ArrayList<>();
        for (int index = 0; index < list.size(); index++) {
            stacks.add(ItemStack.parseOptional(registries, list.getCompound(index)));
        }
        return stacks;
    }
}
