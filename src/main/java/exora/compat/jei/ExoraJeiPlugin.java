package exora.compat.jei;

import exora.core.Exora;
import exora.industry.ProductionBlock.Kind;
import exora.industry.ProductionEntity;
import exora.industry.ProductionRecipe;
import exora.industry.ProductionMachines;
import exora.industry.client.MachineScreen;
import exora.materials.ElectricalMaterials;
import java.util.List;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import exora.energy.ElectricalBlocks;
import exora.energy.UtilityBlocks;
import exora.equipment.ElectricalEquipment;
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

    public static final RecipeType<RecipeHolder<ProductionRecipe>> WIRE_DRAWING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "wire_drawing"));
    public static final RecipeType<RecipeHolder<ProductionRecipe>> ASSEMBLY =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "electronics_assembly"));
    public static final RecipeType<RecipeHolder<SmeltingRecipe>> SMELTING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "electric_smelting"));

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new PressingRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
        var gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new ElectricPressRecipeCategory(gui),
                new PoweredRecipeCategory<>(gui, WIRE_DRAWING, ProductionMachines.WIRE_MILL.get(), Kind.MILL.rate(),
                        ProductionRecipe::parts, ProductionRecipe::energy),
                new PoweredRecipeCategory<>(gui, ASSEMBLY, ProductionMachines.ELECTRONICS_WORKBENCH.get(), Kind.BENCH.rate(),
                        ProductionRecipe::parts, ProductionRecipe::energy),
                new PoweredRecipeCategory<>(gui, SMELTING, ProductionMachines.ELECTRIC_FURNACE.get(), Kind.FURNACE.rate(),
                        recipe -> List.of(new ProductionRecipe.Part(recipe.getIngredients().getFirst(), 1)),
                        recipe -> ProductionEntity.SMELT_ENERGY));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        var manager = level.getRecipeManager();
        registration.addRecipes(WIRE_DRAWING, manager.getAllRecipesFor(ProductionMachines.DRAWING.get()));
        registration.addRecipes(ASSEMBLY, manager.getAllRecipesFor(ProductionMachines.ASSEMBLY.get()));
        registration.addRecipes(SMELTING, manager.getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.SMELTING));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.COAL_GENERATOR.get()), Component.translatable("jei.exora.coal_generator.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.POWER_METER.get()), Component.translatable("jei.exora.power_meter.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.REINFORCED_CABLE.get()), Component.translatable("jei.exora.reinforced_cable.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalMaterials.ASH.get()), Component.translatable("jei.exora.ash.info"));
        utilityInfo(registration, UtilityBlocks.BANK.get(), "battery_bank");
        utilityInfo(registration, UtilityBlocks.DOCK.get(), "charging_dock");
        utilityInfo(registration, UtilityBlocks.SWITCH.get(), "disconnect_switch");
        utilityInfo(registration, UtilityBlocks.FUSE_BOX.get(), "fuse_box");
        utilityInfo(registration, ElectricalEquipment.BATTERY_CELL.get(), "battery_cell");
        utilityInfo(registration, ElectricalEquipment.PORTABLE_BATTERY.get(), "portable_battery");
        utilityInfo(registration, ElectricalEquipment.WORK_LIGHT.get(), "rechargeable_work_light");
        utilityInfo(registration, ElectricalEquipment.FIELD_METER.get(), "field_meter");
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

    private static void utilityInfo(IRecipeRegistration registration, net.minecraft.world.level.ItemLike item, String id) {
        registration.addItemStackInfo(new ItemStack(item), Component.translatable("jei.exora." + id + ".info"));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(WorkshopMachines.MECHANICAL_PRESS.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(WorkshopMachines.HAND_CRANK.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(ElectricalMachines.ELECTRIC_PRESS.get()), ELECTRIC_PRESSING);
        registration.addRecipeCatalyst(new ItemStack(ProductionMachines.WIRE_MILL.get()), WIRE_DRAWING);
        registration.addRecipeCatalyst(new ItemStack(ProductionMachines.ELECTRONICS_WORKBENCH.get()), ASSEMBLY);
        registration.addRecipeCatalyst(new ItemStack(ProductionMachines.ELECTRIC_FURNACE.get()), SMELTING);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addRecipeClickArea(MechanicalPressScreen.class, 66, 55, 60, 15, PRESSING);
        registration.addRecipeClickArea(ElectricPressScreen.class, 67, 57, 58, 11, ELECTRIC_PRESSING);
        registration.addGuiContainerHandler(MachineScreen.class, new IGuiContainerHandler<>() {
            @Override public java.util.Collection<IGuiClickableArea> getGuiClickableAreas(MachineScreen screen, double x, double y) {
                return switch (screen.getMenu().layout()) {
                    case BENCH -> List.of(IGuiClickableArea.createBasic(109, 55, 28, 13, ASSEMBLY));
                    case MILL -> List.of(IGuiClickableArea.createBasic(61, 55, 76, 13, WIRE_DRAWING));
                    case FURNACE -> List.of(IGuiClickableArea.createBasic(61, 55, 76, 13, SMELTING));
                    default -> List.of();
                };
            }
        });
    }
}
