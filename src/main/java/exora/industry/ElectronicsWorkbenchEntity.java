package exora.industry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.state.BlockState;

public final class ElectronicsWorkbenchEntity extends ProcessingEntity {
    public ElectronicsWorkbenchEntity(BlockPos pos, BlockState state) {
        super(ElectricalMachines.WORKBENCH_ENTITY.get(), pos, state, ProcessingKind.ELECTRONICS_WORKBENCH);
    }

    @Override
    protected boolean accepts(int slot, ItemStack stack) {
        if (slot < 0 || slot >= kind().inputCount() || level == null) return false;
        for (var holder : level.getRecipeManager().getAllRecipesFor(ElectricalMachines.ASSEMBLING.get()))
            for (Ingredient ingredient : holder.value().ingredients())
                if (ingredient.test(stack)) return true;
        return false;
    }

    @Override
    protected List<Match> matches() {
        if (level == null) return List.of();
        int occupied = 0;
        for (int slot = 0; slot < kind().inputCount(); slot++) if (!slots.getStackInSlot(slot).isEmpty()) occupied++;
        if (occupied == 0) return List.of();
        List<RecipeHolder<AssemblingRecipe>> recipes = new ArrayList<>(
                level.getRecipeManager().getAllRecipesFor(ElectricalMachines.ASSEMBLING.get()));
        recipes.sort(Comparator.comparing(holder -> holder.id().toString()));
        List<Match> matches = new ArrayList<>();
        for (var holder : recipes) {
            var recipe = holder.value();
            if (recipe.ingredients().size() != occupied) continue;
            int[] assigned = assign(recipe);
            if (assigned != null) matches.add(new Match(recipe.result().copy(), recipe.energy(), assigned));
        }
        return matches;
    }

    private int[] assign(AssemblingRecipe recipe) {
        int[] assigned = new int[recipe.ingredients().size()];
        boolean[] used = new boolean[kind().inputCount()];
        return assign(recipe, 0, used, assigned) ? assigned : null;
    }

    private boolean assign(AssemblingRecipe recipe, int ingredient, boolean[] used, int[] assigned) {
        if (ingredient == recipe.ingredients().size()) return true;
        Ingredient wanted = recipe.ingredients().get(ingredient);
        for (int slot = 0; slot < kind().inputCount(); slot++) {
            if (used[slot] || !wanted.test(slots.getStackInSlot(slot))) continue;
            used[slot] = true;
            assigned[ingredient] = slot;
            if (assign(recipe, ingredient + 1, used, assigned)) return true;
            used[slot] = false;
        }
        return false;
    }
}