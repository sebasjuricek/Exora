package exora.industry;

import exora.energy.LocalPowerGrid;
import exora.energy.PowerBuffer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

public final class ElectricPressEntity extends BlockEntity {
    public static final int RATE = 16;
    public static final int CAPACITY = 640;
    static final int INPUT = 0;
    static final int OUTPUT = 1;
    static final int ADDITION = 2;
    public enum Condition { EMPTY, READY, WORKING, NO_POWER, LIMITED, BLOCKED, PAUSED, OUTPUT, INVALID, CIRCUIT_LIMIT, FITTING }

    private record Job(ItemStack blank, ItemStack addition, ItemStack result, int needed) {}
    private Job job;
    private int spent;
    private int runningRate;
    private boolean loading;
    private ItemStack display = ItemStack.EMPTY;

    private final RecipeManager.CachedCheck<ElectricPressRecipe.Input, ElectricPressRecipe> recipes =
            RecipeManager.createCheck(ElectricalMachines.PRESSING.get());
    private final PowerBuffer energy = new PowerBuffer(CAPACITY, RATE, 0,
            () -> level == null ? 0L : level.getGameTime(), this::markProgressChanged);
    private final IEnergyStorage rearPort = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) {
            return energy.receiveEnergy(Math.min(amount, demand()), simulate);
        }
        @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return stored(); }
        @Override public int getMaxEnergyStored() { return CAPACITY; }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return true; }
    };
    private final ItemStackHandler slots = new ItemStackHandler(3) {
        @Override public boolean isItemValid(int slot, ItemStack stack) {
            if (stack.isEmpty() || level == null) return false;
            if (slot == INPUT) return inputMatchesAny(stack);
            if (slot == ADDITION) return additionMatchesAny(stack);
            return false;
        }
        @Override protected void onContentsChanged(int slot) { inventoryChanged(slot); }
    };
    private final IItemHandler feed = new IItemHandler() {
        @Override public int getSlots() { return 2; }
        @Override public ItemStack getStackInSlot(int slot) { return slots.getStackInSlot(handlerSlot(slot)); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slots.insertItem(handlerSlot(slot), stack, simulate);
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return slots.getSlotLimit(handlerSlot(slot)); }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slots.isItemValid(handlerSlot(slot), stack); }
    };
    private final RangedWrapper output = new RangedWrapper(slots, OUTPUT, OUTPUT + 1) {
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
    };

    public ElectricPressEntity(BlockPos pos, BlockState state) { super(ElectricalMachines.PRESS_ENTITY.get(), pos, state); }

    private static int handlerSlot(int wrapperSlot) { return wrapperSlot == 0 ? INPUT : ADDITION; }

    private ElectricPressRecipe recipe(ItemStack input, ItemStack addition) {
        if (input.isEmpty() || level == null) return null;
        var match = recipes.getRecipeFor(new ElectricPressRecipe.Input(input, addition), level);
        if (match.isEmpty() && !addition.isEmpty())
            match = recipes.getRecipeFor(new ElectricPressRecipe.Input(input, ItemStack.EMPTY), level);
        return match.map(holder -> holder.value()).orElse(null);
    }

    private boolean inputMatchesAny(ItemStack stack) {
        if (level == null) return false;
        for (var holder : level.getRecipeManager().getAllRecipesFor(ElectricalMachines.PRESSING.get()))
            if (holder.value().ingredient().test(stack)) return true;
        return false;
    }

    private boolean additionMatchesAny(ItemStack stack) {
        if (level == null) return false;
        for (var holder : level.getRecipeManager().getAllRecipesFor(ElectricalMachines.PRESSING.get())) {
            var addition = holder.value().addition();
            if (!addition.isEmpty() && addition.test(stack)) return true;
        }
        return false;
    }

    ItemStackHandler slots() { return slots; }
    IItemHandler feedPort() { return feed; }
    RangedWrapper outputPort() { return output; }
    private Direction rear() { return getBlockState().getValue(ElectricPressBlock.FACING).getOpposite(); }

    IEnergyStorage energyPort(Direction side) { return side == rear() ? rearPort : null; }

    void inventoryChanged(int slot) {
        if (loading) return;
        setChanged();
        if ((slot == INPUT || slot == ADDITION) && job == null) publishStock();
    }

    private void markProgressChanged() {
        if (level instanceof ServerLevel server) server.blockEntityChanged(worldPosition);
    }

    private int demand() {
        if (job != null) return hasRoom(job.result) ? Math.max(0, job.needed - spent - stored()) : 0;
        var recipe = recipe(slots.getStackInSlot(INPUT), slots.getStackInSlot(ADDITION));
        return recipe != null && !paused() && hasRoom(recipe.result()) ? Math.max(0, recipe.energy() - stored()) : 0;
    }

    int signal() {
        ItemStack stack = slots.getStackInSlot(OUTPUT);
        return stack.isEmpty() ? 0 : 1 + 14 * stack.getCount() / stack.getMaxStackSize();
    }

    public Condition condition() {
        ItemStack input = slots.getStackInSlot(INPUT);
        ItemStack addition = slots.getStackInSlot(ADDITION);
        if (job == null) {
            if (input.isEmpty()) return signal() > 0 ? Condition.OUTPUT : Condition.EMPTY;
            var recipe = recipe(input, addition);
            if (recipe == null) return inputMatchesAny(input) ? Condition.FITTING : Condition.INVALID;
            if (paused()) return Condition.PAUSED;
            if (!hasRoom(recipe.result())) return Condition.BLOCKED;
        } else if (!hasRoom(job.result)) return Condition.BLOCKED;
        if (runningRate == RATE) return Condition.WORKING;
        if (runningRate > 0) return Condition.LIMITED;
        if (energy.getEnergyStored() > 0) return Condition.READY;
        if (level instanceof ServerLevel server && LocalPowerGrid.exceedsLimit(server, worldPosition.relative(rear())))
            return Condition.CIRCUIT_LIMIT;
        return Condition.NO_POWER;
    }

    private boolean paused() { return level != null && level.hasNeighborSignal(worldPosition); }

    private boolean hasRoom(ItemStack result) {
        ItemStack out = slots.getStackInSlot(OUTPUT);
        return (out.isEmpty() || ItemStack.isSameItemSameComponents(out, result))
                && out.getCount() + result.getCount() <= Math.min(slots.getSlotLimit(OUTPUT), result.getMaxStackSize());
    }

    void run(ServerLevel server, BlockState state) {
        runningRate = 0;
        process(server);
        boolean active = runningRate > 0;
        if (state.getValue(ElectricPressBlock.LIT) != active)
            server.setBlock(worldPosition, state.setValue(ElectricPressBlock.LIT, active), Block.UPDATE_CLIENTS);
    }

    private void process(ServerLevel server) {
        if (job == null) {
            ItemStack input = slots.getStackInSlot(INPUT);
            ItemStack addition = slots.getStackInSlot(ADDITION);
            if (input.isEmpty() || paused()) return;
            ElectricPressRecipe recipe = recipe(input, addition);
            if (recipe == null || !hasRoom(recipe.result())) return;
            pullIfNeeded(server);
            if (energy.getEnergyStored() == 0) return;
            job = new Job(input.copyWithCount(1),
                    recipe.addition().isEmpty() ? ItemStack.EMPTY : addition.copyWithCount(1),
                    recipe.assemble(new ElectricPressRecipe.Input(input, addition), server.registryAccess()), recipe.energy());
            slots.extractItem(INPUT, 1, false);
            if (!recipe.addition().isEmpty()) slots.extractItem(ADDITION, 1, false);
            publishStock();
        } else {
            if (!hasRoom(job.result)) return;
            pullIfNeeded(server);
        }

        runningRate = energy.spend(Math.min(RATE, job.needed - spent));
        spent += runningRate;
        if (spent != job.needed) return;
        ItemStack out = slots.getStackInSlot(OUTPUT);
        slots.setStackInSlot(OUTPUT, job.result.copyWithCount(out.getCount() + job.result.getCount()));
        job = null;
        spent = 0;
        publishStock();
    }

    private void pullIfNeeded(ServerLevel server) {
        if (energy.getEnergyStored() >= RATE) return;
        int room = rearPort.receiveEnergy(RATE - energy.getEnergyStored(), true);
        if (room > 0) energy.receiveEnergy(LocalPowerGrid.pullExternal(server, worldPosition, rear(), room), false);
    }

    public int spent() { return spent; }
    public int needed() { return job == null ? 0 : job.needed; }
    public int stored() { return energy.getEnergyStored(); }
    private ItemStack visibleStock() { return job != null ? job.blank : slots.getStackInSlot(INPUT); }
    public ItemStack displayedStock() { return display; }

    void dropContents() {
        for (int slot = 0; slot < slots.getSlots(); slot++)
            drop(slots.getStackInSlot(slot));
        if (job != null) {
            drop(job.blank);
            drop(job.addition);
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
        tag.put("Stock", visibleStock().copyWithCount(1).saveOptional(registries));
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        display = ItemStack.parseOptional(registries, tag.getCompound("Stock"));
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
        active.put("Addition", job.addition.saveOptional(registries));
        active.put("Result", job.result.saveOptional(registries));
        active.putInt("Needed", job.needed);
        active.putInt("Spent", spent);
        tag.put("Job", active);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loading = true;
        CompoundTag inventory = tag.getCompound("Inventory").copy();
        // Phase A saved two slots. Keep their indices and append the fitting slot on load.
        inventory.putInt("Size", ADDITION + 1);
        try { slots.deserializeNBT(registries, inventory); }
        finally { loading = false; }
        energy.restore(tag.getInt("Energy"));
        CompoundTag active = tag.getCompound("Job");
        ItemStack blank = ItemStack.parseOptional(registries, active.getCompound("Blank"));
        ItemStack addition = ItemStack.parseOptional(registries, active.getCompound("Addition"));
        ItemStack result = ItemStack.parseOptional(registries, active.getCompound("Result"));
        int needed = active.getInt("Needed");
        job = blank.isEmpty() || result.isEmpty() || needed < 1 || needed > ElectricPressRecipe.MAX_ENERGY
                ? null : new Job(blank.copyWithCount(1), addition.copyWithCount(1), result, needed);
        spent = job == null ? 0 : Math.clamp(active.getInt("Spent"), 0, needed);
    }
}
