package exora.industry;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.core.WorkshopProgress;
import exora.core.WorkshopProgress.Stage;
import exora.energy.DynamoEntity;
import exora.energy.WorkshopGrid;
import exora.materials.WorkshopMaterials;
import exora.science.ResearchBenchMenu;
import exora.science.WorkshopResearch;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ElectricalGridTest {
    private static final class Grid {
        final ServerLevel level;
        final BlockPos dynamo, crank, cable, meter, bench, research;
        final FakePlayer smith, guest;
        final WorkshopProgress progress;

        Grid(GameTestHelper helper) {
            level = helper.getLevel();
            dynamo = helper.absolutePos(new BlockPos(1, 2, 0));
            crank = dynamo.north();
            cable = dynamo.south();
            meter = cable.south();
            bench = meter.east();
            research = bench.east();
            smith = player("ElectricalSmith");
            guest = player("ElectricalGuest");
            progress = WorkshopProgress.get(level);
            progress.advance(smith.getUUID(), Stage.MECHANICAL_WORKING);
            progress.advance(smith.getUUID(), Stage.POWERED_PRESSING);
            progress.advance(smith.getUUID(), Stage.COMMISSIONED);
            level.setBlockAndUpdate(dynamo, WorkshopGrid.DYNAMO.get().defaultBlockState());
            level.setBlockAndUpdate(crank, WorkshopMachines.HAND_CRANK.get().defaultBlockState());
            restoreCable();
            level.setBlockAndUpdate(meter, WorkshopGrid.METER.get().defaultBlockState());
            level.setBlockAndUpdate(bench, ElectricalMachines.CIRCUIT_BENCH.get().defaultBlockState());
            level.setBlockAndUpdate(research, WorkshopResearch.BENCH.get().defaultBlockState());
        }

        private FakePlayer player(String name) {
            var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), name));
            player.setPos(Vec3.atCenterOf(research));
            return player;
        }

        ResearchBenchMenu research(FakePlayer player) {
            var menu = new ResearchBenchMenu(1, player.getInventory(), ContainerLevelAccess.create(level, research));
            player.containerMenu = menu;
            return menu;
        }

        void restoreCable() { level.setBlockAndUpdate(cable, WorkshopGrid.CABLE.get().defaultBlockState()); }
        void turn() { use(crank, smith); }
        void use(BlockPos pos, FakePlayer player) {
            level.getBlockState(pos).useWithoutItem(level, player,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
        }
        void reload(BlockPos pos) {
            var saved = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), saved, level.registryAccess()));
        }
        CompoundTag job() { return level.getBlockEntity(bench).saveWithoutMetadata(level.registryAccess()); }
        int work() { return job().getInt("Work"); }
        DynamoEntity source() { return (DynamoEntity) level.getBlockEntity(dynamo); }
    }

    private static void give(FakePlayer player, Item item) { player.getInventory().add(new ItemStack(item)); }

    private static void supplies(FakePlayer player) {
        give(player, ElectricalMachines.COPPER_WIRE.get());
        give(player, ElectricalMachines.FIRED_CERAMIC_TILE.get());
        give(player, Items.REDSTONE);
    }

    @GameTest(template = "press_rig")
    public static void starterRecipesCraftWithPersonalResearch(GameTestHelper helper) {
        var grid = new Grid(helper);
        var menu = grid.research(grid.smith);
        give(grid.smith, WorkshopMaterials.COPPER_PRESSED_PLATE.get());
        give(grid.smith, Items.REDSTONE);
        helper.assertTrue(menu.clickMenuButton(grid.smith, ResearchBenchMenu.ELECTRICAL), "Research failed");
        for (String path : new String[]{"copper_wire", "insulated_cable", "fired_ceramic_tile",
                "mechanical_dynamo", "low_voltage_cable", "power_meter", "circuit_bench"}) {
            var id = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, path);
            var recipe = (CraftingRecipe) grid.level.getRecipeManager().byKey(id).orElseThrow().value();
            var unlocked = gridFor(grid, grid.smith, recipe);
            var locked = gridFor(grid, grid.guest, recipe);
            helper.assertFalse(locked.getSlot(0).hasItem(), "Unresearched player crafted " + path);
            helper.assertTrue(CrafterBlock.getPotentialResults(grid.level,
                    net.minecraft.world.item.crafting.CraftingInput.of(3, 3, locked.getItems().subList(1, 10))).isEmpty(),
                    "An ownerless Crafter offered " + path);
            unlocked.clicked(0, 0, net.minecraft.world.inventory.ClickType.PICKUP, grid.smith);
            var expected = recipe.getResultItem(grid.level.registryAccess());
            helper.assertTrue(ItemStack.matches(expected, unlocked.getCarried()), "Taking the researched result failed for " + path);
            if (path.equals("copper_wire") || path.equals("fired_ceramic_tile")) {
                helper.assertTrue(unlocked.getItems().subList(1, 10).stream().anyMatch(stack ->
                        stack.is(exora.equipment.WorkshopEquipment.WORKSHOP_HAMMER.get()) && stack.getDamageValue() == 1),
                        "The Workshop Hammer did not return with one use spent");
            }
        }
        helper.succeed();
    }

    private static CraftingMenu gridFor(Grid grid, FakePlayer player, CraftingRecipe recipe) {
        var menu = new CraftingMenu(2, player.getInventory(), ContainerLevelAccess.create(grid.level, grid.research));
        int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
        var ingredients = recipe.getIngredients();
        for (int i = 0; i < ingredients.size(); i++) {
            ItemStack[] candidates = ingredients.get(i).getItems();
            if (candidates.length > 0) menu.getSlot(1 + 3 * (i / width) + i % width).set(candidates[0].copy());
        }
        return menu;
    }

    @GameTest(template = "press_rig", timeoutTicks = 180)
    public static void commissionsAfterRealMeteredWorkAndReload(GameTestHelper helper) {
        var grid = new Grid(helper);
        var menu = grid.research(grid.smith);
        give(grid.smith, WorkshopMaterials.COPPER_PRESSED_PLATE.get());
        helper.assertFalse(menu.clickMenuButton(grid.smith, ResearchBenchMenu.ELECTRICAL), "Research accepted one sample");
        give(grid.smith, Items.REDSTONE);
        helper.assertTrue(menu.clickMenuButton(grid.smith, ResearchBenchMenu.ELECTRICAL), "P3-commissioned player could not learn Electrical");
        helper.assertFalse(menu.clickMenuButton(grid.smith, ResearchBenchMenu.ELECTRICAL), "Research was repeated");
        helper.assertTrue(grid.smith.getInventory().countItem(Items.REDSTONE) == 0
                && grid.smith.getInventory().countItem(WorkshopMaterials.COPPER_PRESSED_PLATE.get()) == 0, "Research did not debit both samples");

        var recipes = grid.level.getRecipeManager();
        for (String id : new String[]{"copper_wire", "fired_ceramic_tile", "mechanical_dynamo", "low_voltage_cable", "power_meter", "circuit_bench", "insulated_cable"}) {
            var recipe = recipes.byKey(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, id)).orElseThrow();
            helper.assertTrue(grid.smith.getRecipeBook().contains(recipe) && !grid.guest.getRecipeBook().contains(recipe), "Recipe book leaked " + id);
        }
        var crafting = new CraftingMenu(2, grid.smith.getInventory(), ContainerLevelAccess.create(grid.level, grid.research));
        crafting.getSlot(1).set(new ItemStack(Items.BRICK));
        crafting.getSlot(2).set(new ItemStack(exora.equipment.WorkshopEquipment.WORKSHOP_HAMMER.get()));
        helper.assertTrue(crafting.getSlot(0).getItem().is(ElectricalMachines.FIRED_CERAMIC_TILE.get()), "Ceramic recipe could not be crafted");

        supplies(grid.guest);
        grid.use(grid.bench, grid.guest);
        helper.assertFalse(grid.job().hasUUID("Operator"), "Guest started a job without research");
        supplies(grid.smith);
        grid.use(grid.bench, grid.smith);
        helper.assertTrue(grid.job().getUUID("Operator").equals(grid.smith.getUUID()), "Bench did not reserve a job");
        grid.guest.setShiftKeyDown(true);
        grid.use(grid.bench, grid.guest);
        grid.guest.setShiftKeyDown(false);
        helper.assertTrue(grid.job().hasUUID("Operator"), "Guest cancelled another player's job");
        grid.turn();
        helper.assertTrue(grid.source().getEnergyStored() == 32, "Existing crank did not charge the Dynamo");

        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(grid.work() == 32, "Waiting for first two pulses"))
                .thenExecute(() -> {
                    grid.level.setBlockAndUpdate(grid.cable, Blocks.AIR.defaultBlockState());
                    grid.reload(grid.bench);
                }).thenExecuteAfter(8, () -> {
                    helper.assertTrue(grid.work() == 32 && grid.job().getUUID("Operator").equals(grid.smith.getUUID()),
                            "Disconnect or reload lost work or ownership");
                    grid.turn();
                }).thenExecuteAfter(4, grid::turn).thenExecuteAfter(4, grid::turn)
                .thenExecute(() -> {
                    grid.reload(grid.dynamo);
                    helper.assertTrue(grid.source().getEnergyStored() == 96, "Reload changed stored charge");
                    grid.restoreCable();
                }).thenWaitUntil(() -> helper.assertTrue(grid.job().getBoolean("CircuitReady"), "Waiting for the reconnected batch"))
                .thenExecute(() -> {
                    helper.assertTrue(grid.source().getEnergyStored() == 0, "The batch did not debit exactly 128 FE");
                    grid.reload(grid.meter);
                    helper.assertTrue(grid.level.getBlockEntity(grid.meter).saveWithoutMetadata(grid.level.registryAccess())
                            .getInt("LastReading") == 16, "Reload lost the meter's accepted transfer");
                    helper.assertTrue(grid.progress.stage(grid.smith.getUUID()) == Stage.METERED_CIRCUIT
                            && grid.progress.stage(grid.guest.getUUID()) == Stage.NEW, "The batch credited the wrong operator");
                    grid.reload(grid.bench);
                    grid.use(grid.bench, grid.guest);
                    grid.use(grid.bench, grid.guest);
                    var circuit = ElectricalMachines.BASIC_CIRCUIT.get();
                    helper.assertTrue(grid.guest.getInventory().countItem(circuit) == 1, "Output was lost or duplicated");
                    helper.assertFalse(grid.research(grid.guest).clickMenuButton(grid.guest, ResearchBenchMenu.COMMISSION_GRID),
                            "A traded circuit bypassed metered evidence");
                    helper.assertFalse(menu.clickMenuButton(grid.smith, ResearchBenchMenu.COMMISSION_GRID), "Commissioned without a circuit");
                    give(grid.smith, circuit);
                    helper.assertTrue(menu.clickMenuButton(grid.smith, ResearchBenchMenu.COMMISSION_GRID), "Grid did not commission");
                    helper.assertTrue(grid.smith.getInventory().countItem(circuit) == 1, "Commissioning spent the proof circuit");
                    var restored = WorkshopProgress.load(grid.progress.save(new CompoundTag(), grid.level.registryAccess()), grid.level.registryAccess());
                    helper.assertTrue(restored.stage(grid.smith.getUUID()) == Stage.GRID_COMMISSIONED, "Reload lost Age III");
                }).thenSucceed();
    }

    @GameTest(template = "press_rig", timeoutTicks = 120)
    public static void unmeteredJobProducesWithoutEvidence(GameTestHelper helper) {
        var grid = new Grid(helper);
        grid.progress.advance(grid.smith.getUUID(), Stage.ELECTRICAL_FUNDAMENTALS);
        grid.level.setBlockAndUpdate(grid.meter, WorkshopGrid.CABLE.get().defaultBlockState());
        var rear = grid.level.getCapability(Capabilities.EnergyStorage.BLOCK, grid.dynamo, Direction.SOUTH);
        helper.assertTrue(rear != null && grid.level.getCapability(Capabilities.EnergyStorage.BLOCK, grid.dynamo, Direction.NORTH) == null,
                "Dynamo exposed the wrong sided capability");
        grid.turn();
        helper.assertTrue(rear.extractEnergy(64, true) == 16 && rear.getEnergyStored() == 32, "Simulated extraction changed energy");
        helper.assertTrue(rear.receiveEnergy(16, false) == 0 && rear.extractEnergy(5, false) == 5 && rear.extractEnergy(64, false) == 11
                && rear.extractEnergy(1, false) == 0, "Extract-only per-tick budget was not shared");
        supplies(grid.smith);
        grid.use(grid.bench, grid.smith);
        grid.smith.setShiftKeyDown(true);
        grid.use(grid.bench, grid.smith);
        grid.smith.setShiftKeyDown(false);
        helper.assertTrue(!grid.job().hasUUID("Operator") && grid.smith.getInventory().countItem(Items.REDSTONE) == 1,
                "Cancellation did not return exactly the reserved stock");

        helper.startSequence().thenExecuteAfter(4, grid::turn).thenExecuteAfter(4, grid::turn)
                .thenExecuteAfter(4, grid::turn).thenExecuteAfter(4, grid::turn)
                .thenExecute(() -> grid.use(grid.bench, grid.smith))
                .thenWaitUntil(() -> helper.assertTrue(grid.job().getBoolean("CircuitReady"), "Waiting for the unmetered job"))
                .thenExecute(() -> {
                    helper.assertTrue(grid.progress.stage(grid.smith.getUUID()) == Stage.ELECTRICAL_FUNDAMENTALS,
                            "Unmetered work awarded progression");
                    helper.assertTrue(rear.getEnergyStored() == 16, "Unmetered work did not share the capability's stored balance");
                }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void routingStaysLocalAndDoesNotCountSideMeters(GameTestHelper helper) {
        var grid = new Grid(helper);
        var cable = WorkshopGrid.CABLE.get().defaultBlockState();
        grid.level.setBlockAndUpdate(grid.meter, cable);
        grid.level.setBlockAndUpdate(grid.meter.west(), WorkshopGrid.METER.get().defaultBlockState());
        grid.turn();
        var delivery = WorkshopGrid.draw(grid.level, grid.bench, 16);
        helper.assertTrue(delivery.amount() == 16 && !delivery.metered(), "A meter on a side branch counted toward delivery");

        for (int height = 1; height <= 17; height++) grid.level.setBlockAndUpdate(grid.cable.above(height), cable);
        var overlong = WorkshopGrid.draw(grid.level, grid.cable.above(18), 16);
        helper.assertTrue(overlong.supply() == WorkshopGrid.Supply.DISCONNECTED && grid.source().getEnergyStored() == 16,
                "The starter route transferred from beyond its distance limit");
        var far = new BlockPos(1_000_000, 100, 1_000_000);
        helper.assertFalse(grid.level.isLoaded(far), "Boundary fixture was already loaded");
        var missing = WorkshopGrid.draw(grid.level, far, 16);
        helper.assertTrue(missing.supply() == WorkshopGrid.Supply.DISCONNECTED && !grid.level.isLoaded(far),
                "An unloaded grid transfer loaded a chunk");
        helper.succeed();
    }
}
