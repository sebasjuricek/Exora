package exora.industry;

import exora.core.Exora;
import exora.industry.FirstOilTest.Rig;
import exora.industry.WorksSection.Role;
import exora.materials.Petroleum;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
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
public final class GasHouseTest {
    private static Rig at(GameTestHelper h, int x, int z, FieldBlock.Kind k) {
        var r = new Rig(h.getLevel(), h.absolutePos(new BlockPos(x, 2, z)));
        r.place(k, NORTH);
        h.assertTrue(r.unit().usable(), "Unformed " + k);
        return r;
    }
    private static boolean press(Rig r, int id) { return r.unit().control(r.user(), r.unit().read(2) * 8 + id); }
    private static IFluidHandler port(Rig r, Role role) {
        var f = r.unit().plan.facing;
        return r.l().getCapability(Capabilities.FluidHandler.BLOCK, role.at(r.c(), f, 1), role.side(f));
    }
    private static int amount(Rig r, int i) { return r.unit().tanks[i].amount(); }
    private static FluidStack oil(Petroleum grade, int n) { return new FluidStack(grade.fluid(), n); }
    private static void move(GameTestHelper h, IFluidHandler from, IFluidHandler to, Petroleum grade, int n) {
        var expected = oil(grade, n);
        h.assertTrue(from.drain(expected, SIMULATE).getAmount() == n && to.fill(expected, SIMULATE) == n,
                "Bad offer " + grade);
        h.assertTrue(to.fill(from.drain(expected, EXECUTE), EXECUTE) == n, "Lost " + grade);
    }

