package exora.industry;

import exora.core.Exora;
import exora.energy.*;
import net.minecraft.world.level.block.Blocks;
import exora.industry.FirstOilTest.Rig;
import exora.industry.WorksSection.Role;
import exora.materials.Petroleum;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.*;
import static exora.industry.FieldBlock.Kind.*;
import static exora.materials.Petroleum.*;
import static net.minecraft.core.Direction.*;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.*;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TowerYardTest {
    @GameTest(template = "steam_works_rig", batch = "tower_yard", timeoutTicks = 120)
    public static void splitRatings(GameTestHelper h) {
        var r = place(h, 7, 10, FieldBlock.Kind.MOTOR, NORTH);
        var level = r.l();
        var lead = Role.MOTOR_E.at(r.c(), NORTH, 1).north();
        var meter = lead.north();
        var breaker = meter.north();
        var sink = breaker.north();
        level.setBlockAndUpdate(lead, ElectricalBlocks.INDUSTRIAL_TRUNK.get().defaultBlockState());
        level.setBlockAndUpdate(
                meter, ElectricalBlocks.INDUSTRIAL_METER.get().defaultBlockState().setValue(SupplyBlock.FACING, EAST));
        level.setBlockAndUpdate(breaker,
                UtilityBlocks.BREAKER.get()
                        .defaultBlockState()
                        .setValue(UtilityBlock.FACING, EAST)
                        .setValue(UtilityBlock.LIT, true)
                        .setValue(UtilityBlock.OPEN, false));
        level.setBlockAndUpdate(
                sink, UtilityBlocks.BANK_II.get().defaultBlockState().setValue(UtilityBlock.FACING, EAST));
        var bank = (BatteryBankEntity) level.getBlockEntity(sink);
        var gauge = (PowerMeterEntity) level.getBlockEntity(meter);
        r.unit().tanks[0].restore(4000);
        int[] before = {0};
        h.runAfterDelay(26, () -> {
            h.assertTrue(gauge.measured() == 192 && gauge.averageTenths() == 1920 && gauge.peakReading() == 192,
                    "Industrial delivery " + gauge.measured());
            level.setBlockAndUpdate(breaker.above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            before[0] = bank.stored();
        });
        h.runAfterDelay(49, () -> {
            h.assertTrue(before[0] == bank.stored() && gauge.peakReading() == 0
                            && level.getBlockState(breaker).getValue(UtilityBlock.OPEN),
                    "Redstone hold or rolling peak");
            level.setBlockAndUpdate(
                    meter, ElectricalBlocks.POWER_METER.get().defaultBlockState().setValue(SupplyBlock.FACING, EAST));
            level.removeBlock(breaker.above(), false);
        });
        h.runAfterDelay(56, () -> {
            h.assertTrue(((PowerMeterEntity) level.getBlockEntity(meter)).measured() == 128, "Legacy meter rating");
            h.assertTrue(bank.stored() + r.unit().engine.credit() + r.unit().tanks[0].amount() * 128 == 4000 * 128,
                    "Motor balance");
            h.succeed();
        });
    }

    private static Rig place(GameTestHelper h, int x, int z, FieldBlock.Kind k, Direction facing) {
        var r = new Rig(h.getLevel(), h.absolutePos(new BlockPos(x, 1, z)));
        r.place(k, facing);
        h.assertTrue(r.unit().usable(), "Unformed " + k + " " + facing);
        return r;
    }
    private static boolean press(Rig r, int id) { return r.unit().control(r.user(), r.unit().read(2) * 8 + id); }
    private static IFluidHandler port(Rig r, Role role) {
        var f = r.unit().plan.facing;
        return r.l().getCapability(Capabilities.FluidHandler.BLOCK, role.at(r.c(), f, 1), role.side(f));
    }
    @GameTest(template = "steam_works_rig", batch = "tower_yard")
    public static void fourOrientations(GameTestHelper h) {
        int i = 0;
        for (var f : new Direction[] {NORTH, EAST, SOUTH, WEST}) {
            var r = place(h, 4 + 10 * (i % 2), 3 + 7 * (i / 2), TOWER, f);
            i++;
            var u = r.unit();
            h.assertTrue(u.plan.count == 48
                            && u.plan.cells.stream().filter(c -> c.role().part() == FieldWorks.SECTION.get()).count()
                                    == 45,
                    "Bill");
            h.assertTrue(port(r, Role.TOWER_IN).fill(new FluidStack(CRUDE.fluid(), 1), EXECUTE) == 0
                            && port(r, Role.TOWER_IN).fill(new FluidStack(SETTLED.fluid(), 100), EXECUTE) == 64,
                    "Grade");
            for (var role : new Role[] {Role.TOWER_TRAY_3, Role.TOWER_TRAY_6}) {
                var p = role.at(r.c(), f, 1);
                r.l().setBlockAndUpdate(p, FieldWorks.SECTION.get().defaultBlockState().setValue(FieldBlock.FACING, f));
                u.tick(r.l());
                h.assertTrue(!u.usable() && u.plan.missing == role && port(r, Role.TOWER_A) == null, "False tray");
                r.l().setBlockAndUpdate(p, role.part().defaultBlockState().setValue(FieldBlock.FACING, f));
                u.tick(r.l());
            }
            for (var role : new Role[] {Role.TOWER_A, Role.TOWER_B, Role.TOWER_D}) {
                var side = role == Role.TOWER_A ? f.getClockWise()
                        : role == Role.TOWER_B  ? f.getCounterClockWise()
                                                : f.getOpposite();
                h.assertTrue(role.side(f) == side
                                && role.y
                                        == (role == Role.TOWER_A               ? 6
                                                        : role == Role.TOWER_B ? 3
                                                                               : 0),
                        "Rotated socket");
                u.tanks[role.tank()].restore(112);
                var drain = port(r, role);
                h.assertTrue(
                        drain.drain(112, EXECUTE).getAmount() == 64 && drain.drain(1, EXECUTE).isEmpty(), "Output cap");
            }
        }
        h.succeed();
    }
    @GameTest(template = "steam_works_rig", batch = "tower_yard", timeoutTicks = 240)
    public static void distillAndDescend(GameTestHelper h) {
        var r = place(h, 9, 4, TOWER, NORTH);
        var u = r.unit();
        u.tanks[0].restore(800);
        u.tanks[2].restore(3850);
        u.tanks[4].restore(25);
        h.assertTrue(press(r, 6) && r.supply(64) == 0 && u.tanks[0].amount() == 800, "B backpressure");
        u.tick(r.l());
        h.assertTrue(u.status() == FieldUnit.State.FULL_B && u.read(9) + u.read(22) - 4000 == 200, "B shortfall");
        u.tanks[2].restore(0);
        var a = place(h, 13, 5, TANK, EAST);
        var b = place(h, 5, 5, TANK, WEST);
        for (var sink : new Rig[] {a, b}) {
            boolean high = sink == a;
            var grade = high ? NAPHTHA : FIELD;
            for (int i = 0; i < grade.ordinal(); i++) h.assertTrue(press(sink, 3), "Tank grade");
            int x = high ? 3 : -3;
            for (int y = 0; y <= (high ? 6 : 3); y++)
                r.l().setBlockAndUpdate(r.c().offset(x, y, 1), FieldWorks.HEADERS.get(grade).get().defaultBlockState());
            r.l().setBlockAndUpdate(r.c().offset(x > 0 ? 2 : -2, high ? 6 : 3, 1),
                    FieldWorks.HEADERS.get(grade).get().defaultBlockState());
        }
        int[] paid = {r.supply(1)};
        u.tick(r.l());
        h.assertTrue(u.progress == 1 && u.tanks[4].amount() == 0 && u.tanks[0].amount() == 0, "First debit");
        r.reload();
        for (int i = 1; i <= 112; i++) h.runAfterDelay(i, () -> paid[0] += r.supply(Math.min(64, 6399 - paid[0])));
        h.runAfterDelay(118, () -> {
            h.assertTrue(r.unit().progress == 6399 && r.unit().tanks[3].amount() == 0, "Premature output");
            r.reload();
        });
        h.runAfterDelay(122, () -> paid[0] += r.supply(64));
        h.runAfterDelay(170, () -> {
            h.assertTrue(paid[0] == 6400 && a.unit().tanks[0].amount() == 250 && b.unit().tanks[0].amount() == 350
                            && r.unit().tanks[3].amount() == 200,
                    "Three cuts and downpipes");
            h.assertTrue(!press(r, 4), "Refund after completion");
            h.succeed();
        });
    }
    @GameTest(template = "steam_works_rig", batch = "tower_yard", timeoutTicks = 320)
    public static void depotOrThreeMolds(GameTestHelper h) {
        var road = place(h, 4, 3, DRUM, NORTH);
        var bulk = place(h, 9, 3, DRUM, NORTH);
        var depot = place(h, 4, 4, DEPOT, SOUTH);
        var die = place(h, 7, 4, PROCESSOR, NORTH);
        var liner = place(h, 14, 3, PROCESSOR, NORTH);
        h.assertTrue(press(road, 5) && press(bulk, 5) && press(bulk, 5) && press(die, 1) && press(liner, 5)
                        && press(liner, 5),
                "Selectors");
        var l = road.l();
        l.setBlockAndUpdate(bulk.c().south(), FieldWorks.HEADERS.get(FEED).get().defaultBlockState());
        l.setBlockAndUpdate(bulk.c().south().west(), FieldWorks.HEADERS.get(FEED).get().defaultBlockState());
        for (var r : new Rig[] {road, bulk}) {
            r.unit().tanks[0].restore(250);
            r.unit().tanks[1].restore(50);
        }
        h.assertTrue(depot.unit().port(NORTH).fill(new FluidStack(FIELD.fluid(), 1), EXECUTE) == 0
                        && depot.unit().port(SOUTH) == null,
                "Depot grade/face");
        var can = new ItemStack(FieldWorks.CAN.get());
        ServiceCan.write(can, Petroleum.MOTOR, 785);
        depot.unit().slots.setStackInSlot(0, can);
        h.assertTrue(press(depot, 2) && !press(depot, 2), "Two service claims");
        liner.unit().tanks[0].restore(250);
        var stock = l.getCapability(Capabilities.ItemHandler.BLOCK, liner.c(), UP);
        h.assertTrue(stock.insertItem(0, new ItemStack(FieldWorks.POLYMER.get(), 2), false).isEmpty(), "Liner intake");
        for (int i = 1; i <= 260; i++)
            h.runAfterDelay(i, () -> {
                for (var r : new Rig[] {road, bulk, die, liner}) r.supply(64);
            });
        h.runAfterDelay(18, () -> {
            road.reload();
            bulk.reload();
            liner.reload();
            depot.reload();
        });
        h.runAfterDelay(240, () -> {
            h.assertTrue(
                    ItemStack.matches(die.unit().slots.getStackInSlot(1), new ItemStack(FieldWorks.POLYMER.get(), 6)),
                    "Three molds");
            h.assertTrue(
                    ItemStack.matches(liner.unit().slots.getStackInSlot(1), new ItemStack(FieldWorks.LINER.get(), 2)),
                    "Liners");
            h.assertTrue(ServiceCan.read(depot.unit().slots.getStackInSlot(0)).amount() == 1000
                            && depot.unit().depot.delivered == 215 && depot.unit().tanks[0].amount() == 85,
                    "Partial can");
            h.succeed();
        });
    }
    @GameTest(template = "steam_works_rig", batch = "tower_yard")
    public static void cancelIsolatedOrders(GameTestHelper h) {
        var r = place(h, 4, 3, TOWER, NORTH);
        var u = r.unit();
        u.tanks[0].restore(800);
        u.slots.setStackInSlot(1, new ItemStack(Items.CHARCOAL));
        r.supply(1);
        u.tick(r.l());
        u.tanks[0].restore(2000);
        h.assertTrue(press(r, 0) && press(r, 4) && !press(r, 4) && u.recovery.amount() == 800
                        && u.tanks[0].amount() == 2000 && u.slots.getStackInSlot(1).isEmpty(),
                "Isolated tower");
        var p = place(h, 10, 4, PROCESSOR, NORTH);
        press(p, 5);
        press(p, 5);
        p.unit().tanks[0].restore(250);
        p.unit().slots.setStackInSlot(2, GasProcess.linerStock());
        p.supply(1);
        p.unit().tick(p.l());
        p.unit().slots.setStackInSlot(2, new ItemStack(FieldWorks.POLYMER.get(), 64));
        h.assertTrue(press(p, 0) && press(p, 4), "Cancel liner");
        p.reload();
        h.assertTrue(p.unit().recovery.amount() == 250 && p.unit().slots.getStackInSlot(2).getCount() == 64
                        && p.unit().slots.getStackInSlot(3).getCount() == 2,
                "Queued stock");
        var g = place(h, 15, 4, FieldBlock.Kind.MOTOR, NORTH);
        g.unit().tanks[0].restore(1003);
        press(g, 5);
        var e = g.unit().engine;
        h.assertTrue(e.extractEnergy(500, false) == 192 && e.credit() == 64, "Motor rate");
        h.runAfterDelay(2, () -> {
            h.assertTrue(e.extractEnergy(500, false) == 192 && e.credit() == 0 && g.unit().tanks[0].amount() == 1000,
                    "Motor reserve");
            h.succeed();
        });
    }
}
