package exora.industry;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.core.WorkshopProgress;
import exora.core.WorkshopProgress.Stage;
import exora.energy.ShaftCouplerBlock;
import exora.energy.ShaftRoute;
import exora.energy.ShaftSegmentBlock;
import exora.energy.WaterWheelBlock;
import exora.energy.WorkshopDrives;
import exora.materials.WorkshopMaterials;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WorkshopRotaryTest {
    private static final BlockState STONE = Blocks.STONE.defaultBlockState();
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();
    private static final BlockState FLOW = WATER.setValue(LiquidBlock.LEVEL, 1);

    private static final class Rig {
        final ServerLevel level;
        final BlockPos pos;
        final BlockPos coupler;
        final BlockPos shaft;
        final BlockPos wheel;
        final BlockPos water;
        final FakePlayer smith;
        final FakePlayer guest;
        final WorkshopProgress progress;

        Rig(GameTestHelper helper) {
            level = helper.getLevel();
            pos = helper.absolutePos(new BlockPos(1, 2, 2));
            coupler = pos.north();
            shaft = coupler.east();
            wheel = shaft.east();
            water = wheel.below();
            smith = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "RotarySmith"));
            guest = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "RotaryGuest"));
            progress = WorkshopProgress.get(level);
            progress.advance(smith.getUUID(), Stage.MECHANICAL_WORKING);
            level.setBlockAndUpdate(pos, WorkshopMachines.MECHANICAL_PRESS.get().defaultBlockState());
        }

        void route() {
            level.setBlockAndUpdate(coupler, WorkshopDrives.SHAFT_COUPLER.get().defaultBlockState()
                    .setValue(ShaftCouplerBlock.INLET, Direction.EAST).setValue(ShaftCouplerBlock.OUTLET, Direction.SOUTH));
            orientShaft(Direction.Axis.X);
            level.setBlockAndUpdate(wheel, WorkshopDrives.WATER_WHEEL.get().defaultBlockState()
                    .setValue(WaterWheelBlock.FACING, Direction.WEST));
            level.setBlockAndUpdate(water.west(), STONE);
            level.setBlockAndUpdate(water.east(2), STONE);
            for (BlockPos channel : new BlockPos[]{water, water.east()}) {
                level.setBlockAndUpdate(channel.north(), STONE);
                level.setBlockAndUpdate(channel.south(), STONE);
                level.setBlockAndUpdate(channel.below(), STONE);
            }
            level.setBlockAndUpdate(water.east(), WATER);
        }

        void orientShaft(Direction.Axis axis) {
            level.setBlockAndUpdate(shaft, WorkshopDrives.SHAFT_SEGMENT.get().defaultBlockState().setValue(ShaftSegmentBlock.AXIS, axis));
        }

        MechanicalPressEntity press() { return (MechanicalPressEntity) level.getBlockEntity(pos); }
        CompoundTag job() { return press().saveWithoutMetadata(level.registryAccess()).getCompound("Job"); }
        int work() { return job().getInt("Progress"); }
        int plates() { return press().getItem(MechanicalPressEntity.OUTPUT).getCount(); }
        void toggle(FakePlayer player) {
            var assembly = new ItemStack(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, assembly);
            level.getBlockState(pos).useItemOn(assembly, level, player, InteractionHand.MAIN_HAND, hit(pos));
        }
        void toggleCoupler() {
            guest.setShiftKeyDown(true);
            level.getBlockState(coupler).useWithoutItem(level, guest, hit(coupler));
            guest.setShiftKeyDown(false);
        }
        void reloadPress() {
            var saved = press().saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), saved, level.registryAccess()));
        }
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
    }

    @GameTest(template = "press_rig", timeoutTicks = 240)
    public static void batchesPauseAndResumeWithPhysicalChanges(GameTestHelper helper) {
        var rig = new Rig(helper);
        var port = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.pos, Direction.UP);
        helper.assertTrue(port != null && port.insertItem(0, new ItemStack(WorkshopMaterials.COPPER_METAL_BLANK.get(), 2), false).isEmpty(),
                "The press no longer accepts hopper feed");
        rig.route();
        rig.level.setBlockAndUpdate(rig.water, FLOW);
        rig.toggle(rig.guest);

        helper.startSequence().thenExecuteAfter(18, () -> {
            helper.assertTrue(rig.level.getBlockState(rig.wheel).getValue(WaterWheelBlock.POWERED) && rig.work() == 0,
                    "Flow was missing or a guest authorized the press");
            rig.toggle(rig.smith);
        }).thenWaitUntil(() -> helper.assertTrue(rig.work() == 1, "Waiting for the first routed stroke"))
                .thenExecute(() -> {
                    rig.toggleCoupler();
                    rig.reloadPress();
                }).thenExecuteAfter(17, () -> {
                    helper.assertTrue(rig.work() == 1 && rig.job().getUUID("Operator").equals(rig.smith.getUUID()),
                            "Disengaging and reloading changed reserved work or operator");
                    rig.orientShaft(Direction.Axis.Z);
                    rig.toggleCoupler();
                }).thenExecuteAfter(17, () -> {
                    helper.assertTrue(rig.work() == 1, "A perpendicular shaft transmitted work");
                    rig.orientShaft(Direction.Axis.X);
                }).thenWaitUntil(() -> helper.assertTrue(rig.work() == 2, "Waiting for the reconnected stroke"))
                .thenExecute(() -> rig.level.setBlockAndUpdate(rig.water, STONE))
                .thenExecuteAfter(17, () -> {
                    helper.assertFalse(rig.level.getBlockState(rig.wheel).getValue(WaterWheelBlock.POWERED), "Dry wheel stayed powered");
                    helper.assertTrue(rig.work() == 2 && rig.plates() == 0, "A dry wheel advanced the press");
                    rig.level.setBlockAndUpdate(rig.water, FLOW);
                }).thenWaitUntil(() -> helper.assertTrue(rig.plates() == 2, "Waiting for a complete two-blank batch"))
                .thenExecuteAfter(16, () -> {
                    helper.assertTrue(rig.plates() == 2 && rig.press().getItem(MechanicalPressEntity.INPUT).isEmpty() && rig.work() == 0,
                            "Resuming lost input or created extra output");
                    helper.assertTrue(rig.press().getItem(MechanicalPressEntity.OUTPUT).is(WorkshopMaterials.COPPER_PRESSED_PLATE.get()),
                            "Routed work changed the recipe result");
                    helper.assertTrue(rig.progress.stage(rig.smith.getUUID()) == Stage.POWERED_PRESSING
                            && rig.progress.stage(rig.guest.getUUID()) == Stage.NEW, "Batch credited a guest or missed its absent operator");
                }).thenSucceed();
    }

    @GameTest(template = "press_rig", timeoutTicks = 160)
    public static void rotaryAndCrankShareReservationsAndBackpressure(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.progress.advance(rig.guest.getUUID(), Stage.MECHANICAL_WORKING);
        rig.press().setItem(MechanicalPressEntity.INPUT, new ItemStack(WorkshopMaterials.IRON_METAL_BLANK.get(), 2));
        rig.press().setItem(MechanicalPressEntity.OUTPUT, new ItemStack(WorkshopMaterials.IRON_PRESSED_PLATE.get(), 64));
        rig.level.setBlockAndUpdate(rig.coupler, WorkshopMachines.HAND_CRANK.get().defaultBlockState());
        rig.level.getBlockState(rig.coupler).useWithoutItem(rig.level, rig.smith, hit(rig.coupler));
        helper.assertTrue(rig.work() == 1, "P3 crank could not start a manual job");
        rig.route();
        rig.level.setBlockAndUpdate(rig.water, FLOW);
        rig.toggle(rig.guest);

        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(rig.work() == 4, "Waiting for the first blocked job"))
                .thenExecuteAfter(12, () -> {
                    helper.assertTrue(rig.plates() == 64 && rig.press().getItem(MechanicalPressEntity.INPUT).getCount() == 1
                            && rig.job().getUUID("Operator").equals(rig.smith.getUUID()), "A blocked batch replaced its job or overfilled");
                    helper.assertTrue(rig.progress.stage(rig.smith.getUUID()) == Stage.MECHANICAL_WORKING, "Output blockage awarded credit");
                    rig.toggle(rig.guest);
                    var port = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.pos, Direction.DOWN);
                    helper.assertTrue(port.extractItem(0, 2, false).getCount() == 2, "Output extraction failed");
                }).thenExecuteAfter(17, () -> {
                    helper.assertTrue(rig.plates() == 63 && rig.work() == 0 && rig.press().getItem(MechanicalPressEntity.INPUT).getCount() == 1,
                            "Output retry failed or disabled feed started another job");
                    helper.assertTrue(rig.progress.stage(rig.smith.getUUID()) == Stage.POWERED_PRESSING
                            && rig.progress.stage(rig.guest.getUUID()) == Stage.MECHANICAL_WORKING, "A new drive stole manual job credit");
                    rig.toggle(rig.guest);
                }).thenWaitUntil(() -> helper.assertTrue(rig.plates() == 64, "Waiting for the next rotary job"))
                .thenExecute(() -> helper.assertTrue(rig.progress.stage(rig.guest.getUUID()) == Stage.POWERED_PRESSING,
                        "The new rotary job did not credit its authorizing operator"))
                .thenSucceed();
    }

    @GameTest(template = "empty")
    public static void routesRespectLimitAndUnloadedBoundary(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos start = helper.absolutePos(new BlockPos(1, 2, 1));
        BlockState shaft = WorkshopDrives.SHAFT_SEGMENT.get().defaultBlockState();
        for (int i = 1; i <= ShaftRoute.MAX_CONNECTORS; i++) level.setBlockAndUpdate(start.above(i), shaft);
        BlockPos end = start.above(ShaftRoute.MAX_CONNECTORS + 1);
        helper.assertTrue(ShaftRoute.trace(level, start, Direction.UP).pos().equals(end)
                && ShaftRoute.trace(level, start, Direction.UP).reachesEndpoint(), "A line at the limit could not reach its endpoint");
        level.setBlockAndUpdate(end, shaft);
        var limited = ShaftRoute.trace(level, start, Direction.UP);
        helper.assertTrue(!limited.reachesEndpoint() && limited.pos().equals(end), "An overlong line kept traversing");

        BlockPos unloaded = new BlockPos(1_000_000, 64, 1_000_000);
        helper.assertFalse(level.isLoaded(unloaded), "Boundary fixture was already loaded");
        var boundary = ShaftRoute.trace(level, unloaded.west(), Direction.EAST);
        helper.assertFalse(boundary.reachesEndpoint() || level.isLoaded(unloaded), "Tracing a line loaded an absent chunk");
        helper.succeed();
    }
}
