package exora.industry;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.energy.HandCrankBlock;
import exora.energy.HandCrankBlockEntity;
import exora.materials.WorkshopMaterials;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WorkshopPressTest {
    private static final class Rig {
        final ServerLevel level;
        final BlockPos pos;
        final BlockPos handle;
        final FakePlayer player;

        Rig(GameTestHelper helper) {
            level = helper.getLevel();
            pos = helper.absolutePos(new BlockPos(1, 2, 2));
            handle = pos.north();
            level.setBlockAndUpdate(pos, WorkshopMachines.MECHANICAL_PRESS.get().defaultBlockState());
            mount();
            player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "PressTester"));
            player.setPos(Vec3.atCenterOf(pos));
        }

        void mount() {
            level.setBlockAndUpdate(handle, WorkshopMachines.HAND_CRANK.get().defaultBlockState());
        }

        MechanicalPressEntity press() { return (MechanicalPressEntity) level.getBlockEntity(pos); }

        void turn(FakePlayer operator) {
            level.getBlockState(handle).useWithoutItem(level, operator, hit(handle));
        }

        void load(ItemStack stack) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            level.getBlockState(pos).useItemOn(stack, level, player, InteractionHand.MAIN_HAND, hit(pos));
        }

        void collect() {
            if (player.isShiftKeyDown()) level.getBlockState(pos).useWithoutItem(level, player, hit(pos));
            else menu(player).clicked(1, 0, ClickType.QUICK_MOVE, player);
        }

        MechanicalPressMenu menu(FakePlayer viewer) {
            viewer.setPos(Vec3.atCenterOf(pos));
            var menu = new MechanicalPressMenu(1, viewer.getInventory(), press(), ContainerLevelAccess.create(level, pos));
            viewer.containerMenu = menu;
            return menu;
        }

        void reload() {
            var tag = press().saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess()));
        }

        static BlockHitResult hit(BlockPos pos) {
            return new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
        }
    }

    @GameTest(template = "empty")
    public static void craftWorkshopMachines(GameTestHelper helper) {
        var level = helper.getLevel();
        var crank = CraftingInput.of(2, 2, List.of(new ItemStack(Items.COPPER_INGOT), new ItemStack(Items.STICK),
                new ItemStack(Items.IRON_NUGGET), ItemStack.EMPTY));
        var stone = new ItemStack(Items.COBBLESTONE);
        var wood = new ItemStack(Items.OAK_PLANKS);
        var press = CraftingInput.of(3, 3, List.of(stone, new ItemStack(Items.IRON_INGOT), stone,
                wood, new ItemStack(Items.IRON_NUGGET), wood, stone, stone, stone));
        var recipes = level.getRecipeManager();
        helper.assertTrue(recipes.getRecipeFor(RecipeType.CRAFTING, crank, level)
                .map(r -> r.value().assemble(crank, level.registryAccess()).is(WorkshopMachines.HAND_CRANK.get().asItem()))
                .orElse(false), "Survival crank pattern failed");
        helper.assertTrue(recipes.getRecipeFor(RecipeType.CRAFTING, press, level)
                .map(r -> r.value().assemble(press, level.registryAccess()).is(WorkshopMachines.MECHANICAL_PRESS.get().asItem()))
                .orElse(false), "Base press pattern failed");
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "NewSmith"));
        var menu = new CraftingMenu(1, player.getInventory(), ContainerLevelAccess.create(level, helper.absolutePos(BlockPos.ZERO)));
        var assembly = List.of(new ItemStack(WorkshopMaterials.IRON_PRESSED_PLATE.get()), new ItemStack(Items.IRON_NUGGET),
                new ItemStack(Items.STICK));
        for (int i = 0; i < 9; i++) menu.getSlot(i + 1).set(press.getItem(i).copy());
        helper.assertTrue(menu.getSlot(0).getItem().is(WorkshopMachines.MECHANICAL_PRESS.asItem()),
                "A fresh player could not craft a press");
        for (int i = 0; i < 9; i++) menu.getSlot(i + 1).set(i < assembly.size() ? assembly.get(i) : ItemStack.EMPTY);
        helper.assertTrue(menu.getSlot(0).getItem().is(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get())
                && CrafterBlock.getPotentialResults(level, CraftingInput.of(3, 1, assembly)).isPresent(),
                "Player crafting or vanilla Crafter rejected the shaft assembly");
        var pressing = recipes.getAllRecipesFor(WorkshopMachines.PRESSING.get());
        helper.assertTrue(pressing.size() == 2, "Expected both base pressing recipes, found " + pressing.size());
        helper.assertTrue(pressing.stream().anyMatch(holder -> holder.id().getPath().equals("pressing/iron_plate")),
                "Base iron pressing recipe is missing");
        helper.assertTrue(pressing.stream().anyMatch(holder -> holder.id().getPath().equals("pressing/copper_plate")),
                "Base copper pressing recipe is missing");
        helper.succeed();
    }

    @GameTest(template = "press_rig")
    public static void pauseReloadAndShareCrank(GameTestHelper helper) {
        var rig = new Rig(helper);
        var helperPlayer = new FakePlayer(rig.level, new GameProfile(UUID.randomUUID(), "OtherSmith"));
        var crank = rig.level.getBlockState(rig.handle);
        helper.assertTrue(crank.canSurvive(rig.level, rig.handle), "Socket must support the crank");
        helper.assertTrue(rig.level.getBlockEntity(rig.handle) instanceof HandCrankBlockEntity, "Crank has no block entity");
        helper.assertTrue(!crank.setValue(HandCrankBlock.FACING, Direction.EAST).canSurvive(rig.level, rig.pos.east()), "Wrong face supported crank");
        rig.turn(rig.player);
        helper.assertTrue(!rig.press().saveWithoutMetadata(rig.level.registryAccess()).contains("Job"), "Empty turn stored work");

        rig.load(new ItemStack(WorkshopMaterials.COPPER_METAL_BLANK.get(), 2));
        helper.assertTrue(rig.player.getMainHandItem().isEmpty(), "Loading left blanks in hand");
        helper.assertTrue(!rig.press().crank(Direction.SOUTH, rig.player), "Wrong face delivered work");
        rig.turn(rig.player);
        rig.turn(helperPlayer);
        rig.level.setBlockAndUpdate(rig.handle, Blocks.AIR.defaultBlockState());
        rig.reload();
        helper.startSequence().thenExecuteAfter(12, () -> {
            var job = rig.press().saveWithoutMetadata(rig.level.registryAccess()).getCompound("Job");
            helper.assertTrue(job.getInt("Progress") == 1 && job.getUUID("Operator").equals(rig.player.getUUID()),
                    "Duplicate turn, stopped drive or reload changed progress or owner");
            helper.assertTrue(rig.press().getItem(0).getCount() == 1 && rig.press().getItem(1).isEmpty(), "Lost queued blank or deposited early");
            rig.mount();
            rig.turn(helperPlayer);
            helper.assertTrue(rig.press().saveWithoutMetadata(rig.level.registryAccess()).getCompound("Job").getUUID("Operator")
                    .equals(rig.player.getUUID()), "Second player stole job");
        }).thenExecuteAfter(4, () -> rig.turn(helperPlayer)).thenExecuteAfter(4, () -> {
            rig.turn(rig.player);
            rig.reload();
            rig.collect();
            rig.collect();
            helper.assertTrue(rig.player.getInventory().countItem(WorkshopMaterials.COPPER_PRESSED_PLATE.get()) == 1,
                    "Expected exactly one copper plate after reloading the completed job");
            helper.assertTrue(rig.press().getItem(0).getCount() == 1 && rig.press().getItem(1).isEmpty(), "Extra input spent or output retained");
        }).thenSucceed();
    }

    @GameTest(template = "press_rig")
    public static void fullOutputWaitsForHopper(GameTestHelper helper) {
        var rig = new Rig(helper);
        var top = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.pos, Direction.UP);
        var bottom = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.pos, Direction.DOWN);
        var blanks = new ItemStack(WorkshopMaterials.IRON_METAL_BLANK.get(), 2);
        helper.assertTrue(top != null && bottom != null, "Missing top or bottom port");
        helper.assertTrue(!top.insertItem(0, new ItemStack(Items.DIRT), false).isEmpty(), "Accepted dirt");
        helper.assertTrue(!bottom.insertItem(0, blanks, false).isEmpty(), "Accepted input from below");
        helper.assertTrue(top.insertItem(0, blanks, false).isEmpty() && top.extractItem(0, 1, false).isEmpty(), "Top port rules failed");
        rig.press().setItem(1, new ItemStack(WorkshopMaterials.IRON_PRESSED_PLATE.get(), 64));
        rig.turn(rig.player);
        helper.startSequence().thenExecuteAfter(4, () -> rig.turn(rig.player))
                .thenExecuteAfter(4, () -> rig.turn(rig.player)).thenExecuteAfter(4, () -> rig.turn(rig.player))
                .thenExecuteAfter(5, () -> {
                    rig.turn(rig.player);
                    rig.reload();
                    helper.assertTrue(rig.press().getItem(1).getCount() == 64 && rig.press().getItem(0).getCount() == 1,
                            "Blocked job overfilled output or started another blank");
                    var port = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.pos, Direction.DOWN);
                    port.extractItem(0, 1, true);
                    helper.assertTrue(rig.press().getItem(1).getCount() == 64, "Simulated pull mutated output");
                    rig.level.setBlockAndUpdate(rig.pos.below(), Blocks.HOPPER.defaultBlockState());
                }).thenWaitUntil(() -> {
                    var hopper = (HopperBlockEntity) rig.level.getBlockEntity(rig.pos.below());
                    helper.assertTrue(hopper.countItem(WorkshopMaterials.IRON_PRESSED_PLATE.get()) >= 1, "Waiting for hopper");
                    helper.assertTrue(rig.press().getItem(1).getCount() + hopper.countItem(WorkshopMaterials.IRON_PRESSED_PLATE.get()) == 65,
                            "Expected 64 old plates plus one released job");
                }).thenExecuteAfter(10, () -> {
                    var hopper = (HopperBlockEntity) rig.level.getBlockEntity(rig.pos.below());
                    helper.assertTrue(rig.press().getItem(1).getCount() + hopper.countItem(WorkshopMaterials.IRON_PRESSED_PLATE.get()) == 65,
                            "Retry duplicated output");
                }).thenSucceed();
    }

    @GameTest(template = "press_rig")
    public static void insertAndCollectIronPlate(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.load(new ItemStack(WorkshopMaterials.IRON_METAL_BLANK.get(), 2));
        helper.assertTrue(rig.press().getItem(0).getCount() == 2 && rig.player.getMainHandItem().isEmpty(),
                "Press rejected a valid iron blank");
        rig.load(new ItemStack(Items.DIRT));
        helper.assertTrue(rig.press().getItem(0).getCount() == 2, "Invalid input changed the press inventory");
        helper.assertTrue(rig.player.getMainHandItem().is(Items.DIRT), "Invalid input was consumed");
        helper.startSequence()
                .thenExecuteAfter(4, () -> rig.turn(rig.player))
                .thenExecuteAfter(4, () -> rig.turn(rig.player))
                .thenExecuteAfter(4, () -> rig.turn(rig.player))
                .thenExecuteAfter(4, () -> rig.turn(rig.player))
                .thenExecuteAfter(1, () -> {
                    helper.assertTrue(rig.press().getItem(1).getCount() == 1, "Four turns did not produce an iron plate");
                    helper.assertTrue(rig.press().getItem(0).getCount() == 1, "Wrong number of iron blanks consumed");
                    rig.collect();
                    helper.assertTrue(rig.player.getInventory().countItem(WorkshopMaterials.IRON_PRESSED_PLATE.get()) == 1,
                            "Could not collect the finished iron plate");
                    helper.assertTrue(rig.press().getItem(1).isEmpty(), "Output remained after collection");
                }).thenSucceed();
    }

    @GameTest(template = "press_rig")
    public static void legacyJobFinishesAfterRefactor(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.load(new ItemStack(WorkshopMaterials.IRON_METAL_BLANK.get()));
        rig.turn(rig.player);
        var saved = rig.press().saveWithFullMetadata(rig.level.registryAccess());
        saved.getCompound("Job").putBoolean("ProvesPressing", true); // P3 job schema
        rig.level.removeBlockEntity(rig.pos);
        rig.level.setBlockEntity(BlockEntity.loadStatic(rig.pos, rig.level.getBlockState(rig.pos), saved, rig.level.registryAccess()));
        helper.startSequence().thenExecuteAfter(4, () -> rig.turn(rig.player))
                .thenExecuteAfter(4, () -> rig.turn(rig.player)).thenExecuteAfter(4, () -> {
                    rig.turn(rig.player);
                    helper.assertTrue(rig.press().getItem(1).is(WorkshopMaterials.IRON_PRESSED_PLATE), "Lost a P2 job");
                }).thenSucceed();
    }

    @GameTest(template = "press_rig")
    public static void onlyOwnerCanCancelReservation(GameTestHelper helper) {
        var rig = new Rig(helper);
        var guest = new FakePlayer(rig.level, new GameProfile(UUID.randomUUID(), "Guest"));
        rig.load(new ItemStack(WorkshopMaterials.IRON_METAL_BLANK.get()));
        rig.turn(rig.player);
        guest.setShiftKeyDown(true);
        rig.level.getBlockState(rig.pos).useWithoutItem(rig.level, guest, Rig.hit(rig.pos));
        helper.assertTrue(rig.press().saveWithoutMetadata(rig.level.registryAccess()).contains("Job"), "Guest cancelled a reservation");
        var ownerView = rig.menu(rig.player);
        var guestView = rig.menu(guest);
        helper.assertTrue(ownerView.canCancel() && !guestView.canCancel(), "Shared menus exposed the wrong permissions");
        helper.assertFalse(guestView.clickMenuButton(guest, MechanicalPressMenu.CANCEL_JOB), "Guest used cancel button");
        helper.assertFalse(ownerView.clickMenuButton(guest, MechanicalPressMenu.CANCEL_JOB), "Foreign menu click was accepted");
        helper.assertTrue(ownerView.clickMenuButton(rig.player, MechanicalPressMenu.CANCEL_JOB), "Owner could not cancel");
        helper.assertFalse(ownerView.clickMenuButton(rig.player, MechanicalPressMenu.CANCEL_JOB), "Cancellation repeated");
        helper.assertTrue(rig.player.getInventory().countItem(WorkshopMaterials.IRON_METAL_BLANK.get()) == 1
                && !rig.press().saveWithoutMetadata(rig.level.registryAccess()).contains("Job"), "Cancellation did not settle once");
        helper.succeed();
    }

    @GameTest(template = "press_rig")
    public static void menuAndRedstonePreserveSharedWork(GameTestHelper helper) {
        var rig = new Rig(helper);
        var menu = rig.menu(rig.player);
        rig.player.getInventory().setItem(9, new ItemStack(WorkshopMaterials.IRON_METAL_BLANK.get(), 2));
        menu.clicked(2, 0, ClickType.QUICK_MOVE, rig.player);
        helper.assertTrue(rig.press().getItem(0).getCount() == 2 && rig.player.getInventory().getItem(9).isEmpty(),
                "Shift-click failed to load the real press inventory");
        menu.setCarried(new ItemStack(Items.DIRT));
        menu.clicked(1, 0, ClickType.PICKUP, rig.player);
        helper.assertTrue(rig.press().getItem(1).isEmpty() && menu.getCarried().is(Items.DIRT), "Output accepted insertion");
        var other = rig.menu(new FakePlayer(rig.level, new GameProfile(UUID.randomUUID(), "Helper")));
        rig.turn(rig.player);
        rig.level.setBlockAndUpdate(rig.pos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        helper.startSequence().thenExecuteAfter(5, () -> {
            rig.turn(rig.player);
            menu.broadcastChanges();
            other.broadcastChanges();
            helper.assertTrue(menu.progress() == 1 && other.progress() == 1 && menu.required() == 4
                    && rig.press().condition() == MechanicalPressEntity.Condition.PAUSED, "Pause changed progress or viewer snapshots");
            helper.assertTrue(rig.press().displayedStock().is(WorkshopMaterials.IRON_METAL_BLANK.get()), "Die did not show the reserved blank");
            var display = new MechanicalPressEntity(rig.pos, rig.press().getBlockState());
            display.onDataPacket(null, rig.press().getUpdatePacket(), rig.level.registryAccess());
            helper.assertTrue(display.displayedStock().is(WorkshopMaterials.IRON_METAL_BLANK.get()),
                    "A tracking client's block entity packet did not update its die");
            rig.level.removeBlock(rig.pos.east(), false);
            rig.turn(rig.player);
            helper.assertTrue(rig.press().progress() == 2, "Removing redstone did not resume the reserved job");
        }).thenSucceed();
    }

    @GameTest(template = "press_rig")
    public static void dismantleReturnsReservedBlank(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.load(new ItemStack(WorkshopMaterials.IRON_METAL_BLANK.get(), 3));
        rig.press().setItem(1, new ItemStack(WorkshopMaterials.COPPER_PRESSED_PLATE.get()));
        rig.turn(rig.player);
        rig.reload();
        rig.level.destroyBlock(rig.pos, true);
        helper.assertTrue(rig.level.isEmptyBlock(rig.handle), "Unsupported crank stayed mounted");
        var drops = rig.level.getEntitiesOfClass(ItemEntity.class, new AABB(rig.pos).inflate(2));
        int blanks = 0, copper = 0, iron = 0;
        for (var drop : drops) {
            ItemStack item = drop.getItem();
            if (item.is(WorkshopMaterials.IRON_METAL_BLANK)) blanks += item.getCount();
            if (item.is(WorkshopMaterials.COPPER_PRESSED_PLATE)) copper += item.getCount();
            if (item.is(WorkshopMaterials.IRON_PRESSED_PLATE)) iron += item.getCount();
        }
        helper.assertTrue(blanks == 3 && copper == 1 && iron == 0, "Breaking press did not settle queued, reserved and committed stock once");
        helper.succeed();
    }
}
