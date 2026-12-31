package exora.compat.jei;

import exora.core.Exora;
import exora.industry.FieldWorks;
import exora.industry.client.FieldScreen;
import exora.equipment.SurveyKit;
import exora.compat.jei.FieldCategory.Group;
import exora.industry.FoundryKind;
import exora.industry.FoundryMachines;
import exora.industry.FoundryRecipe;
import exora.industry.client.FoundryScreen;
import exora.logistics.Handling;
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
import exora.energy.SteamWorks;
import exora.energy.client.SteamScreen;
import exora.materials.OreMaterials;
import exora.compat.jei.ThermalRecipeCategory.Process;
import exora.energy.UtilityBlocks;
import exora.equipment.ElectricalEquipment;
import exora.equipment.EngineerEquipment;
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
    public static final RecipeType<RecipeHolder<ProductionRecipe>> CRUSHING =
            RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "ore_crushing"));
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
        for (var group : Group.values()) registration.addRecipeCategories(new FieldCategory(gui,group));
        for (var kind : FoundryKind.values()) registration.addRecipeCategories(new FoundryRecipeCategory(gui, kind));
        registration.addRecipeCategories(new ElectricPressRecipeCategory(gui),
                new PoweredRecipeCategory<>(gui, WIRE_DRAWING, ProductionMachines.WIRE_MILL.get(), Kind.MILL.rate(),
                        ProductionRecipe::parts, ProductionRecipe::energy),
                new PoweredRecipeCategory<>(gui, ASSEMBLY, ProductionMachines.ELECTRONICS_WORKBENCH.get(), Kind.BENCH.rate(),
                        ProductionRecipe::parts, ProductionRecipe::energy),
                new PoweredRecipeCategory<>(gui, CRUSHING, ProductionMachines.ORE_CRUSHER.get(), Kind.CRUSHER.rate(),
                        ProductionRecipe::parts, ProductionRecipe::energy, ProductionRecipe::secondary),
                new ThermalRecipeCategory(gui, Process.BOILER),
                new ThermalRecipeCategory(gui, Process.ENGINE),
                new ThermalRecipeCategory(gui, Process.PUMP),
                new PoweredRecipeCategory<>(gui, SMELTING, ProductionMachines.ELECTRIC_FURNACE.get(), Kind.FURNACE.rate(),
                        recipe -> List.of(new ProductionRecipe.Part(recipe.getIngredients().getFirst(), 1)),
                        recipe -> ProductionEntity.SMELT_ENERGY));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        var manager = level.getRecipeManager();
        for (var group : Group.values()) registration.addRecipes(group.type, FieldCategory.steps(group,manager));
        for (var items : List.of(FieldWorks.ITEMS,SurveyKit.ITEMS))
            for (var entry : items.getEntries()) utilityInfo(registration,entry.get(),entry.getId().getPath());
        for (var kind : FoundryKind.values()) {
            registration.addRecipes(FoundryRecipeCategory.type(kind), FoundryRecipe.choices(manager, kind));
            utilityInfo(registration, kind.block(), kind.getSerializedName());
        }
        utilityInfo(registration, FoundryMachines.REFRACTORY_CASING.get(), "refractory_casing");
        utilityInfo(registration, FoundryMachines.FUEL_HATCH.get(), "fuel_hatch");
        utilityInfo(registration, FoundryMachines.ITEM_PORT.get(), "item_port");
        utilityInfo(registration, Handling.BELT_CONVEYOR.get(), "belt_conveyor");
        utilityInfo(registration, Handling.FILTER_GATE.get(), "filter_gate");
        utilityInfo(registration, Handling.BUFFER_CRATE.get(), "buffer_crate");
        utilityInfo(registration, Handling.INDUSTRIAL_CONTROLLER.get(), "industrial_controller");
        registration.addRecipes(WIRE_DRAWING, manager.getAllRecipesFor(ProductionMachines.DRAWING.get()));
        for (Process process : Process.values()) registration.addRecipes(process.type, List.of(process));
        registration.addRecipes(CRUSHING, manager.getAllRecipesFor(ProductionMachines.CRUSHING.get()));
        utilityInfo(registration, SteamWorks.BOILER.get(), "steam_boiler");
        utilityInfo(registration, SteamWorks.ENGINE.get(), "steam_engine");
        utilityInfo(registration, SteamWorks.PUMP.get(), "electric_pump");
        utilityInfo(registration, SteamWorks.RELIEF_VALVE.get(), "relief_valve");
        utilityInfo(registration, SteamWorks.STEAM_PIPE.get(), "steam_pipe");
        utilityInfo(registration, SteamWorks.WATER_PIPE.get(), "water_pipe");
        utilityInfo(registration, SteamWorks.WATER_STORAGE_TANK.get(), "water_storage_tank");
        utilityInfo(registration, ElectricalBlocks.STATUS_INDICATOR.get(), "electrical_status_indicator");
        utilityInfo(registration, ProductionMachines.ORE_CRUSHER.get(), "ore_crusher");
        utilityInfo(registration, OreMaterials.TAILINGS.get(), "tailings");
        registration.addRecipes(ASSEMBLY, manager.getAllRecipesFor(ProductionMachines.ASSEMBLY.get()));
        registration.addRecipes(SMELTING, manager.getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.SMELTING));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.COAL_GENERATOR.get()), Component.translatable("jei.exora.coal_generator.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.POWER_METER.get()), Component.translatable("jei.exora.power_meter.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalBlocks.REINFORCED_CABLE.get()), Component.translatable("jei.exora.reinforced_cable.info"));
        registration.addItemStackInfo(ProductionMachines.ELECTRONICS_WORKBENCH.toStack(),
                Component.translatable("jei.exora.electronics_workbench.info"));
        registration.addItemStackInfo(ElectricalMaterials.CONTACT_STRIP.toStack(),
                Component.translatable("jei.exora.contact_strip.info"));
        registration.addItemStackInfo(new ItemStack(ElectricalMaterials.ASH.get()), Component.translatable("jei.exora.ash.info"));
        utilityInfo(registration, ElectricalBlocks.INDUSTRIAL_TRUNK.get(), "industrial_trunk");
        utilityInfo(registration, ElectricalBlocks.INDUSTRIAL_METER.get(), "industrial_meter");
        utilityInfo(registration, UtilityBlocks.BREAKER.get(), "feeder_breaker");
        utilityInfo(registration, ElectricalEquipment.CELL_II.get(), "level_ii_battery_cell");
        utilityInfo(registration, ElectricalEquipment.PACK_II.get(), "level_ii_portable_battery");
        utilityInfo(registration, UtilityBlocks.BANK_II.get(), "level_ii_battery_bank");
        utilityInfo(registration, UtilityBlocks.DOCK_II.get(), "level_ii_charging_dock");
        utilityInfo(registration, UtilityBlocks.BANK.get(), "battery_bank");
        utilityInfo(registration, UtilityBlocks.DOCK.get(), "charging_dock");
        utilityInfo(registration, UtilityBlocks.SWITCH.get(), "disconnect_switch");
        utilityInfo(registration, UtilityBlocks.FUSE_BOX.get(), "fuse_box");
        utilityInfo(registration, ElectricalMaterials.FUSE_CARTRIDGE.get(), "fuse_cartridge");
        utilityInfo(registration, UtilityBlocks.READER.get(), "local_stock_reader");
        utilityInfo(registration, UtilityBlocks.CLIP.get(), "filtered_transfer_clip");
        utilityInfo(registration, UtilityBlocks.LINK.get(), "insulated_item_link");
        for (var piece : EngineerEquipment.PIECES) utilityInfo(registration, piece.get(), "engineer_equipment");
        utilityInfo(registration, ElectricalEquipment.BATTERY_CELL.get(), "battery_cell");
        utilityInfo(registration, ElectricalEquipment.PORTABLE_BATTERY.get(), "portable_battery");
        utilityInfo(registration, ElectricalEquipment.SETTER.get(), "construction_setter");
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
        for (var group : Group.values()) registration.addRecipeCatalyst(group.icon(), group.type);
        registration.addRecipeCatalyst(new ItemStack(SurveyKit.SCANNER.get()), Group.PUMP.type);
        registration.addRecipeCatalyst(new ItemStack(FieldWorks.CAN.get()), Group.PUMP.type,Group.STILL.type,Group.ENGINE.type,Group.MILL.type,Group.STATION.type,
                Group.SEPARATOR.type, Group.DRESSER.type, Group.DRUM.type, Group.PROCESSOR.type, Group.GAS_ENGINE.type,Group.TOWER.type,Group.CONVERTER.type,Group.DIESEL.type,Group.TURBINE.type,Group.MOTOR.type,Group.DEPOT.type);
        registration.addRecipeCatalyst(new ItemStack(FieldWorks.HEATER.get()), Group.STILL.type,Group.TOWER.type);
        registration.addRecipeCatalyst(new ItemStack(FieldWorks.ROTOR.get()), Group.TURBINE.type);
        registration.addRecipeCatalyst(new ItemStack(FieldWorks.TRAY.get()),Group.TOWER.type);
        registration.addRecipeCatalyst(new ItemStack(FieldWorks.SECTION.get()), Group.STILL.type, Group.PUMP.type,
                Group.SEPARATOR.type, Group.DRESSER.type, Group.GAS_ENGINE.type,Group.TOWER.type,Group.CONVERTER.type,Group.DIESEL.type,Group.TURBINE.type,Group.MOTOR.type);
        for (var kind : FoundryKind.values())
            registration.addRecipeCatalyst(new ItemStack(kind.block()), FoundryRecipeCategory.type(kind));
        var steelmaking = FoundryRecipeCategory.type(FoundryKind.FURNACE);
        registration.addRecipeCatalyst(new ItemStack(FoundryMachines.REFRACTORY_CASING.get()), steelmaking);
        registration.addRecipeCatalyst(new ItemStack(FoundryMachines.FUEL_HATCH.get()), steelmaking);
        registration.addRecipeCatalyst(new ItemStack(FoundryMachines.ITEM_PORT.get()), steelmaking);
        for (Process process : Process.values()) registration.addRecipeCatalyst(process.machine(), process.type);
        registration.addRecipeCatalyst(new ItemStack(ElectricalBlocks.DYNAMO.get()), Process.ENGINE.type);
        registration.addRecipeCatalyst(new ItemStack(ProductionMachines.ORE_CRUSHER.get()), CRUSHING);
        registration.addRecipeCatalyst(new ItemStack(WorkshopMachines.MECHANICAL_PRESS.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(WorkshopMachines.HAND_CRANK.get()), PRESSING);
        registration.addRecipeCatalyst(new ItemStack(ElectricalMachines.ELECTRIC_PRESS.get()), ELECTRIC_PRESSING);
        registration.addRecipeCatalyst(new ItemStack(ProductionMachines.WIRE_MILL.get()), WIRE_DRAWING);
        registration.addRecipeCatalyst(new ItemStack(ProductionMachines.ELECTRONICS_WORKBENCH.get()), ASSEMBLY);
        registration.addRecipeCatalyst(new ItemStack(ProductionMachines.ELECTRIC_FURNACE.get()), SMELTING);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(FieldScreen.class, new IGuiContainerHandler<>() {
            @Override public List<IGuiClickableArea> getGuiClickableAreas(FieldScreen screen, double x, double y) {
                if (screen.showingPlan()) return List.of();
                if (screen.kind() == Group.TURBINE.kind)
                    return List.of(IGuiClickableArea.createBasic(86, 57, 98, 29, Group.TURBINE.type));
                for (var group : Group.values())
                    if (group.kind == screen.kind()) return List.of(IGuiClickableArea.createBasic(58,79,124,15,group.type));
                return List.of();
            }
        });
        registration.addGuiContainerHandler(FoundryScreen.class, new IGuiContainerHandler<>() {
            @Override public List<IGuiClickableArea> getGuiClickableAreas(FoundryScreen screen, double x, double y) {
                if (screen.showingPlan()) return List.of();
                return List.of(IGuiClickableArea.createBasic(82, 61, 52, 14, FoundryRecipeCategory.type(screen.kind())));
            }
        });
        registration.addRecipeClickArea(MechanicalPressScreen.class, 66, 55, 60, 15, PRESSING);
        registration.addRecipeClickArea(ElectricPressScreen.class, 67, 57, 58, 11, ELECTRIC_PRESSING);
        registration.addGuiContainerHandler(SteamScreen.class, new IGuiContainerHandler<>() {
            @Override public java.util.Collection<IGuiClickableArea> getGuiClickableAreas(SteamScreen screen, double x, double y) {
                if (screen.showingPorts()) return List.of();
                return switch (screen.getMenu().layout()) {
                    case BOILER -> List.of(IGuiClickableArea.createBasic(124, 55, 57, 7, Process.BOILER.type));
                    case ENGINE -> List.of(IGuiClickableArea.createBasic(99, 46, 78, 29, Process.ENGINE.type));
                    case PUMP -> List.of(IGuiClickableArea.createBasic(14, 79, 163, 24, Process.PUMP.type));
                    default -> List.of();
                };
            }
        });
        registration.addGuiContainerHandler(MachineScreen.class, new IGuiContainerHandler<>() {
            @Override public java.util.Collection<IGuiClickableArea> getGuiClickableAreas(MachineScreen screen, double x, double y) {
                return switch (screen.getMenu().layout()) {
                    case CRUSHER -> List.of(IGuiClickableArea.createBasic(61, 55, 60, 13, CRUSHING));
                    case BENCH -> List.of(IGuiClickableArea.createBasic(109, 55, 28, 13, ASSEMBLY));
                    case MILL -> List.of(IGuiClickableArea.createBasic(61, 55, 76, 13, WIRE_DRAWING));
                    case FURNACE -> List.of(IGuiClickableArea.createBasic(61, 55, 76, 13, SMELTING));
                    default -> List.of();
                };
            }
        });
    }
}
