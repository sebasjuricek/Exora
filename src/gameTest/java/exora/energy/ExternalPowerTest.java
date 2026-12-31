package exora.energy;

import exora.core.Exora;
import exora.industry.FoundryEntity;
import exora.industry.FoundryKind;
import exora.industry.FoundryMachines;
import exora.industry.FoundryRecipe;
import exora.industry.FurnacePlan;
import exora.materials.FoundryMaterials;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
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

    @GameTest(template = "steam_works_rig")
    public static void heatRechecksPortAndControllerDuringPull(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(3, 2, 3));
        var plan = new FurnacePlan(pos, Direction.NORTH, true);
        for (int cell : FurnacePlan.ORDER) level.setBlockAndUpdate(plan.pos(cell), plan.expected(cell));
        var machine = (FoundryEntity) level.getBlockEntity(pos);
        var input = level.getCapability(Capabilities.ItemHandler.BLOCK, plan.pos(3), Direction.UP);
        var hatch = level.getCapability(Capabilities.ItemHandler.BLOCK, plan.pos(1), Direction.UP);
        input.insertItem(0, new ItemStack(Items.IRON_INGOT, 4), false);
        input.insertItem(1, new ItemStack(Items.COAL), false);
        hatch.insertItem(0, new ItemStack(Items.CHARCOAL), false);
        // Break the recovery promise during admission, then lose the port again during paid work.
        SUPPLIES.put(pos.north(), new EnergyStorage(72, 0, 24, 72) {
            @Override public int extractEnergy(int amount, boolean simulate) {
                if (!simulate) {
                    if (getEnergyStored() > 24)
                        level.setBlockAndUpdate(plan.pos(6), FurnacePlan.Part.CASING.block().defaultBlockState());
                    else {
                        level.removeBlock(pos, false);
                        level.setBlockAndUpdate(pos, plan.expected(2));
                    }
                }
                return super.extractEnergy(amount, simulate);
            }
        });
        try {
            level.setBlockAndUpdate(pos.north(), Blocks.IRON_BLOCK.defaultBlockState());
            var state = level.getBlockState(pos);
            var ticker = state.getTicker(level, FoundryMachines.ENTITY.get());
            ticker.tick(level, pos, state, machine);
            h.assertTrue(machine.read(1) == 0 && machine.read(6) == 24 && hatch.getStackInSlot(0).getCount() == 1,
                    "Port swap burned a charge");
            level.setBlockAndUpdate(plan.pos(6), plan.expected(6));
            ticker.tick(level, pos, state, machine);
            h.assertTrue(machine.read(1) == 24 && machine.read(4) == 1 && hatch.getStackInSlot(0).isEmpty(),
                    "Buffered payment lost");
        } catch (Throwable failure) {
            SUPPLIES.remove(pos.north());
            throw failure;
        }
        h.startSequence().thenExecuteAfter(2, () -> {
            try {
                h.assertTrue(machine.read(1) == 24 && machine.read(6) == 24 && machine.read(4) == 1
                        && machine.read(0) == FoundryEntity.Status.REFIT.ordinal(), "Missing port advanced paid work");
                level.setBlockAndUpdate(plan.pos(6), plan.expected(6));
            } catch (Throwable failure) {
                SUPPLIES.remove(pos.north());
                throw failure;
            }
        }).thenExecuteAfter(4, () -> {
            SUPPLIES.remove(pos.north());
            var replacement = (FoundryEntity) level.getBlockEntity(pos);
            h.assertTrue(machine.isRemoved() && replacement != machine && replacement.read(1) == 0
                    && replacement.read(6) == 0 && replacement.completedBatches() == 0,
                    "Replaced controller inherited an external draw");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig")
    public static void foundrySelectionCannotChangeTermsDuringPayment(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(3, 2, 3));
        var plan = new FurnacePlan(pos, Direction.NORTH, true);
        var manager = level.getRecipeManager();
        var original = List.copyOf(manager.getRecipes());
        var orders = new ArrayList<RecipeHolder<?>>(original);
        var base = FoundryRecipe.choices(manager, FoundryKind.FURNACE).getFirst().value();
        orders.add(new RecipeHolder<>(ResourceLocation.parse("test:second_heat"), new FoundryRecipe(
                FoundryKind.FURNACE, base.parts(), FoundryMaterials.STEEL_INGOT.toStack(2), 9600, base.secondary())));
        try {
            manager.replaceRecipes(orders);
            for (var kind : List.of(FoundryKind.LATHE, FoundryKind.FURNACE)) {
                if (kind == FoundryKind.LATHE) level.setBlockAndUpdate(pos, kind.block().defaultBlockState());
                else for (int cell : FurnacePlan.ORDER) level.setBlockAndUpdate(plan.pos(cell), plan.expected(cell));
                var machine = (FoundryEntity) level.getBlockEntity(pos);
                var input = level.getCapability(Capabilities.ItemHandler.BLOCK,
                        kind == FoundryKind.LATHE ? pos : plan.pos(3), Direction.UP);
                var stack = kind == FoundryKind.LATHE ? FoundryMaterials.STEEL_INGOT.toStack() : new ItemStack(Items.IRON_INGOT, 4);
                h.assertTrue(input.insertItem(0, stack.copy(), false).isEmpty(), "Stock");
                if (kind == FoundryKind.FURNACE) {
                    input.insertItem(1, new ItemStack(Items.COAL), false);
                    level.getCapability(Capabilities.ItemHandler.BLOCK, plan.pos(1), Direction.UP)
                            .insertItem(0, new ItemStack(Items.CHARCOAL), false);
                }
                var inlet = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, Direction.DOWN);
                var supply = new EnergyStorage(48, 0, 48, 48) {
                    @Override public int extractEnergy(int amount, boolean simulate) {
                        if (!simulate) {
                            h.assertTrue(machine.stepRecipe(1, 1), "Cannot stage second choice");
                            h.assertTrue(inlet.receiveEnergy(1, false) == 0, "Recursive FE credit");
                        }
                        return super.extractEnergy(amount, simulate);
                    }
                };
                SUPPLIES.put(pos.north(), supply);
                level.setBlockAndUpdate(pos.north(), Blocks.IRON_BLOCK.defaultBlockState());
                var state = level.getBlockState(pos);
                state.getTicker(level, FoundryMachines.ENTITY.get()).tick(level, pos, state, machine);
                h.assertTrue(machine.read(5) == 1 && machine.read(1) == 0 && machine.read(2) == 0
                        && machine.read(6) == kind.rate() && ItemStack.matches(stack, input.getStackInSlot(0)),
                        "Stale terms or lost payment on " + kind);
                level.removeBlock(pos.north(), false);
            }
        } finally {
            SUPPLIES.remove(pos.north());
            manager.replaceRecipes(original);
        }
        h.succeed();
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
