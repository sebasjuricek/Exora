package exora.energy;

import exora.core.Exora;
import java.util.Arrays;
import java.util.function.IntSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RouteLoadTest {
    @GameTest(batch = "route_load", template = "steam_works_rig")
    public static void loadedBranchesShareTheirRoot(GameTestHelper helper) {
        check(helper, 4, 4, 2);
        check(helper, 16, 8, 6);
        helper.succeed();
    }

    private static void check(GameTestHelper helper, int width, int depth, int y) {
        var level = helper.getLevel();
        BlockPos root = helper.absolutePos(new BlockPos(2, y, 2));
        var cable = ElectricalBlocks.REINFORCED_CABLE.get().defaultBlockState();
        var pipe = SteamWorks.WATER_PIPE.get().defaultBlockState();
        for (int x = 0; x < width; x++) {
            for (int z = 0; z < depth; z++) {
                var node = root.offset(x, 0, z);
                level.setBlockAndUpdate(node, cable);
                level.setBlockAndUpdate(node.above(2), pipe);
            }
        }
        for (int i = 0; i < 4; i++) {
            var sink = root.offset(width, 0, i * depth / 4);
            level.setBlockAndUpdate(sink, UtilityBlocks.BANK.get().defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
            level.setBlockAndUpdate(sink.above(2), SteamWorks.WATER_STORAGE_TANK.get().defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        }
        var line = LocalPowerGrid.endpoint(level, root, Direction.WEST);
        var inlet = FluidRoutes.endpoint(level, root.above(2), Direction.WEST);
        var water = new FluidStack(Fluids.WATER, 150);
        if ("1".equals(System.getenv("EXORA_PROFILE_ROUTES"))) {
            profile("FE " + width * depth, () -> line.receiveEnergy(128, true));
            profile("water " + width * depth, () -> inlet.fill(water, FluidAction.SIMULATE));
            profile("water rebuild " + width * depth, () -> {
                FluidRoutes.invalidate(level);
                return inlet.fill(water, FluidAction.SIMULATE);
            });
        }
        helper.assertTrue(line.receiveEnergy(128, true) == 64 && line.receiveEnergy(128, false) == 64
                && line.receiveEnergy(128, false) == 64 && line.receiveEnergy(128, true) == 0, "Shared FE limit");
        helper.assertTrue(inlet.fill(water, FluidAction.SIMULATE) == 100
                && inlet.fill(water, FluidAction.EXECUTE) == 100
                && inlet.fill(water, FluidAction.EXECUTE) == 0, "Shared water limit");
    }

    private static void profile(String name, IntSupplier simulation) {
        long[] samples = new long[7];
        for (int window = -3; window < samples.length; window++) {
            long start = System.nanoTime();
            for (int call = 0; call < 200; call++)
                if (simulation.getAsInt() <= 0) throw new AssertionError(name);
            if (window >= 0) samples[window] = (System.nanoTime() - start) / 200;
        }
        Arrays.sort(samples);
        System.out.println("Route profile " + name + " median ns per simulation " + samples[3]);
    }
}
