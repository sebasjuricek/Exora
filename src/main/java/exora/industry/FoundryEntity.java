package exora.industry;

import exora.core.LoadedBlocks;
import exora.core.MachineInventory;
import exora.core.MachineMenu;
import exora.energy.LocalPowerGrid;
import exora.energy.PowerBuffer;
import exora.materials.FoundryMaterials;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;

/** One job, one FE allowance and one inventory, even with several operators and automation faces. */
public final class FoundryEntity extends BlockEntity implements MenuProvider, MachineMenu.View {
    public enum Status {
        INCOMPLETE, UNLOADED, CONFLICT, REFIT, PAUSED, NO_RECIPE, INPUT, FUEL, OUTPUT, SLAG,
        NO_POWER, READY, HEATING, WORKING, LIMITED, COMPLETE
    }

    private static final Direction[] FACES = Direction.values();
    private final FoundryKind kind;
    private final FoundryRecipe.Selection recipes;
    private final int output;
    private final FurnaceStructure structure;
    private final MachineInventory slots;
    private final Port feed, products, fuel;
    private final PowerBuffer power;
    private ResourceLocation selection;
    private UUID instance;
    private CompoundTag quarantine;
    private long revision;
    private List<RecipeHolder<FoundryRecipe>> observed;
    private FoundryOrder job;
    private int spent, rate, batches;
    private boolean loading, dismantled;
    private long nextSound;
    private ItemStack displayPart = ItemStack.EMPTY;

    /** Display only a generic stock profile from the paid bench order. No inventory or pack components. */
    private int profile() {
        if (kind != FoundryKind.BENCH || job == null || suspended()) return 0;
        var part = job.output();
        if (part.is(FoundryMaterials.STEEL_FRAME)) return 1;
        if (part.is(FoundryMaterials.LINEAR_ACTUATOR)) return 2;
        if (part.is(FoundryMaterials.CONTROL_ASSEMBLY)) return 3;
        if (part.is(FoundryMaterials.DRIVETRAIN_ASSEMBLY)) return 4;
        return 0;
    }

