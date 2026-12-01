package exora.industry;

import exora.core.machine.MachineKinds;
import exora.core.machine.MachineStatus;
import exora.equipment.Chargeable;
import exora.equipment.ItemCharge;
import exora.materials.ElectricalMaterials;
import exora.materials.WorkshopMaterials;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Assembles contacts, coils, circuits and relays, and is the only station that restores the service
 * condition of an Engineer's piece. Both jobs are server-side and both consume their stock once.
 */
public final class ElectronicsWorkbenchEntity extends ProcessingMachineEntity {
    public static final int FIRST_INPUT = 0;
    public static final int LAST_INPUT = 3;
    public static final int SERVICE_SLOT = 4;
    public static final int OUTPUT = 5;
    public static final int RATE = 16;
    public static final int CAPACITY = 4000;
    public static final int SERVICE_ENERGY = 640;
    public static final int SERVICE = 1;

    public ElectronicsWorkbenchEntity(BlockPos pos, BlockState state) {
        super(ElectricMachines.WORKBENCH_ENTITY.get(), pos, state, MachineKinds.ELECTRONICS_WORKBENCH, CAPACITY, RATE);
    }

    @Override
    protected void startJob() {
        if (level == null) return;
        List<ItemStack> present = new ArrayList<>();
        for (int slot = FIRST_INPUT; slot <= LAST_INPUT; slot++) {
            if (!getItem(slot).isEmpty()) present.add(getItem(slot));
        }
        if (present.isEmpty()) return;
        for (RecipeHolder<MachineRecipe> holder : level.getRecipeManager()
                .getAllRecipesFor(ElectricMachines.ASSEMBLING.get())) {
            MachineRecipe recipe = holder.value();
            if (!recipe.matches(present) || recipe.results().isEmpty()) continue;
            ItemStack result = recipe.results().get(0);
            if (!hasRoomFor(OUTPUT, result)) return;
            List<ItemStack> reserved = new ArrayList<>();
            for (int slot = FIRST_INPUT; slot <= LAST_INPUT; slot++) {
                ItemStack stack = getItem(slot);
                if (stack.isEmpty()) continue;
                reserved.add(stack.split(1));
            }
            setChanged();
            beginJob(reserved, recipe.results(), recipe.energy());
            return;
        }
    }

    @Override
    public void runAction(Player player, int id) {
        if (id != SERVICE) return;
        ItemStack tool = getItem(SERVICE_SLOT);
        if (!(tool.getItem() instanceof Chargeable)) {
            player.displayClientMessage(Component.translatable("workbench.exora.service.empty"), true);
            return;
        }
        if (!ItemCharge.needsService(tool)) {
            player.displayClientMessage(Component.translatable("workbench.exora.service.clean"), true);
            return;
        }
        if (energy().getEnergyStored() < SERVICE_ENERGY) {
            player.displayClientMessage(Component.translatable("workbench.exora.service.no_power", SERVICE_ENERGY), true);
            return;
        }
        if (!hasInput(ElectricalMaterials.CONTACT_STRIP.get())
                || !hasInput(WorkshopMaterials.IRON_PRESSED_PLATE.get())) {
            player.displayClientMessage(Component.translatable("workbench.exora.service.materials"), true);
            return;
        }
        consumeOne(ElectricalMaterials.CONTACT_STRIP.get());
        consumeOne(WorkshopMaterials.IRON_PRESSED_PLATE.get());
        energy().drainInternal(SERVICE_ENERGY);
        ItemCharge.service(tool);
        setChanged();
        player.displayClientMessage(Component.translatable("workbench.exora.service.done"), true);
    }

    private boolean hasInput(Item item) {
        for (int slot = FIRST_INPUT; slot <= LAST_INPUT; slot++) {
            if (getItem(slot).is(item)) return true;
        }
        return false;
    }

    private void consumeOne(Item item) {
        for (int slot = FIRST_INPUT; slot <= LAST_INPUT; slot++) {
            ItemStack stack = getItem(slot);
            if (!stack.is(item)) continue;
            stack.shrink(1);
            if (stack.isEmpty()) setItem(slot, ItemStack.EMPTY);
            return;
        }
    }

    @Override
    protected MachineStatus idleStatus() {
        List<ItemStack> present = new ArrayList<>();
        for (int slot = FIRST_INPUT; slot <= LAST_INPUT; slot++) {
            if (!getItem(slot).isEmpty()) present.add(getItem(slot));
        }
        if (present.isEmpty()) {
            return getItem(OUTPUT).isEmpty() ? MachineStatus.IDLE : MachineStatus.COMPLETE;
        }
        if (level == null) return MachineStatus.IDLE;
        for (RecipeHolder<MachineRecipe> holder : level.getRecipeManager()
                .getAllRecipesFor(ElectricMachines.ASSEMBLING.get())) {
            if (holder.value().matches(present)) return MachineStatus.READY;
        }
        return MachineStatus.INVALID_INPUT;
    }

    @Override
    protected MachineStatus resolveStatus() {
        if (job() == null && !getItem(SERVICE_SLOT).isEmpty()
                && getItem(SERVICE_SLOT).getItem() instanceof Chargeable) {
            MachineStatus base = super.resolveStatus();
            if (base == MachineStatus.IDLE && ItemCharge.needsService(getItem(SERVICE_SLOT))) {
                return energy().isEmpty() ? MachineStatus.NO_POWER : MachineStatus.MISSING_TOOL;
            }
            return base;
        }
        return super.resolveStatus();
    }

    @Override
    public boolean canPlaceIn(int slot, ItemStack stack) {
        if (slot == SERVICE_SLOT) return stack.getItem() instanceof Chargeable;
        return slot >= FIRST_INPUT && slot <= LAST_INPUT;
    }
}
