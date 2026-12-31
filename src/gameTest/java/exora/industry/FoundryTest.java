package exora.industry;

import static exora.industry.FoundryMachines.*;
import static exora.materials.FoundryMaterials.*;
import static net.minecraft.core.Direction.*;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.core.LoadedBlocks;
import exora.core.MachineMenu;
import exora.energy.BatteryBankEntity;
import exora.energy.ElectricalBlocks;
import exora.energy.PowerMeterEntity;
import exora.energy.UtilityBlocks;
import exora.industry.FoundryEntity.Status;
import exora.materials.ElectricalMaterials;
import exora.materials.WorkshopMaterials;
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
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoundryTest {
    @GameTest(template = "steam_works_rig")
    public static void reloadDefaultsAndMissingNames(GameTestHelper h) {
        var rig = new Works(h);
        for (var kind : FoundryKind.values()) {
            rig.place(rig.pos, kind.block(), NORTH);
            rig.reload();
            rig.reload();
            var tag = rig.machine().saveWithFullMetadata(rig.level.registryAccess());
            h.assertTrue(!tag.contains("Selection") && rig.machine().read(5) == 0, "Lost default on " + kind);
            for (String missing : new String[]{"test:removed", "minecraft:"}) {
                tag.putString("Selection", missing);
                rig.machine().loadWithComponents(tag, rig.level.registryAccess());
                rig.reload();
                h.assertTrue(rig.machine().read(5) == -1 && missing.equals(rig.machine()
                        .saveWithFullMetadata(rig.level.registryAccess()).getString("Selection")), "Rebound " + missing);
                rig.next();
                h.assertTrue(rig.machine().read(5) == 0, "Cannot reselect " + kind);
            }
        }
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 245)
    public static void paidHeatLatePortAndBothTrays(GameTestHelper h) {
        var rig = new Works(h);
        rig.build(rig.pos, NORTH, false);
        rig.feed(1);
        rig.menu().getSlot(3).set(STEEL_INGOT.toStack(61));
        h.assertTrue(rig.machine().signal() == 14 && rig.machine().status() == Status.OUTPUT
                && rig.power().receiveEnergy(24, false) == 0, "Partial space on A admitted work");
        rig.take(rig.pos.west(), 2, STEEL_INGOT, 61);
        rig.supply(39, 24);
        h.startSequence().thenExecuteAfter(41, () -> {
            h.assertTrue(rig.machine().read(1) == 936 && rig.machine().read(7) == 0, "Outage lost early heat");
            rig.place(rig.pos.west().above(), ITEM_PORT.get(), NORTH);
            rig.reload();
            h.assertTrue(rig.machine().read(4) == 0 && rig.machine().formed(), "Late recovery changed terms");
            rig.menu().getSlot(3).set(STEEL_INGOT.toStack(64));
            h.assertTrue(rig.machine().signal() == 15 && rig.power().receiveEnergy(24, false) == 0, "Blocked live A");
            rig.take(rig.pos.west(), 2, STEEL_INGOT, 64);
            rig.supply(161, 24);
        }).thenExecuteAfter(2, () -> {
            h.assertTrue(rig.machine().read(1) == 960 && rig.machine().status() == Status.WORKING, "Heating boundary");
        }).thenExecuteAfter(162, () -> {
            h.assertTrue(rig.accepted == 4800 && rig.machine().completedBatches() == 1 && rig.machine().signal() == 1
                    && rig.menu().getSlot(4).getItem().isEmpty(), "Unexpected secondary product or cost");
            rig.take(rig.pos.west(), 2, STEEL_INGOT, 4);
            h.assertTrue(rig.machine().signal() == 0 && rig.machine().read(4) == 1, "Next heat must recover slag");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void unloadedPortDoesNotRequestChunk(GameTestHelper helper) {
        var level = helper.getLevel();
        var start = helper.absolutePos(new BlockPos(1, 1, 1));
        var edge = start.east(15 - (start.getX() & 15));
        for (int i = 0; i < 128 && LoadedBlocks.loadedState(level, edge.east()) != null; i++)
            edge = edge.east(16);
        // Use a virtual footprint. No blocks are placed outside the fixture.
        helper.assertTrue(LoadedBlocks.loadedState(level, edge) != null
                && LoadedBlocks.loadedState(level, edge.east()) == null, "No chunk boundary in test area");
        var footprint = new FurnaceStructure(edge);
        helper.assertTrue(footprint.check(level, NORTH) == FurnaceStructure.UNLOADED + FurnacePlan.HATCH,
                "Cold edge was not reported as an unloaded fitting");
        LoadedBlocks.hasNeighborSignal(level, edge);
        helper.assertTrue(LoadedBlocks.loadedState(level, edge.east()) == null, "Probe loaded the missing chunk");
        helper.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 375)
    public static void meteredBankStopsAtReserveAndRestartsOnSixteen(GameTestHelper h) {
        var rig = new Works(h);
        rig.build(rig.pos, NORTH, true);
        var meterPos = rig.pos.north();
        var source = rig.pos.north(2);
        rig.place(meterPos, ElectricalBlocks.POWER_METER.get(), EAST);
        rig.place(source, UtilityBlocks.BANK.get(), WEST);
        var bank = (BatteryBankEntity) rig.level.getBlockEntity(source);
        var line = rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, source, NORTH);
        h.assertTrue(bank.control(1) && bank.neutralReserve() == 1600, "Level I reserve");
        for (int i = 1; i <= 26; i++)
            h.runAfterDelay(i, () -> h.assertTrue(line.receiveEnergy(64, false) == 64, "Initial charge"));
        h.startSequence().thenExecuteAfter(28, () -> {
            h.assertTrue(bank.stored() == 1664, "Level I charge");
            rig.feed(1);
        }).thenExecuteAfter(8, () -> {
            h.assertTrue(bank.stored() == 1600 && rig.machine().read(1) == 64 && rig.machine().read(7) == 0,
                    "Partial payment crossed reserve or failed to stop");
            // Supply only the remaining 4,736 FE. No replacement fuel or second payment.
            for (int i = 1; i <= 296; i++)
                h.runAfterDelay(i, () -> h.assertTrue(line.receiveEnergy(16, false) == 16, "Trickle input"));
        }).thenExecuteAfter(50, () -> {
            var meter = (PowerMeterEntity) rig.level.getBlockEntity(meterPos);
            h.assertTrue(meter.measured() == 16 && rig.machine().read(7) == 16 && rig.machine().read(1) > 64,
                    "Limited supply did not reach the furnace");
        }).thenExecuteAfter(255, () -> {
            h.assertTrue(bank.stored() == 1600 && rig.machine().completedBatches() == 1, "Incorrect reserve or count");
            rig.take(rig.pos.west(), 2, STEEL_INGOT, 4);
            rig.take(rig.pos.west().above(), 0, FURNACE_SLAG, 1);
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 470)
    public static void twoHeatsOnOneMeteredBurn(GameTestHelper helper) {
        var rig = new Works(helper);
        rig.build(rig.pos, NORTH, false);
        rig.place(rig.pos.north(), ElectricalBlocks.POWER_METER.get(), EAST);
        rig.place(rig.pos.north(2), ElectricalBlocks.COAL_GENERATOR.get(), NORTH);
        rig.feed(2);
        rig.put(rig.pos.north(2), 0, Items.COAL, 1);
        int[] paid = {0};
        helper.startSequence().thenExecuteAfter(40, () -> {
            var meter = (PowerMeterEntity) rig.level.getBlockEntity(rig.pos.north());
            helper.assertTrue(meter.measured() == 24 && rig.machine().read(1) > 0, "No metered control feed");
            rig.level.removeBlock(rig.pos.north(), false);
        }).thenExecuteAfter(3, () -> paid[0] = rig.machine().read(1)).thenExecuteAfter(15, () -> {
            helper.assertTrue(rig.machine().read(1) == paid[0] && (rig.machine().hearth() & Hearth.HOLD) != 0,
                    "Disconnected meter advanced the heat");
            rig.place(rig.pos.north(), ElectricalBlocks.POWER_METER.get(), EAST);
        }).thenExecuteAfter(380, () -> {
            rig.take(rig.pos.west(), 2, STEEL_INGOT.get(), 8);
            helper.assertTrue(rig.machine().completedBatches() == 2 && rig.machine().read(6) == 0
                    && rig.menu().getSlot(4).getItem().isEmpty(), "Unexpected heat, FE or unfitted slag");
            rig.reload();
            helper.assertTrue(rig.machine().completedBatches() == 2 && rig.menu().getSlot(3).getItem().isEmpty(),
                    "Batch counter or settled output lost through reload");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 300)
    public static void interruptionAndSlagBackpressure(GameTestHelper helper) {
        var rig = new Works(helper);
        rig.build(rig.pos, NORTH, true);
        var materials = rig.port(rig.pos.west(), UP);
        var slag = rig.port(rig.pos.west().above(), WEST);
        var hatch = rig.port(rig.pos.east(), EAST);
        helper.assertTrue(rig.port(rig.pos, UP) == null && !hatch.isItemValid(0, new ItemStack(Items.IRON_INGOT))
                && !materials.isItemValid(0, new ItemStack(Items.COAL)) && !slag.isItemValid(0, FURNACE_SLAG.toStack()),
                "Misrouted a furnace port");
        rig.put(rig.pos.west(), 0, Items.IRON_INGOT, 4);
        rig.put(rig.pos.west(), 1, Items.COAL, 1);
        helper.assertTrue(rig.machine().status() == Status.FUEL && rig.power().receiveEnergy(24, false) == 0,
                "Carbon alone satisfied heat");
        rig.put(rig.pos.east(), 0, Items.CHARCOAL, 1);
        var stale = rig.menu();
        stale.getSlot(4).set(new ItemStack(FURNACE_SLAG.get(), 64));
        helper.assertTrue(rig.machine().status() == Status.SLAG && rig.power().receiveEnergy(24, false) == 0,
                "Accepted work without slag space");
        helper.assertTrue(slag.extractItem(0, 64, false).getCount() == 64, "Wrong recovery output");
        helper.assertTrue(rig.power().receiveEnergy(100, true) == 24 && rig.power().receiveEnergy(100, false) == 24
                && rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, rig.pos, DOWN).receiveEnergy(1, false) == 0,
                "FE allowance shared incorrectly");
        helper.startSequence().thenExecuteAfter(5, () -> {
            helper.assertTrue(rig.machine().read(1) == 24 && materials.getStackInSlot(0).isEmpty()
                    && hatch.getStackInSlot(0).isEmpty(), "First FE did not reserve one batch");
            rig.set(rig.pos.south().above(), Blocks.AIR);
            helper.assertTrue(rig.machine().read(3) == 11 && rig.power().receiveEnergy(24, false) == 0
                    && !materials.insertItem(0, new ItemStack(Items.IRON_INGOT), false).isEmpty(), "Missing wall ignored");
            rig.set(rig.pos.south().above(), REFRACTORY_CASING.get());
            rig.set(rig.pos.west().above(), REFRACTORY_CASING.get());
            helper.assertTrue(rig.machine().status() == Status.REFIT, "Changed the reserved slag after removing outlet");
            rig.place(rig.pos.west().above(), ITEM_PORT.get(), NORTH);
            rig.set(rig.pos.north(), Blocks.REDSTONE_BLOCK);
            rig.reload();
            helper.assertTrue(!stale.stillValid(rig.player) && rig.machine().status() == Status.PAUSED
                    && rig.power().receiveEnergy(1, false) == 0, "Reload lost hold or kept stale menu");
            rig.set(rig.pos.north(), Blocks.AIR);
            rig.menu().getSlot(4).set(new ItemStack(FURNACE_SLAG.get(), 64));
            helper.assertTrue(rig.power().receiveEnergy(24, false) == 0 && rig.machine().status() == Status.SLAG,
                    "Resumed blocked heat");
        }).thenExecuteAfter(9, () -> {
            helper.assertTrue(rig.machine().read(1) == 24 && slag.extractItem(0, 64, false).getCount() == 64,
                    "Lost progress or port did not rebind");
            rig.supply(210, 24);
        }).thenExecuteAfter(219, () -> {
            helper.assertTrue(rig.machine().completedBatches() == 1 && rig.accepted == 4776, "Wrong resumed FE cost");
            rig.take(rig.pos.west(), 2, STEEL_INGOT.get(), 4);
            rig.take(rig.pos.west().above(), 0, FURNACE_SLAG.get(), 1);
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig")
    public static void rotatedFurnaceAndSharedWall(GameTestHelper helper) {
        var rig = new Works(helper);
        for (var front : new Direction[]{NORTH, SOUTH, EAST, WEST}) {
            rig.build(rig.pos, front, true);
            helper.assertTrue(rig.machine().formed(), "Could not form facing " + front);
            rig.place(rig.pos.relative(front.getClockWise()), FUEL_HATCH.get(), front.getOpposite());
            helper.assertTrue(rig.machine().read(3) == 1, "Backwards hatch accepted");
        }
        var second = rig.pos.east(2);
        rig.build(rig.pos, WEST, false);
        rig.build(second, EAST, false);
        helper.assertTrue(rig.machine().status() == Status.CONFLICT
                && ((FoundryEntity) rig.level.getBlockEntity(second)).status() == Status.CONFLICT, "Shared chamber wall");
        rig.set(second, Blocks.AIR);
        helper.assertTrue(rig.machine().formed(), "Controller claim persisted after removal");
        helper.succeed();
    }

    @GameTest(template = "steam_works_rig")
    public static void dismantleReturnsEscrowOnce(GameTestHelper helper) {
        var rig = new Works(helper);
        rig.build(rig.pos, NORTH, true);
        ItemStack iron = new ItemStack(Items.IRON_INGOT, 5);
        iron.set(DataComponents.CUSTOM_NAME, Component.literal("Lot D"));
        var port = rig.port(rig.pos.west(), UP);
        helper.assertTrue(port.insertItem(0, iron.copy(), false).isEmpty(), "Named input rejected");
        rig.put(rig.pos.west(), 1, Items.COAL, 1);
        rig.put(rig.pos.east(), 0, Items.CHARCOAL, 1);
        rig.power().receiveEnergy(12, false);
        helper.startSequence().thenExecuteAfter(4, () -> {
            rig.reload();
            rig.level.destroyBlock(rig.pos, false);
            var drops = rig.level.getEntitiesOfClass(ItemEntity.class, new AABB(rig.pos).inflate(1)).stream()
                    .map(ItemEntity::getItem).toList();
            helper.assertTrue(drops.stream().filter(s -> ItemStack.isSameItemSameComponents(s, iron))
                    .mapToInt(ItemStack::getCount).sum() == 5 && drops.stream().mapToInt(ItemStack::getCount).sum() == 6
                    && drops.stream().anyMatch(s -> s.is(Items.COAL)), "Escrow lost or heat refunded " + drops);
            helper.assertTrue(port.extractItem(2, 4, false).isEmpty() && !port.insertItem(0, iron, false).isEmpty(),
                    "Orphan port accessed stock");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", batch = "turning_reload")
    public static void latheSelectionRequiresLiveKeyAndInstance(GameTestHelper h) {
        var rig = new Works(h);
        rig.place(rig.pos, POWER_LATHE.get(), WEST);
        var menu = (AssemblyMenu) rig.menu();
        rig.player.containerMenu = menu;
        var manager = rig.level.getRecipeManager();
        var axis = FoundryRecipe.choices(manager, FoundryKind.LATHE).getLast().id();
        var quote = menu.selection().choose(axis);
        manager.replaceRecipes(java.util.List.copyOf(manager.getRecipes()));
        h.assertFalse(menu.apply(rig.player, quote) || menu.clickMenuButton(rig.player, 3), "Reload accepted stale index");
        var fresh = menu.selection().choose(axis);
        h.assertTrue(menu.apply(rig.player, fresh) && !menu.apply(rig.player, fresh), "Selection or replay");
        rig.reload();
        h.assertTrue(rig.machine().assemblyView().instance().equals(fresh.instance()) && rig.machine().read(5) == 1,
                "Reload discarded the endpoint or order");
        var retired = (AssemblyMenu) rig.menu();
        rig.player.containerMenu = retired;
        var previous = retired.selection();
        rig.level.removeBlock(rig.pos, false);
        rig.place(rig.pos, POWER_LATHE.get(), WEST);
        var replacement = (AssemblyMenu) rig.menu();
        rig.player.containerMenu = replacement;
        h.assertFalse(replacement.selection().instance().equals(previous.instance())
                || replacement.apply(rig.player, previous.choose(axis)) || retired.stillValid(rig.player),
                "Coordinate reuse admitted a retired request");
        var live = replacement.selection();
        var staleIdentity = new AssemblyMenu.Selection(live.menu(), live.session(), previous.instance(),
                live.revision(), java.util.Optional.of(axis));
        h.assertFalse(replacement.apply(rig.player, staleIdentity), "Replacement accepted an old station ID");
        h.assertTrue(replacement.apply(rig.player, live.choose(axis)), "Fresh selection rejected");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void turningClearsHubAndPartsAtCenter(GameTestHelper h) {
        for (int i = 0; i <= 1000; i++) {
            float t = i / 1000F;
            var rods = Turning.RODS.pose(t, true);
            var axle = Turning.AXLE.pose(t, true);
            h.assertTrue(rods.feed() >= 0 && rods.feed() <= 6 && axle.feed() >= 0 && axle.feed() <= 6,
                    "Carriage left the ways");
            if (rods.plunge() > 1.5F)
                h.assertTrue(rods.feed() == 3, "Parting blade off center");
            if (axle.feed() > 1.625F && axle.feed() < 4.375F)
                h.assertTrue(axle.plunge() == 0 && !axle.contact(), "Tool crossed the raised hub");
            if (t >= .88F)
                h.assertTrue(rods.plunge() == 0 && axle.plunge() == 0, "Rapid return in contact");
        }
        h.assertTrue(Turning.RODS.pose(.75F, true).contact() && Turning.AXLE.pose(.75F, true).contact()
                && !Turning.AXLE.pose(.45F, true).contact(), "Wrong contact windows");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 355)
    public static void bothLatheCutsUseActualPayments(GameTestHelper h) {
        var rig = new Works(h);
        rig.place(rig.pos, POWER_LATHE.get(), EAST);
        var sequence = h.startSequence();
        for (int rate : new int[]{48, 24}) for (boolean axle : new boolean[]{false, true}) {
            int cost = axle ? 2880 : 1920;
            int ticks = cost / rate;
            sequence.thenExecute(() -> {
                if (rig.machine().read(5) != (axle ? 1 : 0)) rig.next();
                rig.put(rig.pos, 0, STEEL_INGOT, 1);
                if (axle) rig.put(rig.pos, 1, WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY, 1);
                rig.accepted = 0;
                rig.supply(ticks - 1, rate);
            }).thenExecuteAfter(ticks + 1, () -> {
                var machine = rig.machine();
                h.assertTrue(machine.read(1) == cost - rate && machine.signal() == 0
                        && machine.getBlockState().getValue(FoundryBlock.CLAMPED)
                        && !machine.getBlockState().getValue(FoundryBlock.LIT), "Premature delivery or lost clamp");
                rig.supply(1, rate);
            }).thenExecuteAfter(3, () -> {
                h.assertTrue(rig.accepted == cost && !rig.machine().getBlockState().getValue(FoundryBlock.CLAMPED),
                        "Wrong cost or stuck jaws");
                rig.take(rig.pos, 0, axle ? DRIVEN_AXLE : STEEL_ROD, axle ? 1 : 2);
            });
        }
        sequence.thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 100)
    public static void latheStopsAtContactAndHoldsTheWholePair(GameTestHelper h) {
        var rig = new Works(h);
        rig.place(rig.pos, POWER_LATHE.get(), SOUTH);
        rig.put(rig.pos, 0, STEEL_INGOT, 1);
        rig.menu().getSlot(4).set(STEEL_ROD.toStack(63));
        h.assertTrue(rig.power().receiveEnergy(48, false) == 0 && rig.machine().status() == Status.OUTPUT,
                "One space admitted two rods");
        rig.take(rig.pos, 0, STEEL_ROD, 63);
        rig.supply(12, 48);
        h.startSequence().thenExecuteAfter(14, () -> {
            rig.set(rig.pos.east(), Blocks.REDSTONE_BLOCK);
            rig.reload();
            var client = new FoundryEntity(rig.pos, rig.machine().getBlockState());
            var registry = rig.level.registryAccess();
            client.handleUpdateTag(rig.machine().getUpdateTag(registry), registry);
            h.assertTrue(client.turning() == Turning.RODS && client.toolPose(0, true).contact()
                    && !client.cutting() && rig.machine().status() == Status.PAUSED, "Held contact");
            h.assertTrue(rig.power().receiveEnergy(48, false) == 0, "Spent through redstone");
        }).thenExecuteAfter(6, () -> {
            rig.set(rig.pos.east(), Blocks.AIR);
            h.assertTrue(rig.machine().read(1) == 576, "Advanced without payment");
            rig.menu().getSlot(4).set(STEEL_ROD.toStack(63));
            h.assertTrue(rig.power().receiveEnergy(48, false) == 0, "Active cut ignored full return");
            rig.take(rig.pos, 0, STEEL_ROD, 63);
            rig.supply(28, 48);
        }).thenExecuteAfter(31, () -> {
            rig.take(rig.pos, 0, STEEL_ROD, 2);
            h.assertTrue(rig.accepted == 1920 && rig.machine().completedBatches() == 1, "Contact recovery");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 420)
    public static void latheAndAllAssemblies(GameTestHelper helper) {
        var rig = new Works(helper);
        rig.place(rig.pos, POWER_LATHE.get(), NORTH);
        rig.put(rig.pos, 0, STEEL_INGOT.get(), 1);
        rig.supply(85, 24);
        helper.startSequence().thenExecuteAfter(12, () -> {
            helper.assertTrue(rig.machine().status() == Status.LIMITED && !rig.menu().clickMenuButton(rig.player, 3),
                    "Underfed lathe lost lock");
        }).thenExecuteAfter(76, () -> {
            rig.take(rig.pos, 0, STEEL_ROD.get(), 2);
            helper.assertTrue(rig.accepted == 1920, "Rod cost");
            rig.next();
            rig.put(rig.pos, 0, STEEL_INGOT.get(), 1);
            rig.put(rig.pos, 1, WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get(), 1);
            rig.supply(62, 48);
        }).thenExecuteAfter(66, () -> {
            rig.take(rig.pos, 0, DRIVEN_AXLE.get(), 1);
            rig.place(rig.pos, ASSEMBLY_BENCH.get(), NORTH);
            rig.put(rig.pos, 0, STEEL_ROD.get(), 4);
            rig.put(rig.pos, 1, WorkshopMaterials.IRON_PRESSED_PLATE.get(), 2);
            rig.supply(62, 48);
        }).thenExecuteAfter(65, () -> {
            rig.take(rig.pos, 0, STEEL_FRAME.get(), 1);
            var other = rig.operator();
            var peer = rig.machine().createMenu(2, other.getInventory(), other);
            other.containerMenu = peer;
            var stale = ((AssemblyMenu) peer).selection();
            rig.next();
            helper.assertFalse(((AssemblyMenu) peer).apply(other, stale.choose(
                    FoundryRecipe.choices(rig.level.getRecipeManager(), FoundryKind.BENCH).get(2).id())), "Stale selection advanced a second recipe");
            rig.put(rig.pos, 0, STEEL_ROD.get(), 1);
            rig.put(rig.pos, 1, WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get(), 1);
            rig.put(rig.pos, 2, WorkshopMaterials.IRON_PRESSED_PLATE.get(), 1);
            rig.put(rig.pos, 3, ElectricalMaterials.COPPER_WIRE.get(), 2);
            rig.supply(82, 48);
        }).thenExecuteAfter(86, () -> {
            var other = rig.operator();
            var peer = rig.machine().createMenu(2, other.getInventory(), other);
            other.containerMenu = peer;
            var first = rig.menu();
            rig.player.containerMenu = first;
            helper.assertTrue(first.quickMoveStack(rig.player, 4).is(LINEAR_ACTUATOR.get())
                    && peer.quickMoveStack(other, 4).isEmpty(), "Duplicate collection or missing actuator");
            rig.next();
            rig.put(rig.pos, 0, ElectricalMaterials.BASIC_CIRCUIT.get(), 1);
            rig.put(rig.pos, 1, ElectricalMaterials.CONTROL_RELAY.get(), 1);
            rig.put(rig.pos, 2, ElectricalMaterials.COPPER_WIRE.get(), 2);
            rig.put(rig.pos, 3, STEEL_INGOT.get(), 1);
            rig.supply(62, 48);
        }).thenExecuteAfter(67, () -> {
            rig.take(rig.pos, 0, CONTROL_ASSEMBLY.get(), 1);
            helper.assertTrue(rig.accepted == 14400, "Wrong total FE cost " + rig.accepted);
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 450)
    public static void heatToDrivetrain(GameTestHelper h) {
        var rig = new Works(h);
        rig.build(rig.pos, NORTH, false);
        rig.feed(1);
        rig.supply(200, 24);
        var parts = new java.util.ArrayList<ItemStack>();
        h.startSequence().thenExecuteAfter(204, () -> {
            var steel = rig.port(rig.pos.west(), DOWN).extractItem(2, 4, false);
            h.assertTrue(ItemStack.matches(steel, STEEL_INGOT.toStack(4)), "Heat failed");
            parts.add(steel);
            rig.place(rig.pos, POWER_LATHE.get(), SOUTH);
            h.assertTrue(rig.port(rig.pos, UP).insertItem(0, steel.split(1), false).isEmpty(), "Rod blank");
            rig.supply(40, 48);
        }).thenExecuteAfter(43, () -> {
            var pair = rig.port(rig.pos, NORTH).extractItem(0, 2, false);
            h.assertTrue(ItemStack.matches(pair, STEEL_ROD.toStack(2)), "Not a pair");
            parts.add(pair);
            rig.next();
            h.assertTrue(rig.port(rig.pos, UP).insertItem(0, parts.getFirst().split(1), false).isEmpty(), "Axle blank");
            rig.put(rig.pos, 1, WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY, 1);
            rig.supply(60, 48);
        }).thenExecuteAfter(63, () -> {
            var axle = rig.port(rig.pos, DOWN).extractItem(0, 1, false);
            h.assertTrue(axle.is(DRIVEN_AXLE), "No axle");
            rig.place(rig.pos, ASSEMBLY_BENCH.get(), SOUTH);
            var menu = (AssemblyMenu) rig.menu();
            rig.player.containerMenu = menu;
            var key = FoundryRecipe.choices(rig.level.getRecipeManager(), FoundryKind.BENCH).stream()
                    .filter(r -> r.value().result().is(DRIVETRAIN_ASSEMBLY)).findFirst().orElseThrow().id();
            h.assertTrue(menu.apply(rig.player, menu.selection().choose(key)), "Drive selection");
            var feed = rig.port(rig.pos, UP);
            h.assertTrue(feed.insertItem(0, axle, false).isEmpty()
                    && feed.insertItem(3, parts.getLast().split(1), false).isEmpty(), "Machined parts rejected");
            rig.put(rig.pos, 1, ElectricalMaterials.ELECTRIC_MOTOR, 1);
            rig.put(rig.pos, 2, ElectricalMaterials.WOUND_COIL, 1);
            rig.supply(100, 48);
        }).thenExecuteAfter(103, () -> {
            rig.take(rig.pos, 0, DRIVETRAIN_ASSEMBLY, 1);
            h.assertTrue(rig.accepted == 14400 && parts.getFirst().getCount() == 2
                    && parts.getLast().getCount() == 1, "Lost stock or power");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 155)
    public static void drivetrainWaitsForOutput(GameTestHelper helper) {
        var rig = new Works(helper);
        rig.place(rig.pos, ASSEMBLY_BENCH.get(), SOUTH);
        var choices = FoundryRecipe.choices(rig.level.getRecipeManager(), FoundryKind.BENCH);
        var selector = rig.menu();
        for (int i = 0; i < choices.size(); i++) {
            int index = selector.value(5);
            if (choices.get(index).value().result().is(DRIVETRAIN_ASSEMBLY.get())) break;
            rig.player.containerMenu = selector;
            var assembly = (AssemblyMenu) selector;
            helper.assertTrue(assembly.apply(rig.player, assembly.selection().choose(
                    choices.get(Math.floorMod(index - 1, choices.size())).id())), "Reverse selector");
        }
        rig.put(rig.pos, 0, DRIVEN_AXLE.get(), 1);
        rig.put(rig.pos, 1, ElectricalMaterials.ELECTRIC_MOTOR.get(), 1);
        rig.put(rig.pos, 2, ElectricalMaterials.WOUND_COIL.get(), 1);
        rig.put(rig.pos, 3, STEEL_ROD.get(), 1);
        rig.supply(20, 48);
        helper.startSequence().thenExecuteAfter(25, () -> {
            rig.reload();
            rig.menu().getSlot(4).set(new ItemStack(Items.DIRT));
            helper.assertTrue(rig.machine().status() == Status.OUTPUT && rig.power().receiveEnergy(48, true) == 0,
                    "Output obstruction ignored");
            helper.assertTrue(rig.port(rig.pos, NORTH).extractItem(0, 1, false).is(Items.DIRT), "Rear extraction");
            rig.supply(85, 48);
        }).thenExecuteAfter(90, () -> {
            rig.take(rig.pos, 0, DRIVETRAIN_ASSEMBLY.get(), 1);
            helper.assertTrue(rig.accepted == 4800, "Wrong drivetrain cost");
        }).thenSucceed();
    }

    private static final class Works {
        final GameTestHelper helper;
        final ServerLevel level;
        final BlockPos pos;
        final FakePlayer player;
        int accepted;

        Works(GameTestHelper helper) {
            this.helper = helper;
            level = helper.getLevel();
            pos = helper.absolutePos(new BlockPos(3, 2, 3));
            player = operator();
        }

        FakePlayer operator() {
            var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "Smith"));
            player.setPos(Vec3.atCenterOf(pos));
            return player;
        }

        void build(BlockPos base, Direction front, boolean capture) {
            var left = base.relative(front.getClockWise());
            var right = base.relative(front.getCounterClockWise());
            place(base, FURNACE_CONTROLLER.get(), front);
            place(left, FUEL_HATCH.get(), front);
            place(right, ITEM_PORT.get(), front);
            for (var p : new BlockPos[]{left, base, right}) {
                set(p.above(), REFRACTORY_CASING.get());
                set(p.relative(front.getOpposite()), REFRACTORY_CASING.get());
                set(p.relative(front.getOpposite()).above(), REFRACTORY_CASING.get());
            }
            if (capture) place(right.above(), ITEM_PORT.get(), front);
        }

        void feed(int count) {
            put(pos.west(), 0, Items.IRON_INGOT, count * 4);
            put(pos.west(), 1, Items.CHARCOAL, count);
            put(pos.east(), 0, Items.COAL, count);
        }

        void set(BlockPos spot, Block block) { level.setBlockAndUpdate(spot, block.defaultBlockState()); }
        void place(BlockPos spot, Block block, Direction front) {
            level.setBlockAndUpdate(spot, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, front));
        }
        IItemHandler port(BlockPos spot, Direction side) { return level.getCapability(Capabilities.ItemHandler.BLOCK, spot, side); }
        IEnergyStorage power() { return level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, UP); }
        FoundryEntity machine() { return (FoundryEntity) level.getBlockEntity(pos); }
        MachineMenu menu() { return machine().createMenu(1, player.getInventory(), player); }
        void next() {
            var menu = menu();
            if (menu instanceof AssemblyMenu assembly) {
                player.containerMenu = assembly;
                var choices = FoundryRecipe.choices(level.getRecipeManager(), machine().kind());
                helper.assertTrue(assembly.apply(player, assembly.selection().choose(
                        choices.get((menu.value(5) + 1) % choices.size()).id())), "Assembly selection rejected");
            } else helper.assertTrue(menu.clickMenuButton(player, 2 * (menu.value(5) + 1) + 1), "Selection rejected");
        }
        void put(BlockPos spot, int slot, ItemLike item, int n) {
            var port = port(spot, UP);
            helper.assertTrue(port.insertItem(slot, new ItemStack(item, n), false).isEmpty()
                    && port.extractItem(slot, 1, true).isEmpty(), "Wrong feed for " + item);
        }
        void take(BlockPos spot, int slot, ItemLike item, int n) {
            var port = port(spot, DOWN);
            var result = port.extractItem(slot, 64, false);
            helper.assertTrue(ItemStack.matches(result, new ItemStack(item, n))
                    && port.extractItem(slot, 1, false).isEmpty(), "Wrong settlement for " + item + " got " + result);
        }
        void supply(int ticks, int amount) {
            for (int i = 1; i <= ticks; i++)
                helper.runAfterDelay(i, () -> accepted += power().receiveEnergy(amount, false));
        }
        void reload() {
            var tag = machine().saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess()));
        }
    }
}
