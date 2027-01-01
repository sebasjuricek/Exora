package exora.industry;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.core.MachineMenu;
import exora.industry.FieldBlock.Kind;
import exora.industry.WorksSection.Role;
import exora.materials.Petroleum;
import exora.logistics.Handling;
import exora.logistics.HandlingBlock;
import exora.worlds.Reserves;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.*;
import static net.minecraft.core.Direction.*;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.*;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FirstOilTest {
    record Rig(ServerLevel l, BlockPos c) {
        Rig(GameTestHelper h) {
            this(h.getLevel(), h.absolutePos(new BlockPos(3, 2, 3)));
        }
        FieldUnit unit() {
            return (FieldUnit) l.getBlockEntity(c);
        }
        void place(Kind kind, Direction facing) {
            l.setBlockAndUpdate(
                    c, FieldWorks.UNITS.get(kind).get().defaultBlockState().setValue(FieldBlock.FACING, facing));
            for (var cell : unit().plan.cells) {
                var b = cell.role().part();
                l.setBlockAndUpdate(cell.pos(), b.defaultBlockState().setValue(FieldBlock.FACING, facing));
            }
            unit().tick(l);
        }
        void reload() {
            var n = unit().saveWithFullMetadata(l.registryAccess());
            l.removeBlockEntity(c);
            l.setBlockEntity(BlockEntity.loadStatic(c, l.getBlockState(c), n, l.registryAccess()));
        }
        FakePlayer user() {
            var player = new FakePlayer(l, new GameProfile(UUID.randomUUID(), "Operator"));
            player.setPos(Vec3.atCenterOf(c));
            return player;
        }
        int supply(int amount) {
            return unit().energy(DOWN).receiveEnergy(amount, false);
        }
    }

    /** Click the four feed lanes and collect actual subassemblies before fitting the oil equipment. */
    @GameTest(template = "steam_works_rig", timeoutTicks = 680)
    public static void manualAssemblyFromSteelPartsToWellAndStill(GameTestHelper h) {
        assemble(h, false);
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 850)
    public static void firstOilWithRearBeltAndCrate(GameTestHelper h) {
        assemble(h, true);
    }

    private static void assemble(GameTestHelper h, boolean belt) {
        var rig = new Rig(h);
        if (belt) {
            rig.l.setBlockAndUpdate(rig.c.south(), Handling.BELT_CONVEYOR.get().defaultBlockState()
                    .setValue(HandlingBlock.FACING, SOUTH));
            rig.l.setBlockAndUpdate(rig.c.south(2), Handling.BUFFER_CRATE.get().defaultBlockState());
        }
        rig.l.setBlockAndUpdate(rig.c, FoundryKind.BENCH.block().defaultBlockState());
        var bench = (FoundryEntity) rig.l.getBlockEntity(rig.c);
        var user = rig.user();
        var menu = (AssemblyMenu) bench.createMenu(7, user.getInventory(), user);
        user.containerMenu = menu;
        var catalog = FoundryRecipe.choices(rig.l.getRecipeManager(), FoundryKind.BENCH);
        var stock = new java.util.HashMap<Item, ItemStack>();
        var sequence = h.startSequence();
        int[] paid = {0};
        for (String name : new String[]{"01_steel_frame", "01_steel_frame", "01_steel_frame",
                "02_linear_actuator", "03_control_assembly", "03_control_assembly", "04_drivetrain_assembly",
                "pumpjack", "field_still"}) {
            var recipe = catalog.stream().filter(r -> r.id().getPath().equals("mechanized_assembly/" + name))
                    .findFirst().orElseThrow();
            var order = recipe.value();
            int ticks = order.energy() / 48;
            sequence.thenExecute(() -> {
                var quote = menu.selection();
                if (!quote.recipe().orElseThrow().equals(recipe.id()))
                    h.assertTrue(menu.apply(user, quote.choose(recipe.id())), "Cannot select " + name);
                for (int slot = 0; slot < order.parts().size(); slot++) {
                    var part = order.parts().get(slot);
                    var input = part.examples().getFirst();
                    if (name.equals("pumpjack") || name.equals("field_still") && slot < 2) {
                        var actual = stock.get(input.getItem());
                        h.assertTrue(actual != null && actual.getCount() >= part.count(), "Missing real subassembly");
                        input = actual.split(part.count());
                    }
                    menu.setCarried(input);
                    menu.clicked(slot, 0, net.minecraft.world.inventory.ClickType.PICKUP, user);
                    h.assertTrue(menu.getCarried().isEmpty() && part.matches(menu.getSlot(slot).getItem()),
                            "Cannot hand-load " + name + " at " + slot);
                }
                for (int i = 1; i <= ticks; i++)
                    h.runAfterDelay(i, () -> paid[0] += bench.energyPort(UP).receiveEnergy(48, false));
            }).thenExecuteAfter(ticks + (belt ? 22 : 3), () -> {
                ItemStack made;
                if (belt) {
                    var output = rig.l.getCapability(Capabilities.ItemHandler.BLOCK, rig.c.south(2), UP);
                    made = output.extractItem(0, 64, false);
                    h.assertTrue(menu.getSlot(4).getItem().isEmpty() && output.getStackInSlot(0).isEmpty(), "Duplicate");
                } else {
                    menu.clicked(4, 0, net.minecraft.world.inventory.ClickType.PICKUP, user);
                    made = menu.getCarried();
                }
                var ticket = bench.lots().pickup();
                h.assertTrue(ItemStack.matches(made, order.result()) && ticket != null && ticket.left() == 0
                        && (belt ? ticket.port() : ticket.hand()) == made.getCount()
                        && ticket.recipe().equals(recipe.id()), "Cannot collect " + name);
                stock.merge(made.getItem(), made.copy(), (a, b) -> a.copyWithCount(a.getCount() + b.getCount()));
                menu.setCarried(ItemStack.EMPTY);
            });
        }
        sequence.thenExecute(() -> {
            h.assertTrue(stock.get(FieldWorks.UNITS.get(Kind.PUMP).get().asItem()).getCount() == 1
                    && stock.get(FieldWorks.UNITS.get(Kind.STILL).get().asItem()).getCount() == 1
                    && stock.values().stream().mapToInt(ItemStack::getCount).sum() == 2
                    && paid[0] == 28800 && bench.completedBatches() == 9, "First oil assembly balance " + paid[0]);
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "shared_well", timeoutTicks = 620)
    public static void commonWellAlternatesUnderLoad(GameTestHelper h) {
        var a = new Rig(h);
        var b = new Rig(a.l, a.c.south(1));
        // Orient both head positions within one cell even across a signed coordinate boundary.
        if ((a.c.getZ() >> 8) != (b.c.getZ() >> 8)) b = new Rig(a.l, a.c.north(1));
        var second = b;
        var head = a.c.west(2);
        var key = new Reserves.Key(false, head.getX() >> 8, head.getZ() >> 8, 0);
        h.assertTrue(a.l.getServer() instanceof GameTestServer, "Run in the dedicated GameTest fixture");
        var data = new Reserves();
        a.l.getDataStorage().set("exora_reserves", data);
        data.remember(new Reserves.Site(key, head.getX(), head.getZ(), 2, 1, 0, false));
        for (var r : new Rig[] {a, b}) {
            r.l.setBlockAndUpdate(r.c.west(2).below(), Blocks.STONE.defaultBlockState());
            r.place(Kind.PUMP, NORTH);
            h.assertTrue(r.unit().plan.count == 12, "Pump plan");
        }
        int[] paid = {0};
        for (int i = 1; i <= 515; i++)
            h.runAfterDelay(i, () -> {
                paid[0] += a.supply(200) + second.supply(200);
                h.assertTrue(a.unit().lifted + second.unit().lifted <= 4 * h.getTick(), "Duplicate site grant");
            });
        h.startSequence()
                .thenExecuteAfter(105,
                        () -> {
                            h.assertTrue(Math.abs(a.unit().lifted - second.unit().lifted) <= 4 && a.unit().lifted > 0,
                                    "Claim rotation");
                            a.reload();
                        })
                .thenExecuteAfter(420,
                        () -> {
                            h.assertTrue(a.unit().lifted == 1000 && second.unit().lifted == 1000 && paid[0] == 10000,
                                    "Shared well " + paid[0]);
                            var outlet = a.l.getCapability(Capabilities.FluidHandler.BLOCK, a.c.east(2), EAST);
                            h.assertTrue(outlet != null && outlet.drain(1000, SIMULATE).getAmount() == 32, "A face");
                            a.l.removeBlock(a.c.above(), false);
                            h.assertTrue(outlet.drain(1000, EXECUTE).isEmpty(), "Stale section port");
                        })
                .thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "field_units", timeoutTicks = 360)
    public static void firstHeatInterruptionAndRecovery(GameTestHelper h) {
        var r = new Rig(h);
        r.place(Kind.STILL, NORTH);
        var u = r.unit();
        h.assertTrue(u.plan.count == 11, "Still plan");
        var input = r.l.getCapability(Capabilities.FluidHandler.BLOCK, r.c.east(), NORTH);
        var box = r.l.getCapability(Capabilities.ItemHandler.BLOCK, r.c.west(), NORTH);
        h.assertTrue(
                input != null && box != null && input.fill(new FluidStack(Petroleum.FIELD.fluid(), 20), EXECUTE) == 0,
                "Roles");
        box.insertItem(0, new ItemStack(Items.CHARCOAL), false);
        u.tanks[0].restore(1000);
        u.tanks[1].restore(3601);
        h.assertTrue(r.supply(24) == 0, "A full");
        u.tanks[1].restore(0);
        u.tanks[2].restore(3401);
        h.assertTrue(r.supply(24) == 0, "B full");
        u.tanks[2].restore(0);
        int[] paid = {r.supply(1)};
        for (int i = 5; i < 310; i++) h.runAfterDelay(i, () -> paid[0] += r.supply(24));
        h.startSequence()
                .thenExecuteAfter(3,
                        () -> {
                            h.assertTrue(u.job != null && u.progress == 1 && u.tanks[0].amount() == 0
                                            && u.slots.getStackInSlot(1).isEmpty(),
                                    "One FE and heat");
                            r.l.removeBlock(r.c.above(), false);
                            r.reload();
                        })
                .thenExecuteAfter(20,
                        () -> {
                            h.assertTrue(paid[0] == 1 && r.unit().progress == 1
                                            && input.fill(new FluidStack(Petroleum.CRUDE.fluid(), 20), EXECUTE) == 0,
                                    "Orphaned port");
                            r.l.setBlockAndUpdate(r.c.above(),
                                    FieldWorks.SECTION.get().defaultBlockState().setValue(FieldBlock.FACING, NORTH));
                        })
                .thenExecuteAfter(285,
                        () -> {
                            var restored = r.unit();
                            h.assertTrue(restored.job == null && paid[0] == 5760 && restored.tanks[1].amount() == 400
                                            && restored.tanks[2].amount() == 600,
                                    "First run spent " + paid[0]);
                            var sample = new ItemStack(FieldWorks.CAN.get());
                            restored.direct(r.user(), sample, Role.A, SOUTH);
                            h.assertTrue(ServiceCan.read(sample).amount() == 64 && restored.tanks[1].amount() == 336,
                                    "Can debit");
                            restored.direct(r.user(), sample, Role.B, SOUTH);
                            h.assertTrue(restored.tanks[2].amount() == 600, "Grade change");
                            var seal = restored.recoveryDrop();
                            var old = restored.id;
                            r.l.removeBlock(r.c, false);
                            r.place(Kind.STILL, NORTH);
                            r.unit().placed(r.user(), seal);
                            h.assertTrue(r.unit().held && !r.unit().id.equals(old) && r.unit().tanks[1].amount() == 336,
                                    "Sealed placement");
                        })
                .thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "field_units")
    public static void cancelToPrivateRecovery(GameTestHelper h) {
        var r = new Rig(h);
        r.place(Kind.STILL, WEST);
        var u = r.unit();
        var player = r.user();
        u.slots.setStackInSlot(1, new ItemStack(Items.CHARCOAL));
        u.tanks[0].restore(1000);
        r.supply(12);
        u.tick(r.l);
        u.tanks[0].restore(2000);
        var menu = (MachineMenu) u.createMenu(1, player.getInventory(), player);
        int cmd = menu.value(2) * 8;
        h.assertTrue(menu.clickMenuButton(player, cmd) && !menu.clickMenuButton(player, cmd), "Stale revision");
        h.assertTrue(menu.clickMenuButton(player, menu.value(2) * 8 + 4), "Cancel");
        r.reload();
        h.assertTrue(r.unit().job == null && r.unit().recovery.amount() == 1000 && r.unit().tanks[0].amount() == 2000
                        && r.unit().power.getEnergyStored() == 0 && r.unit().slots.getStackInSlot(1).isEmpty(),
                "Refund ledger");
        var n = FieldSave.save(r.unit(), r.l.registryAccess(), false);
        n.putInt("schema", 200);
        FieldSave.load(r.unit(), n, r.l.registryAccess());
        h.assertTrue(r.unit().quarantine != null && FieldSave.save(r.unit(), r.l.registryAccess(), false).equals(n),
                "Bad schema erased");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "field_units")
    public static void engineDemandCreditAndLimits(GameTestHelper h) {
        var r = new Rig(h);
        r.place(Kind.ENGINE, NORTH);
        var port = r.unit().port(EAST);
        h.assertTrue(port != null && r.unit().port(WEST) == null && r.unit().energy(UP) == null, "Engine orientation");
        h.assertTrue(port.fill(new FluidStack(Petroleum.FIELD.fluid(), 33), SIMULATE) == 32
                        && port.fill(new FluidStack(Petroleum.FIELD.fluid(), 33), EXECUTE) == 32,
                "Fuel allowance");
        var e = r.unit().engine;
        h.assertTrue(
                e.extractEnergy(80, true) == 80 && e.credit() == 0 && r.unit().tanks[0].amount() == 32, "Simulation");
        e.send(new net.neoforged.neoforge.energy.EnergyStorage(100) {
            @Override
            public int receiveEnergy(int n, boolean sim) {
                h.assertTrue(e.extractEnergy(80, false) == 0, "Reentrant draw");
                return sim ? n : 7;
            }
        });
        h.assertTrue(e.credit() == 73 && e.extractEnergy(3, false) == 3 && e.credit() == 70, "Partial debit");
        r.reload();
        h.assertTrue(r.unit().engine.credit() == 70 && r.unit().tanks[0].amount() == 31, "Credit reload");
        h.startSequence()
                .thenExecuteAfter(2,
                        () -> {
                            h.assertTrue(r.unit().engine.extractEnergy(900, false) == 80
                                            && r.unit().engine.extractEnergy(1, false) == 0
                                            && r.unit().engine.credit() == 70 && r.unit().tanks[0].amount() == 30,
                                    "Rating");
                        })
                .thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "field_units")
    public static void exactPaidStrokes(GameTestHelper h) {
        var r = new Rig(h);
        r.place(Kind.PUMP, EAST);
        int[] ticks = {0, 500, 250, 167};
        for (int grade = 1; grade <= 3; grade++) {
            var s = new Reserves.Site(new Reserves.Key(false, 0, 0, 0), 0, 0, grade, 1, 0, false);
            var u = r.unit();
            u.tanks[0].restore(0);
            u.lifted = 0;
            for (int i = 0; i < ticks[grade]; i++) {
                u.power.restore(s.price() - 1);
                h.assertTrue(!u.lift(s), "Unpaid stroke");
                u.power.restore(s.price());
                h.assertTrue(u.lift(s) && u.power.getEnergyStored() == 0, "Missed stroke");
            }
            h.assertTrue(u.lifted == 1000 && u.tanks[0].amount() == 1000, "Incorrect short stroke");
            u.power.restore(s.price());
            h.assertTrue(!u.lift(s) && u.power.getEnergyStored() == s.price(), "Overrun");
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "oil_bank", timeoutTicks = 920)
    public static void firstRunOnOneBank(GameTestHelper h) {
        var r = new Rig(h);
        var l = r.l;
        // Never replace a real player's dimension data when running a test via /test.
        h.assertTrue(l.getServer() instanceof GameTestServer, "Run in the dedicated GameTest fixture");
        // Fixture-only level data isolates the low-grade bill from other batches.
        var reserves = new Reserves();
        l.getDataStorage().set("exora_reserves", reserves);
        var head = r.c.west(2);
        reserves.remember(new Reserves.Site(new Reserves.Key(false, head.getX() >> 8, head.getZ() >> 8, 0), head.getX(),
                head.getZ(), 1, 1, 0, false));
        l.setBlockAndUpdate(head.below(), Blocks.STONE.defaultBlockState());
        r.place(Kind.PUMP, NORTH);
        var bank = r.c.below().east();
        l.setBlockAndUpdate(
                bank, exora.energy.UtilityBlocks.BANK.get().defaultBlockState().setValue(FieldBlock.FACING, NORTH));
        var store = (exora.energy.BatteryBankEntity) l.getBlockEntity(bank);
        var full = store.saveWithFullMetadata(l.registryAccess());
        full.putInt("Energy", 32000);
        store.loadWithComponents(full, l.registryAccess());
        l.setBlockAndUpdate(r.c.below(), exora.energy.ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        r.unit().service = 2;
        r.unit().slots.setStackInSlot(0, new ItemStack(FieldWorks.CAN.get()));
        h.startSequence()
                .thenExecuteAfter(530,
                        () -> {
                            var pump = r.unit();
                            var can = pump.slots.extractItem(0, 1, false);
                            h.assertTrue(store.stored() == 24000 && ServiceCan.read(can).amount() == 1000,
                                    "One can, 8000 FE. Remaining " + store.stored() + " FE, lifted " + pump.lifted);
                            for (var cell : pump.plan.cells) l.removeBlock(cell.pos(), false);
                            l.removeBlock(r.c, false);
                            r.place(Kind.STILL, NORTH);
                            r.unit().service = 1;
                            r.unit().slots.setStackInSlot(0, can);
                            r.unit().slots.setStackInSlot(1, new ItemStack(Items.CHARCOAL));
                        })
                .thenExecuteAfter(300,
                        () -> {
                            h.assertTrue(store.stored() == 18240 && r.unit().tanks[1].amount() == 400
                                            && r.unit().tanks[2].amount() == 600,
                                    "One-bank total " + (32000 - store.stored()));
                        })
                .thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "field_units")
    public static void automaticTankAndTrayShareOneAllowance(GameTestHelper h) {
        var r = new Rig(h);
        r.place(Kind.TANK, EAST);
        var l = r.l;
        var tank = r.unit();
        var a = tank.port(WEST);
        var b = tank.port(EAST);
        h.assertTrue(
                a.fill(new FluidStack(Petroleum.CRUDE.fluid(), 65), EXECUTE) == 64 && b.drain(32, EXECUTE).isEmpty(),
                "Tank rate");
        var can = new ItemStack(FieldWorks.CAN.get());
        tank.direct(r.user(), can, null, EAST);
        h.assertTrue(ServiceCan.read(can).amount() == 0, "Tray bypass");
        h.startSequence()
                .thenExecuteAfter(2,
                        () -> {
                            tank.direct(r.user(), can, null, EAST);
                            h.assertTrue(ServiceCan.read(can).amount() == 64 && tank.tanks[0].amount() == 0,
                                    "Full tray allowance");
                            var p = r.user();
                            var menu = (MachineMenu) tank.createMenu(1, p.getInventory(), p);
                            h.assertTrue(menu.clickMenuButton(p, menu.value(2) * 8 + 3), "Empty grade selection");
                            h.assertTrue(a.fill(new FluidStack(Petroleum.FIELD.fluid(), 10), EXECUTE) == 0,
                                    "Old capability");
                            var engine = new Rig(l, r.c.east(2));
                            engine.place(Kind.ENGINE, SOUTH);
                            l.setBlockAndUpdate(
                                    r.c.east(), FieldWorks.PIPES.get(Petroleum.FIELD).get().defaultBlockState());
                            tank.tanks[0].restore(500);
                            tank.mode = 1;
                        })
                .thenExecuteAfter(8,
                        () -> {
                            var other = (FieldUnit) l.getBlockEntity(r.c.east(2));
                            h.assertTrue(
                                    other.tanks[0].amount() == 64 && tank.tanks[0].amount() == 436, "Staggered line");
                        })
                .thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "field_units")
    public static void everyFacingBindsTheSamePorts(GameTestHelper h) {
        var r = new Rig(h);
        for (var dir : Direction.Plane.HORIZONTAL) {
            r.place(Kind.STILL, dir);
            var u = r.unit();
            var front = r.c.relative(dir.getClockWise());
            var back = front.relative(dir.getOpposite());
            h.assertTrue(r.l.getCapability(Capabilities.FluidHandler.BLOCK, front, dir) != null, "01 wrong " + dir);
            h.assertTrue(r.l.getCapability(Capabilities.FluidHandler.BLOCK, front, dir.getOpposite()) == null,
                    "Hidden input");
            var a = r.l.getCapability(Capabilities.FluidHandler.BLOCK, back, dir.getOpposite());
            h.assertTrue(a != null && a.isFluidValid(0, new FluidStack(Petroleum.FIELD.fluid(), 1)), "A wrong " + dir);
            for (var part : u.plan.cells) r.l.removeBlock(part.pos(), false);
            r.l.removeBlock(r.c, false);
            h.assertTrue(a.drain(64, EXECUTE).isEmpty(), "Obsolete capability");
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "field_units")
    public static void sealedJobKeepsOnlyUnspentStock(GameTestHelper h) {
        var r = new Rig(h);
        r.place(Kind.STILL, SOUTH);
        var old = r.unit();
        old.tanks[0].restore(1500);
        old.slots.setStackInSlot(1, new ItemStack(Items.CHARCOAL, 3));
        r.supply(24);
        old.tick(r.l);
        var drops = net.minecraft.world.level.block.Block.getDrops(old.getBlockState(), r.l, r.c, old);
        h.assertTrue(drops.size() == 1 && drops.getFirst().getMaxStackSize() == 1, "Single seal");
        r.l.removeBlock(r.c, false);
        r.place(Kind.STILL, SOUTH);
        var u = r.unit();
        var p = r.user();
        u.placed(p, drops.getFirst());
        h.assertTrue(u.review && u.job == null && u.recovery.amount() == 1000 && u.tanks[0].amount() == 500
                        && u.slots.getStackInSlot(1).getCount() == 2 && u.power.getEnergyStored() == 0,
                "Escrow/heat");
        var stranger = r.user();
        var menu = (MachineMenu) u.createMenu(1, stranger.getInventory(), stranger);
        h.assertTrue(!menu.clickMenuButton(stranger, menu.value(2) * 8), "Untrusted resume");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "field_units")
    public static void savedOrderWinsAtFinalPayment(GameTestHelper h) {
        var r = new Rig(h);
        r.place(Kind.STILL, NORTH);
        var u = r.unit();
        // Saved terms from an older pack. The live order has different cuts and a higher rate.
        u.job = new StillRecipe(1000, 350, 650, 1200, 12);
        u.progress = 1199;
        u.serial = 8;
        u.tanks[2].restore(3351);
        r.reload();
        var v = r.unit();
        v.tick(r.l);
        h.assertTrue(r.supply(24) == 0 && v.progress == 1199, "One mB overfill");
        v.tanks[2].restore(3350);
        h.assertTrue(r.supply(24) == 1, "Excess final payment");
        v.tick(r.l);
        r.reload();
        r.unit().tick(r.l);
        h.assertTrue(r.unit().tanks[1].amount() == 350 && r.unit().tanks[2].amount() == 4000 && r.unit().job == null
                        && r.unit().serial == 8 && r.unit().power.getEnergyStored() == 0,
                "Resettled or repriced heat");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "replaced_well")
    public static void dismantledPumpCannotCollectAnOffer(GameTestHelper h) {
        var r = new Rig(h);
        h.assertTrue(r.l.getServer() instanceof GameTestServer, "Dedicated fixture only");
        var data = new Reserves();
        r.l.getDataStorage().set("exora_reserves", data);
        var head = r.c.west(2);
        var key = new Reserves.Key(false, head.getX() >> 8, head.getZ() >> 8, 0);
        var site = data.remember(new Reserves.Site(key, head.getX(), head.getZ(), 2, 1, 0, false));
        r.l.setBlockAndUpdate(head.below(), Blocks.STONE.defaultBlockState());
        r.place(Kind.PUMP, NORTH);
        var old = r.unit();
        var owner = r.user();
        var menu = (MachineMenu) old.createMenu(1, owner.getInventory(), owner);
        h.assertTrue(r.supply(20) == 20, "No stroke");
        old.tick(r.l);
        var sealed = old.recoveryDrop();
        r.l.removeBlock(r.c, false);
        r.place(Kind.PUMP, NORTH);
        r.unit().placed(owner, sealed);
        r.unit().tick(r.l);
        data.release(r.c, old.id);
        h.assertTrue(!menu.stillValid(owner) && r.unit().held && !old.id.equals(r.unit().id), "Live stale controller");
        h.assertTrue(r.unit().control(owner, r.unit().read(2) * 8), "Review");
        h.runAfterDelay(3, () -> {
            h.assertTrue(old.lifted == 0 && r.unit().lifted == site.rate() && r.unit().power.getEnergyStored() == 0,
                    "Late offer or stale release");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "field_units")
    public static void sealedTankAndUnknownGrade(GameTestHelper h) {
        var r = new Rig(h);
        r.place(Kind.TANK, SOUTH);
        var player = r.user();
        var tank = r.unit();
        h.assertTrue(tank.control(player, tank.read(2) * 8 + 3), "Select Field Oil");
        tank.tanks[0].restore(1234);
        var stack = tank.recoveryDrop();
        r.l.removeBlock(r.c, false);
        r.place(Kind.TANK, NORTH);
        r.unit().placed(player, stack);
        r.reload();
        var placed = r.unit();
        h.assertTrue(placed.tanks[0].amount() == 1234 && placed.review
                        && placed.getBlockState().getValue(FieldBlock.MEDIUM) == Petroleum.FIELD,
                "Lost tank or grade");
        var bad = FieldSave.save(placed, r.l.registryAccess(), false);
        bad.putString("grade", "unknown");
        FieldSave.load(placed, bad, r.l.registryAccess());
        h.assertTrue(placed.quarantine != null && FieldSave.save(placed, r.l.registryAccess(), true).equals(bad)
                        && placed.port(NORTH).drain(10, EXECUTE).isEmpty(),
                "Unknown liquid was substituted");
        h.succeed();
    }
}
