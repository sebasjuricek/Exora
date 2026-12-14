package exora.industry;

import exora.core.Exora;
import exora.energy.*;
import exora.industry.FirstOilTest.Rig;
import exora.industry.MillRecipe.Order;
import exora.materials.Petroleum;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import exora.materials.ElectricalMaterials;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.*;
import static exora.industry.FieldBlock.Kind.*;
import static exora.materials.Petroleum.*;
import static net.minecraft.core.Direction.*;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.*;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GatheringTest {
    private static Rig at(Rig r, BlockPos p, FieldBlock.Kind kind, Direction face) {
        var next = new Rig(r.l(), p);
        next.place(kind, face);
        return next;
    }
    private static boolean press(Rig r, int command) {
        var u = r.unit();
        return u.control(r.user(), u.read(2) * 8 + command);
    }
    private static FluidStack fluid(Petroleum oil, int n) { return new FluidStack(oil.fluid(), n); }
    private static void pipe(Rig r, BlockPos p) {
        r.l().setBlockAndUpdate(p, FieldWorks.PIPES.get(CRUDE).get().defaultBlockState());
    }

    @GameTest(template = "steam_works_rig", batch = "mill_orders", timeoutTicks = 150)
    public static void allFiveMillOrders(GameTestHelper h) {
        var start = new Rig(h);
        for (var order : Order.values()) {
            var r = at(start, start.c().east(order.ordinal() * 2), MILL, NORTH);
            for (int i = 0; i < order.ordinal(); i++) h.assertTrue(press(r, 3), "Select " + order);
            var u = r.unit();
            h.assertTrue(u.medium(0) == order.grade && u.medium(1) == BITUMEN, "Mill grade");
            if (!order.input().isEmpty()) {
                var feed = r.l().getCapability(Capabilities.ItemHandler.BLOCK, r.c(), UP);
                h.assertTrue(feed.insertItem(0, order.input(), false).isEmpty(), "Item input");
            }
            u.tanks[0].restore(order.feed);
            u.tanks[1].restore(4000);
            if (order.product > 0) h.assertTrue(r.supply(16) == 0, "Full A accepted FE");
            u.tanks[1].restore(0);
            int[] paid = {r.supply(1)};
            for (int i = 4; i < 80; i++) h.runAfterDelay(i, () -> paid[0] += r.supply(99));
            h.runAfterDelay(3, () -> {
                h.assertTrue(u.progress == 1 && u.tanks[0].amount() == 0 && u.slots.getStackInSlot(1).isEmpty()
                                && !press(r, 3),
                        "Reservation or busy selection " + order);
                r.reload();
            });
            h.runAfterDelay(86, () -> {
                var end = r.unit();
                h.assertTrue(end.quarantine == null && paid[0] == (order == Order.BEARINGS ? 640 : 320)
                                && end.progress == 0 && end.line.mill.settled == 1
                                && end.tanks[1].amount() == order.product,
                        "Settlement " + order + " " + paid[0]);
                var chute = r.l().getCapability(Capabilities.ItemHandler.BLOCK, r.c(), WEST);
                h.assertTrue(ItemStack.matches(chute.extractItem(0, 64, false), order.output())
                                && chute.extractItem(0, 64, false).isEmpty(),
                        "Chute issued twice " + order);
            });
        }
        h.runAfterDelay(90, h::succeed);
    }

    @GameTest(template = "steam_works_rig", batch = "mill_orders")
    public static void cancelOrDismantleReturnsFeedOnce(GameTestHelper h) {
        for (int i = 0; i < 2; i++) {
            var r = new Rig(h);
            r = at(r, r.c().east(i * 2), MILL, NORTH);
            press(r, 3);
            press(r, 3);
            var u = r.unit();
            u.slots.setStackInSlot(1, new ItemStack(Items.GRAVEL, 2));
            u.tanks[0].restore(100);
            u.slots.setStackInSlot(2, new ItemStack(FieldWorks.ASPHALT.get(), 61));
            h.assertTrue(r.supply(16) == 0, "Not enough chute space");
            u.slots.extractItem(2, 61, false);
            r.supply(7);
            u.tick(r.l());
            u.tanks[0].restore(2000);
            u.slots.setStackInSlot(1, new ItemStack(Items.GRAVEL, 64));
            if (i == 0) {
                h.assertTrue(press(r, 0) && press(r, 4) && !press(r, 4), "Cancel twice");
                r.reload();
            } else {
                var sealed = u.recoveryDrop();
                r.l().removeBlock(r.c(), false);
                r.place(MILL, SOUTH);
                r.unit().placed(r.user(), sealed);
                h.assertTrue(r.unit().review && !r.unit().id.equals(u.id), "No review");
            }
            var restored = r.unit();
            h.assertTrue(restored.quarantine == null && !restored.line.running()
                            && restored.power.getEnergyStored() == 0 && restored.recovery.amount() == 100
                            && restored.tanks[0].amount() == 2000 && restored.medium(0) == BITUMEN
                            && restored.slots.getStackInSlot(1).getCount() == 64
                            && restored.slots.getStackInSlot(3).getCount() == 2,
                    "Restored feed");
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "line_boundary")
    public static void exactNodeBoundaryAndInvalidation(GameTestHelper h) {
        var r = new Rig(h);
        var root = h.absolutePos(new BlockPos(2, 2, 2));
        for (int x = 0; x < 16; x++)
            for (int z = 0; z < 8; z++) pipe(r, root.offset(x, 0, z));
        var sink = at(r, root.east(16), TANK, EAST);
        var inlet = r.l().getCapability(Capabilities.FluidHandler.BLOCK, root, WEST);
        h.assertTrue(FluidRoutes.inspect(r.l(), root.west(), EAST, CRUDE.fluid()).nodes() == 128
                        && inlet.fill(fluid(CRUDE, 64), SIMULATE) == 32 && sink.unit().tanks[0].amount() == 0,
                "128-node simulation");
        pipe(r, root.above());
        h.assertTrue(inlet.fill(fluid(CRUDE, 64), EXECUTE) == 0
                        && FluidRoutes.inspect(r.l(), root.west(), EAST, CRUDE.fluid()).oversized(),
                "129-node route");
        r.l().removeBlock(root.above(), false);
        h.assertTrue(inlet.fill(fluid(BITUMEN, 64), EXECUTE) == 0 && inlet.fill(fluid(CRUDE, 64), EXECUTE) == 32
                        && inlet.fill(fluid(CRUDE, 1), EXECUTE) == 0 && sink.unit().tanks[0].amount() == 32,
                "Repair and shared rating");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "two_spans", timeoutTicks = 110)
    public static void unpoweredBreakTankJoinsTwoSpans(GameTestHelper h) {
        var r = new Rig(h);
        // Leave an air gap between folds so every pipe is on the delivery path.
        var root = h.absolutePos(new BlockPos(2, 2, 1));
        var source = at(r, root, TANK, EAST);
        // 12 + 6 × 13 horizontal and six bends.
        for (int lane = 0; lane < 7; lane++) {
            for (int x = lane == 0 ? 1 : 0; x < 13; x++) pipe(r, root.offset(x, 0, 2 * lane));
            if (lane < 6) pipe(r, root.offset(lane % 2 == 0 ? 12 : 0, 0, 2 * lane + 1));
        }
        var mid = at(r, root.offset(13, 0, 12), TANK, EAST);
        // Three riser nodes, six runs of twelve and five bends.
        var leg = mid.c().east();
        for (int y = 0; y < 3; y++) pipe(r, leg.above(y));
        for (int lane = 0; lane < 6; lane++) {
            for (int x = 1; x <= 12; x++) pipe(r, leg.offset(-x, 2, -2 * lane));
            if (lane < 5) pipe(r, leg.offset(lane % 2 == 0 ? -12 : -1, 2, -2 * lane - 1));
        }
        var sink = at(r, leg.offset(0, 2, -10), TANK, EAST);
        h.assertTrue(FluidRoutes.inspect(r.l(), source.c(), EAST, CRUDE.fluid()).nodes() == 96
                        && FluidRoutes.inspect(r.l(), mid.c(), EAST, CRUDE.fluid()).nodes() == 80,
                "Spans joined");
        source.unit().tanks[0].restore(320);
        source.unit().mode = 1;
        h.runAfterDelay(24, () -> {
            h.assertTrue(
                    mid.unit().tanks[0].amount() > 0 && sink.unit().tanks[0].amount() == 0, "Passive break lost stock");
            mid.unit().mode = 1;
        });
        h.runAfterDelay(86, () -> {
            h.assertTrue(sink.unit().tanks[0].amount() == 320 && source.unit().tanks[0].amount() == 0
                            && mid.unit().tanks[0].amount() == 0,
                    "Two-span balance");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "paid_line", timeoutTicks = 240)
    public static void paidParcelAndClosedBranch(GameTestHelper h) {
        var station = new Rig(h);
        var source = at(station, station.c().west(), TANK, EAST);
        station.place(STATION, EAST);
        var stop = at(station, station.c().east(), STOP, EAST);
        var meter = at(station, station.c().east(2), METER, EAST);
        var sink = at(station, station.c().east(3), TANK, EAST);
        press(station, 1);
        press(stop, 0);
        source.unit().tanks[0].restore(4000);
        int[] spent = {0};
        for (int t = 1; t <= 180; t++) h.runAfterDelay(t, () -> spent[0] += station.supply(99));
        h.runAfterDelay(25, station::reload);
        h.runAfterDelay(85, () -> {
            h.assertTrue(spent[0] == 1000 && station.unit().tanks[1].amount() == 1000
                            && source.unit().tanks[0].amount() == 3000 && sink.unit().tanks[0].amount() == 0,
                    "Parcel cost " + spent[0]);
            press(stop, 0);
        });
        h.runAfterDelay(114, () -> h.assertTrue(meter.unit().read(32) > 0, "No measured flow"));
        h.runAfterDelay(186, () -> {
            h.assertTrue(spent[0] == 1000 && sink.unit().tanks[0].amount() == 1000 && meter.unit().read(33) == 1000
                            && meter.unit().read(32) == 0 && station.unit().read(28) == 1000,
                    "Receipt ledger");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "line_service")
    public static void isolatedDrainAndSealedCrafting(GameTestHelper h) {
        var r = new Rig(h);
        r.place(STOP, NORTH);
        var valve = r.unit();
        var before = valve.port(SOUTH);
        for (int i = 0; i < 3; i++) press(r, 3);
        h.assertTrue(before.fill(fluid(BITUMEN, 4), EXECUTE) == 0, "Stale inlet after regrade");
        valve.tanks[0].restore(157);
        var output = valve.port(NORTH);
        r.l().setBlockAndUpdate(r.c().above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        h.assertTrue(valve.port(SOUTH).fill(fluid(BITUMEN, 4), EXECUTE) == 0 && output.drain(32, EXECUTE).isEmpty(),
                "Redstone isolation");
        var sealed = valve.recoveryDrop();
        var plain = new ItemStack(FieldWorks.UNITS.get(STOP).get());
        for (var stock : List.of(plain, sealed)) {
            var grid = CraftingInput.of(3, 2,
                    List.of(ItemStack.EMPTY, new ItemStack(Items.GLASS), ItemStack.EMPTY, plain,
                            new ItemStack(ElectricalMaterials.CONTROL_RELAY.get()), stock));
            var crafted = r.l().getRecipeManager()
                                  .getRecipeFor(RecipeType.CRAFTING, grid, r.l())
                                  .map(recipe -> recipe.value().assemble(grid, r.l().registryAccess()))
                                  .orElse(ItemStack.EMPTY);
            h.assertTrue(
                    stock == sealed ? crafted.isEmpty() : crafted.is(FieldWorks.UNITS.get(PRIORITY).get().asItem()),
                    "Occupied valve crafting");
        }
        var can = new ItemStack(FieldWorks.CAN.get());
        ServiceCan.write(can, BITUMEN, 930);
        valve.slots.setStackInSlot(0, can);
        valve.service = 4;
        valve.tick(r.l());
        h.assertTrue(valve.tanks[0].amount() == 87 && ServiceCan.read(valve.slots.getStackInSlot(0)).amount() == 1000
                        && !press(r, 3),
                "Drain exceeded can capacity");
        r.reload();
        h.assertTrue(r.unit().tanks[0].amount() == 87 && r.unit().medium(0) == BITUMEN, "Held drain restore");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "station_blocked")
    public static void partialDeliverySurvivesRecovery(GameTestHelper h) {
        var r = new Rig(h);
        r.place(STATION, SOUTH);
        var source = at(r, r.c().north(), TANK, SOUTH);
        var station = r.unit();
        press(r, 1);
        press(r, 1);
        station.tanks[1].restore(1997);
        source.unit().tanks[0].restore(1200);
        station.tick(r.l());
        h.assertTrue(r.supply(16) == 3, "Station overcharged near capacity");
        station.tick(r.l());
        station.tick(r.l());
        h.assertTrue(source.unit().tanks[0].amount() == 1136 && station.tanks[0].amount() == 61 && station.lifted == 3
                        && station.tanks[1].amount() == 2000 && r.supply(16) == 0 && !press(r, 1),
                "Full station or partial parcel");
        var sealed = station.recoveryDrop();
        r.l().removeBlock(r.c(), false);
        r.place(STATION, WEST);
        var restored = r.unit();
        var user = r.user();
        restored.placed(user, sealed);
        var port = restored.port(WEST);
        h.assertTrue(port.drain(64, EXECUTE).isEmpty() && restored.control(user, 8 * restored.read(2))
                        && port.drain(64, SIMULATE).getAmount() == 64 && restored.read(28) == 0
                        && port.drain(64, EXECUTE).getAmount() == 64 && restored.read(28) == 64 && restored.lifted == 3
                        && restored.mode == 2 && restored.power.getEnergyStored() == 0,
                "Paid delivery or review");
        r.reload();
        h.assertTrue(r.unit().tanks[1].amount() == 1936 && r.unit().read(28) == 64, "Receipt lost on restart");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "fittings")
    public static void crossingCheckPriorityAndSwitch(GameTestHelper h) {
        var r = new Rig(h);
        r.place(CROSS, NORTH);
        press(r, 1);
        press(r, 3);
        var c = r.unit();
        h.assertTrue(c.port(WEST).fill(fluid(FIELD, 150), EXECUTE) == 128
                        && c.port(SOUTH).fill(fluid(CRUDE, 100), EXECUTE) == 100
                        && c.port(EAST).drain(100, EXECUTE).isEmpty() && !press(r, 3),
                "Crossed feeds");
        r.reload();
        h.assertTrue(
                r.unit().medium(1) == FIELD && r.unit().tanks[0].amount() == 100 && r.unit().tanks[1].amount() == 128,
                "Crossing restore");
        var v = at(r, r.c().east(3), PRIORITY, NORTH);
        press(v, 4);
        v.unit().tanks[0].restore(80);
        h.assertTrue(v.unit().port(WEST).drain(80, SIMULATE).getAmount() == 55
                        && v.unit().port(WEST).drain(80, EXECUTE).getAmount() == 55
                        && v.unit().port(WEST).drain(1, EXECUTE).isEmpty()
                        && v.unit().port(EAST).drain(80, EXECUTE).getAmount() == 25,
                "Priority floor");
        var check = at(r, r.c().south(2), CHECK, NORTH);
        h.assertTrue(check.unit().port(NORTH).fill(fluid(CRUDE, 1), EXECUTE) == 0 && check.unit().port(WEST) == null,
                "Reverse check");
        var tank = at(r, r.c().east(6), TANK, SOUTH);
        var sw = at(r, tank.c().south(), SWITCH, SOUTH);
        boolean expected = true;
        for (int n : new int[] {4000, 8000, 12000, 8000}) {
            tank.unit().tanks[0].restore(n);
            sw.unit().tick(r.l());
            if (n == 12000) expected = false;
            h.assertTrue(sw.unit().line.call() == expected, "Hysteresis " + n);
            if (n == 12000) {
                press(sw, 1);
                h.assertTrue(sw.unit().line.call(), "Inversion");
                press(sw, 1);
            }
        }
        sw.reload();
        sw.unit().tick(sw.l());
        h.assertTrue(!sw.unit().line.call() && press(sw, 1) && sw.unit().line.call(), "Switch memory");
        r.l().removeBlock(tank.c(), false);
        sw.unit().tick(sw.l());
        h.assertTrue(!sw.unit().line.call() && sw.unit().status() == FieldUnit.State.DISCONNECTED, "Missing tank call");
        h.succeed();
    }
}
