package exora.compat.jei;

import exora.core.Exora;
import exora.energy.EnergyContent;
import exora.industry.ElectricMachines;
import exora.industry.MachineRecipe;
import exora.industry.PressingRecipe;
import exora.industry.WorkshopMachines;
import exora.industry.client.MechanicalPressScreen;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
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
    public static final RecipeType<RecipeHolder<MachineRecipe>> CRUSHING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "crushing"));
    public static final RecipeType<RecipeHolder<MachineRecipe>> WINDING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "winding"));
    public static final RecipeType<RecipeHolder<MachineRecipe>> ASSEMBLING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "assembling"));

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        var helper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new PressingRecipeCategory(helper));
        registration.addRecipeCategories(new MachineRecipeCategory(helper, CRUSHING,
                Component.translatable("jei.exora.crushing"), new ItemStack(ElectricMachines.CRUSHER.get())));
        registration.addRecipeCategories(new MachineRecipeCategory(helper, WINDING,
                Component.translatable("jei.exora.winding"), new ItemStack(ElectricMachines.WIRE_MILL.get())));
        registration.addRecipeCategories(new MachineRecipeCategory(helper, ASSEMBLING,
                Component.translatable("jei.exora.assembling"), new ItemStack(ElectricMachines.WORKBENCH.get())));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        registration.addRecipes(PRESSING, level.getRecipeManager().getAllRecipesFor(WorkshopMachines.PRESSING.get()));
        registration.addRecipes(CRUSHING, level.getRecipeManager().getAllRecipesFor(ElectricMachines.CRUSHING.get()));
        registration.addRecipes(WINDING, level.getRecipeManager().getAllRecipesFor(ElectricMachines.WINDING.get()));
        registration.addRecipes(ASSEMBLING,
                level.getRecipeManager().getAllRecipesFor(ElectricMachines.ASSEMBLING.get()));
        registration.addItemStackInfo(new ItemStack(WorkshopMachines.MECHANICAL_PRESS.get()),
                Component.translatable("jei.exora.pressing.info"));
        registration.addItemStackInfo(new ItemStack(WorkshopMachines.HAND_CRANK.get()),
                Component.translatable("jei.exora.crank.info"));
        registration.addItemStackInfo(new ItemStack(EnergyContent.DYNAMO.get()),
                Component.translatable("jei.exora.dynamo.info"));
        registration.addItemStackInfo(new ItemStack(EnergyContent.LOCAL_CABLE.get()),
                Component.translatable("jei.exora.cable.info"));
        registration.addItemStackInfo(new ItemStack(EnergyContent.POWER_METER.get()),
                Component.translatable("jei.exora.meter.info"));
        registration.addItemStackInfo(new ItemStack(ElectricMachines.WORKBENCH.get()),
                Component.translatable("jei.exora.workbench.info"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(WorkshopMachines.MECHANICAL_PRESS.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(WorkshopMachines.HAND_CRANK.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(ElectricMachines.PRESS.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(ElectricMachines.CRUSHER.get()), CRUSHING);
        registration.addRecipeCatalyst(new ItemStack(ElectricMachines.WIRE_MILL.get()), WINDING);
        registration.addRecipeCatalyst(new ItemStack(ElectricMachines.WORKBENCH.get()), ASSEMBLING);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(MechanicalPressScreen.class, 66, 55, 60, 15, PRESSING);
    }
}
