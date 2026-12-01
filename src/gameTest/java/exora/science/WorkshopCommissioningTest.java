package exora.science;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.core.WorkshopProgress;
import exora.core.WorkshopProgress.Stage;
import exora.energy.WorkshopDrives;
import exora.equipment.WorkshopEquipment;
import exora.industry.WorkshopMachines;
import exora.materials.WorkshopMaterials;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WorkshopCommissioningTest {
    // FakePlayer suppresses vanilla crafting statistics. Use normal server stat accounting for Hand Tooling.
    private static FakePlayer smith(ServerLevel level, BlockPos bench) {
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "Smith")) {
            @Override
            public void awardStat(Stat<?> stat, int count) { getStats().increment(this, stat, count); }
        };
        player.setPos(Vec3.atCenterOf(bench));
        return player;
    }

    private static ResearchBenchMenu openBench(FakePlayer player, BlockPos pos) {
        var bench = new ResearchBenchMenu(2, player.getInventory(), ContainerLevelAccess.create(player.level(), pos));
        player.containerMenu = bench;
        return bench;
    }

    private static CraftingMenu pattern(FakePlayer player, BlockPos pos, ItemStack... ingredients) {
        var table = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(player.level(), pos));
        for (int i = 0; i < ingredients.length; i++) table.getSlot(i + 1).set(ingredients[i]);
        return table;
    }

    private static ItemStack take(GameTestHelper helper, FakePlayer player, CraftingMenu table, Item expected) {
        table.clicked(0, 0, ClickType.PICKUP, player);
        var output = table.getCarried().copy();
        helper.assertTrue(output.is(expected) && output.getCount() == 1, "Crafting failed for " + expected);
        table.setCarried(ItemStack.EMPTY);
        return output;
    }

    private static ItemStack stack(Item item) { return new ItemStack(item); }

    private static CraftingMenu pressPattern(FakePlayer player, BlockPos pos) {
        return pattern(player, pos, stack(Items.COBBLESTONE), stack(Items.IRON_INGOT), stack(Items.COBBLESTONE),
                stack(Items.OAK_PLANKS), stack(Items.IRON_NUGGET), stack(Items.OAK_PLANKS),
                stack(Items.COBBLESTONE), stack(Items.COBBLESTONE), stack(Items.COBBLESTONE));
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
    }

    @GameTest(template = "press_rig")
    public static void researchRotaryDrivesFromP3(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 2));
        level.setBlockAndUpdate(pos, WorkshopResearch.BENCH.get().defaultBlockState());
        var smith = smith(level, pos);
        var guest = smith(level, pos);
        var progress = WorkshopProgress.get(level);
        progress.advance(smith.getUUID(), Stage.MECHANICAL_WORKING);
        progress.advance(smith.getUUID(), Stage.POWERED_PRESSING);
        progress.advance(smith.getUUID(), Stage.COMMISSIONED);
        var legacy = progress.save(new CompoundTag(), level.registryAccess());
        legacy.remove("RotaryDrives");
        legacy.putInt("Version", 1);
        var restored = WorkshopProgress.load(legacy, level.registryAccess());
        helper.assertTrue(restored.stage(smith.getUUID()) == Stage.COMMISSIONED && !restored.knowsRotaryDrives(smith.getUUID()),
                "A P3 record lost commissioning or learned Rotary Drives on upgrade");

        var bench = openBench(smith, pos);
        helper.assertFalse(bench.clickMenuButton(smith, ResearchBenchMenu.ROTARY_DRIVES), "Research skipped the shaft assembly");
        var assembly = stack(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get());
        smith.getInventory().add(assembly.copy());
        guest.getInventory().add(assembly.copy());
        progress.advance(guest.getUUID(), Stage.MECHANICAL_WORKING);
        var guestBench = openBench(guest, pos);
        helper.assertFalse(guestBench.clickMenuButton(guest, ResearchBenchMenu.ROTARY_DRIVES), "A borrowed assembly granted research");
        var locked = pattern(smith, pos, stack(Items.OAK_PLANKS), stack(Items.IRON_NUGGET), stack(Items.OAK_PLANKS),
                ItemStack.EMPTY, assembly.copy(), ItemStack.EMPTY);
        helper.assertFalse(locked.getSlot(0).hasItem(), "P3 commissioning alone unlocked the shaft recipe");
        helper.assertTrue(CrafterBlock.getPotentialResults(level, CraftingInput.of(3, 3, locked.getItems().subList(1, 10))).isEmpty(),
                "An ownerless Crafter offered rotary hardware");

        helper.assertTrue(bench.clickMenuButton(smith, ResearchBenchMenu.ROTARY_DRIVES), "P3 player could not learn Rotary Drives");
        helper.assertFalse(bench.clickMenuButton(smith, ResearchBenchMenu.ROTARY_DRIVES), "Research succeeded twice");
        helper.assertTrue(smith.getInventory().countItem(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get()) == 1,
                "The bench consumed the proof assembly");
        var shafts = pattern(smith, pos, stack(Items.OAK_PLANKS), stack(Items.IRON_NUGGET), stack(Items.OAK_PLANKS),
                ItemStack.EMPTY, assembly.copy(), ItemStack.EMPTY);
        shafts.clicked(0, 0, ClickType.PICKUP, smith);
        helper.assertTrue(shafts.getCarried().is(WorkshopDrives.SHAFT_SEGMENT.asItem()) && shafts.getCarried().getCount() == 4,
                "Could not craft four shaft segments after research");
        var shaft = stack(WorkshopDrives.SHAFT_SEGMENT.asItem());
        take(helper, smith, pattern(smith, pos, shaft.copy(), stack(WorkshopMaterials.IRON_PRESSED_PLATE.get()), shaft.copy(),
                ItemStack.EMPTY, stack(Items.IRON_NUGGET), ItemStack.EMPTY), WorkshopDrives.SHAFT_COUPLER.asItem());
        take(helper, smith, pattern(smith, pos, stack(Items.OAK_PLANKS), stack(Items.STICK), stack(Items.OAK_PLANKS),
                stack(Items.STICK), assembly.copy(), stack(Items.STICK), stack(Items.OAK_PLANKS), stack(Items.STICK),
                stack(Items.OAK_PLANKS)), WorkshopDrives.WATER_WHEEL.asItem());
        for (String path : new String[]{"shaft_segment", "shaft_coupler", "water_wheel"}) {
            var recipe = level.getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, path)).orElseThrow();
            helper.assertTrue(smith.getRecipeBook().contains(recipe) && !guest.getRecipeBook().contains(recipe),
                    "Recipe book did not respect individual rotary research");
        }
        var saved = WorkshopProgress.load(progress.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
        helper.assertTrue(saved.knowsRotaryDrives(smith.getUUID()) && !saved.knowsRotaryDrives(guest.getUUID())
                && saved.stage(smith.getUUID()) == Stage.COMMISSIONED, "Reload changed rotary research or the Workshop milestone");
        helper.succeed();
    }

    @GameTest(template = "press_rig")
    public static void commissionFromSurvivalIngredients(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos press = helper.absolutePos(new BlockPos(1, 2, 2));
        BlockPos crank = press.north();
        BlockPos benchPos = press.east();
        var smith = smith(level, benchPos);
        var partner = smith(level, benchPos);
        var book = WorkshopProgress.get(level);

        var benchItem = take(helper, smith, pattern(smith, benchPos, stack(Items.COBBLESTONE), stack(Items.COBBLESTONE),
                stack(Items.COBBLESTONE), stack(Items.OAK_PLANKS), stack(Items.COPPER_INGOT), stack(Items.OAK_PLANKS),
                stack(Items.OAK_PLANKS), ItemStack.EMPTY, stack(Items.OAK_PLANKS)), WorkshopResearch.BENCH.asItem());
        level.setBlockAndUpdate(benchPos, Block.byItem(benchItem.getItem()).defaultBlockState());
        var hammer = take(helper, smith, pattern(smith, benchPos, stack(Items.IRON_INGOT), stack(Items.STICK),
                stack(Items.IRON_INGOT), ItemStack.EMPTY, stack(Items.STICK)), WorkshopEquipment.WORKSHOP_HAMMER.get());
        var bench = openBench(smith, benchPos);
        smith.getInventory().add(new ItemStack(Items.COPPER_INGOT, 2));
        smith.getInventory().add(new ItemStack(Items.IRON_INGOT, 2));
        helper.assertFalse(bench.clickMenuButton(smith, ResearchBenchMenu.RESEARCH), "Skipped Hand Tooling");
        var blank = take(helper, smith, pattern(smith, benchPos, hammer, stack(Items.IRON_INGOT)), WorkshopMaterials.IRON_METAL_BLANK.get());
        var locked = pressPattern(smith, benchPos);
        locked.clicked(0, 0, ClickType.QUICK_MOVE, smith);
        helper.assertTrue(!locked.getSlot(0).hasItem() && locked.getSlot(2).hasItem(), "Unresearched table crafted a press");
        helper.assertTrue(CrafterBlock.getPotentialResults(level, CraftingInput.of(3, 3, locked.getItems().subList(1, 10))).isEmpty(),
                "Unowned Crafter offered a researched recipe");
        var borrowed = pattern(smith, benchPos, new ItemStack(WorkshopMaterials.IRON_PRESSED_PLATE.get()),
                stack(Items.IRON_NUGGET), stack(Items.STICK));
        helper.assertFalse(borrowed.getSlot(0).hasItem(), "Borrowing a plate bypassed assembly research");

        var iron = WorkshopResearch.carried(smith, Items.IRON_INGOT);
        iron.shrink(2);
        helper.assertFalse(bench.clickMenuButton(smith, ResearchBenchMenu.RESEARCH), "Spent an incomplete sample pair");
        helper.assertFalse(bench.clickMenuButton(partner, ResearchBenchMenu.RESEARCH), "Another player used the open menu");
        smith.getInventory().add(new ItemStack(Items.IRON_INGOT, 2));
        helper.assertTrue(bench.clickMenuButton(smith, ResearchBenchMenu.RESEARCH), "Mechanical Working did not unlock");
        helper.assertFalse(bench.clickMenuButton(smith, ResearchBenchMenu.RESEARCH), "Duplicate research charged samples");
        helper.assertTrue(smith.getInventory().countItem(Items.COPPER_INGOT) == 1 && smith.getInventory().countItem(Items.IRON_INGOT) == 1,
                "Research must spend exactly one of each ingot");
        helper.assertTrue(smith.getRecipeBook().contains(level.getRecipeManager().byKey(
                ResourceLocation.parse("exora:mechanical_press")).orElseThrow()), "Press missing from recipe book");
        take(helper, smith, pressPattern(smith, benchPos), WorkshopMachines.MECHANICAL_PRESS.asItem());
        take(helper, smith, pattern(smith, benchPos, stack(Items.COPPER_INGOT), stack(Items.STICK), ItemStack.EMPTY,
                stack(Items.IRON_NUGGET)), WorkshopMachines.HAND_CRANK.asItem());
        level.setBlockAndUpdate(press, WorkshopMachines.MECHANICAL_PRESS.get().defaultBlockState());
        level.setBlockAndUpdate(crank, WorkshopMachines.HAND_CRANK.get().defaultBlockState());
        smith.setItemInHand(InteractionHand.MAIN_HAND, blank);
        level.getBlockState(press).useItemOn(blank, level, smith, InteractionHand.MAIN_HAND, hit(press));
        level.getBlockState(crank).useWithoutItem(level, partner, hit(crank));
        helper.assertFalse(level.getBlockEntity(press).saveWithoutMetadata(level.registryAccess()).contains("Job"), "Guest started a job");
        level.getBlockState(crank).useWithoutItem(level, smith, hit(crank));
        var saved = level.getBlockEntity(press).saveWithFullMetadata(level.registryAccess());
        level.removeBlockEntity(press);
        level.setBlockEntity(BlockEntity.loadStatic(press, level.getBlockState(press), saved, level.registryAccess()));

        Runnable turn = () -> level.getBlockState(crank).useWithoutItem(level, partner, hit(crank));
        helper.startSequence().thenExecuteAfter(4, turn).thenExecuteAfter(4, turn).thenExecuteAfter(4, turn).thenExecute(() -> {
            helper.assertTrue(book.stage(smith.getUUID()) == Stage.POWERED_PRESSING && book.stage(partner.getUUID()) == Stage.NEW,
                    "Finishing a shared job credited the wrong player");
            level.getBlockState(press).useWithoutItem(level, smith, hit(press));
            var plate = WorkshopResearch.carried(smith, WorkshopMaterials.IRON_PRESSED_PLATE.get()).split(1);
            var assembly = take(helper, smith, pattern(smith, benchPos, plate, stack(Items.IRON_NUGGET), stack(Items.STICK)),
                    WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get());
            var partnerBench = openBench(partner, benchPos);
            book.advance(partner.getUUID(), Stage.MECHANICAL_WORKING);
            partner.getInventory().add(assembly.copy());
            helper.assertFalse(partnerBench.clickMenuButton(partner, ResearchBenchMenu.COMMISSION), "Traded assembly granted pressing proof");
            helper.assertFalse(bench.clickMenuButton(smith, ResearchBenchMenu.COMMISSION), "Commissioned without assembly");
            smith.getInventory().add(assembly);
            level.setBlockAndUpdate(benchPos, Blocks.AIR.defaultBlockState());
            helper.assertFalse(bench.clickMenuButton(smith, ResearchBenchMenu.COMMISSION), "Dismantled bench accepted a request");
            level.setBlockAndUpdate(benchPos, WorkshopResearch.BENCH.get().defaultBlockState());
            var rebuilt = openBench(smith, benchPos);
            helper.assertFalse(bench.clickMenuButton(smith, ResearchBenchMenu.COMMISSION), "Closed menu accepted a stale request");
            helper.assertTrue(rebuilt.clickMenuButton(smith, ResearchBenchMenu.COMMISSION), "Workshop failed to commission");
            helper.assertFalse(rebuilt.clickMenuButton(smith, ResearchBenchMenu.COMMISSION), "Workshop commissioned twice");
            helper.assertTrue(smith.getInventory().countItem(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get()) == 1, "Proof part was spent");
            var restored = WorkshopProgress.load(book.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
            helper.assertTrue(restored.stage(smith.getUUID()) == Stage.COMMISSIONED && restored.stage(partner.getUUID()) == Stage.MECHANICAL_WORKING,
                    "Reload changed the owners' checkpoints");
        }).thenSucceed();
    }
}
