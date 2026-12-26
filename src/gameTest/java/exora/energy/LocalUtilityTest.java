package exora.energy;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.core.MachineMenu;
import exora.equipment.ElectricalEquipment;
import exora.industry.ElectricalMachines;
import exora.industry.ProductionMachines;
import exora.industry.ProductionEntity;
import exora.industry.ProductionRecipe;
import exora.materials.ElectricalMaterials;
import exora.materials.WorkshopMaterials;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LocalUtilityTest {
    @GameTest(template = "empty")
    public static void levelTwoRecipesRequireEmptyCellsAndPacks(GameTestHelper helper) {
        var rig = new Rig(helper);
        var cell = ElectricalEquipment.CELL_II.toStack();
        var cells = List.of(cell, ElectricalMaterials.INSULATED_CABLE.toStack(), cell.copy(),
                cell.copy(), exora.industry.FieldWorks.LINED.toStack(), cell.copy());
        var packRecipe = rig.recipe("level_ii_portable_battery");
        var grid = CraftingInput.of(3, 2, cells);
        helper.assertTrue(packRecipe.matches(grid, rig.level), "Pack did not accept empty cells");
        var pack = packRecipe.assemble(grid, rig.level.registryAccess());
        cell.getCapability(Capabilities.EnergyStorage.ITEM).receiveEnergy(1, false);
        helper.assertFalse(packRecipe.matches(CraftingInput.of(3, 2, cells), rig.level), "Spent a charged cell");

        var packs = List.of(pack, exora.materials.FoundryMaterials.CONTROL_ASSEMBLY.toStack(), pack.copy(),
                pack.copy(), exora.materials.FoundryMaterials.STEEL_FRAME.toStack(), pack.copy(),
                ElectricalBlocks.INDUSTRIAL_TRUNK.toStack(), ItemStack.EMPTY, ElectricalBlocks.INDUSTRIAL_TRUNK.toStack());
        helper.assertTrue(rig.craft("level_ii_battery_bank", packs).is(UtilityBlocks.BANK_II.asItem()), "Empty bank");
        pack.getCapability(Capabilities.EnergyStorage.ITEM).receiveEnergy(1, false);
        helper.assertTrue(rig.craft("level_ii_battery_bank", packs).isEmpty(), "Spent a charged pack");
        helper.runAfterDelay(2, () -> {
            pack.getCapability(Capabilities.EnergyStorage.ITEM).extractEnergy(1, false);
            helper.assertFalse(rig.craft("level_ii_battery_bank", packs).isEmpty(), "Refused a drained pack");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void componentRecipesRequireEmptyCells(GameTestHelper helper) {
        var rig = new Rig(helper);
        var cell = ElectricalEquipment.BATTERY_CELL.toStack();
        var prepared = packGrid(cell, cell.copy());
        ItemStack pack = rig.craft("portable_battery", prepared);
        helper.assertTrue(pack.is(ElectricalEquipment.PORTABLE_BATTERY.get())
                && energy(pack).getEnergyStored() == 0 && energy(pack).getMaxEnergyStored() == 8_000,
                "Two empty cells did not make one empty 8,000 FE pack");
        energy(cell).receiveEnergy(1, false);
        helper.assertTrue(rig.craft("portable_battery", prepared).isEmpty(), "Crafting consumed a charged cell");
        var workLight = new ArrayList<>(List.of(ItemStack.EMPTY, new ItemStack(Items.GLASS), ItemStack.EMPTY,
                WorkshopMaterials.COPPER_PRESSED_PLATE.toStack(), ElectricalMaterials.BASIC_CIRCUIT.toStack(), ItemStack.EMPTY,
                ItemStack.EMPTY, cell, ItemStack.EMPTY));
        helper.assertTrue(rig.craft("rechargeable_work_light", workLight).isEmpty(), "Work light must use an empty cell");
        workLight.set(7, ElectricalEquipment.BATTERY_CELL.toStack());
        helper.assertTrue(rig.craft("rechargeable_work_light", workLight).is(ElectricalEquipment.WORK_LIGHT.get()), "Work light did not craft");
        var field = new ArrayList<>(List.of(ItemStack.EMPTY, ElectricalMaterials.CERAMIC_INSULATOR.toStack(), ElectricalMaterials.ELECTRICAL_CONTACT.toStack(),
                ItemStack.EMPTY, ElectricalMaterials.BASIC_CIRCUIT.toStack(), new ItemStack(Items.GLASS),
                ItemStack.EMPTY, cell, ItemStack.EMPTY));
        helper.assertTrue(rig.craft("field_meter", field).isEmpty(), "Field meter must use an empty cell");
        field.set(7, ElectricalEquipment.BATTERY_CELL.toStack());
        helper.assertTrue(rig.craft("field_meter", field).is(ElectricalEquipment.FIELD_METER.get()), "Field meter did not craft");
        for (String block : List.of("battery_bank", "charging_dock", "disconnect_switch", "fuse_box")) rig.recipe(block);
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 330)
    public static void productionChargesCellsAndPowersRemotePress(GameTestHelper helper) {
        var rig = new Rig(helper);
        BlockPos bench = rig.center.east();
        BlockPos dock = rig.center.west();
        BlockPos press = rig.center.south(2);
        rig.place(rig.center, UtilityBlocks.BANK.get(), Direction.NORTH);
        rig.place(bench, ProductionMachines.ELECTRONICS_WORKBENCH.get(), Direction.EAST);
        var recipes = ProductionRecipe.workbenchRecipes(rig.level.getRecipeManager());
        final int target = java.util.stream.IntStream.range(0, recipes.size())
                .filter(i -> recipes.get(i).id().getPath().endsWith("/battery_cell")).findFirst().orElseThrow();
        rig.player.setPos(Vec3.atCenterOf(bench));
        var benchMenu = ((ProductionEntity) rig.level.getBlockEntity(bench)).createMenu(1, rig.player.getInventory(), rig.player);
        for (int i = 0; i < recipes.size() && benchMenu.value(5) != target; i++)
            helper.assertTrue(benchMenu.clickMenuButton(rig.player, benchMenu.value(5) * 2 + 1), "Could not select the cell recipe");
        var benchInputs = rig.items(bench, Direction.UP);
        List<ItemStack> parts = List.of(ElectricalMaterials.FORMED_CASE.toStack(2), ElectricalMaterials.CAPACITOR.toStack(2),
                ElectricalMaterials.CERAMIC_INSULATOR.toStack(2), ElectricalMaterials.ELECTRICAL_CONTACT.toStack(2));
        for (int i = 0; i < parts.size(); i++) helper.assertTrue(benchInputs.insertItem(i, parts.get(i), false).isEmpty(), "Cell input rejected");
        var supply = rig.power(rig.center, Direction.EAST);
        helper.assertTrue(supply.receiveEnergy(64, true) == 64 && rig.bank().stored() == 0, "Bank simulation changed storage");
        // The east bench becomes the load when the bank input is moved to the west.
        rig.bank().control(0);
        helper.assertTrue(rig.power(rig.center, Direction.WEST).canReceive(), "Reversing the bank did not swap the input");
        var external = new EnergyStorage(2_960, 0, 64, 2_960);
        for (int i = 1; i <= 70; i++) {
            int ticks = i;
            helper.runAfterDelay(ticks, () -> LocalPowerGrid.deliver(external, rig.power(rig.center, Direction.WEST), 64));
        }

        helper.startSequence().thenExecuteAfter(153, () -> {
            var output = rig.items(bench, Direction.DOWN);
            ItemStack first = output.extractItem(0, 1, false);
            // Cells are nonstackable. The second order waits for this output to be taken.
            helper.assertTrue(first.is(ElectricalEquipment.BATTERY_CELL.get()) && energy(first).getEnergyStored() == 0,
                    "The powered bench did not make one empty cell");
            rig.player.getInventory().setItem(9, first);
        }).thenExecuteAfter(63, () -> {
            ItemStack second = rig.items(bench, Direction.DOWN).extractItem(0, 1, false);
            ItemStack first = rig.player.getInventory().removeItemNoUpdate(9);
            ItemStack pack = rig.craft("portable_battery", packGrid(first, second));
            helper.assertTrue(pack.is(ElectricalEquipment.PORTABLE_BATTERY.get()), "Workbench cells did not assemble into a pack");
            helper.assertTrue(rig.bank().stored() == 1040 && external.getEnergyStored() == 0,
                    "Phase B production and the bank failed to conserve incoming FE. Bank: " + rig.bank().stored() + ", source: " + external.getEnergyStored());
            rig.bank().control(0);
            rig.place(dock, UtilityBlocks.DOCK.get(), Direction.WEST);
            helper.assertTrue(rig.items(dock, Direction.UP).insertItem(0, pack, false).isEmpty(), "Dock rejected the pack");
        }).thenExecuteAfter(34, () -> {
            var station = rig.dock(dock);
            rig.player.setPos(Vec3.atCenterOf(dock));
            var view = station.createMenu(5, rig.player.getInventory(), rig.player);
            helper.assertTrue(rig.bank().stored() == 0 && energy(view.getSlot(0).getItem()).getEnergyStored() == 1040,
                    "Dock did not receive the remaining bank FE exactly");
            view.clicked(0, 0, ClickType.QUICK_MOVE, rig.player);
            ItemStack carried = rig.player.getInventory().getItem(9);
            if (carried.isEmpty()) carried = rig.player.getInventory().getItem(0);
            // The menu's reverse transfer fills the hotbar from its final slot.
            if (carried.isEmpty()) carried = rig.player.getInventory().getItem(8);
            helper.assertTrue(carried.is(ElectricalEquipment.PORTABLE_BATTERY.get()) && energy(carried).getEnergyStored() == 1040,
                    "Manual extraction failed to take the partial pack with its charge");
            BlockPos remote = press.south();
            rig.place(remote, UtilityBlocks.DOCK.get(), Direction.SOUTH);
            rig.dock(remote).control(0);
            rig.place(press, ElectricalMachines.ELECTRIC_PRESS.get(), Direction.NORTH);
            rig.items(press, Direction.UP).insertItem(0, WorkshopMaterials.IRON_METAL_BLANK.toStack(), false);
            var remotePlayer = rig.peer(remote);
            remotePlayer.getInventory().setItem(0, carried.split(1));
            var remoteView = rig.dock(remote).createMenu(6, remotePlayer.getInventory(), remotePlayer);
            remoteView.clicked(28, 0, ClickType.QUICK_MOVE, remotePlayer);
            helper.assertTrue(cellAt(remoteView) == 1040, "The receiving player's dock lost the carried pack");
        }).thenExecuteAfter(46, () -> {
            ItemStack plate = rig.items(press, Direction.DOWN).extractItem(0, 1, false);
            helper.assertTrue(plate.is(WorkshopMaterials.IRON_PRESSED_PLATE.get()), "Remote dock did not power a plate job");
            helper.assertTrue(rig.power(press.south(), Direction.NORTH).getEnergyStored() == 400, "Remote job spent something other than 640 FE");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 35)
    public static void bankSharesBudgetAndRecoversSavedReserve(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.center, UtilityBlocks.BANK.get(), Direction.SOUTH);
        var bank = rig.bank();
        var input = rig.power(rig.center, Direction.WEST);
        var output = rig.power(rig.center, Direction.EAST);
        helper.assertTrue(input.canReceive() && !input.canExtract() && output.canExtract() && !output.canReceive()
                && rig.power(rig.center, null) == null && rig.power(rig.center, Direction.NORTH) == null, "Bank port sidedness");
        helper.assertTrue(output.extractEnergy(1, false) == 0 && input.receiveEnergy(128, false) == 64
                && output.extractEnergy(128, true) == 0, "One tick bypassed the shared input and output budget");
        for (int tick = 1; tick <= 25; tick++) helper.runAfterDelay(tick, () -> input.receiveEnergy(64, false));
        helper.startSequence().thenExecuteAfter(27, () -> {
            helper.assertTrue(bank.stored() == 1664 && bank.control(1) && bank.neutralReserve() == 1600,
                    "Bank failed to charge or select the reserve floor");
            helper.assertTrue(output.extractEnergy(1, false) == 1 && input.receiveEnergy(64, false) == 63
                    && output.extractEnergy(64, false) == 0, "Reverse-order transactions bypassed the shared cap");
            var first = bank.createMenu(1, rig.player.getInventory(), rig.player);
            var peer = rig.peer(rig.center);
            var view = bank.createMenu(2, peer.getInventory(), peer);
            ItemStack cell = ElectricalEquipment.BATTERY_CELL.toStack();
            first.getSlot(1).set(cell);
            helper.assertTrue(view.getSlot(1).getItem() == cell, "Players did not see a common cell slot");
            rig.set(rig.center.north(), Blocks.REDSTONE_BLOCK);
            rig.reload(rig.center);
            helper.assertTrue(!view.stillValid(peer) && rig.bank().stored() == 1726 && rig.bank().neutralReserve() == 1600,
                    "Replaced bank kept the old menu usable or lost stored energy or configuration");
            helper.assertTrue(rig.power(rig.center, Direction.WEST).receiveEnergy(64, false) == 0
                    && rig.power(rig.center, Direction.EAST).extractEnergy(64, false) == 0, "Redstone did not pause bank ports");
            rig.set(rig.center.north(), Blocks.AIR);
        }).thenExecuteAfter(3, () -> {
            var saved = rig.bank().createMenu(3, rig.player.getInventory(), rig.player);
            int packed = cellAt(saved, 1);
            helper.assertTrue(packed > 0 && rig.bank().stored() + packed == 1726, "Bank trays copied FE after reload");
            rig.level.destroyBlock(rig.center, false);
            int drops = rig.level.getEntitiesOfClass(ItemEntity.class, new AABB(rig.center).inflate(1)).stream()
                    .map(ItemEntity::getItem).filter(stack -> stack.is(ElectricalEquipment.BATTERY_CELL.get()))
                    .mapToInt(stack -> energy(stack).getEnergyStored()).sum();
            helper.assertTrue(drops == packed, "Bank destruction did not return precisely the saved charged cell");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 26)
    public static void dockAutomationRespectsRateFullAndPartial(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.place(rig.center, UtilityBlocks.DOCK.get(), Direction.NORTH);
        rig.set(rig.center.above(), Blocks.HOPPER);
        rig.set(rig.center.below(), Blocks.HOPPER);
        var top = (HopperBlockEntity) rig.level.getBlockEntity(rig.center.above());
        var bottom = (HopperBlockEntity) rig.level.getBlockEntity(rig.center.below());
        ItemStack pack = ElectricalEquipment.PORTABLE_BATTERY.toStack();
        energy(pack).receiveEnergy(7_975, false);
        top.setItem(0, pack);
        helper.startSequence().thenExecuteAfter(8, () -> {
            var power = rig.power(rig.center, Direction.SOUTH);
            var retrieve = rig.items(rig.center, Direction.DOWN);
            helper.assertTrue(rig.power(rig.center, Direction.NORTH) == null && power.getEnergyStored() == 7975
                    && retrieve.extractItem(0, 1, true).isEmpty(), "Hopper extracted an incomplete pack");
            helper.assertTrue(power.receiveEnergy(100, true) == 25 && power.getEnergyStored() == 7975
                    && power.receiveEnergy(100, false) == 25 && power.receiveEnergy(100, false) == 0,
                    "Dock overfilled a portable pack");
        }).thenExecuteAfter(9, () -> {
            helper.assertTrue(bottom.getItem(0).is(ElectricalEquipment.PORTABLE_BATTERY.get())
                    && energy(bottom.getItem(0)).getEnergyStored() == 8000, "Bottom hopper did not take exactly one full pack");
            rig.set(rig.center.below(), Blocks.AIR);
            rig.items(rig.center, Direction.UP).insertItem(0, ElectricalEquipment.BATTERY_CELL.toStack(), false);
            var power = rig.power(rig.center, Direction.SOUTH);
            helper.assertTrue(power.receiveEnergy(128, false) == 32 && power.receiveEnergy(1, false) == 0, "Dock exceeded 32 FE/t");
            rig.dock(rig.center).control(1);
            rig.reload(rig.center);
            ItemStack partial = rig.items(rig.center, Direction.DOWN).extractItem(0, 1, false);
            helper.assertTrue(partial.is(ElectricalEquipment.BATTERY_CELL.get()) && energy(partial).getEnergyStored() == 32,
                    "Partial export was not preserved through save/load");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 110)
    public static void disconnectAndFuseIsolateAndReset(GameTestHelper helper) {
        var rig = new Rig(helper);
        BlockPos generator = rig.center.west(2);
        BlockPos cut = rig.center.west();
        BlockPos cable = rig.center.east();
        BlockPos press = cable.east();
        BlockPos furnace = cable.north();
        rig.place(generator, ElectricalBlocks.COAL_GENERATOR.get(), Direction.WEST);
        rig.place(cut, UtilityBlocks.SWITCH.get(), Direction.SOUTH);
        rig.place(rig.center, UtilityBlocks.FUSE_BOX.get(), Direction.SOUTH);
        rig.set(cable, ElectricalBlocks.LOCAL_CABLE.get());
        rig.place(press, ElectricalMachines.ELECTRIC_PRESS.get(), Direction.EAST);
        rig.place(furnace, ProductionMachines.ELECTRIC_FURNACE.get(), Direction.NORTH);
        rig.items(generator, Direction.UP).insertItem(0, new ItemStack(Items.COAL), false);
        rig.items(press, Direction.UP).insertItem(0, WorkshopMaterials.IRON_METAL_BLANK.toStack(2), false);
        rig.items(furnace, Direction.UP).insertItem(0, new ItemStack(Items.CLAY_BALL, 2), false);
        var box = (FuseBoxEntity) rig.level.getBlockEntity(rig.center);
        box.createMenu(1, rig.player.getInventory(), rig.player).getSlot(0).set(ElectricalMaterials.FUSE_CARTRIDGE.toStack());
        helper.assertTrue(rig.power(cut, Direction.WEST) == null && rig.power(rig.center, Direction.NORTH) == null,
                "An open switch or incorrect fuse face offered energy");
        helper.startSequence().thenExecuteAfter(7, () -> {
            helper.assertTrue(!box.tripped() && box.read(3) == 0, "A disconnected branch began timing a trip");
            rig.use(cut, Direction.SOUTH);
            helper.assertTrue(rig.power(cut, Direction.WEST) != null, "Closing the switch did not reconnect the line");
            box.control(0); // 64 FE/t is above machine demand, while the Local Cable still has a 32 FE/t limit.
        }).thenExecuteAfter(23, () -> {
            helper.assertTrue(!box.tripped() && box.read(3) == 0, "Ordinary capacity saturation consumed the fuse");
            for (int i = 0; i < 3; i++) box.control(0);
        }).thenExecuteAfter(11, () -> {
            helper.assertTrue(box.read(3) >= 9 && box.read(3) < 20, "Sustained excess demand did not advance the trip timer");
            rig.reload(rig.center);
        }).thenExecuteAfter(13, () -> {
            var saved = (FuseBoxEntity) rig.level.getBlockEntity(rig.center);
            helper.assertTrue(saved.tripped() && saved.open() && rig.power(rig.center, Direction.WEST) == null
                    && saved.createMenu(6, rig.player.getInventory(), rig.player).getSlot(0).getItem().isEmpty(),
                    "The delay did not survive reload, trip the fuse, consume it and isolate the line");
            helper.assertTrue(!saved.control(2), "Reset without a replacement fuse");
            rig.reload(rig.center);
            saved = (FuseBoxEntity) rig.level.getBlockEntity(rig.center);
            saved.createMenu(7, rig.player.getInventory(), rig.player).getSlot(0).set(ElectricalMaterials.FUSE_CARTRIDGE.toStack());
            helper.assertTrue(saved.tripped() && saved.open(), "Installing a fuse reset the trip by itself");
            saved.control(0);
            helper.assertTrue(saved.control(2) && !saved.open() && rig.power(rig.center, Direction.WEST) != null,
                    "Fresh fuse and confirmed reset did not restore the line");
            rig.use(cut, Direction.SOUTH);
            helper.assertTrue(rig.power(cut, Direction.WEST) == null, "Opening a live switch left its capability connected");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 490)
    public static void fieldToolsSpendOnlyOnSuccessfulActions(GameTestHelper helper) {
        var rig = new Rig(helper);
        BlockPos anchor = rig.center;
        rig.set(anchor, ElectricalBlocks.REINFORCED_CABLE.get());
        var meter = ElectricalEquipment.FIELD_METER.toStack();
        var meterEnergy = energy(meter);
        meterEnergy.receiveEnergy(40, false);
        rig.player.setItemInHand(InteractionHand.MAIN_HAND, meter);
        helper.assertTrue(rig.useItem(anchor, Direction.UP).consumesAction() && meterEnergy.getEnergyStored() == 20
                && meterEnergy.extractEnergy(20, false) == 0, "Meter query cost or tool output capability incorrect");
        rig.set(anchor.east(), Blocks.STONE);
        helper.assertTrue(!rig.useItem(anchor.east(), Direction.UP).consumesAction() && meterEnergy.getEnergyStored() == 20,
                "Reading a non-electrical face spent FE");
        var light = ElectricalEquipment.WORK_LIGHT.toStack();
        var lightEnergy = energy(light);
        lightEnergy.receiveEnergy(400, false);
        rig.player.setItemInHand(InteractionHand.MAIN_HAND, light);
        helper.assertTrue(!rig.useItem(anchor, Direction.EAST).consumesAction() && lightEnergy.getEnergyStored() == 400,
                "A blocked beacon used charge or replaced a solid block");
        helper.assertTrue(rig.useItem(anchor, Direction.UP).consumesAction() && lightEnergy.getEnergyStored() == 200
                && rig.level.getBlockState(anchor.above()).getLightEmission(rig.level, anchor.above()) == 12,
                "The work light failed to create real light in an empty position");
        helper.startSequence().thenExecuteAfter(45, () -> {
            rig.set(anchor.above(), Blocks.AIR);
            helper.assertTrue(rig.useItem(anchor, Direction.UP).consumesAction() && lightEnergy.getEnergyStored() == 0,
                    "Redeploying the beacon did not consume exactly 200 FE");
            rig.reload(anchor.above());
        }).thenExecuteAfter(366, () -> {
            helper.assertTrue(rig.level.getBlockState(anchor.above()).is(UtilityBlocks.WORK_LIGHT_MARKER.get()),
                    "An earlier beacon's queued expiry removed its replacement");
        }).thenExecuteAfter(43, () -> {
            helper.assertTrue(rig.level.getBlockState(anchor.above()).isAir()
                    && !rig.useItem(anchor, Direction.UP).consumesAction(), "The temporary light did not expire or drained item still worked");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 535)
    public static void fullyChargedBankKeepsItsEnergyWhenNetworkSplits(GameTestHelper helper) {
        var rig = new Rig(helper);
        BlockPos disconnect = rig.center.east();
        BlockPos satellite = disconnect.east();
        rig.place(rig.center, UtilityBlocks.BANK.get(), Direction.SOUTH);
        rig.place(disconnect, UtilityBlocks.SWITCH.get(), Direction.SOUTH);
        rig.place(satellite, UtilityBlocks.BANK.get(), Direction.SOUTH);
        var input = rig.power(rig.center, Direction.WEST);
        for (int tick = 1; tick <= 505; tick++) helper.runAfterDelay(tick, () -> input.receiveEnergy(100, false));
        var remote = (BatteryBankEntity) rig.level.getBlockEntity(satellite);
        int[] balances = new int[2];
        helper.startSequence().thenExecuteAfter(507, () -> {
            helper.assertTrue(rig.bank().stored() == BatteryBankEntity.CAPACITY && remote.stored() == 0
                    && input.receiveEnergy(64, true) == 0 && input.receiveEnergy(64, false) == 0,
                    "Fully charged bank overfilled or the open line allowed transfer");
            rig.use(disconnect, Direction.SOUTH);
        }).thenExecuteAfter(7, () -> {
            rig.use(disconnect, Direction.SOUTH);
            balances[0] = rig.bank().stored();
            balances[1] = remote.stored();
            helper.assertTrue(balances[1] > 0 && balances[0] + balances[1] == BatteryBankEntity.CAPACITY,
                    "Connected banks did not conserve their separate reserves");
            rig.reload(rig.center);
            rig.reload(satellite);
        }).thenExecuteAfter(8, () -> {
            helper.assertTrue(rig.bank().stored() == balances[0]
                    && ((BatteryBankEntity) rig.level.getBlockEntity(satellite)).stored() == balances[1],
                    "A split and reload duplicated or drained bank energy");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void socketBudgetFollowsPackAndDetachedPortsStayDead(GameTestHelper helper) {
        var rig = new Rig(helper);
        var here = rig.center;
        var next = here.east();
        rig.place(here, UtilityBlocks.DOCK.get(), Direction.NORTH);
        rig.place(next, UtilityBlocks.DOCK.get(), Direction.NORTH);
        var feed = rig.items(here, Direction.UP);
        var take = rig.items(here, Direction.DOWN);
        var terminal = rig.power(here, Direction.SOUTH);
        feed.insertItem(0, ElectricalEquipment.PORTABLE_BATTERY.toStack(), false);
        var first = rig.dock(here);
        first.control(1);
        helper.assertTrue(terminal.receiveEnergy(19, false) == 19, "Short charge");
        rig.items(next, Direction.UP).insertItem(0, take.extractItem(0, 1, false), false);
        var second = rig.power(next, Direction.SOUTH);
        helper.assertTrue(second.receiveEnergy(40, true) == 13 && second.receiveEnergy(40, false) == 13
                && second.getEnergyStored() == 32, "Moving a pack reset the socket cap");
        feed.insertItem(0, ElectricalEquipment.FIELD_METER.toStack(), false);
        helper.assertTrue(terminal.receiveEnergy(32, false) == 13, "Changing stock reset the dock");
        var a = first.createMenu(1, rig.player.getInventory(), rig.player);
        var b = first.createMenu(2, rig.player.getInventory(), rig.player);
        helper.assertTrue(a.clickMenuButton(rig.player, 0) && !b.clickMenuButton(rig.player, 0),
                "Stale mode change toggled a peer's selection");
        rig.reload(here);
        helper.assertTrue(take.extractItem(0, 1, false).isEmpty() && feed.getStackInSlot(0).isEmpty()
                && terminal.getEnergyStored() == 0 && !a.stillValid(rig.player), "Detached dock leaked inventory");
        var tool = rig.items(here, Direction.DOWN).extractItem(0, 1, false);
        helper.assertTrue(tool.is(ElectricalEquipment.FIELD_METER.get()) && energy(tool).getEnergyStored() == 13,
                "Partial equipment service lost charge on reload");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 130)
    public static void localClipsHoldNoCargoAcrossCutsAndContention(GameTestHelper helper) {
        var r = new Rig(helper);
        var level = r.level;
        var owner = helper.makeMockServerPlayerInLevel();
        owner.teleportTo(r.center.getX() + .5, r.center.getY(), r.center.getZ() + 1.5);
        var left = r.center.west();
        var right = r.center.east();
        r.set(left.west(), Blocks.CHEST);
        r.set(right.east(), Blocks.CHEST);
        var source = (net.minecraft.world.Container) level.getBlockEntity(left.west());
        var dest = (net.minecraft.world.Container) level.getBlockEntity(right.east());
        var sample = new ItemStack(Items.PAPER, 10);
        sample.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("A"));
        source.setItem(0, new ItemStack(Items.PAPER, 40));
        source.setItem(1, sample.copy());
        for (int i = 0; i < 27; i++) dest.setItem(i, new ItemStack(Items.CLAY_BALL, 64));
        r.place(left, UtilityBlocks.CLIP.get(), Direction.EAST);
        r.place(right, UtilityBlocks.CLIP.get(), Direction.WEST);
        r.set(r.center, UtilityBlocks.LINK.get());
        var start = (LocalStockEntity) level.getBlockEntity(left);
        var end = (LocalStockEntity) level.getBlockEntity(right);
        helper.assertTrue(start.sample(owner, sample) == LocalStockEntity.State.PAIR
                && end.sample(owner, new ItemStack(Items.PAPER)) == LocalStockEntity.State.DIFFERENT
                && end.sample(owner, sample) == LocalStockEntity.State.RECEIVE && sample.getCount() == 10,
                "Sample identity, pairing or sample consumption");
        var menu = start.createMenu(1, owner.getInventory(), owner);
        helper.assertTrue(!start.accessible(r.player) && !menu.clickMenuButton(r.player, 0), "Unauthorized setup");
        for (int i = 0; i < 3; i++) helper.assertTrue(menu.clickMenuButton(owner, menu.action(0)), "Minimum");
        helper.assertTrue(menu.setting(0) == 8 && !menu.clickMenuButton(owner, 0)
                && menu.clickMenuButton(owner, 1), "Reserve or stale edit");
        var feed = r.power(left, Direction.DOWN);
        helper.startSequence().thenExecuteAfter(7, () -> {
            helper.assertTrue(start.status() == LocalStockEntity.State.FULL && feed.receiveEnergy(10, false) == 0,
                    "Full destination charged or moved");
            dest.setItem(26, ItemStack.EMPTY);
        }).thenExecuteAfter(6, () -> {
            helper.assertTrue(start.status() == LocalStockEntity.State.POWER && feed.receiveEnergy(8, true) == 4
                    && feed.receiveEnergy(8, false) == 4, "Expected one item of credit");
            r.set(r.center, Blocks.AIR);
            r.reload(left);
        }).thenExecuteAfter(7, () -> {
            var restored = (LocalStockEntity) level.getBlockEntity(left);
            helper.assertTrue(restored.status() == LocalStockEntity.State.PATH && restored.energy() == 4
                    && feed.receiveEnergy(1, false) == 0 && source.getItem(1).getCount() == 10, "Cut lost credit or stock");
            r.set(r.center, UtilityBlocks.LINK.get());
            r.set(r.center.above(), UtilityBlocks.LINK.get());
        }).thenExecuteAfter(6, () -> {
            helper.assertTrue(dest.getItem(26).isEmpty(), "Fork transferred");
            r.set(r.center.above(), Blocks.AIR);
            r.set(right.above(), Blocks.REDSTONE_BLOCK);
        }).thenExecuteAfter(6, () -> {
            helper.assertTrue(dest.getItem(26).isEmpty(), "Redstone hold transferred");
            r.set(right.above(), Blocks.AIR);
        }).thenExecuteAfter(11, () -> {
            var restored = (LocalStockEntity) level.getBlockEntity(left);
            helper.assertTrue(restored.status() == LocalStockEntity.State.TARGET && restored.energy() == 0
                    && ItemStack.matches(dest.getItem(26), sample.copyWithCount(1))
                    && source.getItem(1).getCount() == 9 && source.getItem(0).getCount() == 40,
                    "Exact match or target failed");
            dest.removeItem(26, 1);
        }).thenExecuteAfter(6, () -> {
            helper.assertTrue(r.power(left, Direction.UP).receiveEnergy(4, false) == 4, "No second credit");
            source.removeItem(1, 1);
        }).thenExecuteAfter(6, () -> {
            var restored = (LocalStockEntity) level.getBlockEntity(left);
            helper.assertTrue(restored.status() == LocalStockEntity.State.KEEP && restored.energy() == 4
                    && source.getItem(1).getCount() == 8 && dest.getItem(26).isEmpty(), "Competing take bypassed reserve");
            // Restore a continuous native supply after the contested take.
            var settings = restored.createMenu(2, owner.getInventory(), owner);
            settings.clickMenuButton(owner, settings.action(1)); // to four
            source.setItem(1, sample.copyWithCount(14));
            var supply = left.below();
            r.place(supply.west(), UtilityBlocks.BANK.get(), Direction.SOUTH);
            r.power(supply.west(), Direction.WEST).receiveEnergy(64, false);
            r.set(supply, ElectricalBlocks.LOCAL_CABLE.get());
        }).thenExecuteAfter(20, () -> {
            var restored = (LocalStockEntity) level.getBlockEntity(left);
            var battery = (BatteryBankEntity) level.getBlockEntity(left.below().west());
            helper.assertTrue(source.getItem(1).getCount() == 10 && dest.getItem(26).getCount() == 4
                    && battery.stored() + restored.energy() + 16 == 68,
                    "One item per five ticks, four FE per item including prepaid credit");
            r.set(right.east(), Blocks.AIR);
            r.set(right.east(), Blocks.CHEST);
            source.setItem(1, sample.copy());
        }).thenExecuteAfter(6, () -> {
            helper.assertTrue(((LocalStockEntity) level.getBlockEntity(left)).status() == LocalStockEntity.State.ACCESS
                    && source.getItem(1).getCount() == 10, "Replaced chest inherited authority");
            level.getServer().getPlayerList().remove(owner);
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void readerOnlyMirrorsAvailableChest(GameTestHelper helper) {
        var r = new Rig(helper);
        r.set(r.center.north(), Blocks.CHEST);
        r.place(r.center, UtilityBlocks.READER.get(), Direction.SOUTH);
        var chest = (net.minecraft.world.Container) r.level.getBlockEntity(r.center.north());
        chest.setItem(0, new ItemStack(Items.IRON_INGOT, 19));
        var reader = (LocalStockEntity) r.level.getBlockEntity(r.center);
        var view = reader.createMenu(1, r.player.getInventory(), r.player);
        view.clicked(0, 0, ClickType.PICKUP, r.player);
        helper.assertTrue(view.count() == 19 && view.size() == 27 && view.getCarried().isEmpty()
                && view.quickMoveStack(r.player, 0).isEmpty() && view.getSlot(0).getItem() != chest.getItem(0),
                "Reader exposed a live stack");
        r.set(r.center.north().above(), Blocks.STONE);
        helper.runAfterDelay(6, () -> {
            view.broadcastChanges();
            helper.assertTrue(view.size() == 0 && view.getSlot(0).getItem().isEmpty()
                    && chest.getItem(0).getCount() == 19, "Blocked chest leaked stock");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void doubleChestIsOneOwnerAcrossBothFaces(GameTestHelper helper) {
        var r = new Rig(helper);
        var state = Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.TYPE,
                net.minecraft.world.level.block.state.properties.ChestType.LEFT);
        var side = net.minecraft.world.level.block.ChestBlock.getConnectedDirection(state);
        var other = r.center.relative(side);
        r.level.setBlockAndUpdate(r.center, state);
        r.level.setBlockAndUpdate(other, state.setValue(net.minecraft.world.level.block.ChestBlock.TYPE,
                net.minecraft.world.level.block.state.properties.ChestType.RIGHT));
        var a = ChestAccess.at(r.level, r.center, r.player);
        var b = ChestAccess.at(r.level, other, r.player);
        helper.assertTrue(a != null && b != null && a.stock().getContainerSize() == 54, "Broken double chest");
        var filter = new ItemStack(Items.IRON_INGOT);
        a.stock().setItem(1, filter.copyWithCount(3));
        a.stock().setItem(45, filter.copyWithCount(6));
        helper.assertTrue(b.scan(filter).count() == 9, "Count did not cover both halves exactly once");
        r.place(r.center.south(), UtilityBlocks.CLIP.get(), Direction.SOUTH);
        r.place(other.south(), UtilityBlocks.CLIP.get(), Direction.SOUTH);
        helper.assertTrue(!a.exclusive(r.level, r.center.south()) && !b.exclusive(r.level, other.south()),
                "Second clip on one inventory could build a return loop");
        helper.succeed();
    }

    private static List<ItemStack> packGrid(ItemStack first, ItemStack second) {
        return List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
                first, ElectricalMaterials.FORMED_CASE.toStack(), second,
                ItemStack.EMPTY, ElectricalMaterials.INSULATED_CABLE.toStack(), ItemStack.EMPTY);
    }

    private static IEnergyStorage energy(ItemStack stack) { return stack.getCapability(Capabilities.EnergyStorage.ITEM); }
    private static int cellAt(MachineMenu menu) { return cellAt(menu, 0); }
    private static int cellAt(MachineMenu menu, int slot) {
        var cap = energy(menu.getSlot(slot).getItem());
        return cap == null ? -1 : cap.getEnergyStored();
    }

    private static final class Rig {
        final GameTestHelper helper;
        final ServerLevel level;
        final BlockPos center;
        final FakePlayer player;

        Rig(GameTestHelper helper) {
            this.helper = helper;
            level = helper.getLevel();
            center = helper.absolutePos(new BlockPos(2, 2, 2));
            player = peer(center);
        }

        FakePlayer peer(BlockPos pos) {
            var p = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "CircuitTech"));
            p.setPos(Vec3.atCenterOf(pos));
            return p;
        }
        void set(BlockPos pos, Block block) { level.setBlockAndUpdate(pos, block.defaultBlockState()); }
        void place(BlockPos pos, Block block, Direction front) {
            helper.assertTrue(helper.getBounds().contains(Vec3.atCenterOf(pos)), "Utility rig outside test structure at " + pos);
            level.setBlockAndUpdate(pos, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, front));
        }
        BlockHitResult hit(BlockPos pos, Direction face) { return new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false); }
        void use(BlockPos pos, Direction face) { level.getBlockState(pos).useWithoutItem(level, player, hit(pos, face)); }
        InteractionResult useItem(BlockPos pos, Direction face) { return player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(pos, face))); }
        IEnergyStorage power(BlockPos pos, Direction side) { return level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, side); }
        IItemHandler items(BlockPos pos, Direction side) { return level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side); }
        BatteryBankEntity bank() { return (BatteryBankEntity) level.getBlockEntity(center); }
        ChargingDockEntity dock(BlockPos pos) { return (ChargingDockEntity) level.getBlockEntity(pos); }
        CraftingRecipe recipe(String name) {
            return (CraftingRecipe) level.getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, name))
                    .orElseThrow().value();
        }
        ItemStack craft(String name, List<ItemStack> grid) {
            var input = CraftingInput.of(3, 3, grid);
            var recipe = recipe(name);
            return recipe.matches(input, level) ? recipe.assemble(input, level.registryAccess()) : ItemStack.EMPTY;
        }
        void reload(BlockPos pos) {
            var tag = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(pos);
            level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess()));
        }
    }
}