    public ItemStack displayPart() { return displayPart; }

    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registry) {
        var tag = new CompoundTag();
        if (kind == FoundryKind.BENCH) tag.putByte("Profile", (byte) profile());
        return tag;
    }

    @Override public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registry) {
        displayPart = switch (tag.getByte("Profile")) {
            case 1 -> FoundryMaterials.STEEL_FRAME.toStack();
            case 2 -> FoundryMaterials.LINEAR_ACTUATOR.toStack();
            case 3 -> FoundryMaterials.CONTROL_ASSEMBLY.toStack();
            case 4 -> FoundryMaterials.DRIVETRAIN_ASSEMBLY.toStack();
            default -> ItemStack.EMPTY;
        };
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return kind == FoundryKind.BENCH ? ClientboundBlockEntityDataPacket.create(this) : null;
    }

    @Override public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet,
                                       HolderLookup.Provider registry) {
        handleUpdateTag(packet.getTag(), registry);
    }

    public FoundryEntity(BlockPos pos, BlockState state) {
        super(FoundryMachines.ENTITY.get(), pos, state);
        kind = ((FoundryBlock) state.getBlock()).kind();
        if (kind == FoundryKind.BENCH) instance = UUID.randomUUID();
        recipes = new FoundryRecipe.Selection(kind);
        output = kind.layout.inputs();
        structure = kind == FoundryKind.FURNACE ? new FurnaceStructure(pos) : null;
        slots = new MachineInventory(kind.layout.slots()) {
            @Override public boolean isItemValid(int slot, ItemStack stack) { return accepts(slot, stack); }
            @Override protected void onContentsChanged(int index) {
                if (!loading && level != null) {
                    if (index >= output) FoundryEntity.this.setChanged();
                    else level.blockEntityChanged(worldPosition);
                }
            }
        };
        power = new PowerBuffer(kind.rate(), kind.rate(), 0, () -> level == null ? 0 : level.getGameTime(),
                () -> level.blockEntityChanged(worldPosition));
        if (structure != null) {
            feed = new Port(0, 1, output);
            products = new Port(output + 1);
            fuel = new Port(2);
        } else {
            feed = new Port(0, 1, 2, 3);
            products = new Port(output);
            fuel = null;
        }
    }

    public FoundryKind kind() { return kind; }
    public int completedBatches() { return batches; }
    private Direction front() { return getBlockState().getValue(FoundryBlock.FACING); }
    private boolean live() { return quarantine == null && !isRemoved() && !dismantled && level instanceof ServerLevel; }
    boolean suspended() { return quarantine != null; }

    @Override public boolean accessible(Player player) {
        if (kind != FoundryKind.BENCH) return true;
        return live() && player.level() == level && player.isAlive() && !player.isSpectator()
                && level instanceof ServerLevel server && server.mayInteract(player, worldPosition)
                && server.shouldTickBlocksAt(net.minecraft.world.level.ChunkPos.asLong(worldPosition))
                && LoadedBlocks.loadedState(server, worldPosition) != null
                && server.getBlockEntity(worldPosition) == this && player.canInteractWithBlock(worldPosition, 4);
    }

    private int fault() { return structure == null ? 0 : structure.check((ServerLevel) level, front()); }
    boolean formed() { return live() && structure != null && fault() == 0; }

    private final IEnergyStorage inlet = new IEnergyStorage() {
        @Override public int receiveEnergy(int amount, boolean simulate) {
            if (!live() || amount <= 0) return 0;
            return power.receiveEnergy(Math.min(amount, demand()), simulate);
        }
        @Override public int extractEnergy(int amount, boolean simulate) { return 0; }
        @Override public int getEnergyStored() { return power.getEnergyStored(); }
        @Override public int getMaxEnergyStored() { return power.getMaxEnergyStored(); }
        @Override public boolean canExtract() { return false; }
        @Override public boolean canReceive() { return true; }
    };

    private final class Port implements IItemHandler {
        private final int[] map;
        Port(int... map) { this.map = map; }

        @Override public int getSlots() { return map.length; }
        @Override public int getSlotLimit(int slot) { return slots.getSlotLimit(map[slot]); }
        @Override public ItemStack getStackInSlot(int slot) {
            return live() ? slots.getStackInSlot(map[slot]) : ItemStack.EMPTY;
        }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return accepts(map[slot], stack); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return live() && map[slot] < output ? slots.insertItem(map[slot], stack, simulate) : stack;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return live() && map[slot] >= output && amount > 0 ? slots.extractItem(map[slot], amount, simulate) : ItemStack.EMPTY;
        }
    }

    IEnergyStorage energyPort(Direction side) { return inlet; }
    IItemHandler itemPort(Direction side) {
        if (side == null || structure != null) return null;
        return AssemblyView.port(front(), side) == AssemblyView.Port.PRODUCT ? products : feed;
    }
    IItemHandler furnacePort(boolean hatch, boolean upper) { return hatch ? fuel : upper ? products : feed; }

    private boolean accepts(int slot, ItemStack stack) {
        if (!live() || slot >= output || stack.isEmpty()) return false;
        var recipe = selected();
        return recipe != null && slot < recipe.parts().size() && recipe.parts().get(slot).ingredient().test(stack);
    }

    private List<RecipeHolder<FoundryRecipe>> choices() {
        return recipes.choicesFor(level.getRecipeManager());
    }

    private FoundryRecipe selected() {
        if (selection == null) {
            var choices = choices();
            if (choices.isEmpty()) return null;
            return choices.getFirst().value();
        }
        var holder = level.getRecipeManager().byKey(selection).orElse(null);
        return holder != null && holder.value() instanceof FoundryRecipe recipe && recipe.kind() == kind ? recipe : null;
    }

    private int index(List<RecipeHolder<FoundryRecipe>> available) {
        if (selection == null) return available.isEmpty() ? -1 : 0;
        for (int i = 0; i < available.size(); i++) if (available.get(i).id().equals(selection)) return i;
        return -1;
    }

    public AssemblyView assemblyView() {
        if (kind != FoundryKind.BENCH || !live()) throw new IllegalStateException("No live assembly bench");
        var available = choices();
        // Selection caches a new ordered list when the recipe manager replaces its map,
        // including reloads that leave all keys in exactly the same order.
        if (observed != available) {
            observed = available;
            revision++;
        }
        var id = selection == null && !available.isEmpty() ? available.getFirst().id() : selection;
        return new AssemblyView(instance, revision, Optional.ofNullable(id), front(), status(), spent,
                job == null ? 0 : job.energy(), power.getEnergyStored(), rate, batches);
    }

    boolean selectAssembly(UUID expectedInstance, long expectedRevision, ResourceLocation id) {
        if (!live() || kind != FoundryKind.BENCH || job != null || !instance.equals(expectedInstance)) return false;
        var current = assemblyView();
        if (current.revision() != expectedRevision || current.recipe().filter(id::equals).isPresent()) return false;
        var holder = level.getRecipeManager().byKey(id).orElse(null);
        if (holder == null || !(holder.value() instanceof FoundryRecipe r) || r.kind() != kind) return false;
        selection = id;
        revision++;
        setChanged();
        return true;
    }

    @Override public boolean stepRecipe(int direction, int expected) {
        if (kind == FoundryKind.BENCH) return false;
        if (!live() || job != null || (direction != 1 && direction != -1)) return false;
        var available = choices();
        int index = index(available);
        if (available.isEmpty() || expected != index + 1 || (index == 0 && available.size() == 1)) return false;
        selection = available.get(index == -1 ? 0 : Math.floorMod(index + direction, available.size())).id();
        setChanged();
        return true;
    }

    private int missing(FoundryRecipe recipe) {
        for (int i = 0; i < recipe.parts().size(); i++)
            if (!recipe.parts().get(i).matches(slots.getStackInSlot(i))) return i;
        return -1;
    }

    private Status blocker(FoundryRecipe recipe) {
        int fault = fault();
        if (fault == FurnaceStructure.CONFLICT) return Status.CONFLICT;
        if (fault > FurnaceStructure.UNLOADED) return Status.UNLOADED;
        if (fault > 0) return Status.INCOMPLETE;
        if (LoadedBlocks.hasNeighborSignal((ServerLevel) level, worldPosition)) return Status.PAUSED;
        if (job == null) {
            if (recipe == null) return Status.NO_RECIPE;
            int slot = missing(recipe);
            if (slot >= 0) {
                if (slot == 2 && structure != null) return Status.FUEL;
                return signal() > 0 && slots.getStackInSlot(0).isEmpty() ? Status.COMPLETE : Status.INPUT;
            }
        }
        if (!BatchStock.fits(slots, output, job == null ? recipe.result() : job.output())) return Status.OUTPUT;
        if (structure != null) {
            if (job != null && !job.slag().isEmpty() && !structure.recovery()) return Status.REFIT;
            var slag = job == null ? recipe.secondary() : job.slag();
            if (structure.recovery() && !slag.isEmpty() && !BatchStock.fits(slots, output + 1, slag)) return Status.SLAG;
        }
        return null;
    }

    private int demand() {
        if (job == null && slots.getStackInSlot(0).isEmpty()) return 0;
        var recipe = job == null ? selected() : null;
        if (blocker(recipe) != null) return 0;
        return Math.max(0, (job == null ? recipe.energy() : job.energy()) - spent - power.getEnergyStored());
    }

    private void reserve(FoundryRecipe recipe) {
        if (selection == null) selection = choices().getFirst().id();
        List<ItemStack> escrow = new ArrayList<>();
        for (int i = 0; i < recipe.parts().size(); i++) {
            ItemStack part = slots.extractItem(i, recipe.parts().get(i).count(), false);
            if (structure == null || i != 2) escrow.add(part);
        }
        ItemStack slag = structure != null && structure.recovery() ? recipe.secondary().copy() : ItemStack.EMPTY;
        revision++;
        job = new FoundryOrder(selection, List.copyOf(escrow), recipe.result().copy(), slag, recipe.energy());
    }

    void run(ServerLevel server, BlockState state) {
        var before = job;
        rate = 0;
        if (live() && (job != null || !slots.getStackInSlot(0).isEmpty())) work(server);
        boolean lit = rate > 0;
        if (state.getValue(FoundryBlock.LIT) != lit && !isRemoved())
            server.setBlock(worldPosition, state.setValue(FoundryBlock.LIT, lit), Block.UPDATE_CLIENTS);
        else if (kind == FoundryKind.BENCH && before != job && live())
            server.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    private void work(ServerLevel server) {
        var recipe = job == null ? selected() : null;
        if (blocker(recipe) != null) return;
        int wanted = Math.min(kind.rate(), (job == null ? recipe.energy() : job.energy()) - spent);
        for (Direction side : FACES) {
            int allowed = power.receiveEnergy(wanted - power.getEnergyStored(), true);
            if (allowed <= 0) break;
            int supply = LocalPowerGrid.pullExternal(server, worldPosition, side, allowed);
            if (supply > 0) power.receiveEnergy(supply, false);
        }
        if (!live() || power.getEnergyStored() <= 0 && wanted > 0) return;
        // A foreign energy handler may have changed the selection or trays during the pull.
        if (kind == FoundryKind.BENCH && ((job == null && selected() != recipe) || blocker(recipe) != null)) return;
        if (job == null) {
            if (!live() || blocker(recipe) != null) return;
            reserve(recipe);
        }
        rate = power.spend(wanted);
        spent += rate;
        if (spent >= job.energy()) {
            FoundryOrder finished = job;
            job = null;
            revision++;
            spent = 0;
            if (batches < Integer.MAX_VALUE) batches++;
            // Publish comparator changes only after both trays have committed.
            loading = true;
            try {
                BatchStock.merge(slots, output, finished.output());
                if (!finished.slag().isEmpty()) BatchStock.merge(slots, output + 1, finished.slag());
            } finally {
                loading = false;
            }
            setChanged();
            server.playSound(null, worldPosition, structure != null ? SoundEvents.FIRE_EXTINGUISH : SoundEvents.IRON_TRAPDOOR_CLOSE,
                    SoundSource.BLOCKS, 0.35F, 1.15F);
        } else if (server.getGameTime() >= nextSound) {
            nextSound = server.getGameTime() + 32;
            var sound = switch (kind) {
                case FURNACE -> SoundEvents.FURNACE_FIRE_CRACKLE;
                case LATHE -> SoundEvents.GRINDSTONE_USE;
                case BENCH -> SoundEvents.PISTON_EXTEND;
            };
            server.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.28F, kind == FoundryKind.LATHE ? 1.4F : 0.72F);
        }
    }

    int signal() {
        if (suspended()) return 0;
        int signal = 0;
        for (int i = output; i < slots.getSlots(); i++) {
            var stack = slots.getStackInSlot(i);
            if (!stack.isEmpty()) signal = Math.max(signal, 1 + stack.getCount() * 14 / stack.getMaxStackSize());
        }
        return signal;
    }

    Status status() {
        Status blocker = blocker(job == null ? selected() : null);
        if (blocker != null) return blocker;
        if (job == null || rate == 0) return power.getEnergyStored() == 0 ? Status.NO_POWER : Status.READY;
        if (structure != null && spent * 5L < job.energy()) return Status.HEATING;
        return rate < kind.rate() ? Status.LIMITED : Status.WORKING;
    }

    @Override public int read(int index) {
        return switch (index) {
            case 0 -> status().ordinal();
            case 1 -> spent;
            case 2 -> job == null ? 0 : job.energy();
            case 3 -> kind == FoundryKind.BENCH ? front().get3DDataValue() : fault();
            case 4 -> kind == FoundryKind.BENCH ? batches : structure != null && (job == null ? structure.recovery() : !job.slag().isEmpty()) ? 1 : 0;
            case 5 -> index(choices());
            case 6 -> power.getEnergyStored();
            case 7 -> rate;
            default -> 0;
        };
    }

    void dismantle() {
        if (dismantled || suspended()) return;
        dismantled = true;
        for (int i = 0; i < slots.getSlots(); i++) drop(slots.getStackInSlot(i));
        if (job != null) job.inputs().forEach(this::drop);
    }

    private void drop(ItemStack stack) {
        if (!stack.isEmpty()) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack.copy());
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public MachineMenu createMenu(int id, Inventory inventory, Player player) {
        if (!accessible(player) || inventory.player != player) return null;
        if (kind == FoundryKind.BENCH) return new AssemblyMenu(id, inventory, this, slots);
        return new MachineMenu(FoundryMachines.MENUS.get(kind).get(), id, inventory, kind.layout, this, slots, this);
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (suspended()) {
            tag.merge(quarantine);
            return;
        }
        if (kind == FoundryKind.BENCH) {
            tag.putInt("BenchSchema", AssemblySave.VERSION);
            tag.putUUID("BenchId", instance);
        }
        tag.put("Inventory", slots.serializeNBT(registries));
        tag.putInt("Energy", power.getEnergyStored());
        tag.putInt("Batches", batches);
        if (selection != null) tag.putString("Selection", selection.toString());
        if (job != null) tag.put("Job", job.save(registries, spent));
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        revision++;
        var active = tag.getCompound("Job");
        var loaded = FoundryOrder.load(active, registries, kind);
        if (kind == FoundryKind.BENCH) {
            if (!AssemblySave.supported(tag, registries, loaded)) {
                quarantine = tag.copy();
                com.mojang.logging.LogUtils.getLogger().warn("Suspending Assembly Bench at {}. Preserve save and restore from backup.", worldPosition);
                return;
            }
            quarantine = null;
            if (tag.contains("BenchSchema")) instance = tag.getUUID("BenchId");
        }
        loading = true;
        try { slots.deserializeNBT(registries, tag.getCompound("Inventory")); }
        finally { loading = false; }
        power.restore(tag.getInt("Energy"));
        batches = Math.max(0, tag.getInt("Batches"));
        job = loaded;
        spent = job == null ? 0 : Math.clamp(active.getInt("Spent"), 0, job.energy());
        selection = job == null ? ResourceLocation.tryParse(tag.getString("Selection")) : job.recipe();
        rate = 0;
    }
}
