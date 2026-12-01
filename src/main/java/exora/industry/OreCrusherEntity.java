package exora.industry;

import exora.core.machine.MachineKinds;
import exora.core.machine.MachineStatus;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Doubles raw ore. Both outputs are reserved before the input is taken and committed together, so a
 * full tailings slot stops the crusher instead of losing the concentrate.
 */
public final class OreCrusherEntity extends ProcessingMachineEntity {
    public static final int INPUT = 0;
    public static final int PRIMARY = 1;
    public static final int SECONDARY = 2;
    public static final int RATE = 24;
    public static final int CAPACITY = 4000;

    public OreCrusherEntity(BlockPos pos, BlockState state) {
        super(ElectricMachines.CRUSHER_ENTITY.get(), pos, state, MachineKinds.ORE_CRUSHER, CAPACITY, RATE);
    }

    @Override
    protected void startJob() {
        if (level == null) return;
        ItemStack input = getItem(INPUT);
        if (input.isEmpty()) return;
        List<ItemStack> single = List.of(input.copyWithCount(1));
        for (RecipeHolder<MachineRecipe> holder : level.getRecipeManager()
                .getAllRecipesFor(ElectricMachines.CRUSHING.get())) {
            MachineRecipe recipe = holder.value();
            if (!recipe.matches(single)) continue;
            List<ItemStack> results = recipe.results();
            if (results.isEmpty()) return;
            if (!hasRoomFor(PRIMARY, results.get(0))) return;
            if (results.size() > 1 && !hasRoomFor(SECONDARY, results.get(1))) return;
            ItemStack reserved = input.split(1);
            setChanged();
            beginJob(List.of(reserved), results, recipe.energy());
            return;
        }
    }

    @Override
    protected MachineStatus idleStatus() {
        ItemStack input = getItem(INPUT);
        if (input.isEmpty()) {
            return getItem(PRIMARY).isEmpty() && getItem(SECONDARY).isEmpty()
                    ? MachineStatus.IDLE : MachineStatus.COMPLETE;
        }
        if (level == null) return MachineStatus.IDLE;
        List<ItemStack> single = List.of(input.copyWithCount(1));
        for (RecipeHolder<MachineRecipe> holder : level.getRecipeManager()
                .getAllRecipesFor(ElectricMachines.CRUSHING.get())) {
            if (holder.value().matches(single)) return MachineStatus.READY;
        }
        return MachineStatus.INVALID_INPUT;
    }

    @Override
    public boolean canPlaceIn(int slot, ItemStack stack) {
        return slot == INPUT;
    }
}
