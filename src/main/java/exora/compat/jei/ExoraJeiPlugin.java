package exora.compat.jei;

import exora.core.Exora;
import exora.energy.ElectricalBlocks;
import exora.industry.ElectricPressRecipe;
import exora.industry.ElectricalMachines;
import exora.industry.PressingRecipe;
import exora.industry.WorkshopMachines;
import exora.industry.client.MechanicalPressScreen;
import exora.industry.client.ElectricPressScreen;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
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
    public static final RecipeType<RecipeHolder<ElectricPressRecipe>> ELECTRIC_PRESSING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "electric_pressing"));

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new PressingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ElectricPressRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        registration.addRecipes(PRESSING, level.getRecipeManager().getAllRecipesFor(WorkshopMachines.PRESSING.get()));
        registration.addRecipes(ELECTRIC_PRESSING, level.getRecipeManager().getAllRecipesFor(ElectricalMachines.PRESSING.get()));
        registration.addItemStackInfo(new ItemStack(ElectricalMachines.ELECTRIC_PRESS.get()),
                Component.translatable("jei.exora.electric_pressing.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.DYNAMO.get()), Component.translatable("jei.exora.dynamo.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.LOCAL_CABLE.get()), Component.translatable("jei.exora.cable.info"));
        registration.addItemStackInfo(new ItemStack(WorkshopMachines.MECHANICAL_PRESS.get()),
                Component.translatable("jei.exora.pressing.info"));
        registration.addItemStackInfo(new ItemStack(WorkshopMachines.HAND_CRANK.get()),
                Component.translatable("jei.exora.crank.info"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(WorkshopMachines.MECHANICAL_PRESS.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(WorkshopMachines.HAND_CRANK.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(ElectricalMachines.ELECTRIC_PRESS.get()), ELECTRIC_PRESSING);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(MechanicalPressScreen.class, 66, 55, 60, 15, PRESSING);
        registration.addRecipeClickArea(ElectricPressScreen.class, 67, 57, 58, 11, ELECTRIC_PRESSING);
    }
}
