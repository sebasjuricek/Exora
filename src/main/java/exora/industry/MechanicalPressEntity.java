package exora.industry;

import exora.energy.CrankReceiver;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class MechanicalPressEntity extends BlockEntity implements WorldlyContainer, CrankReceiver {
    static final int INPUT = 0;
    static final int OUTPUT = 1;
    private static final int STROKE_INTERVAL_TICKS = 4;
    private static final int[] TOP = {INPUT};
    private static final int[] BOTTOM = {OUTPUT};
    private static final int[] CLOSED = {};
    private final NonNullList<ItemStack> slots = NonNullList.withSize(2, ItemStack.EMPTY);

    // Only the reserved blank has material value until the result is committed.
    private record Job(ResourceLocation recipe, UUID operator, ItemStack blank, ItemStack result, int required) {}
    private Job job;
    private int progress;
    private long nextStroke;
    private ItemStack display = ItemStack.EMPTY;
    private long animationStart = Long.MIN_VALUE;

    public enum Condition { EMPTY, LOADED, WORKING, BLOCKED, PAUSED, NO_CRANK, INVALID, OUTPUT }

    public MechanicalPressEntity(BlockPos pos, BlockState state) {
        super(WorkshopMachines.PRESS_ENTITY.get(), pos, state);
    }

    private Optional<RecipeHolder<PressingRecipe>> recipeFor(ItemStack stack) {
        if (level == null || stack.isEmpty()) return Optional.empty();
        return level.getRecipeManager().getRecipeFor(WorkshopMachines.PRESSING.get(), new SingleRecipeInput(stack), level);
    }

    @Override
    public boolean acceptsCrank(Direction port) {
        return port == getBlockState().getValue(MechanicalPressBlock.FACING);
    }

    @Override
    public boolean crank(Direction port, Player operator) {
        if (!(level instanceof ServerLevel server) || operator.isSpectator() || !acceptsCrank(port)
                || server.getGameTime() < nextStroke || isFinished() || server.hasNeighborSignal(worldPosition)) return false;
        if (job == null) {
            var recipe = recipeFor(getItem(INPUT));
            if (recipe.isEmpty()) return false;
            var holder = recipe.get();
            ItemStack result = holder.value().assemble(new SingleRecipeInput(getItem(INPUT)), level.registryAccess());
            ItemStack blank = getItem(INPUT).split(1);
            job = new Job(holder.id(), operator.getUUID(), blank, result, holder.value().work());
        }
        progress++;
        nextStroke = level.getGameTime() + STROKE_INTERVAL_TICKS;
        commitIfReady();
        setChanged();
        syncDisplay();
        server.blockEvent(worldPosition, getBlockState().getBlock(), MechanicalPressBlock.STROKE_EVENT, 0);
        return true;
    }

    private boolean isFinished() {
        return job != null && progress == job.required();
    }

    void commitIfReady() {
        if (!isFinished()) return;
        ItemStack output = getItem(OUTPUT);
        ItemStack result = job.result();
        if (!output.isEmpty() && (!ItemStack.isSameItemSameComponents(output, result)
                || output.getCount() + result.getCount() > result.getMaxStackSize())) return;
        slots.set(OUTPUT, result.copyWithCount(output.getCount() + result.getCount()));
        job = null;
        progress = 0;
        setChanged();
        syncDisplay();
    }

    Condition condition() {
        if (isFinished()) return Condition.BLOCKED;
        if (job == null && getItem(INPUT).isEmpty()) return getItem(OUTPUT).isEmpty() ? Condition.EMPTY : Condition.OUTPUT;
        if (job == null && recipeFor(getItem(INPUT)).isEmpty()) return Condition.INVALID;
        if (level instanceof ServerLevel server) {
            if (server.hasNeighborSignal(worldPosition)) return Condition.PAUSED;
            var face = getBlockState().getValue(MechanicalPressBlock.FACING);
            var drive = worldPosition.relative(face);
            if (!server.isLoaded(drive)) return Condition.NO_CRANK;
            var state = server.getBlockState(drive);
            if (!state.is(WorkshopMachines.HAND_CRANK.get()) || state.getValue(exora.energy.HandCrankBlock.FACING) != face)
                return Condition.NO_CRANK;
        }
        return job == null ? Condition.LOADED : Condition.WORKING;
    }

    int progress() { return progress; }

    int required() { return job == null ? 0 : job.required(); }

    boolean ownsJob(Player player) { return job != null && job.operator().equals(player.getUUID()); }

    @Override
    public Component status() {
        return switch (condition()) {
            case EMPTY -> Component.translatable("press.exora.empty");
            case LOADED -> Component.translatable("press.exora.loaded");
            case WORKING -> Component.translatable("press.exora.progress", progress, required());
            case BLOCKED -> Component.translatable("press.exora.blocked");
            case PAUSED -> Component.translatable("press.exora.paused");
            case NO_CRANK -> Component.translatable("press.exora.no_crank");
            case INVALID -> Component.translatable("press.exora.missing_recipe");
            case OUTPUT -> Component.translatable("press.exora.collect");
        };
    }

    private ItemStack visibleStock() {
        if (job != null) return job.blank().copyWithCount(1);
        ItemStack input = getItem(INPUT);
        return (input.isEmpty() ? getItem(OUTPUT) : input).copyWithCount(1);
    }

    private void syncDisplay() {
        if (!(level instanceof ServerLevel server)) return;
        ItemStack visible = visibleStock();
        if (ItemStack.matches(display, visible)) return;
        display = visible;
        BlockState state = getBlockState();
        server.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("Stock", visibleStock().saveOptional(registries));
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        display = ItemStack.parseOptional(registries, tag.getCompound("Stock"));
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        handleUpdateTag(packet.getTag(), registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }

    public ItemStack displayedStock() { return display; }

    void animateStroke() {
        if (level != null && level.isClientSide) animationStart = level.getGameTime();
    }

    public float ramTravel(float partialTick) {
        if (level == null || animationStart == Long.MIN_VALUE) return 0.0F;
        float elapsed = level.getGameTime() - animationStart + partialTick;
        float phase = Mth.clamp(elapsed / STROKE_INTERVAL_TICKS, 0.0F, 1.0F);
        return Mth.sin(Mth.PI * phase) * (3.25F / 16.0F);
    }

    // Retry after the inventory transaction has settled (a hopper can probe or roll back a transfer).
    private void inventoryChanged(int slot) {
        setChanged();
        syncDisplay();
        if (slot == OUTPUT) scheduleCommit();
    }

    private void scheduleCommit() {
        if (level != null && !level.isClientSide && isFinished())
            level.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel) display = visibleStock();
        scheduleCommit();
    }

    ItemStack cancelJob(Player player) {
        if (!ownsJob(player) || player.isSpectator()) return ItemStack.EMPTY;
        ItemStack blank = job.blank();
        job = null;
        progress = 0;
        setChanged();
        syncDisplay();
        return blank;
    }

    void dropContents() {
        Containers.dropContents(level, worldPosition, slots);
        if (job != null) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), job.blank());
            job = null;
            progress = 0;
        }
        clearContent();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, slots, registries);
        tag.putLong("NextStroke", nextStroke);
        if (job != null) {
            CompoundTag active = new CompoundTag();
            active.putString("Recipe", job.recipe().toString());
            active.putUUID("Operator", job.operator());
            active.put("Blank", job.blank().save(registries));
            active.put("Result", job.result().save(registries));
            active.putInt("Required", job.required());
            active.putInt("Progress", progress);
            tag.put("Job", active);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        slots.clear();
        ContainerHelper.loadAllItems(tag, slots, registries);
        nextStroke = tag.getLong("NextStroke");
        job = null;
        progress = 0;
        if (tag.contains("Job")) {
            CompoundTag active = tag.getCompound("Job");
            job = new Job(ResourceLocation.parse(active.getString("Recipe")), active.getUUID("Operator"),
                    ItemStack.parseOptional(registries, active.getCompound("Blank")),
                    ItemStack.parseOptional(registries, active.getCompound("Result")), active.getInt("Required"));
            progress = Math.clamp(active.getInt("Progress"), 0, Math.max(0, job.required()));
        }
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return switch (side) {
            case UP -> TOP;
            case DOWN -> BOTTOM;
            default -> CLOSED;
        };
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == INPUT && recipeFor(stack).isPresent();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.UP && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.DOWN && slot == OUTPUT;
    }

    @Override
    public int getContainerSize() {
        return slots.size();
    }

    @Override
    public boolean isEmpty() {
        return slots.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return slots.get(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        slots.set(slot, stack);
        inventoryChanged(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack taken = ContainerHelper.removeItem(slots, slot, count);
        if (!taken.isEmpty()) inventoryChanged(slot);
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(slots, slot);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        slots.clear();
        inventoryChanged(OUTPUT);
    }
}
