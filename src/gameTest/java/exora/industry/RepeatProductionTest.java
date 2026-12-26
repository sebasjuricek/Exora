package exora.industry;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.core.MachineMenu;
import exora.energy.CoalGeneratorEntity;
import exora.energy.ElectricalBlocks;
import exora.energy.PowerMeterEntity;
import exora.energy.SupplyBlock;
import exora.materials.ElectricalMaterials;
import exora.equipment.EngineerEquipment;
import exora.equipment.ElectricalEquipment;
import exora.energy.UtilityBlocks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import exora.materials.WorkshopMaterials;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RepeatProductionTest {
    @GameTest(template = "empty", timeoutTicks = 760)
    public static void repeatProductionFromWorkshopStock(GameTestHelper helper) {
        var rig = new Rig(helper);
        var iron = WorkshopMaterials.IRON_PRESSED_PLATE.get();
        var copper = WorkshopMaterials.COPPER_PRESSED_PLATE.get();
        var ceramic = ElectricalMaterials.CERAMIC_INSULATOR.get();
        var wire = ElectricalMaterials.COPPER_WIRE.get();
        var shaft = WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get();
        var jacket = ElectricalMaterials.INSULATED_CABLE.get();
        var strip = ElectricalMaterials.CONTACT_STRIP.get();
        var contact = ElectricalMaterials.ELECTRICAL_CONTACT.get();
        var coil = ElectricalMaterials.WOUND_COIL.get();
        var formedCase = ElectricalMaterials.FORMED_CASE.get();
        var circuit = ElectricalMaterials.BASIC_CIRCUIT.get();

        rig.craft(3, List.of(ceramic, wire, ceramic, iron, shaft, iron, iron, Items.FURNACE, iron), ElectricalBlocks.COAL_GENERATOR.asItem(), 1);
        rig.craft(3, List.of(Items.AIR, Items.GLASS, Items.AIR, wire, Items.REDSTONE, ceramic, Items.AIR, iron, Items.AIR),
                ElectricalBlocks.POWER_METER.asItem(), 1);
        rig.craft(3, List.of(ceramic, wire, ceramic, iron, Items.FURNACE, iron, Items.AIR, wire, Items.AIR),
                ProductionMachines.ELECTRIC_FURNACE.asItem(), 1);
        rig.place(rig.source, ElectricalBlocks.COAL_GENERATOR.get(), Direction.WEST);
        rig.place(rig.meter, ElectricalBlocks.POWER_METER.get(), Direction.NORTH);
        rig.set(rig.junction, ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        rig.place(rig.east, ElectricalMachines.ELECTRIC_PRESS.get(), Direction.EAST);
        rig.place(rig.north, ProductionMachines.ELECTRIC_FURNACE.get(), Direction.NORTH);
        rig.insert(rig.source, 0, Items.COAL, 2);
        rig.insert(rig.east, 0, copper, 2);
        rig.insert(rig.north, 0, Items.CLAY_BALL, 1);

        helper.startSequence().thenExecuteAfter(160, () -> {
            rig.take(rig.north, Items.BRICK, 1);
            rig.take(rig.east, strip, 4);
            rig.craft(3, List.of(ceramic, strip, ceramic, iron, shaft, iron, Items.AIR, jacket, Items.AIR),
                    ProductionMachines.WIRE_MILL.asItem(), 1);
            rig.craft(3, List.of(ceramic, Items.PAPER, ceramic, wire, strip, wire, Items.AIR, iron, Items.AIR),
                    ProductionMachines.ELECTRONICS_WORKBENCH.asItem(), 1);
            rig.place(rig.south, ProductionMachines.WIRE_MILL.get(), Direction.SOUTH);
            rig.place(rig.north, ProductionMachines.ELECTRONICS_WORKBENCH.get(), Direction.NORTH);
            rig.insert(rig.south, 0, copper, 2);
            rig.insert(rig.east, 0, iron, 2);
            rig.insert(rig.east, 1, Items.IRON_NUGGET, 2);
        }).thenExecuteAfter(155, () -> {
            rig.take(rig.south, wire, 12);
            rig.take(rig.east, formedCase, 2);
            rig.craft(3, List.of(jacket, jacket, copper, ceramic, formedCase, Items.AIR), ElectricalBlocks.REINFORCED_CABLE.asItem(), 4);
            rig.set(rig.junction, ElectricalBlocks.REINFORCED_CABLE.get().defaultBlockState());
            rig.select("electrical_contact");
            rig.insert(rig.north, 0, strip, 2);
            rig.insert(rig.north, 1, wire, 2);
        }).thenExecuteAfter(44, () -> {
            rig.take(rig.north, contact, 4);
            rig.select("wound_coil");
            rig.insert(rig.north, 0, wire, 4);
            rig.insert(rig.north, 1, Items.IRON_NUGGET, 2);
        }).thenExecuteAfter(64, () -> {
            rig.take(rig.north, coil, 2);
            rig.craft(3, List.of(coil, shaft, formedCase), ElectricalMaterials.ELECTRIC_MOTOR.get(), 1);
            rig.select("basic_circuit");
            rig.insert(rig.north, 0, ceramic, 1);
            rig.insert(rig.north, 1, wire, 1);
            rig.insert(rig.north, 2, contact, 1);
            rig.insert(rig.north, 3, Items.REDSTONE, 1);
        }).thenExecuteAfter(54, () -> {
            rig.take(rig.north, circuit, 1);
            rig.select("control_relay");
            rig.insert(rig.north, 0, circuit, 1);
            rig.insert(rig.north, 1, coil, 1);
            rig.insert(rig.north, 2, contact, 1);
        }).thenExecuteAfter(84, () -> {
            rig.take(rig.north, ElectricalMaterials.CONTROL_RELAY.get(), 1);
            rig.select("capacitor");
            rig.insert(rig.north, 0, ceramic, 1);
            rig.insert(rig.north, 1, contact, 1);
            rig.insert(rig.north, 2, wire, 1);
        }).thenExecuteAfter(44, () -> {
            rig.take(rig.north, ElectricalMaterials.CAPACITOR.get(), 1);
            rig.select("fuse_cartridge");
            rig.insert(rig.north, 0, ceramic, 1);
            rig.insert(rig.north, 1, contact, 1);
            rig.insert(rig.north, 2, Items.REDSTONE, 1);
            rig.insert(rig.north, 3, Items.IRON_NUGGET, 1);
        }).thenExecuteAfter(36, () -> {
            rig.take(rig.north, ElectricalMaterials.FUSE_CARTRIDGE.get(), 1);
            helper.assertTrue(rig.production(rig.north).needed() == 0 && rig.production(rig.north).stored() == 0,
                    "Finished assembly kept a job or hidden FE");
            rig.take(rig.source, ElectricalMaterials.ASH.get(), 1);
            int generated = (2 * CoalGeneratorEntity.BURN_TICKS - rig.generator().burnRemaining()) * CoalGeneratorEntity.RATE;
            helper.assertTrue(generated - rig.generator().stored() == 10400,
                    "The recipe chain spent a different amount of FE from the generator debit");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 740)
    public static void generatorBurnAndHoppersSurviveReload(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.source, ElectricalBlocks.COAL_GENERATOR.get(), Direction.WEST);
        rig.place(rig.meter, ElectricalBlocks.POWER_METER.get(), Direction.NORTH);
        rig.place(rig.junction, ProductionMachines.ELECTRIC_FURNACE.get(), Direction.EAST);
        rig.set(rig.source.above(), Blocks.HOPPER.defaultBlockState());
        rig.set(rig.source.below(), Blocks.HOPPER.defaultBlockState());
        rig.set(rig.junction.above(), Blocks.HOPPER.defaultBlockState());
        rig.set(rig.junction.below(), Blocks.HOPPER.defaultBlockState());
        rig.hopper(rig.source.above()).setItem(0, new ItemStack(Items.CHARCOAL));
        rig.hopper(rig.junction.above()).setItem(0, new ItemStack(Items.CLAY_BALL, 12));
        helper.assertTrue(rig.power(rig.source, Direction.WEST) == null && rig.power(rig.junction, Direction.UP) == null,
                "Unexpected energy capability on a non-terminal side");
        int[] saved = new int[2];
        helper.startSequence().thenExecuteAfter(125, () -> {
            helper.assertTrue(rig.generator().burnRemaining() > 0 && rig.generator().burnRemaining() < CoalGeneratorEntity.BURN_TICKS
                    && rig.meter().measured() == 20, "Furnace did not demand its rated 20 FE/t through the meter");
            rig.set(rig.source.south(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            saved[0] = rig.generator().burnRemaining();
            saved[1] = rig.generator().stored();
            rig.reload(rig.source);
            rig.reload(rig.junction);
        }).thenExecuteAfter(30, () -> {
            helper.assertTrue(rig.generator().burnRemaining() == saved[0] && rig.generator().stored() == saved[1]
                    && rig.generator().condition() == CoalGeneratorEntity.Condition.PAUSED,
                    "Paused generator lost its burn or reserve across reload");
            helper.assertTrue(rig.meter().measured() == 0 && rig.meter().averageTenths() == 0 && rig.meter().lastReading() > 0,
                    "The meter retained live flow on an idle line or forgot its last reading");
            rig.set(rig.source.south(), Blocks.AIR.defaultBlockState());
        }).thenExecuteAfter(407, () -> {
            helper.assertTrue(rig.hopper(rig.source.below()).countItem(ElectricalMaterials.ASH.get()) == 1,
                    "One full burn did not settle exactly one ash into the lower hopper");
            helper.assertTrue(rig.hopper(rig.junction.below()).countItem(Items.BRICK) == 12
                    && rig.generator().stored() == 0 && rig.generator().burnRemaining() == 0,
                    "One charcoal did not yield exactly 12 smelts and zero leftover FE");
            var menu = rig.generator().createMenu(0, rig.player.getInventory(), rig.player);
            menu.getSlot(1).set(new ItemStack(ElectricalMaterials.ASH.get(), 64));
            rig.set(rig.source.below(), Blocks.AIR.defaultBlockState());
            rig.insert(rig.source, 0, Items.COAL, 1);
        }).thenExecuteAfter(8, () -> {
            helper.assertTrue(rig.generator().condition() == CoalGeneratorEntity.Condition.ASH_BLOCKED
                    && rig.generator().burnRemaining() == 0 && rig.generator().stored() == 0,
                    "Blocked ash allowed the next fuel to ignite");
            rig.take(rig.source, ElectricalMaterials.ASH.get(), 64);
        }).thenExecuteAfter(135, () -> {
            helper.assertTrue(rig.generator().stored() == CoalGeneratorEntity.CAPACITY
                    && rig.generator().burnRemaining() == 300, "Full reserve did not pause coal use");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void mixedRoutesAndMeterShareCommittedRate(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.source, ElectricalBlocks.POWER_METER.get(), Direction.NORTH);
        rig.set(rig.meter, ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        rig.set(rig.junction, ElectricalBlocks.REINFORCED_CABLE.get().defaultBlockState());
        rig.place(rig.east, ElectricalMachines.ELECTRIC_PRESS.get(), Direction.EAST);
        rig.place(rig.north, ProductionMachines.ELECTRIC_FURNACE.get(), Direction.NORTH);
        rig.place(rig.south, ProductionMachines.WIRE_MILL.get(), Direction.SOUTH);
        rig.insert(rig.east, 0, WorkshopMaterials.COPPER_METAL_BLANK.get(), 1);
        rig.insert(rig.north, 0, Items.CLAY_BALL, 1);
        rig.insert(rig.south, 0, WorkshopMaterials.COPPER_PRESSED_PLATE.get(), 1);
        var inlet = rig.power(rig.source, Direction.WEST);
        var meter = (PowerMeterEntity) rig.level.getBlockEntity(rig.source);

        helper.assertTrue(rig.power(rig.source, Direction.SOUTH) == null && rig.power(rig.source, Direction.UP) == null,
                "Meter connected across a blind face");
        int simulated = inlet.receiveEnergy(128, true);
        helper.assertTrue(simulated > 0 && meter.lastReading() == 0 && inlet.getEnergyStored() == 0,
                "Simulation changed the line or lost sided access");
        int first = inlet.receiveEnergy(simulated, false);
        int second = inlet.receiveEnergy(128, false);
        helper.assertTrue(first + second == 32 && inlet.receiveEnergy(128, false) == 0,
                "Local section did not share its 32 FE/t across mixed branches");
        rig.set(rig.meter, Blocks.AIR.defaultBlockState());
        helper.assertTrue(inlet.receiveEnergy(128, false) == 0, "A split still transferred FE");
        rig.set(rig.meter, ElectricalBlocks.REINFORCED_CABLE.get().defaultBlockState());
        int total = first + second;
        for (int i = 0; i < 3; i++) total += inlet.receiveEnergy(128, false);
        helper.assertTrue(total == 52 && meter.lastReading() == 52 && meter.direction() == -1,
                "Reinforced route did not deliver 52 FE to its three loads or meter reported the wrong flow");
        var press = (ElectricPressEntity) rig.level.getBlockEntity(rig.east);
        helper.assertTrue(press.stored() + rig.production(rig.north).stored() + rig.production(rig.south).stored() == total,
                "The meter or branch lost FE");
        rig.reload(rig.source);
        helper.assertTrue(((PowerMeterEntity) rig.level.getBlockEntity(rig.source)).lastReading() == 52,
                "The meter lost its diagnostic reading after reload");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mixedMeterFlowIsGrossAndExpires(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.meter, ElectricalBlocks.POWER_METER.get(), Direction.NORTH);
        rig.place(rig.source, ProductionMachines.ELECTRIC_FURNACE.get(), Direction.WEST);
        rig.place(rig.junction, ProductionMachines.WIRE_MILL.get(), Direction.EAST);
        rig.insert(rig.source, 0, Items.CLAY_BALL, 1);
        rig.insert(rig.junction, 0, WorkshopMaterials.COPPER_PRESSED_PLATE.get(), 1);
        var left = rig.power(rig.meter, Direction.WEST);
        var right = rig.power(rig.meter, Direction.EAST);
        helper.assertTrue(left.receiveEnergy(6, false) == 6 && right.receiveEnergy(14, false) == 14,
                "Competing transfers did not commit");
        var meter = rig.meter();
        helper.assertTrue(meter.direction() == 0 && meter.lastReading() == 20, "Mixed flow was netted");
        helper.runAfterDelay(2, () -> helper.assertTrue(meter.averageTenths() == 10, "Wrong rolling sample"));
        helper.runAfterDelay(23, () -> {
            helper.assertTrue(meter.averageTenths() == 0 && meter.measured() == 0 && meter.peakReading() == 20,
                    "Meter live window or retained peak is wrong");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void withdrawnAssemblyRequiresExplicitReselection(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.north, ProductionMachines.ELECTRONICS_WORKBENCH.get(), Direction.NORTH);
        var bench = rig.production(rig.north);
        var choices = ProductionRecipe.workbenchRecipes(rig.level.getRecipeManager());
        var first = choices.getFirst().value();
        var feed = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.north, Direction.UP);
        var stock = first.parts().getFirst().examples().getFirst();
        helper.assertTrue(feed.insertItem(0, stock, true).isEmpty()
                && !bench.saveWithoutMetadata(rig.level.registryAccess()).contains("Selection"), "Simulation pinned a recipe");
        helper.assertTrue(feed.insertItem(0, stock, false).isEmpty(), "Default stock rejected");
        var tag = bench.saveWithoutMetadata(rig.level.registryAccess());
        helper.assertTrue(choices.getFirst().id().toString().equals(tag.getString("Selection")),
                "Default selection did not follow the stock into the save");
        tag.putString("Selection", "pack:withdrawn");
        bench.loadWithComponents(tag, rig.level.registryAccess());
        var menu = bench.createMenu(3, rig.player.getInventory(), rig.player);
        for (int i = 1; i < first.parts().size(); i++)
            menu.getSlot(i).set(first.parts().get(i).examples().getFirst());
        var power = rig.power(rig.north, Direction.SOUTH);
        helper.assertTrue(power.receiveEnergy(16, false) == 0 && menu.value(5) == choices.size(),
                "Removed recipe silently switched to the first match");
        int next = 2 * menu.value(5) + 1;
        helper.assertTrue(menu.clickMenuButton(rig.player, next) && menu.value(5) == 0
                && !menu.clickMenuButton(rig.player, next) && power.receiveEnergy(16, true) == 16,
                "Could not recover selection or replayed a stale click");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void cachedManufacturingPortsAndNamedAsh(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.source, ElectricalBlocks.COAL_GENERATOR.get(), Direction.WEST);
        rig.place(rig.north, ProductionMachines.ELECTRIC_FURNACE.get(), Direction.NORTH);
        rig.insert(rig.source, 0, Items.CHARCOAL, 1);
        rig.insert(rig.north, 0, Items.CLAY_BALL, 1);
        var oldPower = rig.power(rig.north, Direction.SOUTH);
        rig.place(rig.north, ProductionMachines.ELECTRIC_FURNACE.get(), Direction.EAST);
        helper.assertTrue(oldPower.receiveEnergy(20, false) == 0
                && rig.power(rig.north, Direction.WEST).receiveEnergy(20, false) == 20, "Rotated power port");
        var menu = rig.generator().createMenu(0, rig.player.getInventory(), rig.player);
        var named = ElectricalMaterials.ASH.toStack();
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Reference"));
        menu.getSlot(1).set(named);
        var ash = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.source, Direction.DOWN);
        var feed = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.north, Direction.UP);
        helper.assertTrue(ash.extractItem(0, -1, false).isEmpty() && ItemStack.matches(named, ash.getStackInSlot(0)),
                "Invalid extraction mutated ash");
        helper.runAfterDelay(4, () -> {
            helper.assertTrue(rig.generator().condition() == CoalGeneratorEntity.Condition.ASH_BLOCKED
                    && rig.generator().burnRemaining() == 0, "Different ash components allowed a burn");
            rig.reload(rig.source);
            rig.reload(rig.north);
            helper.assertTrue(ash.extractItem(0, 1, false).isEmpty()
                    && !feed.insertItem(0, new ItemStack(Items.CLAY_BALL), false).isEmpty(), "Stale item ports");
            rig.take(rig.source, ElectricalMaterials.ASH.get(), 1);
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 85)
    public static void benchReservationRetriesWithTwoViewers(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.north, ProductionMachines.ELECTRONICS_WORKBENCH.get(), Direction.NORTH);
        rig.select("wound_coil");
        var wire = ElectricalMaterials.COPPER_WIRE.get();
        var coil = ElectricalMaterials.WOUND_COIL.get();
        rig.insert(rig.north, 0, wire, 4);
        rig.insert(rig.north, 1, Items.IRON_NUGGET, 2);
        var bench = rig.production(rig.north);
        var peer = new FakePlayer(rig.level, new GameProfile(UUID.randomUUID(), "BenchPeer"));
        peer.setPos(Vec3.atCenterOf(rig.north));
        var peerMenu = bench.createMenu(2, peer.getInventory(), peer);
        peerMenu.getSlot(4).set(new ItemStack(Items.STICK));
        var power = rig.power(rig.north, Direction.SOUTH);
        helper.assertTrue(power.receiveEnergy(16, true) == 0 && bench.needed() == 0,
                "Incompatible output failed to backpressure before reservation");
        rig.take(rig.north, Items.STICK, 1);
        helper.assertTrue(power.receiveEnergy(64, true) == 16 && power.receiveEnergy(64, false) == 16
                && power.receiveEnergy(64, false) == 0, "Simulated or real bench transfer violated the rear 16 FE/t rate");
        helper.startSequence().thenExecuteAfter(4, () -> {
            helper.assertTrue(bench.spent() == 16 && peerMenu.getSlot(0).getItem().getCount() == 2,
                    "The order failed to reserve component counts exactly once");
            helper.assertTrue(!peerMenu.clickMenuButton(peer, peerMenu.value(5) * 2 + 1),
                    "A peer changed the recipe during the job");
            rig.reload(rig.north);
            helper.assertTrue(!peerMenu.stillValid(peer), "Replacing the entity left the old menu operable");
            rig.set(rig.north.west(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            for (int t = 1; t <= 31; t++) helper.runAfterDelay(t, () -> rig.power(rig.north, Direction.SOUTH).receiveEnergy(16, false));
        }).thenExecuteAfter(36, () -> {
            rig.take(rig.north, coil, 1);
            var replacement = rig.production(rig.north);
            helper.assertTrue(replacement.spent() == 0 && replacement.needed() == 0
                    && replacement.condition() == ElectricPressEntity.Condition.PAUSED,
                    "Interrupted assembly did not commit once or redstone allowed a second order");
            helper.assertTrue(replacement.createMenu(3, rig.player.getInventory(), rig.player).getSlot(0).getItem().getCount() == 2,
                    "The next order lost queued components");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void twoPlatePressReservationSurvivesDismantling(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.north, ElectricalMachines.ELECTRIC_PRESS.get(), Direction.NORTH);
        var plate = WorkshopMaterials.IRON_PRESSED_PLATE.get();
        var strip = ElectricalMaterials.CONTACT_STRIP.get();
        rig.insert(rig.north, 0, plate, 3);
        rig.insert(rig.north, 1, strip, 1);
        helper.assertTrue(rig.power(rig.north, Direction.SOUTH).receiveEnergy(16, false) == 16,
                "Press refused the first 16 FE");
        helper.startSequence().thenExecuteAfter(4, () -> {
            var press = (ElectricPressEntity) rig.level.getBlockEntity(rig.north);
            helper.assertTrue(press.spent() == 16 && press.slots().getStackInSlot(0).getCount() == 1, "Press reservation");
            rig.reload(rig.north);
            rig.level.destroyBlock(rig.north, false);
            var drops = rig.level.getEntitiesOfClass(ItemEntity.class, new AABB(rig.north).inflate(2))
                    .stream().map(ItemEntity::getItem).toList();
            helper.assertTrue(drops.stream().filter(s -> s.is(plate)).mapToInt(ItemStack::getCount).sum() == 3
                    && drops.stream().filter(s -> s.is(strip)).mapToInt(ItemStack::getCount).sum() == 1,
                    "Press failed to return reserved and queued fittings");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 90)
    public static void namedToolOverhaulSurvivesReloadAndBlockedOutput(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.north, ProductionMachines.ELECTRONICS_WORKBENCH.get(), Direction.NORTH);
        rig.select("equipment_service");
        var feed = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.north, Direction.UP);
        var pick = EngineerEquipment.PIECES.getFirst().toStack();
        helper.assertFalse(feed.insertItem(0, pick, false).isEmpty(), "Bench took a full-condition piece");
        pick.set(ElectricalEquipment.WEAR.get(), 307);
        pick.set(ElectricalEquipment.CHARGE.get(), 2761);
        pick.set(DataComponents.CUSTOM_NAME, Component.literal("North tunnel"));
        pick.enchant(rig.level.registryAccess().holderOrThrow(Enchantments.EFFICIENCY), 3);
        var expected = pick.copy();
        expected.set(ElectricalEquipment.WEAR.get(), 0);
        helper.assertTrue(feed.insertItem(0, pick, false).isEmpty(), "Worn equipment rejected");
        rig.insert(rig.north, 1, ElectricalMaterials.CONTACT_STRIP.get(), 1);
        rig.insert(rig.north, 2, WorkshopMaterials.IRON_PRESSED_PLATE.get(), 1);
        var bench = rig.production(rig.north);
        var menu = bench.createMenu(1, rig.player.getInventory(), rig.player);
        menu.getSlot(4).set(new ItemStack(Items.STICK));
        var power = rig.power(rig.north, Direction.SOUTH);
        helper.assertTrue(power.receiveEnergy(16, false) == 0 && menu.getSlot(0).hasItem(), "Blocked output consumed supplies");
        rig.take(rig.north, Items.STICK, 1);
        helper.assertTrue(power.receiveEnergy(16, false) == 16, "Unblocked service bench refused the first 16 FE");
        helper.startSequence().thenExecuteAfter(4, () -> {
            helper.assertTrue(bench.spent() == 16 && bench.needed() == 640 && !menu.getSlot(0).hasItem(), "Service reservation");
            rig.reload(rig.north);
            helper.assertFalse(menu.stillValid(rig.player), "Stale bench still valid");
            var reopened = rig.production(rig.north).createMenu(2, rig.player.getInventory(), rig.player);
            reopened.getSlot(4).set(new ItemStack(Items.STICK));
            helper.assertTrue(rig.power(rig.north, Direction.SOUTH).receiveEnergy(16, false) == 0, "Blocked resumed order took power");
            rig.take(rig.north, Items.STICK, 1);
            for (int t = 1; t <= 39; t++)
                helper.runAfterDelay(t, () -> rig.power(rig.north, Direction.SOUTH).receiveEnergy(16, false));
        }).thenExecuteAfter(44, () -> {
            var output = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.north, Direction.DOWN);
            var restored = output.extractItem(0, 1, false);
            helper.assertTrue(ItemStack.matches(restored, expected) && output.extractItem(0, 1, false).isEmpty(),
                    "Service lost data, added charge or settled twice");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void dockExportsAtWornCapacityAfterReload(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.north, UtilityBlocks.DOCK.get(), Direction.NORTH);
        var boots = EngineerEquipment.PIECES.getLast().toStack();
        boots.set(ElectricalEquipment.WEAR.get(), 101);
        boots.set(ElectricalEquipment.CHARGE.get(), 3867);
        var feed = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.north, Direction.UP);
        helper.assertTrue(feed.insertItem(0, boots, false).isEmpty(), "Dock refused armor");
        var power = rig.power(rig.north, Direction.SOUTH);
        helper.assertTrue(power.receiveEnergy(100, true) == 32 && power.receiveEnergy(100, false) == 32
                && power.receiveEnergy(100, false) == 0, "Dock equipment budget");
        var output = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.north, Direction.DOWN);
        helper.assertTrue(output.extractItem(0, 1, true).isEmpty(), "Partial export at 3899 FE");
        helper.startSequence().thenExecuteAfter(2, () -> {
            rig.reload(rig.north);
            helper.assertTrue(rig.power(rig.north, Direction.SOUTH).receiveEnergy(32, false) == 1, "Dock ignored worn maximum");
            var restored = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.north, Direction.DOWN).extractItem(0, 1, false);
            helper.assertTrue(EngineerEquipment.charge(restored) == 3900 && EngineerEquipment.wear(restored) == 101,
                    "Extracted gear changed across save/reload");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void savedSizeCannotResizeMachinePorts(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.north, ProductionMachines.WIRE_MILL.get(), Direction.NORTH);
        var plate = WorkshopMaterials.COPPER_PRESSED_PLATE.get();
        rig.insert(rig.north, 0, plate, 2);
        var registries = rig.level.registryAccess();
        var tag = rig.production(rig.north).saveWithFullMetadata(registries);
        for (int size : new int[] {1, -1, 64}) {
            tag.getCompound("Inventory").putInt("Size", size);
            rig.production(rig.north).loadWithComponents(tag, registries);
            var saved = rig.production(rig.north).saveWithFullMetadata(registries);
            helper.assertTrue(saved.getCompound("Inventory").getInt("Size") == 2, "Saved size changed mill layout");
            var feed = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.north, Direction.UP);
            var output = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.north, Direction.DOWN);
            helper.assertTrue(ItemStack.matches(feed.getStackInSlot(0), new ItemStack(plate, 2))
                    && output.getStackInSlot(0).isEmpty(), "Stock moved or output disappeared on reload");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 720)
    public static void workshopPoweredComparison(GameTestHelper helper) {
        poweredBatch(helper, WorkshopMaterials.IRON_METAL_BLANK.get());
    }

    @GameTest(template = "empty", timeoutTicks = 720)
    public static void poweredIngotComparison(GameTestHelper helper) {
        poweredBatch(helper, Items.IRON_INGOT);
    }

    private static void poweredBatch(GameTestHelper helper, Item stock) {
        var rig = new Rig(helper);
        rig.place(rig.source, ElectricalBlocks.COAL_GENERATOR.get(), Direction.WEST);
        rig.place(rig.meter, ElectricalMachines.ELECTRIC_PRESS.get(), Direction.EAST);
        rig.insert(rig.meter, 0, stock, 16);
        rig.insert(rig.source, 0, Items.COAL, 2);
        var press = (ElectricPressEntity) rig.level.getBlockEntity(rig.meter);
        var generator = rig.generator();
        long start = rig.level.getGameTime();
        helper.succeedWhen(() -> {
            helper.assertTrue(press.outputPort().getStackInSlot(0).getCount() == 16, "Waiting for sixteen plates");
            int spent = (2 * CoalGeneratorEntity.BURN_TICKS - generator.burnRemaining()) * CoalGeneratorEntity.RATE
                    - press.stored() - generator.stored();
            helper.assertTrue(spent == 16 * 640 && press.spent() == 0, "Expected 10240 FE, measured " + spent);
            rig.take(rig.meter, WorkshopMaterials.IRON_PRESSED_PLATE.get(), 16);
            System.out.println("WORKSHOP " + stock + " coal batch ticks " + (rig.level.getGameTime() - start)
                    + ", FE spent " + spent + ", burn left " + generator.burnRemaining()
                    + ", stored " + (press.stored() + generator.stored()));
        });
    }

    private static final class Rig {
        final GameTestHelper helper;
        final ServerLevel level;
        final BlockPos source, meter, junction, east, north, south;
        final FakePlayer player;

        Rig(GameTestHelper helper) {
            this.helper = helper;
            level = helper.getLevel();
            source = helper.absolutePos(new BlockPos(1, 2, 2));
            meter = source.east();
            junction = meter.east();
            east = junction.east();
            north = junction.north();
            south = junction.south();
            player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "ElectricalTech"));
            player.setPos(Vec3.atCenterOf(north));
        }

        void set(BlockPos pos, BlockState state) {
            helper.assertTrue(helper.getBounds().contains(Vec3.atCenterOf(pos)), "Production rig outside test structure at " + pos);
            level.setBlockAndUpdate(pos, state);
        }
        void place(BlockPos pos, Block block, Direction front) {
            set(pos, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, front));
        }
        void insert(BlockPos pos, int slot, Item item, int count) {
            var port = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
            helper.assertTrue(port.insertItem(slot, new ItemStack(item, count), false).isEmpty(), "Input rejected " + item);
            helper.assertTrue(port.extractItem(slot, count, true).isEmpty(), "Top port allowed extraction");
        }
        void take(BlockPos pos, Item item, int count) {
            var port = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.DOWN);
            helper.assertTrue(port.insertItem(0, new ItemStack(item), true).getCount() == 1, "Output accepted an insertion");
            ItemStack output = port.extractItem(0, 64, false);
            helper.assertTrue(output.is(item) && output.getCount() == count, "Expected " + count + " " + item + ", got " + output);
        }
        void select(String name) {
            MachineMenu menu = production(north).createMenu(1, player.getInventory(), player);
            var recipes = ProductionRecipe.workbenchRecipes(level.getRecipeManager());
            var id = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "electronics_assembly/" + name);
            for (int i = 0; i < recipes.size() && !recipes.get(menu.value(5)).id().equals(id); i++)
                helper.assertTrue(menu.clickMenuButton(player, 2 * menu.value(5) + 1), "Recipe selector refused " + name);
            helper.assertTrue(recipes.get(menu.value(5)).id().equals(id), "Missing assembly recipe " + name);
        }
        void craft(int width, List<Item> items, Item expected, int count) {
            var stacks = items.stream().map(item -> item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item)).toList();
            var input = CraftingInput.of(width, items.size() / width, stacks);
            var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow().value();
            ItemStack result = recipe.assemble(input, level.registryAccess());
            helper.assertTrue(result.is(expected) && result.getCount() == count, "Wrong crafting output " + expected);
        }
        IEnergyStorage power(BlockPos pos, Direction side) { return level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, side); }
        CoalGeneratorEntity generator() { return (CoalGeneratorEntity) level.getBlockEntity(source); }
        PowerMeterEntity meter() { return (PowerMeterEntity) level.getBlockEntity(meter); }
        ProductionEntity production(BlockPos pos) { return (ProductionEntity) level.getBlockEntity(pos); }
        HopperBlockEntity hopper(BlockPos pos) { return (HopperBlockEntity) level.getBlockEntity(pos); }
        void reload(BlockPos pos) {
            var tag = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess()));
        }
    }
}
