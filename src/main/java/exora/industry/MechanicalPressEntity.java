package exora.industry;

import exora.core.WorkshopProgress;
import exora.core.WorkshopProgress.Stage;
import exora.energy.CrankReceiver;
import exora.energy.RotaryReceiver;
import exora.energy.ShaftRoute;
import exora.energy.WaterWheelBlock;
import exora.materials.WorkshopMaterials;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;

public final class MechanicalPressEntity extends BlockEntity implements WorldlyContainer, CrankReceiver, RotaryReceiver {
    static final int INPUT = 0;
    static final int OUTPUT = 1;
    private static final int STROKE_INTERVAL_TICKS = 4;
    private static final int[] TOP = {INPUT};
    private static final int[] BOTTOM = {OUTPUT};
    private static final int[] CLOSED = {};
    private final NonNullList<ItemStack> slots = NonNullList.withSize(2, ItemStack.EMPTY);

    // Only the reserved blank has material value until the result is committed.
    private record Job(ResourceLocation recipe, UUID operator, ItemStack blank, ItemStack result, int required, boolean provesPressing) {}
    private Job job;
    private int progress;
    private long nextStroke;
    private UUID rotaryOperator;

    public MechanicalPressEntity(BlockPos pos, BlockState state) {
        super(WorkshopMachines.PRESS_ENTITY.get(), pos, state);
    }

    private Optional<RecipeHolder<PressingRecipe>> recipeFor(ItemStack stack) {
        if (level == null || stack.isEmpty()) return Optional.empty();
        return level.getRecipeManager().getRecipeFor(WorkshopMachines.PRESSING.get(), new SingleRecipeInput(stack), level);
    }

    @Override
    public boolean acceptsCrank(Direction port) {
        return acceptsRotary(port);
    }

    @Override
    public boolean acceptsRotary(Direction port) {
        return port == getBlockState().getValue(MechanicalPressBlock.FACING);
    }

    @Override
    public boolean crank(Direction port, Player operator) {
        return !operator.isSpectator() && applyWork(port, operator.getUUID());
    }

    @Override
    public boolean receiveRotaryWork(Direction port) {
        return rotaryOperator != null && applyWork(port, rotaryOperator);
    }

    private boolean applyWork(Direction port, UUID operator) {
        if (!(level instanceof ServerLevel server) || !acceptsRotary(port)
                || server.getGameTime() < nextStroke || isFinished()) return false;
        if (job == null) {
            if (!knowsPressing(server, operator)) return false;
            var recipe = recipeFor(getItem(INPUT));
            if (recipe.isEmpty()) return false;
            var holder = recipe.get();
            ItemStack result = holder.value().assemble(new SingleRecipeInput(getItem(INPUT)), level.registryAccess());
            ItemStack blank = getItem(INPUT).split(1);
            job = new Job(holder.id(), operator, blank, result, holder.value().work(),
                    blank.is(WorkshopMaterials.METAL_BLANKS) && result.is(WorkshopMaterials.PRESSED_PLATES));
        }
        progress++;
        nextStroke = level.getGameTime() + STROKE_INTERVAL_TICKS;
        commitIfReady();
        setChanged();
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
        Job finished = job;
        slots.set(OUTPUT, result.copyWithCount(output.getCount() + result.getCount()));
        job = null;
        progress = 0;
        setChanged();
        if (finished.provesPressing() && level instanceof ServerLevel server) {
            NeoForge.EVENT_BUS.post(new PlatePressedEvent(server, finished.operator()));
        }
    }

    private static boolean knowsPressing(ServerLevel level, UUID player) {
        return WorkshopProgress.get(level).stage(player).includes(Stage.MECHANICAL_WORKING);
    }

    Component toggleRotary(Player player) {
        if (!(level instanceof ServerLevel server) || player.isSpectator() || !knowsPressing(server, player.getUUID()))
            return Component.translatable("press.exora.locked");
        if (rotaryOperator != null) {
            rotaryOperator = null;
            setChanged();
            return Component.translatable("press.exora.rotary_disabled");
        }
        rotaryOperator = player.getUUID();
        setChanged();
        return workshopStatus(player);
    }

