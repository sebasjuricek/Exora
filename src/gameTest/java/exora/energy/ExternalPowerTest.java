package exora.energy;

import exora.core.Exora;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@EventBusSubscriber(modid = Exora.MOD_ID)
@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ExternalPowerTest {
    private static final Map<BlockPos, EnergyStorage> SUPPLIES = new HashMap<>();

    @SubscribeEvent
    public static void registerTestSupply(RegisterCapabilitiesEvent event) {
        event.registerBlock(Capabilities.EnergyStorage.BLOCK,
                (level, pos, state, entity, side) -> side == Direction.SOUTH ? SUPPLIES.get(pos) : null,
                Blocks.IRON_BLOCK);
    }

    @GameTest(template = "empty")
    public static void pumpRejectsRecursiveChargeAndChecksSourceAfterPull(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos, SteamWorks.PUMP.get().defaultBlockState().setValue(SteamMachineBlock.FACING, Direction.SOUTH));
        level.setBlockAndUpdate(pos.below(), Blocks.WATER.defaultBlockState());
        var pump = (ElectricPumpEntity) level.getBlockEntity(pos);
        var rear = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, Direction.NORTH);
        var supply = new EnergyStorage(8, 0, 8, 8) {
            @Override public int extractEnergy(int amount, boolean simulate) {
                if (!simulate) {
                    helper.assertTrue(rear.receiveEnergy(8, false) == 0, "Nested charge accepted");
                    level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
                }
                return super.extractEnergy(amount, simulate);
            }
        };
        SUPPLIES.put(pos.north(), supply);
        level.setBlockAndUpdate(pos.north(), Blocks.IRON_BLOCK.defaultBlockState());
        helper.runAfterDelay(6, () -> {
            SUPPLIES.remove(pos.north());
            helper.assertTrue(supply.getEnergyStored() == 0 && rear.getEnergyStored() == 8 && pump.read(1) == 0,
                    "Missing source yielded water or lost power");
            level.setBlockAndUpdate(pos.below(), Blocks.WATER.defaultBlockState());
            helper.runAfterDelay(6, () -> {
                helper.assertTrue(pump.read(1) == 100 && rear.getEnergyStored() == 0, "Stored charge failed to recover");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "empty")
    public static void simultaneousPushAndExtraction(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos, ElectricalBlocks.DYNAMO.get().defaultBlockState()
                .setValue(DynamoBlock.FACING, Direction.SOUTH));
        var dynamo = (DynamoEntity) level.getBlockEntity(pos);
        var rear = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, Direction.NORTH);
        var sink = new EnergyStorage(80, 16, 0) {
            @Override public int receiveEnergy(int amount, boolean simulate) {
                if (!simulate) helper.assertTrue(rear.extractEnergy(16, false) == 0, "Recursive draw spent offered FE");
                return super.receiveEnergy(Math.min(amount, 5), simulate);
            }
        };
        SUPPLIES.put(pos.north(), sink);
        try {
            level.setBlockAndUpdate(pos.north(), Blocks.IRON_BLOCK.defaultBlockState());
            int generated = dynamo.drive(40);
            dynamo.distribute(level);
            helper.assertTrue(sink.getEnergyStored() == 16 && rear.extractEnergy(1, false) == 0
                    && dynamo.stored() + sink.getEnergyStored() == generated, "Partial accepts violated shared cap");
        } finally {
            SUPPLIES.remove(pos.north());
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bankAndDockSettleEvenIfReceiverLocksThem(GameTestHelper helper) {
        var level = helper.getLevel();
        var bankPos = helper.absolutePos(new BlockPos(1, 2, 2));
        var dockPos = bankPos.east(2);
        level.setBlockAndUpdate(bankPos, UtilityBlocks.BANK.get().defaultBlockState()
                .setValue(UtilityBlock.FACING, Direction.EAST));
        level.setBlockAndUpdate(dockPos, UtilityBlocks.DOCK.get().defaultBlockState()
                .setValue(UtilityBlock.FACING, Direction.SOUTH));
        var bank = (BatteryBankEntity) level.getBlockEntity(bankPos);
        var dock = (ChargingDockEntity) level.getBlockEntity(dockPos);
        bank.port(Direction.SOUTH).receiveEnergy(64, false);
        dock.slots.setStackInSlot(0, exora.equipment.ElectricalEquipment.PORTABLE_BATTERY.toStack());
        dock.port(Direction.NORTH).receiveEnergy(32, false);
        dock.control(0);
        dock.control(1);
        helper.runAfterDelay(2, () -> {
            for (var pos : java.util.List.of(bankPos, dockPos)) {
                var terminal = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, Direction.NORTH);
                int before = terminal.getEnergyStored();
                var sink = new EnergyStorage(9) {
                    @Override public int receiveEnergy(int amount, boolean simulate) {
                        if (!simulate) {
                            helper.assertTrue(terminal.extractEnergy(1, false) == 0, "Reentrant draw");
                            if (pos.equals(dockPos)) helper.assertTrue(dock.itemPort(Direction.DOWN)
                                    .extractItem(0, 1, false).isEmpty(), "Hopper took pack during debit");
                            level.setBlockAndUpdate(pos.above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
                        }
                        return super.receiveEnergy(amount, simulate);
                    }
                };
                SUPPLIES.put(pos.north(), sink);
                try {
                    level.setBlockAndUpdate(pos.north(), Blocks.IRON_BLOCK.defaultBlockState());
                    ((LocalPowerGrid.Source) level.getBlockEntity(pos)).distribute(level);
                    helper.assertTrue(sink.getEnergyStored() == 9 && terminal.getEnergyStored() + 9 == before,
                            "Accepted FE was not debited exactly once");
                } finally { SUPPLIES.remove(pos.north()); }
            }
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void removingDockDuringReceiptDropsTheSettledPack(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos, UtilityBlocks.DOCK.get().defaultBlockState()
                .setValue(UtilityBlock.FACING, Direction.SOUTH));
        var dock = (ChargingDockEntity) level.getBlockEntity(pos);
        var pack = exora.equipment.ElectricalEquipment.PORTABLE_BATTERY.toStack();
        pack.set(exora.equipment.ElectricalEquipment.CHARGE.get(), 40);
        dock.slots.setStackInSlot(0, pack);
        dock.control(0);
        var receiver = new EnergyStorage(16) {
            @Override public int receiveEnergy(int amount, boolean simulate) {
                if (!simulate) level.destroyBlock(pos, false);
                return super.receiveEnergy(amount, simulate);
            }
        };
        SUPPLIES.put(pos.north(), receiver);
        try {
            level.setBlockAndUpdate(pos.north(), Blocks.IRON_BLOCK.defaultBlockState());
            dock.distribute(level);
            var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(pos).inflate(1));
            helper.assertTrue(receiver.getEnergyStored() == 16 && drops.size() == 1
                    && drops.getFirst().getItem().getCapability(Capabilities.EnergyStorage.ITEM).getEnergyStored() == 24,
                    "Dropped stock duplicated the received FE");
        } finally { SUPPLIES.remove(pos.north()); }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void externalPullCombinesSourcesWithinCableLimit(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos root = helper.absolutePos(new BlockPos(1, 2, 1));
        BlockPos first = root.north();
        BlockPos second = root.east().north();
        var firstSupply = new EnergyStorage(100, 0, 20, 100);
        var secondSupply = new EnergyStorage(100, 0, 20, 100);
        SUPPLIES.put(first, firstSupply);
        SUPPLIES.put(second, secondSupply);
        try {
            level.setBlockAndUpdate(first, Blocks.IRON_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(second, Blocks.IRON_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(root, ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
            level.setBlockAndUpdate(root.east(), ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());

            int drawn = LocalPowerGrid.pullExternal(level, root.south(), Direction.NORTH, 64);
            helper.assertTrue(drawn == 32, "Pull should combine two supplies up to the 32 FE/t Local Cable limit");
            helper.assertTrue(firstSupply.getEnergyStored() + secondSupply.getEnergyStored() == 168,
                    "Committed source debits should equal the received FE");
            helper.assertTrue(LocalPowerGrid.pullExternal(level, root.south(), Direction.NORTH, 1) == 0,
                    "A second pull should respect the same cable budget");
        } finally {
            SUPPLIES.remove(first);
            SUPPLIES.remove(second);
        }
        helper.succeed();
    }
}
