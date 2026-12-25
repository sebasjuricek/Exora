package exora.industry;

import exora.core.LoadedBlocks;
import exora.core.MachineInventory;
import exora.energy.ElectricalSound;
import exora.energy.LocalPowerGrid;
import exora.energy.PowerBuffer;
import exora.energy.RearPort;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public final class ElectricPressEntity extends BlockEntity {
    public static final int RATE = 16;
    public static final int CAPACITY = 640;
    static final int INPUT = 0;
    static final int OUTPUT = 1;
    static final int FITTING = 2;
    public enum Condition {
        EMPTY, READY, WORKING, NO_POWER, LIMITED, BLOCKED, PAUSED, OUTPUT, INVALID, CIRCUIT_LIMIT,
        DISCONNECTED, MISSING_INPUT
    }

    private record Job(ItemStack blank, ItemStack fitting, ItemStack result, int needed, ResourceLocation id) {}
    private Job job;
    private int spent;
    private int runningRate;
    private boolean limited;
    private boolean loading;
    private long sampleTime;
    private int sampleSpent, sampleCost, sampleRate;
    private ItemStack display = ItemStack.EMPTY;

    private final PowerBuffer energy = new PowerBuffer(CAPACITY, RATE, 0,
            () -> level == null ? 0L : level.getGameTime(), this::markProgressChanged);
    private final IEnergyStorage rearPort = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) {
            return isRemoved() ? 0 : energy.receiveEnergy(Math.min(amount, demand()), simulate);
        }
        @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return stored(); }
        @Override public int getMaxEnergyStored() { return CAPACITY; }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return true; }
    };
    private final RearPort terminal = new RearPort(this, rearPort);
    private final ItemStackHandler slots = new MachineInventory(3) {
        @Override public boolean isItemValid(int slot, ItemStack stack) { return accepts(slot, stack); }
        @Override protected void onContentsChanged(int slot) { inventoryChanged(slot); }
    };
    private final IItemHandler feed = new IItemHandler() {
        private int slot(int slot) {
            return switch (slot) {
                case 0 -> INPUT;
                case 1 -> FITTING;
                default -> throw new IndexOutOfBoundsException(slot);
            };
        }
        @Override public int getSlots() { return 2; }
        @Override public ItemStack getStackInSlot(int slot) { return slots.getStackInSlot(slot(slot)); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return installed() ? slots.insertItem(slot(slot), stack, simulate) : stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return slots.getSlotLimit(slot(slot)); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slots.isItemValid(slot(slot), stack); }
    };
    private final IItemHandler output = new IItemHandler() {
        @Override public int getSlots() { return 1; }
        @Override public ItemStack getStackInSlot(int slot) {
            return slot == 0 && installed() ? slots.getStackInSlot(OUTPUT) : ItemStack.EMPTY;
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 0 && installed() && amount > 0 ? slots.extractItem(OUTPUT, amount, simulate) : ItemStack.EMPTY;
        }
        @Override public int getSlotLimit(int slot) { return slots.getSlotLimit(OUTPUT); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return false; }
    };

    private boolean installed() {
        return !isRemoved() && level instanceof ServerLevel server
                && LoadedBlocks.loadedState(server, worldPosition) != null && server.getBlockEntity(worldPosition) == this;
    }

    public ElectricPressEntity(BlockPos pos, BlockState state) { super(ElectricalMachines.PRESS_ENTITY.get(), pos, state); }

    private boolean accepts(int slot, ItemStack stack) {
        if (stack.isEmpty() || level == null || slot == OUTPUT) return false;
        return level.getRecipeManager().getAllRecipesFor(ElectricalMachines.PRESSING.get()).stream()
                .anyMatch(holder -> slot == INPUT ? holder.value().ingredient().test(stack)
                        : !holder.value().fitting().isEmpty() && holder.value().fitting().test(stack));
    }

    private RecipeHolder<ElectricPressRecipe> recipe() {
        if (level == null || slots.getStackInSlot(INPUT).isEmpty()) return null;
        var input = new ElectricPressRecipe.Input(slots.getStackInSlot(INPUT), slots.getStackInSlot(FITTING));
        RecipeHolder<ElectricPressRecipe> basic = null;
        for (var holder : level.getRecipeManager().getAllRecipesFor(ElectricalMachines.PRESSING.get())) {
            if (!holder.value().matches(input, level)) continue;
            if (!holder.value().fitting().isEmpty()) return holder;
            if (basic == null) basic = holder;
        }
        return basic;
    }

    ItemStackHandler slots() { return slots; }
    IItemHandler feedPort() { return feed; }
    IItemHandler outputPort() { return output; }
    private Direction rear() { return getBlockState().getValue(ElectricPressBlock.FACING).getOpposite(); }

    IEnergyStorage energyPort(Direction side) {
        return terminal.get(side);
    }

    void inventoryChanged(int slot) {
        if (loading) return;
        setChanged();
        if (slot == INPUT && job == null) publishStock();
    }

    private void markProgressChanged() {
        if (level instanceof ServerLevel server) server.blockEntityChanged(worldPosition);
    }

    private int demand() {
        if (job != null) return hasRoom(job.result) ? Math.max(0, job.needed - spent - stored()) : 0;
        var recipe = recipe();
        return recipe != null && !paused() && hasRoom(recipe.value().result()) ? Math.max(0, recipe.value().energy() - stored()) : 0;
    }

    int signal() {
        ItemStack stack = slots.getStackInSlot(OUTPUT);
        return stack.isEmpty() ? 0 : 1 + 14 * stack.getCount() / stack.getMaxStackSize();
    }

    public Condition condition() {
        if (job == null) {
            ItemStack input = slots.getStackInSlot(INPUT);
            if (input.isEmpty()) return signal() > 0 ? Condition.OUTPUT : Condition.EMPTY;
            var recipe = recipe();
            if (recipe == null) return accepts(INPUT, input) ? Condition.MISSING_INPUT : Condition.INVALID;
            if (paused()) return Condition.PAUSED;
            if (!hasRoom(recipe.value().result())) return Condition.BLOCKED;
        } else if (!hasRoom(job.result)) return Condition.BLOCKED;
        if (runningRate > 0) return limited ? Condition.LIMITED : Condition.WORKING;
        if (energy.getEnergyStored() > 0) return Condition.READY;
        if (level instanceof ServerLevel server) {
            BlockPos neighbor = worldPosition.relative(rear());
            if (LocalPowerGrid.exceedsLimit(server, neighbor)) return Condition.CIRCUIT_LIMIT;
            if (!LocalPowerGrid.physicalTerminal(server, neighbor, rear().getOpposite())) return Condition.DISCONNECTED;
        }
        return Condition.NO_POWER;
    }

    private boolean paused() { return level instanceof ServerLevel server && LoadedBlocks.hasNeighborSignal(server, worldPosition); }

    private boolean hasRoom(ItemStack result) {
        return BatchStock.fits(slots, OUTPUT, result);
    }

    void run(ServerLevel server, BlockState state) {
        int lastRate = runningRate;
        Job before = job;
        runningRate = 0;
        process(server);
        if (isRemoved()) return;
        if (lastRate != runningRate || before != job) publishStock();
        boolean active = runningRate > 0;
        if (state.getValue(ElectricPressBlock.LIT) != active)
            server.setBlock(worldPosition, state.setValue(ElectricPressBlock.LIT, active), Block.UPDATE_CLIENTS);
    }

    private void process(ServerLevel server) {
        if (job == null) {
            ItemStack input = slots.getStackInSlot(INPUT);
            if (input.isEmpty() || paused()) return;
            var recipe = recipe();
            if (recipe == null || !hasRoom(recipe.value().result())) return;
            pullIfNeeded(server);
            if (energy.getEnergyStored() == 0 || isRemoved() || paused() || !hasRoom(recipe.value().result())) return;
            input = slots.getStackInSlot(INPUT);
            if (!recipe.value().matches(new ElectricPressRecipe.Input(input, slots.getStackInSlot(FITTING)), server)) return;
            ItemStack fitting = recipe.value().fitting().isEmpty() ? ItemStack.EMPTY : slots.getStackInSlot(FITTING).copyWithCount(1);
            job = new Job(input.copyWithCount(recipe.value().inputCount()), fitting, recipe.value().result().copy(), recipe.value().energy(), recipe.id());
            if (!fitting.isEmpty()) slots.extractItem(FITTING, 1, false);
            slots.extractItem(INPUT, job.blank.getCount(), false);
        } else {
            if (!hasRoom(job.result)) return;
            pullIfNeeded(server);
            if (isRemoved() || !hasRoom(job.result)) return;
        }

        int requested = Math.min(RATE, job.needed - spent);
        runningRate = energy.spend(requested);
        limited = runningRate < requested;
        spent += runningRate;
        // The die reaches stock once per job, including after a restart mid-return.
        int contact = job.needed - job.needed / 4;
        if (spent >= contact && spent - runningRate < contact)
            ElectricalSound.play(server, worldPosition, ElectricalSound.STAMP, .34f);
        if (spent != job.needed) return;
        ItemStack product = job.result;
        job = null;
        spent = 0;
        BatchStock.merge(slots, OUTPUT, product);
    }

    private void pullIfNeeded(ServerLevel server) {
        if (energy.getEnergyStored() >= RATE) return;
        int room = rearPort.receiveEnergy(RATE - energy.getEnergyStored(), true);
        if (room > 0) terminal.exchange(() ->
                energy.receiveEnergy(LocalPowerGrid.pullExternal(server, worldPosition, rear(), room), false));
    }

    ItemStack product() {
        if (job != null) return job.result;
        var next = recipe();
        return next == null ? ItemStack.EMPTY : next.value().result();
    }

    public int spent() { return spent; }
    public int runningRate() { return runningRate; }
    public int needed() { return job == null ? 0 : job.needed; }
    public int stored() { return energy.getEnergyStored(); }
    private ItemStack visibleStock() { return job != null ? job.blank : slots.getStackInSlot(INPUT); }
    public ItemStack displayedStock() { return display; }

    void dropContents() {
        for (int slot = 0; slot < slots.getSlots(); slot++)
            drop(slots.getStackInSlot(slot));
        if (job != null) {
            drop(job.blank);
            drop(job.fitting);
        }
    }

    private void drop(ItemStack stack) {
        if (!stack.isEmpty())
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack.copy());
    }

    private void publishStock() {
        if (level instanceof ServerLevel server) {
            BlockState state = getBlockState();
            server.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (job != null) {
            tag.putInt("Work", spent);
            tag.putInt("Cost", job.needed);
            tag.putInt("Draw", runningRate);
            tag.putLong("Sample", level.getGameTime());
        }
        tag.put("Stock", visibleStock().copyWithCount(1).saveOptional(registries));
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        sampleSpent = tag.getInt("Work");
        sampleCost = tag.getInt("Cost");
        sampleRate = tag.getInt("Draw");
        sampleTime = tag.getLong("Sample");
        display = ItemStack.parseOptional(registries, tag.getCompound("Stock"));
    }

    /** Extrapolate only the current job. A stalled sample holds the die at the paid position. */
    public float travel(float partialTick) {
        if (sampleCost <= 0 || level == null) return 0;
        double elapsed = Math.max(0, level.getGameTime() - sampleTime + partialTick);
        double fraction = Math.min(1, (sampleSpent + elapsed * sampleRate) / sampleCost);
        double stroke = fraction <= .75 ? fraction / .75 : (1 - fraction) * 4;
        return (float) (stroke * stroke * (3 - 2 * stroke));
    }

    @Override public void onDataPacket(net.minecraft.network.Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) { handleUpdateTag(packet.getTag(), registries); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", slots.serializeNBT(registries));
        tag.putInt("Energy", stored());
        if (job == null) return;
        CompoundTag active = new CompoundTag();
        active.put("Blank", job.blank.saveOptional(registries));
        if (!job.fitting.isEmpty()) active.put("Fitting", job.fitting.saveOptional(registries));
        if (job.id != null) active.putString("Recipe", job.id.toString());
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
        runningRate = 0;
        energy.restore(tag.getInt("Energy"));
        CompoundTag active = tag.getCompound("Job");
        ItemStack blank = ItemStack.parseOptional(registries, active.getCompound("Blank"));
        ItemStack result = ItemStack.parseOptional(registries, active.getCompound("Result"));
        ItemStack fitting = ItemStack.parseOptional(registries, active.getCompound("Fitting"));
        ResourceLocation id = active.contains("Recipe") ? ResourceLocation.tryParse(active.getString("Recipe")) : null;
        int needed = active.getInt("Needed");
        job = blank.isEmpty() || result.isEmpty() || needed < 1 || needed > ElectricPressRecipe.MAX_ENERGY
                ? null : new Job(blank, fitting, result, needed, id);
        spent = job == null ? 0 : Math.clamp(active.getInt("Spent"), 0, needed);
    }
}
