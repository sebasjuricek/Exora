package exora.industry;

import static exora.industry.FoundryMachines.*;
import static exora.logistics.Handling.*;
import static exora.materials.FoundryMaterials.*;

import exora.core.Exora;
import exora.materials.ElectricalMaterials;
import exora.materials.IndustrialBlocks;
import exora.materials.WorkshopMaterials;
import java.util.Arrays;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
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
        helper.succeed();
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
