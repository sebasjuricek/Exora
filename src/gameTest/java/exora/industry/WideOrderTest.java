package exora.industry;

import com.mojang.serialization.JsonOps;
import exora.core.Exora;
import exora.materials.FoundryMaterials;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WideOrderTest {
    @GameTest(template = "empty", batch = "infrastructure")
    public static void largeRecipeCostsRoundTrip(GameTestHelper helper) {
        var level = helper.getLevel();
        var ops = RegistryOps.create(JsonOps.INSTANCE, level.registryAccess());
        var manager = level.getRecipeManager();
        for (Recipe<?> recipe : List.<Recipe<?>>of(manager.getAllRecipesFor(WorkshopMachines.PRESSING.get()).getFirst().value(),
                manager.getAllRecipesFor(ElectricalMachines.PRESSING.get()).getFirst().value(),
                manager.getAllRecipesFor(ProductionMachines.ASSEMBLY.get()).getFirst().value(),
                manager.getAllRecipesFor(FoundryKind.LATHE.type()).getFirst().value())) {
            var type = recipe.getType();
            var data = Recipe.CODEC.encodeStart(ops, recipe).getOrThrow().getAsJsonObject();
            String field = recipe instanceof PressingRecipe ? "work" : "energy";
            data.addProperty(field, Integer.MAX_VALUE);
            var decoded = Recipe.CODEC.parse(ops, data).getOrThrow();
            helper.assertTrue(Recipe.CODEC.encodeStart(ops, decoded).getOrThrow().getAsJsonObject()
                    .get(field).getAsInt() == Integer.MAX_VALUE, "Truncated cost " + type);
            data.addProperty(field, 0);
            helper.assertTrue(Recipe.CODEC.parse(ops, data).error().isPresent(), "Zero cost " + type);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "infrastructure")
    public static void savedLargeOrderCommitsOnceAfterLastSevenFE(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(1, 1, 1));
        var state = FoundryKind.LATHE.block().defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        var machine = (FoundryEntity) level.getBlockEntity(pos);
        var saved = machine.saveWithoutMetadata(level.registryAccess());
        saved.remove("LatheId"); // Pre-TOOL-01 job with no persistent endpoint identity.
        var stock = FoundryMaterials.STEEL_INGOT.toStack();
        var order = new FoundryOrder(ResourceLocation.parse("exora:test/removed_recipe"),
                List.of(stock), FoundryMaterials.STEEL_ROD.toStack(2), ItemStack.EMPTY, Integer.MAX_VALUE);
        saved.put("Job", order.save(level.registryAccess(), Integer.MAX_VALUE - 7));
        machine.loadWithComponents(saved, level.registryAccess());
        helper.assertTrue(machine.saveWithoutMetadata(level.registryAccess()).hasUUID("LatheId"),
                "Legacy lathe did not acquire an identity");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(net.minecraft.world.phys.Vec3.atCenterOf(pos));
        var menu = machine.createMenu(1, player.getInventory(), player);
        helper.assertTrue(menu.value(1) == Integer.MAX_VALUE - 7 && menu.value(2) == Integer.MAX_VALUE,
                "Large job changed on load");
        var port = machine.energyPort(null);
        helper.assertTrue(port.receiveEnergy(48, true) == 7 && port.receiveEnergy(48, false) == 7,
                "Terminal did not cap the last partial tick");
        machine.run(level, state);
        machine.loadWithComponents(machine.saveWithoutMetadata(level.registryAccess()), level.registryAccess());
        machine.run(level, machine.getBlockState());
        helper.assertTrue(machine.completedBatches() == 1 && menu.getSlot(4).getItem().getCount() == 2
                && port.getEnergyStored() == 0 && machine.read(1) == 0, "Reload duplicated a paid job");
        helper.succeed();
    }
}
