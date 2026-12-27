package exora.energy;

import exora.core.Exora;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WaterStorageTankTest {
    @GameTest(template = "steam_works_rig")
    public static void tankSharesOneWaterBalanceBetweenPortsAndBuckets(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(3, 4, 3));
        var state = SteamWorks.WATER_STORAGE_TANK.get().defaultBlockState().setValue(SteamMachineBlock.FACING, Direction.EAST);
        level.setBlockAndUpdate(pos, state);
        var tank = (WaterStorageTankEntity) level.getBlockEntity(pos);
        var inlet = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.WEST);
        var outlet = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.DOWN);
        var water = new FluidStack(Fluids.WATER, 9000);

        helper.assertTrue(inlet != null && outlet != null && inlet.getTankCapacity(0) == 8000
                && level.getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.EAST) == null
                && level.getCapability(Capabilities.FluidHandler.BLOCK, pos, null) == null, "Tank ports ignored their sides");
        helper.assertTrue(inlet.fill(water, FluidAction.SIMULATE) == 8000 && tank.read(1) == 0
                && inlet.fill(new FluidStack(SteamWorks.STEAM.get(), 1000), FluidAction.EXECUTE) == 0
                && outlet.fill(water, FluidAction.EXECUTE) == 0, "Tank violated capacity, medium or simulation");
        helper.assertTrue(inlet.fill(water, FluidAction.EXECUTE) == 8000 && tank.signal() == 15
                && inlet.drain(500, FluidAction.EXECUTE).isEmpty()
                && outlet.drain(500, FluidAction.SIMULATE).getAmount() == 500 && tank.read(1) == 8000
                && tank.getUpdateTag(level.registryAccess()).getInt("Gauge") == 16, "Shared balance or full-level gauge was incorrect");

        var save = tank.saveWithoutMetadata(level.registryAccess());
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos, state);
        tank = (WaterStorageTankEntity) level.getBlockEntity(pos);
        helper.assertTrue(tank.read(1) == 0 && outlet.drain(500, FluidAction.EXECUTE).isEmpty()
                && outlet.getFluidInTank(0).isEmpty() && inlet.getTankCapacity(0) == 0,
                "Replacement or old capability retained the removed tank's water");
        tank.loadWithComponents(save, level.registryAccess());
        inlet = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.WEST);
        outlet = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.DOWN);
        helper.assertTrue(tank.read(1) == 8000 && tank.displayedFill() == 1 && outlet.drain(250, FluidAction.EXECUTE).getAmount() == 250,
                "Tank failed to restore its water balance");
        var west = BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, level, pos, Direction.WEST);
        helper.assertTrue(west.getCapability() == inlet, "Tank inlet did not cache on its original face");
        level.setBlock(pos, state.setValue(SteamMachineBlock.FACING, Direction.NORTH), Block.UPDATE_CLIENTS);
        var south = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.SOUTH);
        helper.assertTrue(west.getCapability() == null && inlet.getFluidInTank(0).isEmpty() && inlet.fill(water, FluidAction.EXECUTE) == 0
                && south.fill(water, FluidAction.SIMULATE) == 250, "A rotated tank kept the old inlet live");
        level.setBlockAndUpdate(pos.north(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        helper.assertTrue(south.fill(water, FluidAction.EXECUTE) == 0 && outlet.drain(100, FluidAction.EXECUTE).isEmpty(),
                "Redstone failed to pause the automated ports");

        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var hand = InteractionHand.MAIN_HAND;
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.EAST, pos, false);
        player.setItemInHand(hand, Items.BUCKET.getDefaultInstance());
        level.getBlockState(pos).useItemOn(player.getItemInHand(hand), level, player, hand, hit);
        helper.assertTrue(player.getItemInHand(hand).is(Items.WATER_BUCKET) && tank.read(1) == 6750,
                "Manual bucket withdrawal failed while automation was paused");
        level.getBlockState(pos).useItemOn(player.getItemInHand(hand), level, player, hand, hit);
        helper.assertTrue(player.getItemInHand(hand).is(Items.BUCKET) && tank.read(1) == 7750,
                "Manual bucket filling failed to restore exactly 1,000 mB");
        level.getBlockState(pos).useItemOn(Items.WATER_BUCKET.getDefaultInstance(), level, player, hand, hit);
        helper.assertTrue(tank.read(1) == 7750, "Tank accepted part of a bucket without room for all of it");
        var menu = tank.createMenu(1, player.getInventory(), player);
        helper.assertTrue(menu.value(1) == 7750 && menu.value(2) == 8000, "Tank panel truncated its quantities");
        helper.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 180)
    public static void tankBuffersPumpAndResumesBoilerFeedAfterASplit(GameTestHelper helper) {
        var level = helper.getLevel();
        var pumpPos = helper.absolutePos(new BlockPos(2, 3, 2));
        var tankPos = pumpPos.above().east(2);
        var outletPos = tankPos.below();
        var boilerPos = outletPos.east();
        for (Direction side : List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN))
            level.setBlockAndUpdate(pumpPos.below().relative(side), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pumpPos.below(), Blocks.WATER.defaultBlockState());
        level.setBlockAndUpdate(pumpPos, SteamWorks.PUMP.get().defaultBlockState());
        level.setBlockAndUpdate(pumpPos.above(), SteamWorks.WATER_PIPE.get().defaultBlockState());
        level.setBlockAndUpdate(pumpPos.above().east(), SteamWorks.WATER_PIPE.get().defaultBlockState());
        level.setBlockAndUpdate(tankPos, SteamWorks.WATER_STORAGE_TANK.get().defaultBlockState()
                .setValue(SteamMachineBlock.FACING, Direction.EAST));
        level.setBlockAndUpdate(boilerPos, SteamWorks.BOILER.get().defaultBlockState().setValue(SteamMachineBlock.FACING, Direction.EAST));
        level.setBlockAndUpdate(pumpPos.south(), ElectricalBlocks.COAL_GENERATOR.get().defaultBlockState()
                .setValue(SupplyBlock.FACING, Direction.SOUTH));
        level.getCapability(Capabilities.ItemHandler.BLOCK, pumpPos.south(), Direction.UP)
                .insertItem(0, Items.COAL.getDefaultInstance(), false);
        var tank = (WaterStorageTankEntity) level.getBlockEntity(tankPos);
        var boiler = (BoilerEntity) level.getBlockEntity(boilerPos);
        var pipe = SteamWorks.WATER_PIPE.get().defaultBlockState();
        int[] buffered = new int[1];

        helper.startSequence().thenExecuteAfter(36, () -> {
            buffered[0] = tank.read(1);
            helper.assertTrue(buffered[0] >= 500 && buffered[0] <= 1000 && boiler.read(1) == 0
                    && tank.status == SteamMachineEntity.Status.NO_OUTLET, "Pump did not charge the disconnected tank");
            level.setBlockAndUpdate(pumpPos.west(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(outletPos, pipe);
        }).thenExecuteAfter(8, () -> {
            helper.assertTrue(boiler.read(1) == 200 && tank.read(7) == 100, "Tank did not export at the scheduled batch rate");
            level.setBlockAndUpdate(outletPos, Blocks.AIR.defaultBlockState());
            tank.loadWithComponents(tank.saveWithoutMetadata(level.registryAccess()), level.registryAccess());
        }).thenExecuteAfter(8, () -> {
            helper.assertTrue(boiler.read(1) == 200 && tank.read(1) == buffered[0] - 200
                    && tank.status == SteamMachineEntity.Status.NO_OUTLET, "Saved tank fed a disconnected boiler");
            level.setBlockAndUpdate(outletPos, pipe);
            level.setBlockAndUpdate(outletPos.east(2), Blocks.REDSTONE_BLOCK.defaultBlockState());
        }).thenExecuteAfter(40, () -> {
            helper.assertTrue(tank.read(1) == 0 && boiler.read(1) == buffered[0]
                    && !level.getBlockState(tankPos).getValue(SteamMachineBlock.LIT),
                    "Reconnected line failed to drain its saved water into the boiler");
        }).thenSucceed();
    }
}
