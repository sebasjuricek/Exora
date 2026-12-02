package exora.compat.jei;

import exora.core.Exora;
import exora.energy.ElectricalBlocks;
import exora.industry.AssemblingRecipe;
import exora.industry.ElectricPressRecipe;
import exora.industry.WireMillRecipe;
import exora.industry.ElectricalMachines;
import exora.industry.PressingRecipe;
import exora.industry.WorkshopMachines;
import exora.industry.client.MechanicalPressScreen;
import exora.industry.client.ElectricPressScreen;
import exora.industry.client.ElectricFurnaceScreen;
import exora.industry.client.WireMillScreen;
import exora.industry.client.ElectronicsWorkbenchScreen;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.constants.RecipeTypes;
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
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;

@JeiPlugin
public final class ExoraJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "jei");
    public static final RecipeType<RecipeHolder<PressingRecipe>> PRESSING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "pressing"));
    public static final RecipeType<RecipeHolder<ElectricPressRecipe>> ELECTRIC_PRESSING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "electric_pressing"));
    public static final RecipeType<RecipeHolder<WireMillRecipe>> WIRE_MILLING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "wire_milling"));
    public static final RecipeType<RecipeHolder<AssemblingRecipe>> ASSEMBLING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "assembling"));
    public static final RecipeType<RecipeHolder<SmeltingRecipe>> ELECTRIC_SMELTING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "electric_smelting"));

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new PressingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ElectricPressRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new WireMillRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new AssemblingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        registration.addRecipeCategories(new ElectricFurnaceRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        registration.addRecipes(PRESSING, level.getRecipeManager().getAllRecipesFor(WorkshopMachines.PRESSING.get()));
        registration.addRecipes(ELECTRIC_PRESSING, level.getRecipeManager().getAllRecipesFor(ElectricalMachines.PRESSING.get()));
        registration.addRecipes(WIRE_MILLING, level.getRecipeManager().getAllRecipesFor(ElectricalMachines.WIRE_MILLING.get()));
        registration.addRecipes(ASSEMBLING, level.getRecipeManager().getAllRecipesFor(ElectricalMachines.ASSEMBLING.get()));
        registration.addRecipes(ELECTRIC_SMELTING, level.getRecipeManager().getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.SMELTING));
        registration.addItemStackInfo(new ItemStack(ElectricalMachines.ELECTRIC_PRESS.get()),
                Component.translatable("jei.exora.electric_pressing.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.DYNAMO.get()), Component.translatable("jei.exora.dynamo.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.LOCAL_CABLE.get()), Component.translatable("jei.exora.cable.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.REINFORCED_CABLE.get()), Component.translatable("jei.exora.reinforced_cable.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.POWER_METER.get()), Component.translatable("jei.exora.power_meter.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.COAL_GENERATOR.get()), Component.translatable("jei.exora.coal_generator.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalMachines.ELECTRIC_FURNACE.get()), Component.translatable("jei.exora.electric_furnace.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalMachines.WIRE_MILL.get()), Component.translatable("jei.exora.wire_mill.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalMachines.ELECTRONICS_WORKBENCH.get()), Component.translatable("jei.exora.electronics_workbench.info"));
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
        registration.addRecipeCatalyst(new ItemStack(ElectricalMachines.WIRE_MILL.get()), WIRE_MILLING);
        registration.addRecipeCatalyst(new ItemStack(ElectricalMachines.ELECTRONICS_WORKBENCH.get()), ASSEMBLING);
        registration.addRecipeCatalyst(new ItemStack(ElectricalMachines.ELECTRIC_FURNACE.get()), ELECTRIC_SMELTING);
        registration.addRecipeCatalyst(new ItemStack(ElectricalMachines.ELECTRIC_FURNACE.get()), RecipeTypes.SMELTING);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(MechanicalPressScreen.class, 66, 55, 60, 15, PRESSING);
        registration.addRecipeClickArea(ElectricPressScreen.class, 67, 57, 58, 11, ELECTRIC_PRESSING);
        registration.addRecipeClickArea(ElectricFurnaceScreen.class, 67, 57, 58, 11, ELECTRIC_SMELTING);
        registration.addRecipeClickArea(WireMillScreen.class, 67, 57, 58, 11, WIRE_MILLING);
        registration.addRecipeClickArea(ElectronicsWorkbenchScreen.class, 76, 57, 52, 11, ASSEMBLING);
    }
}