package exora.industry;

import exora.core.Exora;
import exora.materials.FoundryMaterials;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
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

    @GameTest(template = "empty")
    public static void viewerAndBlockBinding(GameTestHelper h) {
        var bench = bench(h);
        var level = h.getLevel();
        var pos = bench.getBlockPos();
        var a = h.makeMockPlayer(GameType.SURVIVAL);
        var b = h.makeMockPlayer(GameType.SURVIVAL);
        var first = open(bench, a);
        var other = open(bench, b);
        var recipes = FoundryRecipe.choices(level.getRecipeManager(), FoundryKind.BENCH);
        var target = recipes.get(1).id();
        var request = first.selection().choose(target);
        var rival = other.selection().choose(recipes.getLast().id());
        h.assertFalse(first.apply(b, request) || other.apply(b, request)
                || first.apply(a, request.choose(ResourceLocation.parse("minecraft:stick"))), "Foreign authority");
        h.assertTrue(first.apply(a, request) && !first.apply(a, request) && !other.apply(b, rival)
                && bench.assemblyView().recipe().orElseThrow().equals(target), "Lost race or accepted replay");
        var pending = first.selection().choose(recipes.getFirst().id());
        var reopened = open(bench, a);
        h.assertFalse(first.apply(a, pending) || reopened.apply(a, pending), "Reused menu number");
        var fresh = reopened.selection().choose(recipes.getFirst().id());
        reopened.getSlot(4).set(new ItemStack(Items.IRON_INGOT));
        a.setPos(Vec3.atCenterOf(pos.above(32)));
        reopened.clicked(4, 0, ClickType.PICKUP, a);
        h.assertTrue(!reopened.apply(a, fresh) && reopened.quickMoveStack(a, 4).isEmpty()
                && reopened.getSlot(4).hasItem() && reopened.getCarried().isEmpty(), "Distant access");
        a.setPos(Vec3.atCenterOf(pos));
        var oldPort = bench.itemPort(Direction.DOWN);
        level.removeBlock(pos, false);
        var replacement = bench(h);
        var menu = open(replacement, a);
        h.assertFalse(reopened.apply(a, fresh) || menu.apply(a, fresh) || oldPort.getStackInSlot(0).is(Items.IRON_INGOT)
                || replacement.selectAssembly(fresh.instance(), menu.selection().revision(), target)
                || replacement.assemblyView().instance().equals(fresh.instance()), "Replaced instance accepted request");
        var spectator = h.makeMockPlayer(GameType.SPECTATOR);
        spectator.setPos(Vec3.atCenterOf(pos));
        h.assertTrue(replacement.createMenu(3, spectator.getInventory(), spectator) == null, "Spectator opened bench");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void preserveUnknownWorkAndRecoverFromLegacy(GameTestHelper h) {
        var bench = bench(h);
        var level = h.getLevel();
        var registry = level.registryAccess();
        var legacy = bench.saveWithoutMetadata(registry);
        legacy.remove("BenchSchema");
        legacy.remove("BenchId");
        var job = new FoundryOrder(ResourceLocation.parse("exora:old/retired"),
                List.of(FoundryMaterials.STEEL_ROD.toStack()), FoundryMaterials.STEEL_FRAME.toStack(),
                ItemStack.EMPTY, 250);
        legacy.put("Job", job.save(registry, 241));
        bench.loadWithComponents(legacy, registry);
        var supported = bench.saveWithoutMetadata(registry);
        var before = bench.assemblyView();
        for (int i = 0; i < 4; i++) {
            var bad = supported.copy();
            switch (i) {
                case 0 -> bad.putInt("BenchSchema", 99);
                case 1 -> bad.getCompound("Job").putInt("Version", 9);
                case 2 -> bad.getCompound("Job").putInt("Spent", -1);
                case 3 -> bad.getCompound("Inventory").putInt("Size", 77);
            }
            bench.loadWithComponents(bad, registry);
            bench.run(level, bench.getBlockState());
            h.assertTrue(bench.suspended() && bench.energyPort(null).receiveEnergy(48, false) == 0
                    && bench.saveWithoutMetadata(registry).equals(bad), "Changed unsupported data " + i);
            var drops = Block.getDrops(bench.getBlockState(), level, bench.getBlockPos(), bench);
            h.assertTrue(drops.size() == 1 && drops.getFirst().has(DataComponents.BLOCK_ENTITY_DATA), "Unsealed drop");
        }
        level.removeBlock(bench.getBlockPos(), false);
        var restored = bench(h);
        restored.loadWithComponents(supported, registry);
        var menu = open(restored, h.makeMockPlayer(GameType.SURVIVAL));
        h.assertTrue(before.instance().equals(menu.observation().instance()) && menu.value(1) == 241
                && restored.energyPort(null).receiveEnergy(48, false) == 9, "Changed saved owner or payment");
        restored.run(level, restored.getBlockState());
        h.assertTrue(restored.completedBatches() == 1 && menu.getSlot(4).hasItem(), "Failed recovery");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 60)
    public static void vanillaHoppersAcrossInterruptedBatch(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(3, 2, 3));
        level.setBlockAndUpdate(pos, FoundryKind.BENCH.block().defaultBlockState());
        var bench = (FoundryEntity) level.getBlockEntity(pos);
        var saved = bench.saveWithoutMetadata(level.registryAccess());
        var job = new FoundryOrder(bench.assemblyView().recipe().orElseThrow(),
                List.of(FoundryMaterials.STEEL_ROD.toStack(4), exora.materials.WorkshopMaterials.IRON_PRESSED_PLATE.toStack(2)),
                FoundryMaterials.STEEL_FRAME.toStack(), ItemStack.EMPTY, 2880);
        saved.put("Job", job.save(level.registryAccess(), job.energy()-7));
        bench.loadWithComponents(saved, level.registryAccess());
        level.setBlockAndUpdate(pos.above(), Blocks.HOPPER.defaultBlockState());
        level.setBlockAndUpdate(pos.below(), Blocks.HOPPER.defaultBlockState());
        var top = (HopperBlockEntity) level.getBlockEntity(pos.above());
        var bottom = (HopperBlockEntity) level.getBlockEntity(pos.below());
        top.setItem(0, FoundryMaterials.STEEL_ROD.toStack());
        h.runAfterDelay(14, () -> {
            h.assertTrue(top.isEmpty() && bottom.isEmpty(), "Hopper feed or early product");
            bench.loadWithComponents(bench.saveWithoutMetadata(level.registryAccess()), level.registryAccess());
            h.assertTrue(bench.energyPort(null).receiveEnergy(48, false) == 7, "Remainder changed");
        });
        h.runAfterDelay(35, () -> {
            h.assertTrue(bottom.getItem(0).is(FoundryMaterials.STEEL_FRAME) && bottom.getItem(0).getCount() == 1
                    && bench.itemPort(Direction.UP).getStackInSlot(0).is(FoundryMaterials.STEEL_ROD)
                    && bench.completedBatches() == 1, "Hopper queue or product lost");
            h.succeed();
        });
    }
}
