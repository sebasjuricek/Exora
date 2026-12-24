package exora.industry;

import exora.core.Exora;
import exora.materials.FoundryMaterials;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AssemblyContractTest {
    private static FoundryEntity bench(GameTestHelper h) {
        var pos = h.absolutePos(new BlockPos(1, 1, 1));
        h.getLevel().setBlockAndUpdate(pos, FoundryKind.BENCH.block().defaultBlockState());
        return (FoundryEntity) h.getLevel().getBlockEntity(pos);
    }

    private static AssemblyMenu open(FoundryEntity machine, Player player) {
        player.setPos(Vec3.atCenterOf(machine.getBlockPos()));
        var menu = (AssemblyMenu) machine.createMenu(3, player.getInventory(), player);
        player.containerMenu = menu;
        return menu;
    }

    @GameTest(template = "empty", batch = "assembly_reload")
    public static void reloadInvalidatesEvenIdenticalKeys(GameTestHelper h) {
        var bench = bench(h);
        var manager = h.getLevel().getRecipeManager();
        var choices = FoundryRecipe.choices(manager, FoundryKind.BENCH);
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var menu = open(bench, player);
        var target = choices.getLast().id();
        var old = menu.selection().choose(target);
        manager.replaceRecipes(List.copyOf(manager.getRecipes()));
        h.assertFalse(menu.apply(player, old) || menu.clickMenuButton(player, 1), "Stale action after reload");
        h.assertTrue(menu.apply(player, menu.selection().choose(target))
                && bench.assemblyView().recipe().orElseThrow().equals(target), "ID lost on reload");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void wideJobKeepsFeedAcrossRestart(GameTestHelper h) {
        var bench = bench(h);
        var registry = h.getLevel().registryAccess();
        var id = bench.assemblyView().recipe().orElseThrow();
        var rod = FoundryMaterials.STEEL_ROD.toStack();
        var feed = bench.itemPort(Direction.UP);
        h.assertTrue(feed.insertItem(0, rod.copy(), false).isEmpty(), "Queued input rejected");
        var save = bench.saveWithoutMetadata(registry);
        var job = new FoundryOrder(id, List.of(rod), FoundryMaterials.STEEL_FRAME.toStack(),
                ItemStack.EMPTY, Integer.MAX_VALUE);
        save.put("Job", job.save(registry, Integer.MAX_VALUE - 7));
        bench.loadWithComponents(save, registry);
        var view = bench.assemblyView();
        var menu = open(bench, h.makeMockPlayer(GameType.SURVIVAL));
        h.assertTrue(view.status().ordinal() == menu.value(0) && view.spent() == menu.value(1)
                && view.cost() == menu.value(2) && view.buffer() == menu.value(6) && view.draw() == menu.value(7)
                && view.spent() == Integer.MAX_VALUE - 7 && view.cost() == Integer.MAX_VALUE
                && view.remedy() == AssemblyView.Remedy.SUPPLY_POWER, "Wire words disagree with snapshot");
        for (var side : Direction.values()) {
            h.assertTrue((view.port(side) == AssemblyView.Port.INPUT) == (bench.itemPort(side) == feed), "Port " + side);
        }
        h.assertTrue(bench.energyPort(null).receiveEnergy(48, false) == 7, "Payment overflow");
        bench.run(h.getLevel(), bench.getBlockState());
        bench.loadWithComponents(bench.saveWithoutMetadata(registry), registry);
        bench.run(h.getLevel(), bench.getBlockState());
        var products = bench.itemPort(Direction.DOWN);
        h.assertTrue(products.extractItem(0, 64, false).is(FoundryMaterials.STEEL_FRAME)
                && products.extractItem(0, 1, false).isEmpty() && feed.getStackInSlot(0).getCount() == 1
                && bench.assemblyView().batches() == 1, "Lost queue or double product");
        h.succeed();
    }
}
