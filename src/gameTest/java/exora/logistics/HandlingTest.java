package exora.logistics;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.core.LoadedBlocks;
import exora.industry.FoundryEntity;
import exora.industry.FoundryMachines;
import exora.materials.FoundryMaterials;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HandlingTest {
    @GameTest(template = "steam_works_rig", timeoutTicks = 75)
    public static void occupiedRearBeltDoesNotPreventBottomCollection(GameTestHelper h) {
        var rig = new Line(h);
        var lathe = rig.belt.south();
        rig.level.setBlockAndUpdate(lathe, FoundryMachines.POWER_LATHE.get().defaultBlockState()
                .setValue(HandlingBlock.FACING, Direction.SOUTH));
        var feed = rig.port(lathe, Direction.SOUTH);
        var energy = rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, lathe, Direction.EAST);
        rig.level.setBlockAndUpdate(rig.sorter, Blocks.STONE.defaultBlockState());
        var belt = rig.port(rig.belt, Direction.UP);
        h.assertTrue(belt.insertItem(0, new ItemStack(Items.IRON_INGOT), false).isEmpty(), "Rear obstruction");
        h.assertTrue(feed.insertItem(0, FoundryMaterials.STEEL_INGOT.toStack(), false).isEmpty(), "Feed");
        for (int i = 1; i <= 40; i++) h.runAfterDelay(i, () -> energy.receiveEnergy(48, false));
        h.runAfterDelay(50, () -> {
            var result = rig.port(lathe, Direction.DOWN).extractItem(0, 64, false);
            h.assertTrue(ItemStack.matches(result, FoundryMaterials.STEEL_ROD.toStack(2))
                    && rig.port(lathe, Direction.NORTH).extractItem(0, 64, false).isEmpty()
                    && belt.getStackInSlot(0).is(Items.IRON_INGOT), "Duplicated or displaced stock");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 130)
    public static void localStopAndLatheToSortedCrate(GameTestHelper helper) {
        var rig = new Line(helper);
        var lathe = rig.belt.south();
        var control = lathe.east();
        rig.level.setBlockAndUpdate(control, Handling.INDUSTRIAL_CONTROLLER.get().defaultBlockState());
        rig.level.setBlockAndUpdate(lathe, FoundryMachines.POWER_LATHE.get().defaultBlockState()
                .setValue(HandlingBlock.FACING, Direction.SOUTH));
        var feed = rig.port(lathe, Direction.UP);
        var power = rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, lathe, Direction.WEST);
        var rod = FoundryMaterials.STEEL_ROD.toStack();
        rig.gate().use(rig.player, rod);
        helper.assertTrue(feed.insertItem(0, FoundryMaterials.STEEL_INGOT.toStack(), false).isEmpty(), "Lathe input refused");
        rig.toggle(control);
        helper.assertTrue(rig.level.hasNeighborSignal(lathe) && power.receiveEnergy(48, false) == 0,
                "Industrial Controller did not hold the lathe");
        rig.toggle(control);
        for (int t = 1; t < 52; t++) helper.runAfterDelay(t, () -> power.receiveEnergy(48, false));
        helper.startSequence().thenExecuteAfter(94, () -> {
            helper.assertTrue(((FoundryEntity) rig.level.getBlockEntity(lathe)).completedBatches() == 1, "Wrong batch count");
            helper.assertTrue(ItemStack.matches(rod.copyWithCount(2), rig.port(rig.right, Direction.WEST).extractItem(0, 8, false)),
                    "Turned rods never reached the matching lane");
            helper.assertTrue(rig.gate().cargo().isEmpty() && rig.port(rig.belt, Direction.DOWN).getStackInSlot(0).isEmpty()
                    && rig.crate(rig.ahead).isEmpty() && rig.crate(rig.right).isEmpty(), "Extra or misdirected rods");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 100)
    public static void namedFilterPartialDeliveryAndBackpressure(GameTestHelper helper) {
        var rig = new Line(helper);
        var parcel = new ItemStack(Items.IRON_INGOT, 12);
        parcel.set(DataComponents.CUSTOM_NAME, Component.literal("Heat 14"));
        var crate = rig.crate(rig.right);
        crate.setItem(0, parcel.copyWithCount(61));
        for (int i = 1; i < crate.getContainerSize(); i++) crate.setItem(i, new ItemStack(Items.STONE, 64));
        var input = rig.port(rig.sorter, Direction.UP);
        helper.assertTrue(input.insertItem(0, parcel, false).getCount() == 12, "Unconfigured gate took stock");
        rig.gate().use(rig.player, parcel);
        helper.assertTrue(input.insertItem(0, parcel, true).getCount() == 4 && rig.gate().cargo().isEmpty()
                && input.insertItem(0, parcel, false).getCount() == 4 && parcel.getCount() == 12, "Bad intake budget");
        helper.assertTrue(rig.port(rig.sorter, Direction.DOWN).extractItem(0, 8, false).isEmpty(), "Stole moving stock");
        helper.startSequence().thenExecuteAfter(4, () -> {
            rig.reload(rig.sorter);
            helper.assertTrue(ItemStack.matches(rig.gate().sample(), parcel.copyWithCount(1)), "Sample lost on reload");
        }).thenExecuteAfter(24, () -> {
            helper.assertTrue(crate.getItem(0).getCount() == 64 && rig.crate(rig.ahead).isEmpty(), "Wrong partial delivery");
            helper.assertTrue(ItemStack.matches(rig.port(rig.sorter, Direction.DOWN).extractItem(0, 8, true),
                    parcel.copyWithCount(5)), "Missing stopped parcel");
            helper.assertTrue(input.insertItem(0, parcel, false).getCount() == 12, "Detached port took stock");
            rig.reload(rig.sorter);
            crate.removeItem(0, 5);
        }).thenExecuteAfter(16, () -> {
            helper.assertTrue(rig.gate().cargo().isEmpty() && crate.getItem(0).getCount() == 64, "Did not resume on space");
            helper.assertTrue(rig.port(rig.sorter, Direction.SOUTH).insertItem(0,
                    new ItemStack(Items.IRON_INGOT), false).isEmpty(), "Gate did not reopen");
        }).thenExecuteAfter(15, () -> {
            helper.assertTrue(ItemStack.matches(rig.crate(rig.ahead).getItem(0), new ItemStack(Items.IRON_INGOT)),
                    "The plain variant should go straight");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig")
    public static void crateReserveHopperAndTwoViewers(GameTestHelper helper) {
        var rig = new Line(helper);
        var crate = rig.crate(rig.right);
        var stock = new ItemStack(Items.COPPER_INGOT, 3);
        crate.setItem(0, stock.copy());
        rig.toggle(rig.right);
        var stale = crate.createMenu(1, rig.player.getInventory(), rig.player);
        rig.reload(rig.right);
        helper.assertFalse(stale.stillValid(rig.player), "Detached crate still open");
        var output = rig.port(rig.right, Direction.EAST);
        helper.assertTrue(output.extractItem(0, 64, true).getCount() == 2 && output.getStackInSlot(0).getCount() == 3,
                "Simulated reserve extraction changed stock");
        rig.level.setBlockAndUpdate(rig.right.below(), Blocks.HOPPER.defaultBlockState());
        helper.startSequence().thenExecuteAfter(32, () -> {
            var second = rig.operator();
            var live = rig.crate(rig.right);
            var firstView = live.createMenu(2, rig.player.getInventory(), rig.player);
            var secondView = live.createMenu(3, second.getInventory(), second);
            helper.assertTrue(output.extractItem(0, 1, false).isEmpty() && live.getItem(0).getCount() == 1,
                    "Hopper or port bypassed Keep One");
            helper.assertTrue(ItemStack.matches(firstView.quickMoveStack(rig.player, 0), stock.copyWithCount(1))
                    && secondView.quickMoveStack(second, 0).isEmpty(), "Two players collected the same item");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig")
    public static void pausedGateReturnsOnlyItsRealCargo(GameTestHelper helper) {
        var rig = new Line(helper);
        rig.gate().use(rig.player, new ItemStack(Items.DIAMOND));
        rig.port(rig.sorter, Direction.UP).insertItem(0, new ItemStack(Items.COAL, 7), false);
        rig.level.setBlockAndUpdate(rig.sorter.above(), Blocks.STONE.defaultBlockState());
        helper.assertFalse(LoadedBlocks.hasNeighborSignal(rig.level, rig.sorter), "Stone powered the gate by itself");
        rig.level.setBlockAndUpdate(rig.sorter.above(2), Blocks.LEVER.defaultBlockState()
                .setValue(BlockStateProperties.ATTACH_FACE, AttachFace.FLOOR).setValue(BlockStateProperties.POWERED, true));
        helper.assertTrue(LoadedBlocks.hasNeighborSignal(rig.level, rig.sorter), "Missed strong power through stone");
        helper.startSequence().thenExecuteAfter(20, () -> {
            helper.assertTrue(rig.gate().cargo().getCount() == 7, "Paused gate moved");
            rig.reload(rig.sorter);
            rig.level.destroyBlock(rig.sorter, false);
            var drops = rig.level.getEntitiesOfClass(ItemEntity.class, new AABB(rig.sorter).inflate(1));
            helper.assertTrue(drops.size() == 1 && ItemStack.matches(drops.getFirst().getItem(), new ItemStack(Items.COAL, 7)),
                    "Gate duplicated its sample or lost cargo");
        }).thenSucceed();
    }

    private static final class Line {
        final ServerLevel level;
        final BlockPos sorter, belt, ahead, right;
        final FakePlayer player;

        Line(GameTestHelper helper) {
            level = helper.getLevel();
            sorter = helper.absolutePos(new BlockPos(2, 2, 2));
            belt = sorter.south();
            ahead = sorter.north();
            right = sorter.east();
            player = operator();
            level.setBlockAndUpdate(sorter, Handling.FILTER_GATE.get().defaultBlockState());
            level.setBlockAndUpdate(belt, Handling.BELT_CONVEYOR.get().defaultBlockState());
            level.setBlockAndUpdate(ahead, Handling.BUFFER_CRATE.get().defaultBlockState());
            level.setBlockAndUpdate(right, Handling.BUFFER_CRATE.get().defaultBlockState());
        }

        FakePlayer operator() {
            var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "Handler"));
            player.setPos(Vec3.atCenterOf(sorter));
            return player;
        }

        void toggle(BlockPos pos) {
            player.setShiftKeyDown(true);
            var state = level.getBlockState(pos);
            ((HandlingBlock) state.getBlock()).useWithoutItem(state, level, pos, player,
                    new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
            player.setShiftKeyDown(false);
        }

        ConveyorEntity gate() { return (ConveyorEntity) level.getBlockEntity(sorter); }
        BufferCrateEntity crate(BlockPos pos) { return (BufferCrateEntity) level.getBlockEntity(pos); }
        IItemHandler port(BlockPos pos, Direction side) {
            return level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
        }
        void reload(BlockPos pos) {
            var tag = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess()));
        }
    }
}
