package exora.industry;

import static exora.industry.FoundryMachines.*;
import static exora.logistics.Handling.*;
import static exora.materials.FoundryMaterials.*;

import exora.core.Exora;
import exora.energy.UtilityBlocks;
import exora.equipment.ElectricalEquipment;
import exora.materials.ElectricalMaterials;
import exora.materials.IndustrialBlocks;
import exora.materials.OreMaterials;
import exora.materials.WorkshopMaterials;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoundryCraftingTest {
    @GameTest(template = "empty")
    public static void starterMachinesAndLocalRoutes(GameTestHelper helper) {
        var plate = WorkshopMaterials.IRON_PRESSED_PLATE.get();
        var shaft = WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get();
        var grating = IndustrialBlocks.METAL_GRATING.get();
        var circuit = ElectricalMaterials.BASIC_CIRCUIT.get();
        var cable = ElectricalMaterials.INSULATED_CABLE.get();
        var blank = Items.AIR;
        var brick = Items.BRICK;
        var steel = STEEL_INGOT.get();
        var rod = STEEL_ROD.get();
        var frame = STEEL_FRAME.get();
        var control = CONTROL_ASSEMBLY.get();
        craft(helper, FURNACE_CONTROLLER.get(), 1,
                plate, circuit, plate, cable, Items.FURNACE, cable, brick, brick, brick);
        craft(helper, REFRACTORY_CASING.get(), 3, blank, brick, blank, brick, plate, brick, blank, brick, blank);
        craft(helper, FUEL_HATCH.get(), 1, brick, plate, brick, blank, grating, blank);
        craft(helper, ITEM_PORT.get(), 1, blank, grating, blank, plate, blank, plate, blank, brick, blank);
        craft(helper, POWER_LATHE.get(), 1,
                steel, shaft, steel, ElectricalMaterials.ELECTRIC_MOTOR.get(), circuit, shaft, plate, cable, plate);
        craft(helper, ASSEMBLY_BENCH.get(), 1, rod, Items.CRAFTING_TABLE, rod, steel, circuit, steel, plate, cable, plate);
        craft(helper, BELT_CONVEYOR.get(), 6,
                grating, grating, grating, rod, DRIVETRAIN_ASSEMBLY.get(), rod, blank, frame, blank);
        craft(helper, FILTER_GATE.get(), 2, blank, LINEAR_ACTUATOR.get(), blank, grating, control, grating);
        craft(helper, INDUSTRIAL_CONTROLLER.get(), 1, blank, control, blank,
                cable, ElectricalMaterials.CONTROL_RELAY.get(), cable, blank, plate, blank);
        craft(helper, BUFFER_CRATE.get(), 2, Items.CHEST, frame, Items.CHEST);
        craft(helper, IndustrialBlocks.INDUSTRIAL_FLOORING.get(), 4, blank, Items.GRAVEL, blank,
                FURNACE_SLAG.get(), plate, FURNACE_SLAG.get(), blank, Items.GRAVEL, blank);
        var aggregate = OreMaterials.AGGREGATE.get();
        craft(helper, IndustrialBlocks.INDUSTRIAL_FLOORING.get(), 4, blank, aggregate, blank,
                aggregate, plate, aggregate, blank, aggregate, blank);
        craft(helper, grating, 6, plate, blank, plate, Items.IRON_BARS, Items.IRON_NUGGET, Items.IRON_BARS);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void everyStockHasAProducerAndConsumer(GameTestHelper h) {
        var catalog = MaterialOrders.catalog(h.getLevel());
        var stocks = List.of(STEEL_INGOT, FURNACE_SLAG, STEEL_ROD, DRIVEN_AXLE, STEEL_FRAME,
                LINEAR_ACTUATOR, CONTROL_ASSEMBLY, DRIVETRAIN_ASSEMBLY);
        var consumers = List.of(STEEL_ROD.toStack(), IndustrialBlocks.INDUSTRIAL_FLOORING.toStack(),
                STEEL_FRAME.toStack(), DRIVETRAIN_ASSEMBLY.toStack(), BUFFER_CRATE.toStack(),
                FILTER_GATE.toStack(), INDUSTRIAL_CONTROLLER.toStack(), BELT_CONVEYOR.toStack());
        for (int i = 0; i < stocks.size(); i++) {
            var stock = stocks.get(i).toStack();
            var consumer = consumers.get(i);
            h.assertTrue(isStock(stock) && catalog.stream().anyMatch(b -> b.makes(stock)), "No source " + stock);
            h.assertTrue(catalog.stream().anyMatch(b -> b.uses(stock) && b.makes(consumer)), "No use " + stock);
        }
        var heat = catalog.stream().filter(b -> b.makes(FURNACE_SLAG.toStack())).findFirst().orElseThrow();
        var oneCoal = List.of(new ItemStack(Items.IRON_INGOT,4), new ItemStack(Items.COAL));
        h.assertTrue(new MaterialOrders.Shortage(2,1).equals(heat.shortage(oneCoal)), "Counted carbon as fuel twice");
        var frame = catalog.stream().filter(b -> b.makes(STEEL_FRAME.toStack())).findFirst().orElseThrow();
        var rods = STEEL_ROD.toStack(3);
        var named = STEEL_ROD.toStack();
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Gate master"));
        var copy = named.copy();
        var plates = WorkshopMaterials.IRON_PRESSED_PLATE.toStack(2);
        h.assertTrue(new MaterialOrders.Shortage(0,1).equals(frame.shortage(List.of(rods, named, plates))),
                "Two different stacks cannot occupy one lane");
        h.assertTrue(frame.shortage(List.of(rods, STEEL_ROD.toStack(), plates)) == null
                && rods.getCount()==3 && ItemStack.matches(copy,named), "Preview changed stock");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void componentRulesAgreeWithCraftingAndRejectWithoutMutation(GameTestHelper h) {
        var level = h.getLevel();
        var catalog = MaterialOrders.catalog(level);
        var axle = catalog.stream().filter(b -> b.makes(DRIVEN_AXLE.toStack())).findFirst().orElseThrow();
        h.assertTrue(!axle.uses(FieldWorks.BEARING.toStack()) && axle.uses(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.toStack()),
                "Dry shaft confused with greased bearing");
        var bearing = FieldWorks.BEARING.toStack();
        var wrong = CraftingInput.of(2, 1, List.of(STEEL_INGOT.toStack(), bearing));
        h.assertTrue(level.getRecipeManager().getAllRecipesFor(FoundryKind.LATHE.type()).stream()
                .filter(r -> r.id().equals(axle.id())).noneMatch(r -> r.value().matches(wrong, level))
                && ItemStack.matches(bearing, FieldWorks.BEARING.toStack()), "Bearing admitted or spent");
        var battery = catalog.stream().filter(b -> b.makes(ElectricalEquipment.PACK_II.toStack())).findFirst().orElseThrow();
        var cell = ElectricalEquipment.CELL_II.toStack();
        h.assertTrue(battery.uses(cell), "Fresh cells excluded");
        cell.set(ElectricalEquipment.CHARGE.get(), 1);
        h.assertTrue(!battery.uses(cell) && cell.get(ElectricalEquipment.CHARGE.get())==1, "Charged cell accepted or spent");
        var bank = catalog.stream().filter(b -> b.makes(UtilityBlocks.BANK_II.toStack())).findFirst().orElseThrow();
        var slots = bank.parts().stream().map(p -> p.ingredient().isEmpty() ? ItemStack.EMPTY
                : p.ingredient().getItems()[0].copy()).toList();
        var recipe = level.getRecipeManager().byKey(bank.id()).orElseThrow().value();
        var grid = (ShapedRecipe) recipe;
        h.assertTrue(new MaterialOrders.Shortage(0,4).equals(bank.shortage(List.of())), "Expected four empty packs");
        h.assertTrue(grid.matches(CraftingInput.of(3,3,slots), level) && bank.shortage(slots)==null, "Empty bank bill");
        var pack = slots.getFirst();
        pack.set(ElectricalEquipment.CHARGE.get(), 1);
        var before = pack.copy();
        h.assertTrue(!grid.matches(CraftingInput.of(3,3,slots),level) && !bank.uses(pack)
                && bank.shortage(slots)!=null && ItemStack.matches(before,pack), "Charged pack accepted or mutated");
        h.succeed();
    }

    private static void craft(GameTestHelper helper, ItemLike product, int count, ItemLike... materials) {
        var stacks = Arrays.stream(materials).map(item -> item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item)).toList();
        var grid = CraftingInput.of(3, materials.length / 3, stacks);
        var level = helper.getLevel();
        var result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(ItemStack.matches(result, new ItemStack(product, count)), "Expected " + count + " " + product);
    }
}
