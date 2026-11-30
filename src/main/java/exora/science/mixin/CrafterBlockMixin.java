package exora.science.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import exora.science.WorkshopResearch;
import java.util.Optional;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.CrafterBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CrafterBlock.class)
abstract class CrafterBlockMixin {
    // A vanilla Crafter has no research owner. Filter both its preview and its actual dispense.
    @ModifyReturnValue(method = "getPotentialResults", at = @At("RETURN"))
    private static Optional<RecipeHolder<CraftingRecipe>> exora$requireOperator(Optional<RecipeHolder<CraftingRecipe>> result) {
        return result.filter(recipe -> !WorkshopResearch.requiresMechanicalWorking(recipe.id()));
    }
}
