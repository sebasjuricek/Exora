package exora.industry;

import exora.core.LoadedBlocks;
import exora.energy.CrankReceiver;
import exora.energy.HandCrankBlockEntity;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;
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
    private record Turn(UUID key, UUID user, HandCrankBlockEntity handle, long expiry, boolean retried) {}
    private Turn turn;
    private boolean dismantled;
    private CompoundTag sealed;

    boolean sealed() { return sealed != null; }
    Object reservation() { return job; }

    boolean accessible(Player player) {
        return live() && player.level() == level && player.isAlive() && !player.isSpectator()
                && level.mayInteract(player, worldPosition) && player.canInteractWithBlock(worldPosition, 4);
    }

    private boolean live() {
        return !isRemoved() && !dismantled && !sealed() && level instanceof ServerLevel server
                && LoadedBlocks.loadedState(server, worldPosition) != null
                && server.shouldTickBlocksAt(ChunkPos.asLong(worldPosition)) && server.getBlockEntity(worldPosition) == this;
    }

    UUID turnKey() { return turn == null ? null : turn.key; }

    boolean consumeTurn(Player player, HandCrankBlockEntity crank, UUID key) {
        if (turn == null || !turn.key.equals(key) || !turn.user.equals(player.getUUID())) return false;
        Turn current = turn;
        turn = null;
        if (crank != current.handle || crank.isRemoved() || job == null || isFinished()
                || !accessible(player) || level.getGameTime() > current.expiry) return false;
        if (level.getGameTime() >= nextStroke) return true;
        // The client can run ahead by a tick. Rotate the grant once, never queue work on the server.
        if (!current.retried && player instanceof ServerPlayer serverPlayer && condition() == Condition.WORKING)
            offer(serverPlayer, crank, current.expiry, true);
        return false;
    }

    private void offer(ServerPlayer player, HandCrankBlockEntity crank, long expiry, boolean retried) {
        turn = new Turn(UUID.randomUUID(), player.getUUID(), crank, expiry, retried);
        PacketDistributor.sendToPlayer(player, new PressActions.Turn(crank.getBlockPos(), turn.key));
    }

    ItemStack expectedProduct() {
        if (job != null) return job.result();
        return recipeFor(getItem(INPUT)).map(holder -> holder.value().result()).orElse(ItemStack.EMPTY);
    }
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
        if (!(level instanceof ServerLevel server) || operator.isSpectator() || !accessible(operator) || !acceptsCrank(port)
                || server.getGameTime() < nextStroke || isFinished() || LoadedBlocks.hasNeighborSignal(server, worldPosition)) return false;
        var handle = worldPosition.relative(port);
        if (!server.mayInteract(operator, handle) || !operator.canInteractWithBlock(handle, 0)
                || LoadedBlocks.loadedState(server, handle) == null || !server.shouldTickBlocksAt(ChunkPos.asLong(handle))
                || !(server.getBlockEntity(handle) instanceof HandCrankBlockEntity crank)
                || crank.getBlockState().getValue(exora.energy.HandCrankBlock.FACING) != port) return false;
        turn = null;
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
        if (job != null && !isFinished() && operator instanceof ServerPlayer player && player.getMainHandItem().isEmpty()) {
            offer(player, crank, nextStroke + 16, false);
        }
        setChanged();
        syncDisplay();
        if (job != null) WorkshopSound.play(server, worldPosition,
                isFinished() ? WorkshopSound.STOP : WorkshopSound.STROKE, .35f);
        server.blockEvent(worldPosition, getBlockState().getBlock(), MechanicalPressBlock.STROKE_EVENT, job == null ? 1 : 0);
        return true;
    }

    public boolean hasSettledOutput() { return job == null && !getItem(OUTPUT).isEmpty(); }

    private boolean isFinished() {
        return job != null && progress == job.required();
    }

    void commitIfReady() {
        if (!isFinished() || !live()) return;
        ItemStack output = getItem(OUTPUT);
        ItemStack result = job.result();
        if (!output.isEmpty() && (!ItemStack.isSameItemSameComponents(output, result)
                || output.getCount() + result.getCount() > result.getMaxStackSize())) return;
        slots.set(OUTPUT, result.copyWithCount(output.getCount() + result.getCount()));
        WorkshopSound.play(level, worldPosition, WorkshopSound.FINISH, .54f);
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
            if (LoadedBlocks.hasNeighborSignal(server, worldPosition)) return Condition.PAUSED;
            var face = getBlockState().getValue(MechanicalPressBlock.FACING);
            var drive = worldPosition.relative(face);
            if (LoadedBlocks.loadedState(server, drive) == null) return Condition.NO_CRANK;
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

    private int wheelStep = -1;

    void animateStroke(boolean completed) {
        if (level == null || !level.isClientSide) return;
        animationStart = level.getGameTime();
        wheelStep = (wheelStep + 1) & 3;
        if (!completed) return;
        Direction face = getBlockState().getValue(MechanicalPressBlock.FACING);
        var point = worldPosition.getCenter().relative(face, .26);
        Direction side = face.getClockWise();
        for (int sign = -1; sign <= 1; sign += 2) {
            level.addParticle(net.minecraft.core.particles.ParticleTypes.WAX_OFF,
                    point.x, point.y - .14, point.z, .06 * sign * side.getStepX(), .01, .06 * sign * side.getStepZ());
        }
    }

    public float wheelAngle(float partialTick) {
        return wheelStep < 0 ? 0 : 90 * (wheelStep + phase(partialTick));
    }

    private float phase(float partialTick) {
        if (level == null || animationStart == Long.MIN_VALUE) return 0.0F;
        float elapsed = level.getGameTime() - animationStart + partialTick;
        return Mth.clamp(elapsed / STROKE_INTERVAL_TICKS, 0.0F, 1.0F);
    }

    public float ramTravel(float partialTick) {
        float phase = phase(partialTick);
        float travel = phase < .4f ? phase / .4f : (1 - phase) / .6f;
        return travel * travel * (3 - 2 * travel) * (3.25F / 16.0F);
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
        if (!ownsJob(player) || !accessible(player)) return ItemStack.EMPTY;
        turn = null;
        WorkshopSound.play(level, worldPosition, WorkshopSound.LOAD, .34f);
        ItemStack blank = job.blank();
        job = null;
        progress = 0;
        setChanged();
        syncDisplay();
        return blank;
    }

    void dropContents() {
        if (dismantled || sealed()) return;
        dismantled = true;
        turn = null;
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
        if (sealed()) {
            tag.merge(sealed);
            return;
        }
        tag.putInt("PressSchema", 1);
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
        job = null;
        progress = 0;
        turn = null;
        sealed = null;
        if (!PressSave.supported(tag, registries)) {
            sealed = tag.copy();
            com.mojang.logging.LogUtils.getLogger().warn("Suspending Mechanical Press at {}. Restore a supported backup.", worldPosition);
            return;
        }
        ContainerHelper.loadAllItems(tag, slots, registries);
        nextStroke = tag.getLong("NextStroke");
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
        if (sealed() || isRemoved() || dismantled) return CLOSED;
        return switch (side) {
            case UP -> TOP;
            case DOWN -> BOTTOM;
            default -> CLOSED;
        };
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !sealed() && !isRemoved() && !dismantled && slot == INPUT && recipeFor(stack).isPresent();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return side == Direction.UP && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return live() && side == Direction.DOWN && slot == OUTPUT;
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
        return accessible(player);
    }

    @Override
    public void clearContent() {
        slots.clear();
        inventoryChanged(OUTPUT);
    }
}