    Component workshopStatus(Player player) {
        Component jobStatus = status(player);
        if (!(level instanceof ServerLevel server)) return jobStatus;
        var end = ShaftRoute.trace(server, worldPosition, getBlockState().getValue(MechanicalPressBlock.FACING));
        if (rotaryOperator == null && !end.reachesWheel()) return jobStatus;
        Component drive = rotaryOperator == null ? Component.translatable("press.exora.rotary_idle")
                : end.reachesWheel() ? WaterWheelBlock.flowStatus(server, end.pos()) : end.status();
        return Component.translatable("press.exora.status_with_drive", jobStatus, drive);
    }

    @Override
    public Component rotaryStatus() {
        return rotaryOperator == null ? Component.translatable("press.exora.rotary_idle") : status();
    }

    @Override
    public Component status(Player player) {
        if (job == null && rotaryOperator == null && !getItem(INPUT).isEmpty()
                && level instanceof ServerLevel server && !knowsPressing(server, player.getUUID()))
            return Component.translatable("press.exora.locked");
        return status();
    }

    @Override
    public Component status() {
        if (isFinished()) return Component.translatable("press.exora.blocked", job.result().getHoverName());
        if (job != null) return Component.translatable("press.exora.progress", job.result().getHoverName(), progress, job.required());
        ItemStack input = getItem(INPUT);
        if (!getItem(OUTPUT).isEmpty()) return Component.translatable("press.exora.collect", getItem(OUTPUT).getHoverName(), getItem(OUTPUT).getCount());
        if (!input.isEmpty()) {
            if (recipeFor(input).isEmpty()) return Component.translatable("press.exora.missing_recipe", input.getHoverName());
            return Component.translatable(rotaryOperator == null ? "press.exora.loaded" : "press.exora.rotary_loaded",
                    input.getHoverName(), input.getCount());
        }
        return Component.translatable("press.exora.empty");
    }

    // Retry after the inventory transaction has settled (a hopper can probe or roll back a transfer).
    private void inventoryChanged(int slot) {
        setChanged();
        if (slot == OUTPUT) scheduleCommit();
    }

    private void scheduleCommit() {
        if (level != null && !level.isClientSide && isFinished())
            level.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        scheduleCommit();
    }

    ItemStack cancelJob(Player player) {
        if (job == null || !job.operator().equals(player.getUUID())) return ItemStack.EMPTY;
        ItemStack blank = job.blank();
        job = null;
        progress = 0;
        setChanged();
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
        if (rotaryOperator != null) tag.putUUID("RotaryOperator", rotaryOperator);
        if (job != null) {
            CompoundTag active = new CompoundTag();
            active.putString("Recipe", job.recipe().toString());
            active.putUUID("Operator", job.operator());
            active.put("Blank", job.blank().save(registries));
            active.put("Result", job.result().save(registries));
            active.putInt("Required", job.required());
            active.putInt("Progress", progress);
            active.putBoolean("ProvesPressing", job.provesPressing());
            tag.put("Job", active);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        slots.clear();
        ContainerHelper.loadAllItems(tag, slots, registries);
        nextStroke = tag.getLong("NextStroke");
        rotaryOperator = tag.hasUUID("RotaryOperator") ? tag.getUUID("RotaryOperator") : null;
        job = null;
        progress = 0;
        if (tag.contains("Job")) {
            CompoundTag active = tag.getCompound("Job");
            job = new Job(ResourceLocation.parse(active.getString("Recipe")), active.getUUID("Operator"),
                    ItemStack.parseOptional(registries, active.getCompound("Blank")),
                    ItemStack.parseOptional(registries, active.getCompound("Result")), active.getInt("Required"),
                    active.getBoolean("ProvesPressing"));
            progress = active.getInt("Progress");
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
