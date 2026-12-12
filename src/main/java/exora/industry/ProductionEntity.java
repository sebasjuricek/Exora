package exora.industry;

import exora.core.MachineInventory;
import exora.core.MachineMenu;
import exora.equipment.EngineerEquipment;
import exora.energy.LocalPowerGrid;
import exora.energy.PowerBuffer;
import exora.industry.ElectricPressEntity.Condition;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

public final class ProductionEntity extends BlockEntity implements MenuProvider, MachineMenu.View {
    public static final int SMELT_ENERGY = 800;
    private record Order(ResourceLocation id, List<ItemStack> inputs, ItemStack result, int energy, ItemStack secondary) {}

    private final ProductionBlock.Kind kind;
    private final int output;
    private final PowerBuffer energy;
    private final ItemStackHandler slots;
    private final IItemHandler feedPort;
    private final IItemHandler outputPort;
    private final RecipeManager.CachedCheck<SingleRecipeInput, SmeltingRecipe> smelting;
    private final RecipeManager.CachedCheck<RecipeInput, ProductionRecipe> batch;
    private final RecipeType<ProductionRecipe> batchType;
    private final RecipeInput input = new RecipeInput() {
        @Override public ItemStack getItem(int index) { return slots.getStackInSlot(index); }
        @Override public int size() { return output; }
    };
    private final IEnergyStorage rearPort = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) {
            return energy.receiveEnergy(Math.min(amount, demand()), simulate);
        }
        @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return energy.getEnergyStored(); }
        @Override public int getMaxEnergyStored() { return kind.rate(); }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return true; }
    };

    private ResourceLocation selection;
    private Order job;
    private int spent;
    private int runningRate;
    private boolean limited;
    private boolean loading;

    public ProductionEntity(BlockPos pos, BlockState state) {
        super(ProductionMachines.ENTITY.get(), pos, state);
        kind = ((ProductionBlock) state.getBlock()).kind();
        output = kind.layout().inputs();
        energy = new PowerBuffer(kind.rate(), kind.rate(), 0, () -> level == null ? 0L : level.getGameTime(),
                () -> { if (level != null) level.blockEntityChanged(worldPosition); });
        smelting = kind == ProductionBlock.Kind.FURNACE ? RecipeManager.createCheck(RecipeType.SMELTING) : null;
        batchType = switch (kind) {
            case MILL -> ProductionMachines.DRAWING.get();
            case CRUSHER -> ProductionMachines.CRUSHING.get();
            default -> null;
        };
        batch = batchType == null ? null : RecipeManager.createCheck(batchType);
        slots = new MachineInventory(kind.layout().slots()) {
            @Override public boolean isItemValid(int slot, ItemStack stack) { return accepts(slot, stack); }
            @Override protected void onContentsChanged(int slot) {
                if (!loading) {
                    if (slot >= output) setChanged();
                    else if (level != null) level.blockEntityChanged(worldPosition);
                }
            }
        };
        feedPort = new RangedWrapper(slots, 0, output) {
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        };
        outputPort = new RangedWrapper(slots, output, slots.getSlots()) {
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        };
    }

    private Direction rear() { return getBlockState().getValue(ProductionBlock.FACING).getOpposite(); }
    IEnergyStorage energyPort(Direction side) { return side == rear() ? rearPort : null; }
    IItemHandler itemPort(Direction side) { return side == Direction.UP ? feedPort : side == Direction.DOWN ? outputPort : null; }
    private boolean paused() { return level != null && level.hasNeighborSignal(worldPosition); }

    private boolean accepts(int slot, ItemStack stack) {
        if (slot >= output || stack.isEmpty() || level == null) return false;
        if (smelting != null) return smelting.getRecipeFor(new SingleRecipeInput(stack), level).isPresent();
        if (batch != null) return level.getRecipeManager().getAllRecipesFor(batchType).stream()
                .anyMatch(holder -> holder.value().parts().getFirst().ingredient().test(stack));
        var recipe = selectedRecipe();
        if (recipe != null && recipe.value().service() && slot == 0
                && (!EngineerEquipment.isPiece(stack) || EngineerEquipment.wear(stack) == 0)) return false;
        return recipe != null && slot < recipe.value().parts().size()
                && recipe.value().parts().get(slot).ingredient().test(stack);
    }

    private RecipeHolder<ProductionRecipe> selectedRecipe() {
        if (selection != null) {
            var holder = level.getRecipeManager().byKey(selection).orElse(null);
            if (holder != null && holder.value() instanceof ProductionRecipe recipe && recipe.kind() == kind)
                return new RecipeHolder<>(holder.id(), recipe);
        }
        var available = ProductionRecipe.workbenchRecipes(level.getRecipeManager());
        return available.isEmpty() ? null : available.getFirst();
    }

    private Order candidate() {
        if (input.isEmpty()) return null;
        if (smelting != null) {
            var single = new SingleRecipeInput(input.getItem(0));
            var holder = smelting.getRecipeFor(single, level).orElse(null);
            return holder == null ? null : new Order(holder.id(), List.of(single.item().copyWithCount(1)),
                    holder.value().assemble(single, level.registryAccess()), SMELT_ENERGY, ItemStack.EMPTY);
        }
        var holder = batch != null ? batch.getRecipeFor(input, level).orElse(null) : selectedRecipe();
        if (holder == null || !holder.value().matches(input, level)) return null;
        var recipe = holder.value();
        List<ItemStack> reserved = new ArrayList<>(recipe.parts().size());
        for (int i = 0; i < recipe.parts().size(); i++) reserved.add(input.getItem(i).copyWithCount(recipe.parts().get(i).count()));
        return new Order(holder.id(), reserved, recipe.assemble(input, level.registryAccess()), recipe.energy(),
                kind == ProductionBlock.Kind.CRUSHER ? recipe.secondary().copy() : ItemStack.EMPTY);
    }

    private boolean room(Order order) {
        return room(output, order.result) && (kind != ProductionBlock.Kind.CRUSHER || room(output + 1, order.secondary));
    }

    private boolean room(int slot, ItemStack result) {
        ItemStack existing = slots.getStackInSlot(slot);
        return !result.isEmpty() && (existing.isEmpty() || ItemStack.isSameItemSameComponents(existing, result))
                && existing.getCount() + result.getCount() <= Math.min(slots.getSlotLimit(slot), result.getMaxStackSize());
    }

    private int demand() {
        Order order = job != null ? job : paused() ? null : candidate();
        return order == null || !room(order) ? 0 : Math.max(0, order.energy - spent - energy.getEnergyStored());
    }

    void run(ServerLevel server, BlockState state) {
        runningRate = 0;
        process(server);
        boolean lit = runningRate > 0;
        if (state.getValue(ProductionBlock.LIT) != lit)
            server.setBlock(worldPosition, state.setValue(ProductionBlock.LIT, lit), Block.UPDATE_CLIENTS);
    }

    private void process(ServerLevel server) {
        Order order = job != null ? job : paused() ? null : candidate();
        if (order == null || !room(order)) return;
        int request = Math.min(order.energy - spent, kind.rate()) - energy.getEnergyStored();
        int receivable = energy.receiveEnergy(request, true);
        if (receivable > 0)
            energy.receiveEnergy(LocalPowerGrid.pullExternal(server, worldPosition, rear(), receivable), false);
        if (job == null) {
            if (energy.getEnergyStored() <= 0) return;
            job = order;
            if (kind == ProductionBlock.Kind.BENCH) selection = order.id;
            for (int i = 0; i < order.inputs.size(); i++) slots.extractItem(i, order.inputs.get(i).getCount(), false);
        }
        int requested = Math.min(kind.rate(), job.energy - spent);
        runningRate = energy.spend(requested);
        limited = runningRate < requested;
        spent += runningRate;
        if (spent >= job.energy) {
            putResult(output, job.result);
            if (kind == ProductionBlock.Kind.CRUSHER) putResult(output + 1, job.secondary);
            job = null;
            spent = 0;
        }
    }

    private void putResult(int slot, ItemStack result) {
        int count = slots.getStackInSlot(slot).getCount() + result.getCount();
        slots.setStackInSlot(slot, result.copyWithCount(count));
    }

    public int spent() { return spent; }
    public int stored() { return energy.getEnergyStored(); }
    public int needed() { return job == null ? 0 : job.energy; }

    Condition condition() {
        if (job == null) {
            if (input.isEmpty()) return signal() == 0 ? Condition.EMPTY : Condition.OUTPUT;
            if (paused()) return Condition.PAUSED;
            Order available = candidate();
            if (available == null) {
                if (kind == ProductionBlock.Kind.BENCH && selectedRecipe() != null) return Condition.MISSING_INPUT;
                return Condition.INVALID;
            }
            if (!room(available)) return Condition.BLOCKED;
        } else if (!room(job)) return Condition.BLOCKED;
        if (runningRate > 0) return limited ? Condition.LIMITED : Condition.WORKING;
        if (stored() > 0) return Condition.READY;
        if (level instanceof ServerLevel server) {
            BlockPos neighbor = worldPosition.relative(rear());
            if (LocalPowerGrid.exceedsLimit(server, neighbor)) return Condition.CIRCUIT_LIMIT;
            if (!LocalPowerGrid.physicalTerminal(server, neighbor, rear().getOpposite())) return Condition.DISCONNECTED;
        }
        return Condition.NO_POWER;
    }

    int signal() {
        ItemStack primary = slots.getStackInSlot(output);
        if (kind != ProductionBlock.Kind.CRUSHER) return fullness(primary);
        return Math.max(fullness(primary), fullness(slots.getStackInSlot(output + 1)));
    }

    private static int fullness(ItemStack stack) {
        return stack.isEmpty() ? 0 : 1 + 14 * stack.getCount() / stack.getMaxStackSize();
    }

    private int recipeIndex(List<RecipeHolder<ProductionRecipe>> recipes) {
        for (int i = 0; i < recipes.size(); i++)
            if (recipes.get(i).id().equals(selection)) return i;
        return recipes.isEmpty() ? -1 : 0;
    }

    @Override public boolean stepRecipe(int direction, int expected) {
        if (job != null || level == null || kind != ProductionBlock.Kind.BENCH) return false;
        var available = ProductionRecipe.workbenchRecipes(level.getRecipeManager());
        int index = recipeIndex(available);
        if (available.size() < 2 || index != expected) return false;
        selection = available.get(Math.floorMod(index + direction, available.size())).id();
        setChanged();
        return true;
    }

    @Override public int read(int index) {
        return switch (index) {
            case 0 -> condition().ordinal();
            case 1 -> spent;
            case 2 -> needed();
            case 3 -> stored();
            case 4 -> kind.rate();
            case 5 -> kind == ProductionBlock.Kind.BENCH ? recipeIndex(ProductionRecipe.workbenchRecipes(level.getRecipeManager())) : 0;
            case 6 -> job != null ? 1 : 0;
            case 7 -> runningRate;
            default -> 0;
        };
    }

    void dropContents() {
        for (int slot = 0; slot < slots.getSlots(); slot++) drop(slots.getStackInSlot(slot));
        if (job != null) job.inputs.forEach(this::drop);
    }

    private void drop(ItemStack stack) {
        if (!stack.isEmpty()) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack.copy());
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public MachineMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(ProductionMachines.menuType(kind), id, inventory, kind.layout(), this, slots, this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", slots.serializeNBT(registries));
        tag.putInt("Energy", stored());
        if (selection != null) tag.putString("Selection", selection.toString());
        if (job == null) return;
        var active = new CompoundTag();
        var inputs = new ListTag();
        for (ItemStack stack : job.inputs) inputs.add(stack.saveOptional(registries));
        active.put("Inputs", inputs);
        active.put("Result", job.result.saveOptional(registries));
        if (!job.secondary.isEmpty()) active.put("Secondary", job.secondary.saveOptional(registries));
        active.putString("Recipe", job.id.toString());
        active.putInt("Needed", job.energy);
        active.putInt("Spent", spent);
        tag.put("Job", active);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loading = true;
        try { slots.deserializeNBT(registries, tag.getCompound("Inventory")); }
        finally { loading = false; }
        energy.restore(tag.getInt("Energy"));
        selection = ResourceLocation.tryParse(tag.getString("Selection"));
        var active = tag.getCompound("Job");
        var inputs = active.getList("Inputs", Tag.TAG_COMPOUND).stream()
                .map(stack -> ItemStack.parseOptional(registries, (CompoundTag) stack)).toList();
        ItemStack result = ItemStack.parseOptional(registries, active.getCompound("Result"));
        ItemStack secondary = kind == ProductionBlock.Kind.CRUSHER
                ? ItemStack.parseOptional(registries, active.getCompound("Secondary")) : ItemStack.EMPTY;
        ResourceLocation recipe = ResourceLocation.tryParse(active.getString("Recipe"));
        int needed = active.getInt("Needed");
        job = recipe == null || result.isEmpty() || inputs.isEmpty() || inputs.size() > output
                || inputs.stream().anyMatch(ItemStack::isEmpty) || (kind == ProductionBlock.Kind.CRUSHER && secondary.isEmpty())
                || needed < 1 || needed > ProductionRecipe.MAX_ENERGY
                ? null : new Order(recipe, inputs, result, needed, secondary);
        spent = job == null ? 0 : Math.clamp(active.getInt("Spent"), 0, needed);
    }
}
