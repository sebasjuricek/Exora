package exora.industry;

import exora.core.Exora;
import exora.energy.*;
import exora.industry.FirstOilTest.Rig;
import exora.industry.WorksSection.Role;
import exora.materials.ElectricalMaterials;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.*;
import static exora.industry.FieldBlock.Kind.*;
import static exora.materials.FoundryMaterials.*;
import static exora.materials.Petroleum.*;
import static net.minecraft.core.Direction.*;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.*;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DistrictTest {
    private static Rig place(GameTestHelper h, int x, int z, FieldBlock.Kind kind, Direction f) {
        var r = new Rig(h.getLevel(), h.absolutePos(new BlockPos(x, 1, z)));
        r.place(kind, f);
        h.assertTrue(r.unit().usable(), "Invalid " + kind + " facing " + f);
        return r;
    }
    private static IEnergyStorage terminal(Rig r, Role role) {
        var f = r.unit().plan.facing;
        return r.l().getCapability(Capabilities.EnergyStorage.BLOCK, role.at(r.c(), f, 1), f);
    }
    static boolean press(Rig r, int id) {
        return r.unit().control(r.user(), r.unit().read(2) * 8 + id);
    }
    static BatteryBankEntity bank(Rig r, BlockPos pos, Direction input, boolean industrial, int opening) {
        var level = r.l();
        level.setBlockAndUpdate(pos, (industrial ? UtilityBlocks.BANK_II : UtilityBlocks.BANK).get()
                .defaultBlockState().setValue(UtilityBlock.FACING, input.getCounterClockWise()));
        var n = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
        n.putInt("Energy", opening);
        n.putInt("Reserve", 3);
        level.removeBlockEntity(pos);
        level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), n, level.registryAccess()));
        return (BatteryBankEntity) level.getBlockEntity(pos);
    }
    private static void wire(Rig r, BlockPos... positions) {
        for (var p : positions) r.l().setBlockAndUpdate(p, ElectricalBlocks.INDUSTRIAL_TRUNK.get().defaultBlockState());
    }

    @GameTest(template = "steam_works_rig", batch = "district", timeoutTicks = 370)
    public static void carbonToBench(GameTestHelper h) {
        var converter = place(h, 4, 4, CONVERTER, NORTH);
        var u = converter.unit();
        u.tanks[0].restore(400);
        u.tanks[1].restore(100);
        h.assertTrue(press(converter, 5) && press(converter, 5) && press(converter, 1), "Repeat carbon");
        var level = converter.l();
        var bench = FoundryMachines.ASSEMBLY_BENCH.get();
        var sites = new BlockPos[] {converter.c().east(5), converter.c().east(9)};
        var outputs = new Item[] {FieldWorks.ROTOR.get().asItem(), FieldWorks.UNITS.get(TURBINE).get().asItem()};
        int[] paid = new int[3];
        h.startSequence().thenExecuteFor(204, () -> paid[0] += converter.supply(48)).thenExecute(() -> {
            h.assertTrue(paid[0] == 9600 && u.tanks[2].amount() == 400 && u.slots.getStackInSlot(1).getCount() == 2,
                    "Carbon debit");
            var stock = new ItemStack[][] {
                {u.slots.extractItem(1, 2, false), new ItemStack(DRIVEN_AXLE.get(), 2),
                        new ItemStack(FieldWorks.BEARING.get(), 2), new ItemStack(STEEL_ROD.get(), 4)},
                {new ItemStack(STEEL_FRAME.get(), 4), new ItemStack(CONTROL_ASSEMBLY.get(), 2),
                        new ItemStack(ElectricalMaterials.WOUND_COIL.get(), 6), new ItemStack(FieldWorks.LINED.get(), 2)}
            };
            var choices = FoundryRecipe.choices(level.getRecipeManager(), FoundryKind.BENCH);
            for (int k = 0; k < 2; k++) {
                level.setBlockAndUpdate(sites[k], bench.defaultBlockState());
                var entity = (FoundryEntity) level.getBlockEntity(sites[k]);
                var view = entity.assemblyView();
                var wanted = outputs[k];
                var id = choices.stream().filter(c -> c.value().result().is(wanted)).findFirst().orElseThrow().id();
                h.assertTrue(entity.selectAssembly(view.instance(), view.revision(), id), "Select order");
                var in = level.getCapability(Capabilities.ItemHandler.BLOCK, sites[k], UP);
                for (int slot = 0; slot < 4; slot++)
                    h.assertTrue(in.insertItem(slot, stock[k][slot], false).isEmpty(), "Bench feed");
            }
        }).thenExecuteFor(125, () -> {
            for (int k = 0; k < 2; k++)
                paid[k + 1] += level.getCapability(Capabilities.EnergyStorage.BLOCK, sites[k], UP).receiveEnergy(48, false);
        }).thenExecute(() -> {
            for (int k = 0; k < 2; k++) {
                var out = level.getCapability(Capabilities.ItemHandler.BLOCK, sites[k], DOWN);
                h.assertTrue(paid[k + 1] == 5760 && ItemStack.matches(out.extractItem(0, 64, false),
                        new ItemStack(outputs[k])), "Bench product " + k);
            }
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "district")
    public static void rotatedFittingsCreditAndRecovery(GameTestHelper h) {
        var r = place(h, 10, 6, TURBINE, EAST);
        var u = r.unit();
        var l = r.l();
        var intake = r.c().west(2);
        var gas = l.getCapability(Capabilities.FluidHandler.BLOCK, intake, WEST);
        var e = terminal(r, Role.TURBINE_E);
        var f = terminal(r, Role.TURBINE_F);
        h.assertTrue(u.plan.count == 63 && u.plan.cells.stream().filter(c -> c.role().part() == FieldWorks.SECTION.get()).count() == 62
                && l.getCapability(Capabilities.FluidHandler.BLOCK, intake, EAST) == null
                && l.getCapability(Capabilities.EnergyStorage.BLOCK, r.c().north(3), DOWN) == null
                && gas.fill(new FluidStack(WET.fluid(), 1), EXECUTE) == 0
                && gas.fill(new FluidStack(GAS.fluid(), 64), SIMULATE) == 32
                && gas.fill(new FluidStack(GAS.fluid(), 5), EXECUTE) == 5, "Rotated layout and grade");
        int stale = u.read(2) * 8 + 6;
        h.assertTrue(press(r, 6) && !u.control(r.user(), stale) && f.extractEnergy(192, false) == 0
                && e.extractEnergy(500, true) == 192 && e.extractEnergy(192, true) == 192
                && u.tanks[0].amount() == 5 && e.extractEnergy(1, false) == 1 && u.engine.credit() == 191
                && e.extractEnergy(500, false) == 191 && press(r, 6) && press(r, 5)
                && f.extractEnergy(73, false) == 73 && e.extractEnergy(1, false) == 0,
                "Independent selectors, stale action or repeated simulation");
        var rotor = r.c().west().above();
        l.removeBlock(rotor, false);
        h.assertTrue(f.extractEnergy(1, false) == 0 && gas.fill(new FluidStack(GAS.fluid(), 1), EXECUTE) == 0,
                "Cached view survived a broken rotor");
        l.setBlockAndUpdate(rotor, FieldWorks.ROTOR.get().defaultBlockState().setValue(FieldBlock.FACING, WEST));
        u.tick(l);
        h.assertTrue(u.plan.missing == Role.TURBINE_ROTOR && !u.usable(), "Backwards rotor");
        l.setBlockAndUpdate(rotor, FieldWorks.ROTOR.get().defaultBlockState().setValue(FieldBlock.FACING, EAST));
        u.tick(l);
        h.assertTrue(u.usable() && u.engine.remaining() == 119 && f.extractEnergy(1, false) == 1,
                "Repair reset budget");
        r.reload();
        r.unit().tick(l);
        h.assertTrue(f.extractEnergy(1, false) == 0 && terminal(r, Role.TURBINE_E).extractEnergy(1, false) == 0
                && r.unit().engine.credit() == 118 && r.unit().tanks[0].amount() == 3, "Saved selectors or credit");
        var item = r.unit().recoveryDrop();
        l.removeBlock(r.c(), false);
        r.place(TURBINE, EAST);
        r.unit().placed(null, item);
        r.unit().tick(l);
        var restored = terminal(r, Role.TURBINE_F);
        h.assertTrue(restored.extractEnergy(1, false) == 0 && press(r, 0) && restored.extractEnergy(118, false) == 118
                && r.unit().tanks[0].amount() == 3 && r.unit().engine.credit() == 0, "Consume sealed credit first");
        var bad = FieldSave.save(r.unit(), l.registryAccess(), false);
        bad.putInt("isolated", 4);
        FieldSave.load(r.unit(), bad, l.registryAccess());
        h.assertTrue(r.unit().quarantine != null && restored.extractEnergy(1, false) == 0, "Invalid selector");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "district")
    public static void partialAcceptanceAndSharedCredit(GameTestHelper h) {
        var r = place(h, 10, 7, TURBINE, SOUTH);
        var u = r.unit();
        var e = terminal(r, Role.TURBINE_E);
        var f = terminal(r, Role.TURBINE_F);
        u.tanks[0].restore(1);
        var load = new net.neoforged.neoforge.energy.EnergyStorage(192) {
            @Override
            public int receiveEnergy(int max, boolean simulate) {
                h.assertTrue(f.extractEnergy(1, false) == 0 && !press(r, 6), "Reentrant delivery");
                return super.receiveEnergy(simulate ? max : Math.min(max, 37), simulate);
            }
        };
        u.engine.send(load);
        h.assertTrue(load.getEnergyStored() == 37 && u.tanks[0].amount() == 0 && u.engine.credit() == 155
                && e.extractEnergy(500, true) == 155 && f.extractEnergy(500, true) == 155
                && f.extractEnergy(99, false) == 99 && e.extractEnergy(99, false) == 56
                && u.engine.credit() == 0 && u.engine.delivered() == 192
                && f.extractEnergy(1, false) == 0, "Paid an offer or repeated the residual");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "district")
    public static void independentBreakersAndSharedTrunk(GameTestHelper h) {
        var r = place(h, 10, 8, TURBINE, NORTH);
        var l = r.l();
        var a = r.c().east(3).north();
        var b = r.c().west(3).north();
        for (var p : List.of(a, b)) {
            l.setBlockAndUpdate(p, ElectricalBlocks.INDUSTRIAL_METER.get().defaultBlockState()
                    .setValue(SupplyBlock.FACING, EAST));
            l.setBlockAndUpdate(p.north(), UtilityBlocks.BREAKER.get().defaultBlockState()
                    .setValue(UtilityBlock.FACING, EAST).setValue(UtilityBlock.OPEN, false).setValue(UtilityBlock.LIT, true));
        }
        var e = bank(r, a.north(2), SOUTH, true, 0);
        var f = bank(r, b.north(2), SOUTH, true, 0);
        r.unit().tanks[0].restore(64);
        var first = (PowerMeterEntity) l.getBlockEntity(a);
        var second = (PowerMeterEntity) l.getBlockEntity(b);
        int[] start = {0};
        h.startSequence().thenExecuteAfter(5, () -> {
            h.assertTrue(first.measured() == 192 && second.measured() == 192 && e.stored() == f.stored(), "Dual run");
            var panel = r.unit();
            h.assertTrue(panel.read(29) == 192 && panel.read(30) == 192 && panel.read(35) == 0 && panel.read(14) == 384,
                    "Mixed panel samples at full load");
            l.setBlockAndUpdate(a.north().above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            start[0] = e.stored();
        }).thenExecuteAfter(4, () -> {
            h.assertTrue(first.measured() == 0 && e.stored() == start[0] && second.measured() == 192,
                    "F lost power with E open");
            h.assertTrue(r.unit().read(29) == 0 && r.unit().read(30) == 192 && r.unit().read(35) == 192,
                    "Panel did not follow the interrupted line");
            l.removeBlock(a.north().above(), false);
            l.setBlockAndUpdate(b.north().above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            start[0] = f.stored();
        }).thenExecuteAfter(4, () -> {
            h.assertTrue(second.measured() == 0 && f.stored() == start[0] && first.measured() == 192, "E restart");
            l.removeBlock(b.north().above(), false);
        }).thenExecuteAfter(3, () -> {
            h.assertTrue(first.measured() == 192 && second.measured() == 192
                    && e.stored() + f.stored() + r.unit().engine.getEnergyStored() == 64 * 192, "Restore both");
            l.removeBlock(a.north(2), false);
            l.removeBlock(b.north(2), false);
            for (int x = 0; x <= 6; x++) wire(r, b.north(2).east(x));
            var tee = b.north(3).east(3);
            l.setBlockAndUpdate(tee, ElectricalBlocks.INDUSTRIAL_METER.get().defaultBlockState()
                    .setValue(SupplyBlock.FACING, EAST));
            bank(r, tee.north(), SOUTH, true, 0);
        }).thenExecuteAfter(4, () -> {
            h.assertTrue(first.measured() + second.measured() == 256
                    && ((PowerMeterEntity) l.getBlockEntity(b.north(3).east(3))).measured() == 256, "Joined trunk limit");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "district")
    public static void relayEdgesAndDisconnect(GameTestHelper h) {
        var r = place(h, 10, 5, RELAY, NORTH);
        var pos = r.c().south();
        var u = r.unit();
        h.assertTrue(u.status() == FieldUnit.State.DISCONNECTED && u.port(SOUTH) == null, "Missing bank");
        var original = u;
        for (int n : new int[] {112000, 111999, 112000, 208000, 208001}) {
            bank(r, pos, EAST, true, n);
            u.tick(r.l());
            if (n == 111999) {
                r.reload();
                u = r.unit();
                u.tick(r.l());
            }
            boolean call = n == 111999 || n == 208000 || n == 112000 && u != original;
            h.assertTrue(u.read(28) == n - 64000 && u.read(31) == 192000 && u.line.call() == call
                    && r.l().getSignal(r.c(), SOUTH) == (call ? 15 : 0)
                    && r.l().getSignal(r.c(), NORTH) == 0, "Usable band " + n);
        }
        bank(r, pos, EAST, false, 7000);
        u.tick(r.l());
        h.assertTrue(u.line.call() && u.read(28) == 0 && u.read(31) == 24000, "Level I reserve floor");
        r.l().removeBlock(pos, false);
        u.tick(r.l());
        h.assertTrue(!u.line.call() && u.status() == FieldUnit.State.DISCONNECTED, "Stale relay signal");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "district", timeoutTicks = 650)
    public static void blackStartFromEarlyReserve(GameTestHelper h) {
        var starter = place(h, 10, 6, ENGINE, NORTH);
        var l = starter.l();
        var relay = place(h, 11, 6, RELAY, WEST);
        var battery = bank(starter, starter.c().east(2), SOUTH, false, 8300);
        var tower = place(h, 12, 4, TOWER, SOUTH);
        var p = starter.c().below();
        wire(starter, p, p.south(), p.south().east(), p.south().east(2), p.south().east(2).above(),
                tower.c().below(), tower.c().below().south(), tower.c().south());
        starter.unit().mode = 1;
        starter.unit().tanks[0].restore(400);
        tower.unit().tanks[0].restore(800);
        tower.unit().tanks[4].restore(25);
        tower.unit().heatMode = 1;
        h.startSequence().thenExecuteAfter(8, () -> {
            h.assertTrue(relay.unit().line.call() && starter.unit().tanks[0].amount() < 400, "Call standby");
        }).thenExecuteAfter(565, () -> {
            h.assertTrue(!relay.unit().line.call() && battery.stored() >= 8000
                    && tower.unit().tanks[1].amount() == 250 && tower.unit().tanks[2].amount() == 350
                    && tower.unit().tanks[3].amount() == 200, "Cold tower failed to restart");
            h.assertTrue(8300 + 32000 == battery.stored() + 6400 + starter.unit().engine.getEnergyStored(),
                    "Bank and starter reconciliation");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "district", timeoutTicks = 700)
    public static void turbineAndDieselUseFiveToFour(GameTestHelper h) {
        var g = place(h, 10, 7, GOVERNOR, NORTH);
        var turbine = place(h, 11, 4, TURBINE, WEST);
        var diesel = place(h, 9, 9, DIESEL, EAST);
        turbine.unit().tanks[0].restore(375);
        diesel.unit().tanks[0].restore(600);
        h.assertTrue(press(g, 0) && press(g, 5) && press(g, 0) && g.unit().read(31) == 1, "Set 5 to 4");
        int[] total = {0};
        h.startSequence().thenExecuteAfter(24, () -> {}).thenExecuteFor(600, () -> {
            var u = g.unit();
            int request = h.getTick() % 7 == 0 ? 1 : 256;
            total[0] += u.energy(SOUTH).extractEnergy(request, false);
            int left = 72000 - turbine.unit().engine.getEnergyStored() - u.read(28);
            int right = 57600 - diesel.unit().engine.getEnergyStored() - u.read(29);
            h.assertTrue(left == total[0] * 5 / 9 && left + right == total[0], "Governor share");
        }).thenExecute(() -> h.assertTrue(total[0] == 129600, "Entire matched lot")).thenSucceed();
    }
}
