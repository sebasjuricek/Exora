package exora.industry;

import exora.core.Exora;
import exora.energy.*;
import exora.industry.GasRecipe.Order;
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
import static exora.materials.FoundryMaterials.*;
import static net.minecraft.core.Direction.*;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.*;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ConversionWorksTest {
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
    private static int[] power(GameTestHelper h, Rig r, int start, int ticks, int rate) {
        int[] paid = {0};
        for (int t = start; t < start + ticks; t++) h.runAfterDelay(t, () -> paid[0] += r.supply(rate));
        return paid;
    }

    @GameTest(template = "steam_works_rig", batch = "conversion_works", timeoutTicks = 335)
    public static void moldAndAssembleStationFittings(GameTestHelper h) {
        var mold = place(h, 3, 4, PROCESSOR, NORTH);
        h.assertTrue(press(mold, 5) && press(mold, 5) && press(mold, 1), "Repeat liner");
        mold.unit().tanks[0].restore(500);
        mold.unit().slots.setStackInSlot(2, new ItemStack(FieldWorks.POLYMER.get(), 4));
        var molding = power(h, mold, 1, 165, 16);
        var l = mold.l();
        var choices = FoundryRecipe.choices(l.getRecipeManager(), FoundryKind.BENCH);
        BlockPos[] sites = {mold.c().east(4), mold.c().east(8)};
        var output = new Item[] {FieldWorks.HEAD.get(), FieldWorks.COMPRESSION.get()};
        int[] fees = {0, 0};
        h.runAfterDelay(170, () -> {
            h.assertTrue(molding[0] == 2560 && mold.unit().slots.getStackInSlot(1).getCount() == 4, "Two liner pairs");
            for (int j = 0; j < 2; j++) {
                var pos = sites[j];
                l.setBlockAndUpdate(pos, FoundryMachines.ASSEMBLY_BENCH.get().defaultBlockState());
                var bench = (FoundryEntity) l.getBlockEntity(pos);
                var view = bench.assemblyView();
                var wanted = output[j];
                var id = choices.stream().filter(c -> c.value().result().is(wanted)).findFirst().orElseThrow().id();
                h.assertTrue(bench.selectAssembly(view.instance(), view.revision(), id), "Select assembly");
                var feed = l.getCapability(Capabilities.ItemHandler.BLOCK, pos, UP);
                var sleeves = mold.unit().slots.extractItem(1, j + 1, false);
                ItemStack[] inputs = j == 0
                        ? new ItemStack[] {sleeves, new ItemStack(FieldWorks.BEARING.get()),
                                  new ItemStack(LINEAR_ACTUATOR.get())}
                        : new ItemStack[] {sleeves, new ItemStack(DRIVETRAIN_ASSEMBLY.get()),
                                  new ItemStack(FieldWorks.SEAL.get(), 2), new ItemStack(STEEL_FRAME.get())};
                for (int slot = 0; slot < inputs.length; slot++)
                    h.assertTrue(feed.insertItem(slot, inputs[slot], false).isEmpty(), "Fitting stock");
            }
        });
        for (int t = 171; t <= 273; t++)
            h.runAfterDelay(t, () -> {
                for (int j = 0; j < 2; j++)
                    fees[j] += l.getCapability(Capabilities.EnergyStorage.BLOCK, sites[j], UP).receiveEnergy(48, false);
            });
        h.runAfterDelay(276, () -> {
            for (int j = 0; j < 2; j++) {
                var chute = l.getCapability(Capabilities.ItemHandler.BLOCK, sites[j], DOWN);
                h.assertTrue(
                        ItemStack.matches(chute.extractItem(0, 64, false), new ItemStack(output[j])), "Fitting output");
            }
            h.assertTrue(fees[0] == 2880 && fees[1] == 4800 && mold.unit().slots.getStackInSlot(1).getCount() == 1,
                    "Assembly bill");
            h.succeed();
        });
    }
    private static void charge(Rig r) {
        r.unit().tanks[0].restore(200);
        r.unit().tanks[1].restore(50);
    }

    @GameTest(template = "steam_works_rig", batch = "conversion_works")
    public static void indexedPortsAndRefunds(GameTestHelper h) {
        int i = 0;
        for (var facing : new Direction[] {NORTH, EAST, SOUTH, WEST}) {
            int x = 4 + 10 * (i % 2), z = 3 + 6 * (i / 2);
            var r = place(h, x, z, CONVERTER, facing);
            i++;
            h.assertTrue(r.unit().plan.count == 19
                            && port(r, Role.CONVERTER_IN).fill(new FluidStack(CONDENSATE.fluid(), 50), EXECUTE) == 0
                            && port(r, Role.CONVERTER_SECOND).fill(new FluidStack(BOTTOMS.fluid(), 200), EXECUTE) == 0,
                    "Crossed converter inlets");
            var stale = port(r, Role.CONVERTER_A);
            charge(r);
            r.unit().tanks[2].restore(3751);
            h.assertTrue(
                    r.supply(48) == 0 && !press(r, 5) && r.unit().tanks[0].amount() == 200, "A must have 250 mB free");
            r.unit().tanks[2].restore(0);
            h.assertTrue(
                    press(r, 5) && r.unit().process.selection == Order.GAS_ORDER, "Index with unchanged input stock");
            r.unit().tanks[2].restore(1);
            h.assertTrue(stale.drain(1, EXECUTE).isEmpty()
                            && port(r, Role.CONVERTER_A).drain(1, EXECUTE).getFluid() == GAS.fluid(),
                    "Stale A handle");
            h.assertTrue(r.supply(1) == 1, "First payment");
            r.unit().tick(r.l());
            h.assertTrue(!press(r, 5) && r.unit().progress == 1, "Moving gate");
            r.reload();
            r.unit().tick(r.l());
            h.assertTrue(press(r, 0) && press(r, 4) && !press(r, 4) && !press(r, 5), "Cancel once and lock recovery");
            r.reload();
            h.assertTrue(r.unit().recovery.amount() == 200 && r.unit().process.extra() == 50 && r.unit().progress == 0,
                    "Isolated returns");
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "conversion_works", timeoutTicks = 190)
    public static void carbonOnlyAtCommit(GameTestHelper h) {
        var r = place(h, 5, 3, CONVERTER, NORTH);
        h.assertTrue(press(r, 5) && press(r, 5) && r.unit().process.selection == Order.CARBON, "Select carbon");
        charge(r);
        var a = Role.CONVERTER_A.at(r.c(), NORTH, 1);
        var tray = r.l().getCapability(Capabilities.ItemHandler.BLOCK, a, DOWN);
        h.assertTrue(tray != null && r.l().getCapability(Capabilities.ItemHandler.BLOCK, a, SOUTH) == null
                        && r.l().getCapability(Capabilities.ItemHandler.BLOCK, r.c(), DOWN) == null,
                "One chute");
        r.unit().slots.setStackInSlot(1, Order.CARBON.product().copyWithCount(64));
        h.assertTrue(r.supply(48) == 0 && r.unit().tanks[1].amount() == 50
                        && tray.extractItem(0, 64, false).getCount() == 64,
                "Item backpressure");
        var paid = power(h, r, 1, 99, 48);
        h.runAfterDelay(104, () -> {
            h.assertTrue(paid[0] == 4752 && r.unit().progress == 4752 && tray.extractItem(0, 1, false).isEmpty()
                            && r.unit().tanks[2].amount() == 0,
                    "Early insert or gas");
            r.reload();
            r.unit().tick(r.l());
            h.assertTrue(r.supply(48) == 48, "Last payment");
        });
        h.runAfterDelay(110, () -> {
            r.reload();
            r.unit().tick(r.l());
            var chute = r.l().getCapability(Capabilities.ItemHandler.BLOCK, a, DOWN);
            h.assertTrue(tray.extractItem(0, 1, false).isEmpty() && chute.extractItem(0, 64, true).getCount() == 1
                            && chute.extractItem(0, 1, false).is(FieldWorks.CARBON.get())
                            && chute.extractItem(0, 1, false).isEmpty() && r.unit().tanks[2].amount() == 200
                            && !press(r, 4),
                    "Single settlement");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "conversion_works", timeoutTicks = 335)
    public static void returnAndTwoRoadOrders(GameTestHelper h) {
        var r = place(h, 3, 3, CONVERTER, NORTH);
        var drum = place(h, 2, 5, DRUM, WEST);
        charge(r);
        drum.unit().tanks[1].restore(350);
        h.assertTrue(press(drum, 5) && press(drum, 1), "Road continuously");
        drum.unit().tanks[0].restore(250);
        var c = power(h, r, 1, 105, 48);
        var d = power(h, drum, 1, 90, 32);
        // Four transfer windows for 250 mB on the 64 mB port, from any batch offset.
        int arrival = 102 + Math.ceilDiv(250, 64) * FluidRoutes.BATCH_TICKS;
        h.runAfterDelay(arrival, () -> {
            h.assertTrue(r.unit().medium(2) == NAPHTHA && r.unit().tanks[2].amount() == 0
                            && drum.unit().tanks[0].amount() == 250 && drum.unit().tanks[2].amount() == 300,
                    "Return through rear A and first road");
        });
        var b = power(h, drum, arrival + 1, 85, 32);
        h.runAfterDelay(arrival + 86, () -> {
            h.assertTrue(c[0] == 4800 && d[0] + b[0] == 5120 && drum.unit().tanks[0].amount() == 0
                            && drum.unit().tanks[1].amount() == 250 && drum.unit().tanks[2].amount() == 600
                            && drum.unit().medium(2) == Petroleum.MOTOR,
                    "Two road balance");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "conversion_works", timeoutTicks = 565)
    public static void stationLotAtRatedLoad(GameTestHelper h) {
        var converter = place(h, 4, 3, CONVERTER, NORTH);
        var drum = place(h, 9, 3, DRUM, NORTH);
        charge(converter);
        h.assertTrue(press(converter, 5), "Gas");
        for (int j = 0; j < 3; j++) press(drum, 5);
        h.assertTrue(drum.unit().process.selection == Order.BLEND, "Station needs a fitting");
        h.assertTrue(drum.unit().slots.insertItem(1, new ItemStack(FieldWorks.HEAD.get()), false).isEmpty(), "Fit");
        for (int j = 0; j < 3; j++) press(drum, 5);
        h.assertTrue(drum.unit().process.selection == Order.STATION_BLEND, "Index Station");
        drum.unit().tanks[0].restore(250);
        drum.unit().tanks[1].restore(350);
        var c = power(h, converter, 1, 108, 48);
        var b = power(h, drum, 1, 90, 32);
        h.runAfterDelay(42, () -> {
            h.assertTrue(!press(drum, 5) && !drum.unit().slotUnlocked(1), "Head and selection locked");
            drum.reload();
            converter.reload();
        });
        var engine = place(h, 5, 9, GAS_ENGINE, NORTH);
        var diesel = place(h, 14, 8, DIESEL, NORTH);
        var fuel = port(diesel, Role.DIESEL_IN);
        h.assertTrue(diesel.unit().plan.count == 25
                        && fuel.fill(new FluidStack(Petroleum.MOTOR.fluid(), 1), EXECUTE) == 0
                        && fuel.fill(new FluidStack(FIELD.fluid(), 1), EXECUTE) == 0,
                "Diesel grade");
        h.runAfterDelay(115, () -> {
            h.assertTrue(c[0] == 4800 && b[0] == 2560 && drum.unit().slotUnlocked(1) && drum.unit().process.fitted()
                            && drum.unit().tanks[2].amount() == 600 && drum.unit().medium(2) == Petroleum.STATION_OIL
                            && converter.unit().tanks[2].amount() == 250 && converter.unit().medium(2) == GAS,
                    "Station lot");
            diesel.unit().tanks[0].restore(drum.unit().tanks[2].amount());
            drum.unit().tanks[2].restore(0);
            engine.unit().tanks[0].restore(150 - 25 + converter.unit().tanks[2].amount());
            converter.unit().tanks[2].restore(0);
        });
        int[] gross = {0};
        for (int j = 0; j < 375; j++) {
            int step = j;
            h.runAfterDelay(116 + j, () -> {
                int a = engine.unit().engine.extractEnergy(256, false);
                int d = diesel.unit().engine.extractEnergy(256, false);
                h.assertTrue(a == 160 && d == (step < 300 ? 192 : 0), "Parallel rated tick " + step);
                gross[0] += a + d;
            });
        }
        h.runAfterDelay(495, () -> {
            h.assertTrue(gross[0] == 117600 && gross[0] - 6000 - 2560 - 1440 - 6400 - c[0] - b[0] == 93840
                            && engine.unit().engine.getEnergyStored() + diesel.unit().engine.getEnergyStored() == 0,
                    "Station net and credit");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "conversion_works")
    public static void sealedHeadAndDieselCredit(GameTestHelper h) {
        var r = place(h, 3, 4, DRUM, NORTH);
        var operator = r.user();
        var u = r.unit();
        var menu = u.createMenu(1, operator.getInventory(), operator);
        h.assertTrue(menu.getSlot(1).mayPlace(new ItemStack(FieldWorks.HEAD.get())), "Fitting slot");
        menu.getSlot(1).set(new ItemStack(FieldWorks.HEAD.get()));
        for (int j = 0; j < 3; j++) h.assertTrue(press(r, 5), "Choose Station");
        u.tanks[0].restore(250);
        u.tanks[1].restore(350);
        h.assertTrue(r.supply(7) == 7, "Paid start");
        u.tick(r.l());
        h.assertTrue(!menu.getSlot(1).mayPickup(operator) && menu.quickMoveStack(operator, 1).isEmpty(), "Locked head");
        var sealed = u.recoveryDrop();
        r.l().removeBlock(r.c(), false);
        r.place(DRUM, NORTH);
        u = r.unit();
        u.placed(operator, sealed);
        h.assertTrue(u.review && u.quarantine == null && u.process.fitted() && !u.process.running()
                        && u.medium(2) == Petroleum.STATION_OIL && u.recovery.amount() == 250
                        && u.process.extra() == 350,
                "Sealed station charge");
        h.assertTrue(u.control(operator, u.read(2) * 8)
                        && u.createMenu(2, operator.getInventory(), operator)
                                .quickMoveStack(operator, 1)
                                .is(FieldWorks.HEAD.get())
                        && !u.process.fitted(),
                "Recover one physical fitting");

        var diesel = place(h, 12, 6, DIESEL, SOUTH);
        var e = Role.DIESEL_E.at(diesel.c(), SOUTH, 1);
        var out = diesel.l().getCapability(Capabilities.EnergyStorage.BLOCK, e, SOUTH);
        h.assertTrue(diesel.l().getCapability(Capabilities.EnergyStorage.BLOCK, e, NORTH) == null
                        && port(diesel, Role.DIESEL_IN).fill(new FluidStack(Petroleum.STATION_OIL.fluid(), 3), EXECUTE)
                                == 3
                        && out.extractEnergy(400, true) == 192 && out.extractEnergy(97, false) == 97
                        && diesel.unit().engine.credit() == 95,
                "Partial Diesel credit");
        diesel.reload();
        diesel.unit().tick(diesel.l());
        h.assertTrue(out.extractEnergy(1, false) == 0 && diesel.unit().engine.extractEnergy(191, false) == 191
                        && diesel.unit().engine.getEnergyStored() == 0,
                "Exact fuel on restart");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "conversion_works", timeoutTicks = 790)
    public static void pairedEnginesMeetIrregularShopDemand(GameTestHelper h) {
        // Both front E terminals point straight into the governor's isolated inputs.
        var meter = place(h, 10, 6, GOVERNOR, NORTH);
        var gas = place(h, 11, 5, GAS_ENGINE, WEST);
        var diesel = place(h, 9, 8, DIESEL, EAST);
        gas.unit().tanks[0].restore(375);
        diesel.unit().tanks[0].restore(600);
        h.assertTrue(meter.unit().energy(NORTH) == null && meter.unit().energy(DOWN) == null
                        && !meter.unit().energy(SOUTH).canReceive() && !meter.unit().energy(EAST).canExtract(),
                "Governor isolation");
        int[] demand = {0, 1, 256, 256, 192, 152, 340, 251, 255, 256, 220};
        int[] total = {0};
        for (int j = 1; j <= 710; j++) {
            int ask = demand[j % demand.length];
            h.runAfterDelay(j, () -> {
                var u = meter.unit();
                var out = u.energy(SOUTH);
                int bound = out.extractEnergy(ask, true);
                int n = out.extractEnergy(ask, false);
                h.assertTrue(
                        n == bound && n <= 256 && (n < 256 || out.extractEnergy(1, false) == 0), "Shared rear limit");
                total[0] += n;
                int l = total[0] * 25 / 49;
                h.assertTrue(u.read(28) + gas.unit().engine.getEnergyStored() == 60000 - l
                                && u.read(29) + diesel.unit().engine.getEnergyStored() == 57600 - total[0] + l
                                && u.read(30) == total[0] * 25 % 49,
                        "Unbalanced draw " + total[0]);
            });
        }
        h.runAfterDelay(713, () -> {
            h.assertTrue(total[0] == 117600 && meter.unit().read(28) + meter.unit().read(29) == 0, "Dry branches");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "conversion_works")
    public static void dryStartCarryAndSealedDispatch(GameTestHelper h) {
        var r = place(h, 4, 4, GOVERNOR, NORTH);
        var u = r.unit();
        var left = u.energy(EAST);
        var right = u.energy(WEST);
        var rear = u.energy(SOUTH);
        h.assertTrue(right.receiveEnergy(500, false) == 192 && right.receiveEnergy(1, false) == 0
                        && rear.extractEnergy(256, true) == 1 && u.read(30) == 0 && rear.extractEnergy(256, false) == 1
                        && rear.extractEnergy(1, false) == 0 && !press(r, 5),
                "First unpaid share");
        h.assertTrue(press(r, 1) && press(r, 1) && rear.extractEnergy(3, false) == 3 && u.read(30) == 25 && press(r, 1)
                        && left.receiveEnergy(192, false) == 192,
                "Override preserves carry");
        r.reload();
        h.assertTrue(r.unit().read(30) == 25 && rear.extractEnergy(1, false) == 0, "Saved carry");
        var sealed = r.unit().recoveryDrop();
        r.l().removeBlock(r.c(), false);
        r.place(GOVERNOR, NORTH);
        var player = r.user();
        r.unit().placed(player, sealed);
        h.assertTrue(r.unit().read(28) == 192 && r.unit().read(29) == 188 && r.unit().read(30) == 25
                        && r.unit().energy(SOUTH).extractEnergy(1, false) == 0,
                "Protected stores");
        for (int id : new int[] {0, 0, 5, 0})
            h.assertTrue(r.unit().control(player, r.unit().read(2) * 8 + id), "Held calibration");
        h.assertTrue(r.unit().read(30) == 0 && r.unit().read(31) == 1, "New window");
        int[] sum = {0};
        for (int t = 1; t <= 6; t++) {
            int step = t;
            h.runAfterDelay(t, () -> {
                var g = r.unit();
                g.energy(EAST).receiveEnergy(192, false);
                g.energy(WEST).receiveEnergy(192, false);
                int n = step == 6 ? 140 : 152;
                for (int i = 0; i < n; i++) sum[0] += g.energy(SOUTH).extractEnergy(1, false);
            });
        }
        h.runAfterDelay(8, () -> {
            h.assertTrue(sum[0] == 900 && r.unit().read(28) == 192 * 7 - 500 && r.unit().read(29) == 188 + 192 * 6 - 400
                            && r.unit().read(30) == 0,
                    "900 tiny debits");
            h.succeed();
        });
    }
}
