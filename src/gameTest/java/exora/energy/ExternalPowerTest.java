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
