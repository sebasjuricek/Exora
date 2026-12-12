package exora.energy;

import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;

import exora.core.Exora;
import exora.core.MenuFields;
import exora.equipment.ElectricalEquipment;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InfrastructureTest {
    @GameTest(template = "empty", batch = "infrastructure")
    public static void everyMenuFieldSurvivesSignedWordTransport(GameTestHelper helper) {
        int[] cases = {0, -1, 32_768, 65_535, 65_536, 262_144_000, Integer.MAX_VALUE, Integer.MIN_VALUE};
        var server = new MenuFields(cases.length);
        var client = new MenuFields(cases.length);
        for (int i = 0; i < cases.length; i++) server.set(i, cases[i]);
        for (int i = 0; i < server.words().getCount(); i++)
            client.words().set(i, (short) server.words().get(i));
        for (int i = 0; i < cases.length; i++) helper.assertTrue(client.get(i) == cases[i], "Truncated field " + i);
        helper.assertTrue(MenuFields.scale(100, Integer.MAX_VALUE - 1, Integer.MAX_VALUE) == 99
                && MenuFields.scale(48, 200_000_000, 262_144_000) == 36
                && MenuFields.scale(48, 42, 0) == 0, "Invalid wide gauge");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "infrastructure")
    public static void tankFacesShareOneBudgetAndConversionCommitsTogether(GameTestHelper helper) {
        var clock = new AtomicInteger();
        var dirty = new AtomicInteger();
        var tank = new MachineTank(() -> Fluids.LAVA, Integer.MAX_VALUE, 256, clock::get, dirty::incrementAndGet);
        var fill = tank.port(true, () -> true);
        var drain = tank.port(false, () -> true);
        var lava = new FluidStack(Fluids.LAVA, 200);
        helper.assertTrue(fill.fill(new FluidStack(Fluids.WATER, 1), EXECUTE) == 0
                && fill.fill(lava, SIMULATE) == 200 && dirty.get() == 0, "Wrong type or mutating simulation");
        helper.assertTrue(fill.fill(lava, EXECUTE) == 200 && drain.drain(120, SIMULATE).getAmount() == 56
                && drain.drain(120, EXECUTE).getAmount() == 56 && fill.fill(lava, EXECUTE) == 0,
                "Port budget exceeded");
        clock.incrementAndGet();
        helper.assertTrue(drain.drain(500, EXECUTE).getAmount() == 144, "Drain lost stock");
        tank.restore(Integer.MAX_VALUE - 3);
        helper.assertTrue(fill.fill(lava, EXECUTE) == 3, "Wide tank overflow");
        var first = new MachineTank(() -> Fluids.WATER, 100, dirty::incrementAndGet);
        var second = new MachineTank(SteamWorks.STEAM, 100, dirty::incrementAndGet);
        second.restore(81);
        var debit = new MachineTank.Change(tank, -10);
        var a = new MachineTank.Change(first, 30);
        var b = new MachineTank.Change(second, 20);
        int before = dirty.get();
        helper.assertTrue(!MachineTank.exchange(EXECUTE, debit, a, b) && !MachineTank.exchange(EXECUTE, a, a)
                && tank.amount() == Integer.MAX_VALUE && first.amount() == 0, "Partial or aliased settlement");
        second.restore(80);
        helper.assertTrue(MachineTank.exchange(SIMULATE, debit, a, b) && dirty.get() == before
                && MachineTank.exchange(EXECUTE, debit, a, b) && tank.amount() == Integer.MAX_VALUE - 10
                && first.amount() == 30 && second.amount() == 100, "Conversion not conserved");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "infrastructure")
    public static void ratedDockAndSharedReserveRespectIndependentLimits(GameTestHelper helper) {
        var clock = new AtomicInteger();
        var buffer = new PowerBuffer(Integer.MAX_VALUE, 65_536, 65_536, true, clock::get, () -> {});
        buffer.restore(Integer.MAX_VALUE - 20);
        helper.assertTrue(buffer.receiveEnergy(100, false) == 20
                && buffer.extractEnergy(Integer.MAX_VALUE, true) == 65_516
                && buffer.extractEnergy(Integer.MAX_VALUE, false) == 65_516
                && buffer.extractEnergy(1, false) == 0, "Wide bank budget");
        clock.incrementAndGet();
        helper.assertTrue(buffer.receiveEnergy(Integer.MAX_VALUE, false) == 65_516
                && buffer.getEnergyStored() == Integer.MAX_VALUE, "Bank overflow");
        var state = UtilityBlocks.DOCK.get().defaultBlockState();
        var dock = new ChargingDockEntity(UtilityBlocks.DOCK_ENTITY.get(), helper.absolutePos(new BlockPos(1, 1, 1)),
                state, 128, 64);
        dock.setLevel(helper.getLevel());
        dock.slots.setStackInSlot(0, ElectricalEquipment.PORTABLE_BATTERY.toStack());
        var terminal = dock.port(state.getValue(UtilityBlock.FACING).getOpposite());
        int accepted = terminal.receiveEnergy(256, false);
        helper.assertTrue(dock.read(5) == 128 && accepted > 0 && accepted <= 128 && terminal.getEnergyStored() == accepted,
                "Dock ignored socket or item rating");
        helper.assertTrue(dock.control(0) && dock.read(5) == 64
                && terminal.extractEnergy(100, true) <= Math.max(0, 64 - accepted), "Mode change reset the allowance");
        dock.setRemoved();
        helper.assertTrue(terminal.extractEnergy(128, false) == 0, "Stale dock handler transferred");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "infrastructure")
    public static void typedPipeRejectsAdjacentMismatchedRuns(GameTestHelper helper) {
        var level = helper.getLevel();
        var root = helper.absolutePos(new BlockPos(1, 1, 1));
        var water = SteamWorks.WATER_PIPE.get();
        level.setBlockAndUpdate(root, water.defaultBlockState());
        var held = FluidRoutes.endpoint(level, root, Direction.NORTH);
        level.setBlockAndUpdate(root.south(), SteamWorks.STEAM_PIPE.get().defaultBlockState());
        helper.assertFalse(FluidRoutes.terminal(level, root.south(), Direction.NORTH, water), "Incompatible junction");
        level.setBlockAndUpdate(root, SteamWorks.STEAM_PIPE.get().defaultBlockState());
        helper.assertTrue(held.fill(new FluidStack(Fluids.WATER, 100), EXECUTE) == 0, "Outdated inlet accepted water");
        helper.succeed();
    }
}
