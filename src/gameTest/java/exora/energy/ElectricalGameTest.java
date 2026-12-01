package exora.energy;

import exora.core.Exora;
import exora.industry.ElectricMachines;
import exora.industry.ElectricPressEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Exercises the shipped Electrical loop at its narrowest point: a fuelled generator, one cable and
 * a powered machine that starts empty. If any of the three systems disagrees about the transfer,
 * the press never charges.
 */
@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ElectricalGameTest {
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void cableCarriesChargeToAPoweredMachine(GameTestHelper helper) {
        BlockPos generatorPos = new BlockPos(1, 1, 1);
        BlockPos cablePos = new BlockPos(2, 1, 1);
        BlockPos pressPos = new BlockPos(3, 1, 1);
        helper.setBlock(generatorPos, EnergyContent.COAL_GENERATOR.get());
        helper.setBlock(cablePos, EnergyContent.LOCAL_CABLE.get());
        helper.setBlock(pressPos, ElectricMachines.PRESS.get());

        if (!(helper.getBlockEntity(generatorPos) instanceof CoalGeneratorEntity generator)) {
            helper.fail("The coal generator did not create its block entity");
            return;
        }
        if (!(helper.getBlockEntity(pressPos) instanceof ElectricPressEntity press)) {
            helper.fail("The electric press did not create its block entity");
            return;
        }
        generator.setItem(CoalGeneratorEntity.FUEL, new ItemStack(Items.COAL, 4));

        helper.runAfterDelay(80, () -> {
            helper.assertTrue(generator.burnTime() > 0, "The generator never started burning fuel");
            helper.assertTrue(press.energyStored() > 0,
                    "No charge reached the press through the cable run");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void dynamoReservesCrankWork(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, EnergyContent.DYNAMO.get());
        if (!(helper.getBlockEntity(pos) instanceof DynamoEntity dynamo)) {
            helper.fail("The dynamo did not create its block entity");
            return;
        }
        boolean accepted = dynamo.crank(dynamo.hub(), null);
        helper.assertTrue(accepted, "A hand crank stroke was refused on an empty dynamo");
        helper.assertTrue(dynamo.store().getEnergyStored() == DynamoEntity.STROKE_ENERGY,
                "A stroke did not store its listed energy");
        helper.succeed();
    }
}