    @GameTest(template = "steam_works_rig", batch = "gas_house", timeoutTicks = 570)
    public static void firstSeals(GameTestHelper h) {
        var sep = at(h, 9, 2, SEPARATOR);
        var still = at(h, 11, 6, STILL);
        var dress = at(h, 6, 5, DRESSER);
        var engine = at(h, 16, 3, GAS_ENGINE);
        var drum = at(h, 6, 10, DRUM);
        var die = at(h, 11, 10, PROCESSOR);
        h.assertTrue(sep.unit().plan.count == 9 && dress.unit().plan.count == 9 && engine.unit().plan.count == 5,
                "Section bills");
        h.assertTrue(press(still, 5) && press(still, 6), "Select settled, gas");
        for (var p : new BlockPos[] {sep.c().offset(1, 0, 2), sep.c().offset(2, 0, 2), sep.c().offset(3, 0, 2),
                     sep.c().offset(3, 0, 3)})
            sep.l().setBlockAndUpdate(p, FieldWorks.HEADERS.get(SETTLED).get().defaultBlockState());
        for (int x = 1; x <= 2; x++)
            sep.l().setBlockAndUpdate(sep.c().offset(-x, 0, 2), FieldWorks.HEADERS.get(WET).get().defaultBlockState());
        var input = port(sep, Role.SEPARATOR_IN);
        h.assertTrue(input.fill(oil(SETTLED, 1), EXECUTE) == 0 && port(still, Role.IN).fill(oil(CRUDE, 1), EXECUTE) == 0
                        && port(engine, Role.GAS_ENGINE_IN).fill(oil(WET, 1), EXECUTE) == 0
                        && port(still, Role.HEAT).fill(oil(WET, 1), EXECUTE) == 0,
                "Wrong grade");
        var power = engine.l().getCapability(Capabilities.EnergyStorage.BLOCK, engine.c().west(), NORTH);
        h.assertTrue(power != null && engine.unit().energy(DOWN) == null, "Generator E only");
        int[] paid = {0}, generated = {0}, loaded = {0};
        for (int i = 1; i <= 540; i++) {
            int tick = i;
            h.runAfterDelay(i, () -> {
                if (tick <= 16) loaded[0] += input.fill(oil(CRUDE, 1000 - loaded[0]), EXECUTE);
                if (tick == 195) {
                    h.assertTrue(amount(dress, 1) == 150 && amount(dress, 2) == 50 && amount(still, 0) == 800,
                            "Split or vent");
                    move(h, port(dress, Role.DRESSER_A), port(still, Role.HEAT), GAS, 25);
                    move(h, port(dress, Role.DRESSER_B), drum.unit().port(EAST), CONDENSATE, 50);
                }
                if (tick >= 196 && tick <= 199)
                    move(h, port(dress, Role.DRESSER_A), port(engine, Role.GAS_ENGINE_IN), GAS, tick == 199 ? 29 : 32);
                if (tick == 220) {
                    h.assertTrue(
                            still.unit().burnedGas && amount(still, 3) == 0 && !press(still, 5), "Lost heat latch");
                    still.reload();
                }
                if (tick == 405) {
                    h.assertTrue(amount(still, 1) == 400 && amount(still, 2) == 400 && amount(engine, 0) == 125
                                    && amount(dress, 1) == 0,
                            "Heat or still balance");
                    move(h, port(still, Role.A), drum.unit().port(WEST), FIELD, 50);
                }
                if (tick == 417) drum.reload();
                if (tick == 454 || tick == 455) move(h, drum.unit().port(SOUTH), die.unit().port(EAST), FEED, 50);
                if (tick == 470) die.reload();
                for (var r : new Rig[] {sep, dress, still, drum, die}) paid[0] += r.supply(100);
                if (tick >= 406) {
                    h.assertTrue(power.extractEnergy(1000, true) <= 160, "Over rate");
                    generated[0] += power.extractEnergy(1000, false);
                }
            });
        }
        h.runAfterDelay(545, () -> {
            h.assertTrue(paid[0] == 10720 && loaded[0] == 1000 && generated[0] == 20000 && amount(engine, 0) == 0,
                    "B3 ledgers " + paid[0] + " / " + generated[0]);
            h.assertTrue(
                    amount(still, 1) == 350 && amount(still, 2) == 400 && amount(drum, 2) == 0 && amount(die, 0) == 0,
                    "Remainder");
            var out = die.l().getCapability(Capabilities.ItemHandler.BLOCK, die.c(), SOUTH);
            h.assertTrue(ItemStack.matches(out.extractItem(0, 64, false), new ItemStack(FieldWorks.POLYMER.get(), 2))
                            && out.extractItem(0, 64, false).isEmpty(),
                    "Polymer settlement");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "gas_house")
    public static void resilientMoldAndBackpressure(GameTestHelper h) {
        var die = at(h, 3, 3, PROCESSOR);
        h.assertTrue(press(die, 5), "Resilient die");
        die.unit().tanks[0].restore(100);
        die.unit().slots.setStackInSlot(1, new ItemStack(FieldWorks.POLYMER.get()));
        h.assertTrue(die.supply(16) == 0, "Blocked item");
        die.unit().slots.extractItem(1, 1, false);
        var sep = at(h, 8, 3, SEPARATOR);
        var dress = at(h, 14, 3, DRESSER);
        for (var r : new Rig[] {sep, dress}) {
            var u = r.unit();
            u.tanks[0].restore(1000);
            for (int i = 1; i < 3; i++) {
                u.tanks[i].restore(4000);
                h.assertTrue(r.supply(32) == 0 && amount(r, 0) == 1000, "Blocked split " + i);
                u.tanks[i].restore(0);
            }
            r.supply(1);
            u.tick(r.l());
            var cell = u.plan.cells.getLast();
            r.l().removeBlock(cell.pos(), false);
            h.assertTrue(r.supply(32) == 0 && u.progress == 1, "Missing section");
            r.reload();
            r.l().setBlockAndUpdate(
                    cell.pos(), FieldWorks.SECTION.get().defaultBlockState().setValue(FieldBlock.FACING, NORTH));
        }
        for (int i = 1; i <= 93; i++)
            h.runAfterDelay(i, () -> {
                for (var r : new Rig[] {die, sep, dress}) r.supply(32);
            });
        h.runAfterDelay(15, () -> h.assertTrue(!press(die, 5), "Swapped active die"));
        h.runAfterDelay(96, () -> {
            h.assertTrue(
                    amount(sep, 1) == 800 && amount(sep, 2) == 200 && amount(dress, 1) == 150 && amount(dress, 2) == 50,
                    "Split recovery");
            h.assertTrue(
                    ItemStack.matches(die.unit().slots.getStackInSlot(1), new ItemStack(FieldWorks.RUBBER.get(), 2)),
                    "Rubber");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "gas_house")
    public static void twoReservationsAndThermalFallback(GameTestHelper h) {
        for (int i = 0; i < 2; i++) {
            var r = at(h, 3 + i * 5, 3, STILL);
            press(r, 6);
            press(r, 6);
            var u = r.unit();
            u.tanks[0].restore(1000);
            u.tanks[3].restore(24 + i);
            u.slots.setStackInSlot(1, new ItemStack(Items.CHARCOAL));
            r.supply(1);
            u.tick(r.l());
            r.reload();
            r.unit().tick(r.l()); // Reclaim the heater and sections after load.
            h.assertTrue(r.unit().burnedGas == (i == 1) && amount(r, 3) == (i == 0 ? 24 : 0)
                            && r.unit().slots.getStackInSlot(1).getCount() == i,
                    "Fallback debit");
            h.assertTrue(press(r, 0) && press(r, 4) && r.unit().recovery.amount() == 1000
                            && amount(r, 3) == (i == 0 ? 24 : 0),
                    "Heat refund");
            var drum = at(h, 3 + i * 5, 9, DRUM);
            var d = drum.unit();
            d.tanks[0].restore(50);
            d.tanks[1].restore(50);
            drum.supply(7);
            d.tick(drum.l());
            d.tanks[0].restore(2000);
            d.tanks[1].restore(2000);
            if (i == 0) {
                h.assertTrue(press(drum, 0) && press(drum, 4) && !press(drum, 4), "Cancel twice");
                drum.reload();
            } else {
                var sealed = d.recoveryDrop();
                drum.l().removeBlock(drum.c(), false);
                drum.place(DRUM, WEST);
                drum.unit().placed(drum.user(), sealed);
            }
            d = drum.unit();
            h.assertTrue(d.quarantine == null && d.recovery.amount() == 50 && d.process.extra() == 50
                            && amount(drum, 0) == 2000 && amount(drum, 1) == 2000 && !d.process.running()
                            && d.power.getEnergyStored() == 0,
                    "Blend return");
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "gas_house")
    public static void gasCreditAndSilo(GameTestHelper h) {
        var engine = at(h, 4, 3, GAS_ENGINE);
        var e = engine.unit();
        e.tanks[0].restore(1);
        h.assertTrue(
                e.engine.extractEnergy(1, true) == 1 && amount(engine, 0) == 1 && e.engine.extractEnergy(1, false) == 1,
                "Gas simulation");
        engine.reload();
        engine.unit().tick(engine.l());
        h.assertTrue(engine.unit().engine.credit() == 159 && engine.unit().engine.extractEnergy(500, false) == 159
                        && amount(engine, 0) == 0,
                "Gas credit");
        var silo = at(h, 11, 4, SILO);
        var sink = at(h, 11, 7, TANK);
        sink.l().setBlockAndUpdate(sink.c(), sink.l().getBlockState(sink.c()).setValue(FieldBlock.FACING, SOUTH));
        var u = silo.unit();
        h.assertTrue(u.plan.count == 31 && press(silo, 1) && press(silo, 5), "Silo formation");
        u.tanks[0].restore(32141);
        silo.reload();
        h.runAfterDelay(30, () -> {
            h.assertTrue(
                    amount(silo, 0) == 32000 && amount(sink, 0) == 141 && silo.unit().signal() == 4, "Silo hold floor");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "gas_house")
    public static void lateDrawAndLegacyHeat(GameTestHelper h) {
        var engine = at(h, 4, 3, GAS_ENGINE);
        var e = engine.unit();
        e.tanks[0].restore(3);
        e.distribute(engine.l());
        h.assertTrue(e.engine.extractEnergy(93, false) == 93 && e.read(14) == 93, "Late draw missing");
        var still = at(h, 10, 3, STILL);
        var s = still.unit();
        s.tanks[0].restore(1000);
        s.slots.setStackInSlot(1, new ItemStack(Items.CHARCOAL));
        still.supply(1);
        s.tick(still.l());
        var old = FieldSave.save(s, still.l().registryAccess(), false);
        old.remove("heatMode");
        old.remove("tank3");
        old.getCompound("order").remove("gas");
        old.getCompound("order").remove("input");
        FieldSave.load(s, old, still.l().registryAccess());
        h.assertTrue(s.quarantine == null && s.job != null && s.progress == 1 && s.job.input() == CRUDE && !s.burnedGas
                        && s.heatMode == 0 && amount(still, 3) == 0,
                "B1 paid heat");
        h.runAfterDelay(1, () -> {
            e.distribute(engine.l());
            h.assertTrue(e.read(14) == 93 && e.engine.extractEnergy(999, true) == 160,
                    "Late draw used a second rate budget");
        });
        h.runAfterDelay(3, () -> {
            e.distribute(engine.l());
            h.assertTrue(e.read(14) == 0 && amount(engine, 0) == 2 && e.engine.credit() == 67,
                    "Stale output or repeat charge");
            h.succeed();
        });
    }
}
