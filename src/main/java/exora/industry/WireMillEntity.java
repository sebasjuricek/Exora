package exora.industry;

import exora.core.machine.MachineKinds;
import exora.core.machine.MachineStatus;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Draws conductor from a plate. The mill takes one plate per job and commits one bundle of wire,
 * which is the difference between hand shaping and a repeatable supply.
 */
public final class WireMillEntity extends ProcessingMachineEntity {
    public static final int INPUT = 0;
    public static final int OUTPUT = 1;
    public static final int RATE = 16;
    public static final int CAPACITY = 4000;

    public WireMillEntity(BlockPos pos, BlockState state) {
        super(ElectricMachines.WIRE_MILL_ENTITY.get(), pos, state, MachineKinds.WIRE_MILL, CAPACITY, RATE);
    }

    @Override
    protected void startJob() {
        if (level == null) return;
        ItemStack input = getItem(INPUT);
        if (input.isEmpty()) return;
        List<ItemStack> single = List.of(input.copyWithCount(1));
        for (RecipeHolder<MachineRecipe> holder : level.getRecipeManager()
                .getAllRecipesFor(ElectricMachines.WINDING.get())) {
            MachineRecipe recipe = holder.value();
            if (!recipe.matches(single) || recipe.results().isEmpty()) continue;
            if (!hasRoomFor(OUTPUT, recipe.results().get(0))) return;
            ItemStack reserved = input.split(1);
            setChanged();
            beginJob(List.of(reserved), recipe.results(), recipe.energy());
            return;
        }
    }

    @Override
    protected MachineStatus idleStatus() {
        ItemStack input = getItem(INPUT);
        if (input.isEmpty()) return getItem(OUTPUT).isEmpty() ? MachineStatus.IDLE : MachineStatus.COMPLETE;
        if (level == null) return MachineStatus.IDLE;
        List<ItemStack> single = List.of(input.copyWithCount(1));
        for (RecipeHolder<MachineRecipe> holder : level.getRecipeManager()
                .getAllRecipesFor(ElectricMachines.WINDING.get())) {
            if (holder.value().matches(single)) return MachineStatus.READY;
        }
        return MachineStatus.INVALID_INPUT;
    }

    @Override
    public boolean canPlaceIn(int slot, ItemStack stack) {
        return slot == INPUT;
    }
}
