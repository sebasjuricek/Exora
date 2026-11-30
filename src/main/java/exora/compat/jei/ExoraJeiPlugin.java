package exora.compat.jei;

import exora.core.Exora;
import exora.industry.PressingRecipe;
import exora.industry.WorkshopMachines;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

@JeiPlugin
public final class ExoraJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "jei");
    public static final RecipeType<RecipeHolder<PressingRecipe>> PRESSING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "pressing"));

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new PressingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        registration.addRecipes(PRESSING, level.getRecipeManager().getAllRecipesFor(WorkshopMachines.PRESSING.get()));
        registration.addItemStackInfo(new ItemStack(WorkshopMachines.MECHANICAL_PRESS.get()),
                Component.translatable("jei.exora.pressing.info"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(WorkshopMachines.MECHANICAL_PRESS.get()), PRESSING);
    }
}
