package exora.science.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import exora.core.WorkshopProgress;
import exora.core.WorkshopProgress.Stage;
import exora.science.WorkshopResearch;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CraftingMenu.class)
abstract class CraftingMenuMixin {
    // Vanilla also uses this method for the player's 2x2 grid. Recipe.matches has no player context.
    @WrapOperation(method = "slotChangedCraftingGrid", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/ResultContainer;setRecipeUsed(Lnet/minecraft/world/level/Level;Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/crafting/RecipeHolder;)Z"))
    private static boolean exora$checkKnowledge(ResultContainer result, Level level, ServerPlayer player,
            RecipeHolder<?> recipe, Operation<Boolean> original) {
        if (WorkshopResearch.requiresMechanicalWorking(recipe.id())
                && !WorkshopProgress.get(player.serverLevel()).stage(player.getUUID()).includes(Stage.MECHANICAL_WORKING)) {
            return false;
        }
        return original.call(result, level, player, recipe);
    }
}
