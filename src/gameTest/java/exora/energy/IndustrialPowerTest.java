package exora.energy;

import exora.core.Exora;
import exora.equipment.ElectricalEquipment;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.*;
import static net.minecraft.core.Direction.*;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class IndustrialPowerTest {
    @GameTest(template = "steam_works_rig", batch = "industrial_power")
    public static void loadedConductorBoundary(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(1, 1, 1));
        var trunk = ElectricalBlocks.INDUSTRIAL_TRUNK.get().defaultBlockState();
        for (int n = 0; n < 256; n++) level.setBlockAndUpdate(pos.offset(n % 16, n / 128, (n / 16) % 8), trunk);
        h.assertFalse(LocalPowerGrid.exceedsLimit(level, pos), "Rejected 256 conductors");
        level.setBlockAndUpdate(pos.above(2), trunk);
        h.assertTrue(LocalPowerGrid.exceedsLimit(level, pos), "Accepted 257 conductors");
        level.removeBlock(pos.above(2), false);
        h.assertFalse(LocalPowerGrid.exceedsLimit(level, pos), "Stale overload");
        h.succeed();
    }

    @GameTest(template = "steam_works_rig", batch = "industrial_power")
    public static void oneBudgetAcrossBranches(GameTestHelper h) {
        var level = h.getLevel();
        var tee = h.absolutePos(new BlockPos(7, 1, 6));
        level.setBlockAndUpdate(tee, ElectricalBlocks.INDUSTRIAL_TRUNK.get().defaultBlockState());
        for (var side : new net.minecraft.core.Direction[] {EAST, WEST}) {
            level.setBlockAndUpdate(tee.relative(side), UtilityBlocks.BANK_II.get().defaultBlockState()
                    .setValue(UtilityBlock.FACING, side.getClockWise()));
        }
        var a = LocalPowerGrid.port(level, tee, NORTH);
        var b = LocalPowerGrid.port(level, tee, SOUTH);
        h.assertTrue(a.receiveEnergy(192, true) == 192 && a.receiveEnergy(192, false) == 192
                && b.receiveEnergy(192, true) == 64 && b.receiveEnergy(192, false) == 64
                && a.receiveEnergy(192, false) == 0, "Shared conductor");
        var left = (BatteryBankEntity) level.getBlockEntity(tee.west());
        var right = (BatteryBankEntity) level.getBlockEntity(tee.east());
        h.assertTrue(left.stored() + right.stored() == 256, "Split feeder conservation");
        h.succeed();
    }

    private static IEnergyStorage energy(ItemStack stack) {
        return stack.getCapability(Capabilities.EnergyStorage.ITEM);
    }

    @GameTest(template = "steam_works_rig", batch = "industrial_power", timeoutTicks = 1350)
    public static void reserveUnderLoad(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(4, 1, 4));
        level.setBlockAndUpdate(pos, UtilityBlocks.BANK_II.get().defaultBlockState());
        var bank = (BatteryBankEntity) level.getBlockEntity(pos);
        for (int floor : new int[] {12800, 32000, 64000}) {
            bank.control(1);
            h.assertTrue(bank.neutralReserve() == floor, "Reserve step");
        }
        var tag = bank.saveWithFullMetadata(level.registryAccess());
        tag.putInt("Energy", Integer.MAX_VALUE);
        level.removeBlockEntity(pos);
        level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess()));
        var b = (BatteryBankEntity) level.getBlockEntity(pos);
        var output = b.port(WEST);
        h.assertTrue(b.stored() == 256000 && b.neutralReserve() == 64000, "Restored level II reserve");
        for (int i = 1; i <= 1263; i++)
            h.runAfterDelay(i, () -> {
                h.assertTrue(output.extractEnergy(152, true) == 152 && output.extractEnergy(152, false) == 152,
                        "Load fell short");
            });
        h.runAfterDelay(1264, () -> {
            h.assertTrue(b.stored() == 64024 && output.extractEnergy(152, false) == 24
                            && output.extractEnergy(1, false) == 0,
                    "Protected floor");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "industrial_power")
    public static void sharedBudget(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(4, 1, 4));
        level.setBlockAndUpdate(pos, UtilityBlocks.BANK_II.get().defaultBlockState());
        var b = (BatteryBankEntity) level.getBlockEntity(pos);
        var input = b.port(EAST);
        var output = b.port(WEST);
        h.assertTrue(input.receiveEnergy(300, false) == 256 && output.extractEnergy(256, false) == 0, "Duplex budget");
        h.runAfterDelay(2, () -> {
            h.assertTrue(output.extractEnergy(192, false) == 192 && input.receiveEnergy(100, true) == 64,
                    "Discharge budget");
            b.slots.setStackInSlot(0, ElectricalEquipment.PACK_II.toStack());
            b.slots.setStackInSlot(1, ElectricalEquipment.PACK_II.toStack());
            b.run(level);
            int total = energy(b.slots.getStackInSlot(0)).getEnergyStored()
                    + energy(b.slots.getStackInSlot(1)).getEnergyStored();
            h.assertTrue(total == 64 && b.stored() == 0 && input.receiveEnergy(1, false) == 0,
                    "Trays exceeded terminal allowance");
            h.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", batch = "industrial_power", timeoutTicks = 550)
    public static void fullCharge(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(4, 1, 4));
        level.setBlockAndUpdate(pos, UtilityBlocks.DOCK_II.get().defaultBlockState());
        var dock = (ChargingDockEntity) level.getBlockEntity(pos);
        var terminal = dock.port(SOUTH);
        var legacy = ElectricalEquipment.PORTABLE_BATTERY.toStack();
        dock.slots.setStackInSlot(0, legacy);
        h.assertTrue(
                terminal.receiveEnergy(200, false) == 32 && terminal.receiveEnergy(1, false) == 0, "Legacy charge");
        var cell = ElectricalEquipment.CELL_II.toStack();
        h.assertTrue(energy(cell).receiveEnergy(100, false) == 32 && energy(cell.copy()).receiveEnergy(1, false) == 0,
                "Copied cell");
        var pack = ElectricalEquipment.PACK_II.toStack();
        h.runAfterDelay(1, () -> {
            h.assertTrue(energy(cell).extractEnergy(30, false) == 16 && energy(cell).extractEnergy(1, false) == 0,
                    "Cell output");
            dock.control(0);
            h.assertTrue(
                    terminal.extractEnergy(200, false) == 16 && terminal.extractEnergy(20, true) == 0, "Legacy supply");
            dock.control(0);
            dock.slots.setStackInSlot(0, pack);
        });
        for (int i = 2; i <= 501; i++)
            h.runAfterDelay(i, () -> {
                h.assertTrue(terminal.receiveEnergy(500, true) == 128 && terminal.receiveEnergy(500, false) == 128
                                && energy(pack).receiveEnergy(1, false) == 0
                                && energy(pack).extractEnergy(1, false) == 0,
                        "Pack duty");
            });
        h.runAfterDelay(502, () -> {
            dock.control(0);
            h.assertTrue(energy(pack).getEnergyStored() == 64000 && terminal.extractEnergy(200, false) == 64
                            && energy(pack).extractEnergy(1, true) == 0,
                    "Pack output");
            h.succeed();
        });
    }
}
