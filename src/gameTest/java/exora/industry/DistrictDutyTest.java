package exora.industry;

import exora.core.Exora;
import exora.energy.*;
import exora.equipment.ElectricalEquipment;
import exora.industry.FirstOilTest.Rig;
import exora.industry.WorksSection.Role;
import exora.worlds.Reserves;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.*;
import static exora.industry.FieldBlock.Kind.*;
import static net.minecraft.core.Direction.*;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.*;

/** Commissioning instrument. The fixture schedules demand and transfers between real sided ports.
 * The five shop stations and Crusher are calibrated loads. Each charging order leaves on a real pack. */
@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DistrictDutyTest {
    private final GameTestHelper h;
    private final FieldUnit pump, lift, tower, converter, drum, separator, dresser, hall, diesel;
    private final List<Line> lines;
    private final int grade, period, strokes, price, bill, order;
    private final Branch utilities, production;
    private IEnergyStorage pack;
    private int elapsed, plant, charging, peak, lastUtility, lastProduction;

    private record Line(IFluidHandler out, IFluidHandler in, int ceiling) {
        void move() {
            int room = ceiling - in.getFluidInTank(0).getAmount();
            if (room <= 0 || out.getFluidInTank(0).isEmpty()) return;
            int amount = in.fill(out.drain(room, SIMULATE), SIMULATE);
            if (amount > 0 && in.fill(out.drain(amount, EXECUTE), EXECUTE) != amount)
                throw new GameTestAssertException("Port changed after simulation");
        }
    }

    private static final class Branch {
        final IEnergyStorage port;
        final PowerMeterEntity meter;
        int total, previous;

        Branch(FieldUnit u, Role terminal) {
            var pos = terminal.at(u.getBlockPos(), NORTH, 1).north();
            u.server().setBlockAndUpdate(pos, ElectricalBlocks.INDUSTRIAL_METER.get().defaultBlockState()
                    .setValue(SupplyBlock.FACING, EAST));
            meter = (PowerMeterEntity) u.server().getBlockEntity(pos);
            port = u.server().getCapability(Capabilities.EnergyStorage.BLOCK, pos, NORTH);
        }
        int draw(int n) {
            if (meter.measured() != previous) throw new GameTestAssertException("Unmetered transfer");
            int offered = port.extractEnergy(n, true);
            previous = port.extractEnergy(n, false);
            if (previous != offered) throw new GameTestAssertException("Offer changed");
            total += meter.measured();
            return previous;
        }
    }

    private FieldUnit place(int x, int z, FieldBlock.Kind kind, int... opening) {
        var r = new Rig(h.getLevel(), h.absolutePos(new BlockPos(x, 1, z)));
        r.place(kind, NORTH);
        var u = r.unit();
        if (kind.process()) u.mode = 1;
        if (kind == TOWER) u.heatMode = 1;
        if (kind == DRUM) {
            u.slots.setStackInSlot(1, new ItemStack(FieldWorks.HEAD.get()));
            for (int n = 0; n < 3; n++) h.assertTrue(u.process.changeDie(), "Select station blend");
        }
        if (kind == CONVERTER) h.assertTrue(u.process.changeDie(), "Select gas");
        for (int n = 0; n < opening.length; n++) u.tanks[n].restore(opening[n]);
        h.assertTrue(u.usable(), "Formation " + kind);
        return u;
    }
    private static IFluidHandler port(FieldUnit unit, Role role) {
        return unit.sectionPort(role, role.side(NORTH));
    }

    private DistrictDutyTest(GameTestHelper h, int grade, boolean paired) {
        this.h = h;
        this.grade = grade;
        // The slow well needs a final settlement tick after the 500th receipt.
        period = grade == 1 ? 501 : 500;
        strokes = Math.ceilDiv(1000, 2 * grade);
        price = 12 + 4 * grade;
        bill = 18760 + strokes * price;
        order = 57600 - bill - 16000;
        h.assertTrue(h.getLevel().getServer() instanceof GameTestServer, "Dedicated test world only");
        var data = new Reserves();
        h.getLevel().getDataStorage().set("exora_reserves", data);
        var head = h.absolutePos(new BlockPos(2, 1, 2));
        // Keep both heads in the ticking footprint. Pocket 0's center points away from the
        // other head so even when they share a 256-block cell their eligibility is distinct.
        boolean reverse = paired && (head.getX() & 255) < 24;
        var key = new Reserves.Key(false, head.getX() >> 8, head.getZ() >> 8, reverse ? 1 : 0);
        data.remember(new Reserves.Site(key, head.getX() - (paired && !reverse ? 24 : 0), head.getZ(), grade, 1, 0, false));
        h.getLevel().setBlockAndUpdate(head.below(), Blocks.STONE.defaultBlockState());
        pump = place(4, 2, PUMP);
        pump.mode = grade == 3 ? 0 : 2; // Stop at precisely 1,000 mB on the short final stroke.
        lift = place(9, 2, STATION, 1000);
        separator = place(13, 2, SEPARATOR, 1000);
        dresser = place(17, 2, DRESSER, 200);
        tower = place(4, 5, TOWER, 800, 0, 0, 0, 25);
        converter = place(11, 5, CONVERTER, 200, 50);
        drum = place(16, 5, DRUM, 250, 350);
        hall = place(5, 10, TURBINE, 375);
        diesel = place(15, 10, DIESEL, 600);
        utilities = new Branch(hall, Role.TURBINE_E);
        production = new Branch(diesel, Role.DIESEL_E);
        lines = List.of(
                new Line(port(pump, Role.OUT), lift.port(SOUTH), 1000),
                new Line(lift.port(NORTH), port(separator, Role.SEPARATOR_IN), 1000),
                new Line(port(separator, Role.SEPARATOR_A), port(tower, Role.TOWER_IN), 800),
                new Line(port(separator, Role.SEPARATOR_B), port(dresser, Role.DRESSER_IN), 200),
                new Line(port(tower, Role.TOWER_A), drum.port(EAST), 250),
                new Line(port(tower, Role.TOWER_B), drum.port(WEST), 350),
                new Line(port(tower, Role.TOWER_D), port(converter, Role.CONVERTER_IN), 200),
                new Line(port(dresser, Role.DRESSER_B), port(converter, Role.CONVERTER_SECOND), 50),
                new Line(port(dresser, Role.DRESSER_A), port(tower, Role.TOWER_HEAT), 25),
                new Line(port(dresser, Role.DRESSER_A), port(hall, Role.TURBINE_IN), 4000),
                new Line(port(converter, Role.CONVERTER_A), port(hall, Role.TURBINE_IN), 4000),
                new Line(drum.port(SOUTH), port(diesel, Role.DIESEL_IN), 4000));
    }

    private void advance() {
        int tick = elapsed % period;
        boolean full = elapsed < 100 * period;
        if (tick == 0 && grade == 3 && elapsed != 0)
            h.assertTrue(DistrictTest.press(new Rig(h.getLevel(), pump.getBlockPos()), 3), "Reset measured can");
        if (tick == 500) {
            utilities.draw(0);
            production.draw(0);
            elapsed++;
            reconcile(full);
            return;
        }
        if (tick % 2 == 0) for (var line : lines) line.move();
        if (tick == 0 && full)
            pack = new ItemStack(ElectricalEquipment.PACK_II.get()).getCapability(Capabilities.EnergyStorage.ITEM);
        int shop = full ? 144 : 120;
        int charge = full ? Math.clamp(order - 80 * (499 - tick), 0, 80) : 0;
        var process = tick < 100 ? tower : tick < 200 ? converter : tick < 280 ? drum
                : tick < 360 ? separator : tick < 420 ? dresser : null;
        int pumpFE = tick < strokes ? pump.energy(DOWN).receiveEnergy(price, true) : 0;
        int liftFE = tick < 63 ? lift.energy(DOWN).receiveEnergy(tick == 62 ? 8 : 16, true) : 0;
        int work = process == null ? 0 : process.energy(DOWN).receiveEnergy(64, true);
        int cost = pumpFE + liftFE + work;
        int request = 32 + charge + cost;
        int actual = utilities.draw(shop);
        h.assertTrue(production.draw(request) == request, "Diesel short at " + elapsed);
        h.assertTrue(!full || actual == shop, "Utility short at " + elapsed);
        int paid = pumpFE == 0 ? 0 : pump.energy(DOWN).receiveEnergy(pumpFE, false);
        if (liftFE != 0) paid += lift.energy(DOWN).receiveEnergy(liftFE, false);
        if (work != 0) paid += process.energy(DOWN).receiveEnergy(work, false);
        h.assertTrue(paid == cost, "Refused paid work");
        plant += paid;
        peak = Math.max(request, peak);
        if (charge > 0) h.assertTrue(pack.receiveEnergy(charge, false) == charge, "Charge receipt");
        if (tick == 499 && full) {
            h.assertTrue(pack.getEnergyStored() == order, "Pack turnover");
            charging += pack.getEnergyStored();
        }
        elapsed++;
        if (elapsed % period == 0) reconcile(full);
    }

    private long settled(FieldUnit u) { return u.serial - (u.process.running() ? 1 : 0); }

    private void checkCut(FieldUnit from, int output, FieldUnit to, int input, int batch) {
        h.assertTrue((1 + settled(from) - to.serial) * batch
                        == from.tanks[output].amount() + to.tanks[input].amount(),
                "Cut ledger " + from.kind + " to " + to.kind);
    }

    private void reconcile(boolean full) {
        int periods = elapsed / period;
        int crude = pump.lifted + (grade == 3 ? 1000 * (periods - 1) : 0);
        if (full) h.assertTrue(crude == 1000 * periods, "Incomplete barrel " + crude);
        int gas = hall.tanks[0].amount() + dresser.tanks[1].amount() + converter.tanks[2].amount();
        int liquid = diesel.tanks[0].amount() + drum.tanks[2].amount();
        int heat = tower.tanks[4].amount();
        int e = utilities.total + utilities.previous;
        int d = production.total + production.previous;
        // Backpressure can release halfway through a demand window. Count that job's inputs
        // at reservation, its products only at settlement and its partial FE in the work ledger.
        long pending = 0;
        for (var u : List.of(pump, lift, separator, dresser, tower, converter, drum)) {
            h.assertTrue(u.power.getEnergyStored() == 0, "Unexpected input FE " + u.kind);
            if (u.process != null && u.process.running()) {
                h.assertTrue(!full && u.progress > 0 && u.progress < u.process.terms().energy(), "Paid work");
                pending += u.progress;
            } else h.assertTrue(u.progress == 0, "Stranded work " + u.kind);
            if (full && u.process != null) h.assertTrue(u.serial == periods, "Batch count " + u.kind);
        }
        long produced = 400 + 150 * settled(dresser) + 250 * settled(converter) - 25 * tower.serial;
        h.assertTrue((produced - heat - gas) * 192 == e + hall.engine.credit(), "Gas ledger");
        h.assertTrue((600 + settled(drum) * 600 - liquid) * 96 == d + diesel.engine.credit(), "Station ledger");
        h.assertTrue(d == plant + charging + 16000 * periods, "Production feeder");
        h.assertTrue(plant == price * (grade == 3 ? strokes * periods : crude / (2 * grade)) + lift.lifted + 2560 * settled(separator) + 1440 * settled(dresser)
                + 6400 * settled(tower) + 4800 * settled(converter) + 2560 * settled(drum) + pending, "Cost ledger");
        checkCut(separator, 1, tower, 0, 800);
        checkCut(separator, 2, dresser, 0, 200);
        checkCut(dresser, 2, converter, 1, 50);
        checkCut(tower, 1, drum, 0, 250);
        checkCut(tower, 2, drum, 1, 350);
        checkCut(tower, 3, converter, 0, 200);
        h.assertTrue(crude + 2000 == 1000 * separator.serial + pump.tanks[0].amount() + lift.tanks[0].amount()
                + lift.tanks[1].amount() + separator.tanks[0].amount(), "Crude ledger");
        if (full) {
            h.assertTrue(peak == (grade == 1 ? 160 : 144) && e == 72000 * periods && d == 57600 * periods
                    && plant == bill * periods && gas == 375 && liquid == 600 && heat == 25
                    && hall.engine.credit() == 0 && diesel.engine.credit() == 0, "Primed balances at " + elapsed
                            + " peak " + peak + " E " + e + " D " + d + " plant " + plant + " gas " + gas
                            + " liquid " + liquid + " heat " + heat + " pump " + pump.lifted + " lift " + lift.lifted);
            lastUtility = e;
            lastProduction = d;
        }
        if (periods == 100 || periods == 200)
            com.mojang.logging.LogUtils.getLogger().info("B6 grade {} period {} E {} Diesel {} plant {} packs {}"
                            + " gas {} liquid {} credit {}/{} paid {}",
                    grade, periods, e, d, plant, charging, gas, liquid, hall.engine.credit(), diesel.engine.credit(), pending);
        if (periods == 200) {
            h.assertTrue(liquid > 7400 && drum.serial < 200 && diesel.tanks[0].amount() > 3800,
                    "No backpressure after removing two loads");
            h.assertTrue(e - lastUtility <= 6000000 && d - lastProduction < 5760000, "Phantom loads");
        }
    }

    private BlockPos pos(int x, int y, int z) { return h.absolutePos(new BlockPos(x, y, z)); }
    private void trunk(int x, int z) {
        h.getLevel().setBlockAndUpdate(pos(x, 0, z), ElectricalBlocks.INDUSTRIAL_TRUNK.get().defaultBlockState());
    }
    private void crude(int x, int z) {
        h.getLevel().setBlockAndUpdate(pos(x, 1, z),
                FieldWorks.HEADERS.get(exora.materials.Petroleum.CRUDE).get().defaultBlockState());
    }

    /** Two independent wells feed the same header. Real grid dispatch decides every payment.
     * Only the intermediate product links are fixture transfers, free-running whenever there is room. */
    @GameTest(template = "steam_works_rig", batch = "district_overlap", timeoutTicks = 2250)
    public static void unscheduledTwoFieldYard(GameTestHelper h) {
        var yard = new DistrictDutyTest(h, 2, true);
        yard.overlap();
    }

    private void overlap() {
        var level = h.getLevel();
        var head = pos(15, 1, 7);
        level.setBlockAndUpdate(head.below(), Blocks.STONE.defaultBlockState());
        var key = new Reserves.Key(false, head.getX() >> 8, head.getZ() >> 8, 1 - pump.read(27));
        int center = head.getX() + (key.pocket() == 0 ? 24 : 0);
        Reserves.of(level).remember(new Reserves.Site(key, center, head.getZ(), 2, 1, 0, false));
        var second = place(17, 7, PUMP);
        second.mode = 2;
        h.assertTrue(second.read(27) != pump.read(27) && second.read(15) == 2 && pump.read(15) == 2, "Well identities");
        for (int x = 7; x <= 20; x++) crude(x, 4);
        for (int z = 2; z <= 3; z++) crude(7, z);
        for (int z = 5; z <= 7; z++) crude(20, z);
        crude(9, 3);
        var r = new Rig(level, hall.getBlockPos());
        var bank = DistrictTest.bank(r, pos(13, 1, 8), SOUTH, true, 96000);
        var service = DistrictTest.bank(r, pos(2, 1, 9), SOUTH, true, 0);
        var cable = ElectricalBlocks.INDUSTRIAL_TRUNK.get().defaultBlockState();
        for (int x = 4; x <= 17; x++) trunk(x, 3);
        for (int x : new int[] {4, 9, 13, 17}) trunk(x, 2);
        for (int x : new int[] {4, 11, 16, 17, 8, 13}) {
            for (int z = 4; z <= (x == 8 ? 8 : x == 17 || x == 13 ? 7 : 5); z++) trunk(x, z);
        }
        level.setBlockAndUpdate(pos(8, 1, 8), cable);
        level.setBlockAndUpdate(pos(13, 1, 7), cable);
        var station = new Rig(level, diesel.getBlockPos());
        int[] cut = new int[5];
        int[] resumed = new int[2];
        boolean[] overlap = {false};
        h.startSequence().thenExecuteFor(2100, () -> {
            for (int i = 1; i < lines.size(); i++) lines.get(i).move();
            if (tower.progress > 0 && converter.progress > 0 && drum.progress > 0) overlap[0] = true;
            if (++elapsed == 260) {
                level.removeBlock(pos(17, 0, 7), false);
                h.assertTrue(DistrictTest.press(r, 5) && DistrictTest.press(station, 0), "Isolate both production sources");
            } else if (elapsed == 265) {
                cut[0] = second.lifted;
                cut[1] = pump.lifted;
                cut[2] = bank.stored();
                cut[3] = (int) tower.serial;
                cut[4] = service.stored();
            } else if (elapsed == 580) {
                h.assertTrue(second.lifted == cut[0] && pump.lifted > cut[1] && service.stored() > cut[4]
                        && utilities.meter.measured() == 0 && production.meter.measured() == 0,
                        "Field isolation");
                h.assertTrue(bank.stored() < cut[2] && tower.serial > cut[3], "Reserve did not run production, bank " + cut[2] + " to " + bank.stored()
                                + ", tower " + cut[3] + " to " + tower.serial + " / " + tower.status());
                trunk(17, 7);
                h.assertTrue(DistrictTest.press(r, 5) && DistrictTest.press(station, 0), "Restore E and Diesel");
            } else if (elapsed > 580) {
                resumed[0] += utilities.meter.measured();
                resumed[1] += production.meter.measured();
            }
        }).thenExecute(() -> {
            h.assertTrue(resumed[0] > 0 && resumed[1] > 0 && bank.stored() > cut[2],
                    "Production sources did not recharge the reserve");
            long work = (pump.lifted + second.lifted) * 5L + lift.lifted;
            for (var u : List.of(pump, second, lift, separator, dresser, tower, converter, drum)) {
                work += u.power.getEnergyStored() + u.progress;
                if (u.process != null) work += settled(u) * u.process.terms().energy();
            }
            long gas = 400 + 150 * settled(dresser) + 250 * settled(converter) - tower.serial * 25
                    - hall.tanks[0].amount() - dresser.tanks[1].amount() - converter.tanks[2].amount() - tower.tanks[4].amount();
            long liquid = 600 + 600 * settled(drum) - diesel.tanks[0].amount() - drum.tanks[2].amount();
            long gross = gas * 192 + liquid * 96 - hall.engine.credit() - diesel.engine.credit();
            long net = service.stored() + bank.stored() - 96000;
            h.assertTrue(gross == work + net && net > 0, "Surplus ledger " + gross + " / " + work + " / " + net);
            h.assertTrue(overlap[0] && second.lifted > cut[0] && pump.lifted > 3000 && second.lifted > 3000
                    && settled(tower) >= 6 && settled(drum) >= 6 && settled(converter) >= 6, "Concurrent production " + overlap[0] + " " + pump.lifted + " " + second.lifted
                            + " orders " + settled(tower) + "/" + settled(drum) + "/" + settled(converter));
            h.assertTrue(pump.lifted + second.lifted + 2000 == 1000 * separator.serial + pump.tanks[0].amount()
                    + second.tanks[0].amount() + lift.tanks[0].amount() + lift.tanks[1].amount()
                    + separator.tanks[0].amount(), "Shared header");
            com.mojang.logging.LogUtils.getLogger().info("B6 overlap wells {} + {}, tower {}, gross {} work {} net {}",
                    pump.lifted, second.lifted, settled(tower), gross, work, net);
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "district_low", timeoutTicks = 50120)
    public static void lowFlowDuty(GameTestHelper h) {
        var test = new DistrictDutyTest(h, 1, false);
        h.startSequence().thenExecuteAfter(2, () -> {}).thenExecuteFor(50100, test::advance)
                .thenExecute(() -> h.assertTrue(test.charging == 1484000, "Low flow pack balance")).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "district_rich", timeoutTicks = 50020)
    public static void richFlowDuty(GameTestHelper h) {
        var test = new DistrictDutyTest(h, 3, false);
        h.startSequence().thenExecuteAfter(2, () -> {}).thenExecuteFor(50000, test::advance)
                .thenExecute(() -> h.assertTrue(test.charging == 1883200, "Rich flow pack balance")).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "district_duty", timeoutTicks = 100020)
    public static void meteredDutyAndReducedDemand(GameTestHelper h) {
        var test = new DistrictDutyTest(h, 2, false);
        h.startSequence().thenExecuteAfter(2, () -> {}).thenExecuteFor(100000, test::advance)
                .thenExecute(() -> h.assertTrue(test.elapsed == 100000 && test.charging == 1784000
                        && test.production.meter.measured() == test.production.previous
                        && test.utilities.meter.measured() == test.utilities.previous, "Final meter interval"))
                .thenSucceed();
    }
}
