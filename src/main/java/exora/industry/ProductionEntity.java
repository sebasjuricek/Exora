package exora.industry;

import exora.core.LoadedBlocks;
import exora.core.MachineInventory;
import exora.core.MachineMenu;
import exora.energy.ElectricalSound;
import exora.energy.LocalPowerGrid;
import exora.energy.PowerBuffer;
import exora.energy.RearPort;
import exora.equipment.EngineerEquipment;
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
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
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

public final class ProductionEntity extends BlockEntity implements MenuProvider, MachineMenu.View {
    public static final int SMELT_ENERGY = 800;
    private record Order(ResourceLocation id, List<ItemStack> inputs, ItemStack result, int energy, ItemStack secondary) {}

    private final ProductionBlock.Kind kind;
    private final int output;
    private final PowerBuffer energy;
    private final MachineInventory slots;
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
            return isRemoved() ? 0 : energy.receiveEnergy(Math.min(amount, demand()), simulate);
        }
        @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return energy.getEnergyStored(); }
        @Override public int getMaxEnergyStored() { return kind.rate(); }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return true; }
    };

    private final RearPort terminal = new RearPort(this, rearPort);
    private ResourceLocation selection;
    private Order job;
    private int spent;
    private int runningRate;
    private boolean limited;
    private boolean loading;
    private int sampleWork, sampleCost, sampleRate;
    private long sampleTick;
    private ItemStack piece = ItemStack.EMPTY;
    private long lastSound = Long.MIN_VALUE;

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
                    else if (level != null) {
                        // Pin even the default recipe when stock arrives. Reordering a pack must
                        // not redirect the hopper's unpaid batch to another compatible recipe.
                        if (kind == ProductionBlock.Kind.BENCH && selection == null && !getStackInSlot(slot).isEmpty()) {
                            var selected = selectedRecipe();
                            if (selected != null) selection = selected.id();
                        }
                        level.blockEntityChanged(worldPosition);
                    }
                }
            }
        };
        feedPort = slots.port(this, 0, output, true);
        outputPort = slots.port(this, output, slots.getSlots(), false);
    }

    private Direction rear() { return getBlockState().getValue(ProductionBlock.FACING).getOpposite(); }
    IEnergyStorage energyPort(Direction side) { return terminal.get(side); }
    IItemHandler itemPort(Direction side) { return side == Direction.UP ? feedPort : side == Direction.DOWN ? outputPort : null; }
    private boolean paused() { return level instanceof ServerLevel server && LoadedBlocks.hasNeighborSignal(server, worldPosition); }

    private boolean accepts(int slot, ItemStack stack) {
        if (slot >= output || stack.isEmpty() || level == null) return false;
        if (smelting != null) return smelting.getRecipeFor(new SingleRecipeInput(stack), level).isPresent();
        if (batch != null) return level.getRecipeManager().getAllRecipesFor(batchType).stream()
                .anyMatch(holder -> holder.value().parts().getFirst().ingredient().test(stack));
        var recipe = selectedRecipe();
        if (recipe != null && recipe.value().service() && slot == 0
                && !EngineerEquipment.serviceable(stack)) return false;
        return recipe != null && slot < recipe.value().parts().size()
                && recipe.value().parts().get(slot).ingredient().test(stack);
    }

    private RecipeHolder<ProductionRecipe> selectedRecipe() {
        if (selection != null) {
            var holder = level.getRecipeManager().byKey(selection).orElse(null);
            if (holder != null && holder.value() instanceof ProductionRecipe recipe && recipe.kind() == kind)
                return new RecipeHolder<>(holder.id(), recipe);
            return null; // The pack removed this recipe. Never start a different one implicitly.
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
        return BatchStock.fits(slots, output, order.result)
                && (kind != ProductionBlock.Kind.CRUSHER || BatchStock.fits(slots, output + 1, order.secondary));
    }

    private int demand() {
        Order order = job != null ? job : paused() ? null : candidate();
        return order == null || !room(order) ? 0 : Math.max(0, order.energy - spent - energy.getEnergyStored());
    }

    void run(ServerLevel server, BlockState state) {
        int previous = runningRate;
        Order prior = job;
        runningRate = 0;
        process(server);
        if (isRemoved()) return;
        boolean lit = runningRate > 0;
        state = getBlockState();
        if (state.getValue(ProductionBlock.LIT) != lit)
            server.setBlock(worldPosition, state.setValue(ProductionBlock.LIT, lit), Block.UPDATE_CLIENTS);
        if (kind != ProductionBlock.Kind.FURNACE && (previous != runningRate || prior != job))
            server.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        if (lit && (kind == ProductionBlock.Kind.MILL ? prior == null : job == null)
                && (lastSound == Long.MIN_VALUE || server.getGameTime() - lastSound >= 10)) {
            lastSound = server.getGameTime();
            ElectricalSound.play(server, worldPosition, switch (kind) {
                case CRUSHER -> ElectricalSound.CRUSH;
                case MILL -> ElectricalSound.DRAW;
                case BENCH -> prior != null && EngineerEquipment.isPiece(prior.result)
                        && EngineerEquipment.serviceable(prior.inputs.getFirst()) ? ElectricalSound.SERVICE : ElectricalSound.SEAT;
                default -> ElectricalSound.QUENCH;
            }, .38f);
        }
    }

    private void process(ServerLevel server) {
        Order order = job != null ? job : paused() ? null : candidate();
        if (order == null || !room(order)) return;
        int request = Math.min(order.energy - spent, kind.rate()) - energy.getEnergyStored();
        int receivable = energy.receiveEnergy(request, true);
        if (receivable > 0) {
            terminal.exchange(() -> energy.receiveEnergy(
                    LocalPowerGrid.pullExternal(server, worldPosition, rear(), receivable), false));
            if (isRemoved() || !room(order)) return;
        }
        if (job == null) {
            if (stored() <= 0 || paused()) return;
            if (kind == ProductionBlock.Kind.BENCH) {
                var current = selectedRecipe();
                if (current == null || !current.id().equals(order.id)) return;
            }
            if (!BatchStock.reserve(slots, order.inputs)) return;
            job = order;
            if (kind == ProductionBlock.Kind.BENCH) selection = order.id;
        }
        int requested = Math.min(kind.rate(), job.energy - spent);
        runningRate = energy.spend(requested);
        limited = runningRate < requested;
        spent += runningRate;
        if (spent >= job.energy) {
            // Finish the entire order before comparators or other observers can see either tray.
            Order finished = job;
            job = null;
            spent = 0;
            loading = true;
            try {
                BatchStock.merge(slots, output, finished.result);
                if (kind == ProductionBlock.Kind.CRUSHER) BatchStock.merge(slots, output + 1, finished.secondary);
            } finally {
                loading = false;
            }
            setChanged();
        }
    }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (job != null && kind != ProductionBlock.Kind.FURNACE) {
            tag.putInt("Work", spent);
            tag.putInt("Cost", job.energy);
            tag.putInt("Rate", runningRate);
            tag.putLong("Sample", level.getGameTime());
            if (kind == ProductionBlock.Kind.BENCH || kind == ProductionBlock.Kind.CRUSHER)
                tag.put("Piece", job.inputs.getFirst().copyWithCount(1).saveOptional(registries));
        }
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        sampleWork = tag.getInt("Work");
        sampleCost = tag.getInt("Cost");
        sampleRate = tag.getInt("Rate");
        sampleTick = tag.getLong("Sample");
        piece = ItemStack.parseOptional(registries, tag.getCompound("Piece"));
    }

    @Override public void onDataPacket(net.minecraft.network.Connection connection, ClientboundBlockEntityDataPacket packet,
            HolderLookup.Provider registries) { handleUpdateTag(packet.getTag(), registries); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    /** Hold on the last paid increment when the line stalls, even across a chunk reload. */
    public double paidWork(float partial) {
        if (level == null) return 0;
        double elapsed = Math.max(0d, level.getGameTime() - sampleTick + partial);
        return Math.clamp(sampleWork + (elapsed - 1) * sampleRate, 0d, sampleCost);
    }
    public double fraction(float partial) { return sampleCost > 0 ? paidWork(partial) / sampleCost : 0; }
    public ItemStack workpiece() { return piece; }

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
        // One past the last row means the selected ID disappeared. Keep the existing
        // index + direction wire format and require an explicit choice to recover.
        return recipes.isEmpty() ? -1 : selection == null ? 0 : recipes.size();
    }

    @Override public boolean stepRecipe(int direction, int expected) {
        if (job != null || level == null || kind != ProductionBlock.Kind.BENCH) return false;
        var available = ProductionRecipe.workbenchRecipes(level.getRecipeManager());
        int index = recipeIndex(available);
        if (index < 0 || index != expected || (direction != -1 && direction != 1)) return false;
        if (index == available.size()) index = direction > 0 ? -1 : 0;
        else if (available.size() < 2) return false;
        selection = available.get(Math.floorMod(index + direction, available.size())).id();
        setChanged();
        return true;
    }

    private int blockedTray() {
        Order order = job != null ? job : candidate();
        if (order == null) return 0;
        return (BatchStock.fits(slots, output, order.result) ? 0 : 1)
                | (BatchStock.fits(slots, output + 1, order.secondary) ? 0 : 2);
    }

    @Override public int read(int index) {
        return switch (index) {
            case 0 -> condition().ordinal();
            case 1 -> spent;
            case 2 -> needed();
            case 3 -> stored();
            case 4 -> kind.rate();
            case 5 -> switch (kind) {
                case BENCH -> recipeIndex(ProductionRecipe.workbenchRecipes(level.getRecipeManager()));
                case CRUSHER -> blockedTray();
                default -> 0;
            };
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
        runningRate = 0;
        limited = false;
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
