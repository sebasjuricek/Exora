package exora.energy;

import exora.core.Exora;
import exora.materials.OreMaterials;
import exora.industry.ProductionEntity;
import exora.industry.ProductionMachines;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@EventBusSubscriber(modid = Exora.MOD_ID)
@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SteamAndOreTest {
    private static final Map<BlockPos, IFluidHandler> LOADS = new HashMap<>();

    @SubscribeEvent
    public static void testTerminals(RegisterCapabilitiesEvent event) {
        event.registerBlock(Capabilities.FluidHandler.BLOCK,
                (level, pos, state, entity, side) -> LOADS.get(pos), Blocks.COPPER_BLOCK);
    }

    @GameTest(template = "steam_works_rig")
    public static void severedPipeSettlesOnlyTheAcceptedPrefix(GameTestHelper helper) {
        var rig = new Rig(helper);
        var root = rig.pos(3, 4, 3);
        var bridge = root.east();
        var load = root.west();
        var valve = bridge.east();
        rig.place(root, SteamWorks.STEAM_PIPE.get());
        rig.place(bridge, SteamWorks.STEAM_PIPE.get());
        rig.place(valve, SteamWorks.RELIEF_VALVE.get().defaultBlockState().setValue(SteamMachineBlock.OPEN, true)
                .setValue(SteamMachineBlock.FACING, Direction.EAST));
        var pipe = rig.fluid(root, Direction.DOWN);
        var tank = new MachineTank(SteamWorks.STEAM, 200, () -> {});
        tank.restore(120);
        var port = tank.port(false, () -> true);
        LOADS.put(load, new FluidRoutes.InputPort(SteamWorks.STEAM.get(), 100) {
            @Override public int fill(FluidStack stack, FluidAction action) {
                if (action.execute()) {
                    helper.assertTrue(port.drain(100, action).isEmpty() && pipe.fill(stack, action) == 0,
                            "Nested transfer took offered steam");
                    rig.place(bridge, Blocks.AIR);
                }
                return Math.min(17, stack.getAmount());
            }
        });
        try {
            rig.place(load, Blocks.COPPER_BLOCK);
            helper.assertTrue(tank.push(rig.level, root.below(), Direction.UP, 100) == 17 && tank.amount() == 103
                    && !rig.level.getBlockState(valve).getValue(SteamMachineBlock.LIT),
                    "Discharge followed a stale path after the cut");
            rig.place(load, Blocks.AIR);
            rig.place(bridge, SteamWorks.STEAM_PIPE.get());
            helper.assertTrue(tank.push(rig.level, root.below(), Direction.UP, 100) == 83 && tank.amount() == 20,
                    "Repair forgot the shared per-tick charge");
        } finally {
            LOADS.remove(load);
        }
        helper.succeed();
    }

    @GameTest(template = "steam_works_rig")
    public static void parallelRunsReuseDiscoveryWithoutReservingCapacity(GameTestHelper helper) {
        var rig = new Rig(helper);
        var supply = new FluidStack(SteamWorks.STEAM.get(), 100);
        var lines = new java.util.ArrayList<IFluidHandler>();
        for (int n = 0; n < 16; n++) {
            var root = rig.pos(2 + (n % 4) * 3, 3 + (n / 4) * 2, 2);
            rig.place(root.south(3).below(), SteamWorks.ENGINE.get(), Direction.NORTH);
            for (int i = 0; i < 4; i++) rig.place(root.south(i), SteamWorks.STEAM_PIPE.get());
            lines.add(rig.fluid(root, Direction.NORTH));
        }
        for (var line : lines) helper.assertTrue(line.fill(supply, FluidAction.SIMULATE) == 100, "Discovery failed");
        long start = System.nanoTime();
        int simulated = 0;
        for (int n = 0; n < 64; n++)
            for (var line : lines) simulated += line.fill(supply, FluidAction.SIMULATE);
        long elapsed = System.nanoTime() - start;
        helper.assertTrue(simulated == 102400, "Simulation affected capacity");
        for (var line : lines) helper.assertTrue(line.fill(supply, FluidAction.EXECUTE) == 100
                && line.fill(supply, FluidAction.EXECUTE) == 0, "Line budgets overlapped or were reused");
        System.out.println("16 independent steam lines, 1024 cached simulations in " + elapsed / 1000 + " us");
        helper.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 180)
    public static void boilerStopsFuelAtBackpressureAndRemembersHeat(GameTestHelper helper) {
        var rig = new Rig(helper);
        var pos = rig.pos(2, 3, 2);
        rig.place(pos, SteamWorks.BOILER.get(), Direction.NORTH);
        var boiler = (BoilerEntity) rig.level.getBlockEntity(pos);
        var water = rig.fluid(pos, Direction.SOUTH);
        var steam = rig.fluid(pos, Direction.UP);
        var bucket = new FluidStack(Fluids.WATER, 1000);
        helper.assertTrue(boiler.addBucket() && water.fill(bucket, FluidAction.SIMULATE) == 1000
                && water.getFluidInTank(0).getAmount() == 1000, "Bucket or simulated fill changed the wrong tank");
        helper.assertTrue(water.fill(new FluidStack(SteamWorks.STEAM.get(), 50), FluidAction.EXECUTE) == 0
                && steam.fill(new FluidStack(SteamWorks.STEAM.get(), 50), FluidAction.EXECUTE) == 0
                && rig.fluid(pos, Direction.NORTH) == null, "An incorrect side accepted fluid");
        rig.feed(pos, Direction.NORTH, Items.CHARCOAL.getDefaultInstance());
        helper.startSequence().thenExecuteAfter(110, () -> {
            helper.assertTrue(boiler.read(1) == 500 && boiler.read(3) == 2000 && boiler.read(5) == 300,
                    "A full boiler spent additional heat or water");
            rig.place(pos.west(), Blocks.REDSTONE_BLOCK);
            rig.reload(pos);
            helper.assertTrue(boiler.read(1) == 500 && boiler.read(3) == 2000 && boiler.read(5) == 300,
                    "Boiler reload changed its balances");
            helper.assertTrue(boiler.control(0), "The menu vent did not clear the tank");
        }).thenExecuteAfter(10, () -> {
            helper.assertTrue(boiler.read(3) == 0 && boiler.read(5) == 300, "A paused boiler used its saved burn");
            rig.place(pos.west(), Blocks.AIR);
        }).thenExecuteAfter(10, () -> {
            helper.assertTrue(boiler.read(3) >= 160 && boiler.read(5) <= 292, "Boiler did not restart when unpaused");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 980)
    public static void pumpAndSteamPowerOreLineForAnEntireBurn(GameTestHelper helper) {
        var rig = new Rig(helper);
        var boilerPos = rig.pos(3, 4, 3);
        var pump = rig.pos(3, 3, 2);
        var engine = rig.pos(5, 4, 3);
        var dynamo = rig.pos(6, 4, 3);
        var coal = rig.pos(3, 3, 4);
        var cable = rig.pos(7, 4, 3);
        var crusher = rig.pos(8, 4, 3);
        var furnace = rig.pos(7, 4, 4);
        var relief = boilerPos.above().east().south();
        for (Direction side : List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN))
            rig.place(pump.below().relative(side), Blocks.STONE);
        rig.place(pump.below(), Blocks.WATER);
        rig.place(pump, SteamWorks.PUMP.get(), Direction.NORTH);
        rig.place(coal, ElectricalBlocks.COAL_GENERATOR.get(), Direction.SOUTH);
        rig.place(pump.south(), ElectricalBlocks.LOCAL_CABLE.get());
        rig.place(pump.above(), SteamWorks.WATER_PIPE.get());
        rig.place(boilerPos, SteamWorks.BOILER.get(), Direction.SOUTH);
        rig.place(engine, SteamWorks.ENGINE.get(), Direction.EAST);
        for (var pos : List.of(boilerPos.above(), boilerPos.above().east(), engine.above()))
            rig.place(pos, SteamWorks.STEAM_PIPE.get());
        rig.place(relief, SteamWorks.RELIEF_VALVE.get(), Direction.SOUTH);
        rig.place(dynamo, ElectricalBlocks.DYNAMO.get(), Direction.WEST);
        rig.place(cable, ElectricalBlocks.REINFORCED_CABLE.get());
        rig.place(crusher, ProductionMachines.ORE_CRUSHER.get(), Direction.EAST);
        rig.place(furnace, ProductionMachines.ELECTRIC_FURNACE.get(), Direction.SOUTH);

        rig.place(boilerPos.south(), Blocks.HOPPER.defaultBlockState().setValue(BlockStateProperties.FACING_HOPPER, Direction.NORTH));
        var fuel = (HopperBlockEntity) rig.level.getBlockEntity(boilerPos.south());
        fuel.setItem(0, Items.CHARCOAL.getDefaultInstance());
        rig.feed(coal, Direction.UP, Items.COAL.getDefaultInstance());
        rig.feed(crusher, Direction.UP, new ItemStack(Items.RAW_IRON, 12));
        rig.feed(furnace, Direction.UP, new ItemStack(OreMaterials.CRUSHED_COPPER.get(), 12));
        var boiler = (BoilerEntity) rig.level.getBlockEntity(boilerPos);
        var converter = (DynamoEntity) rig.level.getBlockEntity(dynamo);

        helper.startSequence().thenExecuteAfter(105, () -> {
            helper.assertTrue(converter.outputLimit() == 64 && converter.output() >= 40, "Steam drive did not sustain both loads");
            helper.assertTrue(rig.level.getFluidState(pump.below()).isSource(), "Pump removed its source");
            int burned = boiler.read(5);
            int hot = boiler.read(3);
            rig.reload(boilerPos);
            rig.reload(pump);
            rig.reload(engine);
            rig.reload(dynamo);
            rig.reload(crusher);
            helper.assertTrue(boiler.read(5) == burned && boiler.read(3) == hot, "Reload changed steam or fuel");
        }).thenExecuteAfter(550, () -> {
            helper.assertTrue(boiler.read(5) > 0 && BoilerEntity.CAPACITY - boiler.read(3) < BoilerEntity.STEAM_RATE,
                    "A completed factory load did not backpressure the boiler: steam " + boiler.read(3)
                            + ", heating ticks " + boiler.read(5));
            rig.expect(crusher, 0, OreMaterials.CRUSHED_IRON.get().getDefaultInstance(), 24);
            rig.expect(crusher, 1, OreMaterials.TAILINGS.get().getDefaultInstance(), 12);
            rig.expect(furnace, 0, Items.COPPER_INGOT.getDefaultInstance(), 12);
            rig.place(relief, rig.level.getBlockState(relief).setValue(SteamMachineBlock.OPEN, true));
        }).thenExecuteAfter(220, () -> {
            helper.assertTrue(boiler.read(5) == 0, "Opening the relief line did not resume the saved burn");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 480)
    public static void pairedEnginesUseAnEntireBoilerBurnWithoutVenting(GameTestHelper helper) {
        var rig = new Rig(helper);
        BlockPos boilerPos = rig.pos(5, 4, 5);
        rig.place(boilerPos, SteamWorks.BOILER.get(), Direction.NORTH);
        for (int offset = -2; offset <= 2; offset++)
            rig.place(boilerPos.above().east(offset), SteamWorks.STEAM_PIPE.get());

        BlockPos west = boilerPos.west(2);
        BlockPos east = boilerPos.east(2);
        rig.place(west, SteamWorks.ENGINE.get(), Direction.WEST);
        rig.place(east, SteamWorks.ENGINE.get(), Direction.EAST);
        rig.place(west.west(), ElectricalBlocks.DYNAMO.get(), Direction.EAST);
        rig.place(east.east(), ElectricalBlocks.DYNAMO.get(), Direction.WEST);
        rig.place(west.west(2), UtilityBlocks.BANK.get(), Direction.NORTH);
        rig.place(east.east(2), UtilityBlocks.BANK.get(), Direction.SOUTH);
        var westBank = (BatteryBankEntity) rig.level.getBlockEntity(west.west(2));
        var eastBank = (BatteryBankEntity) rig.level.getBlockEntity(east.east(2));
        var boiler = (BoilerEntity) rig.level.getBlockEntity(boilerPos);
        helper.assertTrue(boiler.addBucket() && boiler.addBucket(), "Could not fill the Boiler for one burn");
        rig.feed(boilerPos, Direction.NORTH, Items.COAL.getDefaultInstance());

        helper.runAfterDelay(440, () -> {
            helper.assertTrue(boiler.read(5) == 0 && boiler.read(1) == 0 && boiler.read(3) == 0,
                    "A two-engine plant should use an entire coal burn and its steam");
            helper.assertTrue(westBank.stored() + eastBank.stored() == 51_200
                            && westBank.stored() > 24_000 && eastBank.stored() > 24_000,
                    "Both Dynamo branches should receive their share of 51,200 FE: west "
                            + westBank.stored() + ", east " + eastBank.stored());
            helper.succeed();
        });
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 170)
    public static void pumpRespectsBackpressureAndChargesOnlyForDrawnBatches(GameTestHelper helper) {
        var rig = new Rig(helper);
        var pumpPos = rig.pos(2, 4, 2);
        var coalPos = pumpPos.south();
        var boilerPos = pumpPos.above().east();
        for (Direction side : List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN))
            rig.place(pumpPos.below().relative(side), Blocks.STONE);
        rig.place(pumpPos.below(), Blocks.WATER);
        rig.place(pumpPos, SteamWorks.PUMP.get(), Direction.NORTH);
        rig.place(coalPos, ElectricalBlocks.COAL_GENERATOR.get(), Direction.SOUTH);
        rig.feed(coalPos, Direction.UP, Items.COAL.getDefaultInstance());
        var pump = (ElectricPumpEntity) rig.level.getBlockEntity(pumpPos);
        var coal = (CoalGeneratorEntity) rig.level.getBlockEntity(coalPos);
        var outlet = rig.fluid(pumpPos, Direction.UP);

        helper.startSequence().thenExecuteAfter(50, () -> {
            helper.assertTrue(pump.read(1) == 400 && outlet.drain(100, FluidAction.SIMULATE).getAmount() == 100
                    && pump.read(1) == 400, "The pump did not stall at its inspection capacity");
            int delivered = (CoalGeneratorEntity.BURN_TICKS - coal.burnRemaining()) * CoalGeneratorEntity.RATE - coal.stored();
            helper.assertTrue(delivered - pump.read(3) == 32, "Four pumped batches did not spend exactly 32 FE");
            rig.place(pumpPos.west(), Blocks.REDSTONE_BLOCK);
            helper.assertTrue(outlet.drain(100, FluidAction.EXECUTE).isEmpty(), "A paused pump exported from its tank");
            rig.place(pumpPos.below(), Blocks.AIR);
            rig.place(pumpPos.above(), SteamWorks.WATER_PIPE.get());
            rig.place(boilerPos, SteamWorks.BOILER.get(), Direction.EAST);
            rig.reload(pumpPos);
        }).thenExecuteAfter(10, () -> {
            helper.assertTrue(pump.read(1) == 400, "Pump lost or moved water while paused across reload");
            rig.place(pumpPos.west(), Blocks.AIR);
        }).thenExecuteAfter(35, () -> {
            var boiler = (BoilerEntity) rig.level.getBlockEntity(boilerPos);
            helper.assertTrue(pump.read(1) == 0 && boiler.read(1) == 400,
                    "Restarting the pump failed to deliver exactly its saved water");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 90)
    public static void pumpReportsIntakeSeparatelyFromDelivery(GameTestHelper helper) {
        var rig = new Rig(helper);
        var pos = rig.pos(2, 4, 2);
        for (Direction side : List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN))
            rig.place(pos.below().relative(side), Blocks.STONE);
        rig.place(pos.below(), Blocks.WATER);
        rig.place(pos, SteamWorks.PUMP.get(), Direction.NORTH);
        var pump = (ElectricPumpEntity) rig.level.getBlockEntity(pos);
        var feed = rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, Direction.SOUTH);
        helper.assertTrue(feed != null && feed.receiveEnergy(8, false) == 8, "Pump could not accept one batch of FE");

        helper.startSequence().thenWaitUntil(() -> {
            helper.assertTrue(pump.read(5) == 100, "No intake batch was reported");
            helper.assertTrue(pump.read(6) == 8 && pump.read(7) == 0 && pump.read(1) == 100
                    && pump.read(0) == SteamMachineEntity.Status.WORKING.ordinal()
                    && rig.level.getBlockState(pos).getValue(SteamMachineBlock.LIT),
                    "A committed intake was reported as an idle or delivered batch");
        }).thenExecute(() -> {
            var outlet = rig.fluid(pos, Direction.UP);
            helper.assertTrue(outlet.drain(75, FluidAction.EXECUTE).getAmount() == 75, "Could not leave a partial buffer");
        }).thenExecuteAfter(8, () -> {
            helper.assertTrue(pump.read(0) == SteamMachineEntity.Status.NO_OUTLET.ordinal() && pump.read(1) == 25,
                    "A missing outlet with partial water was displayed as missing FE");
            rig.place(pos.above(), SteamWorks.WATER_PIPE.get());
        }).thenExecuteAfter(8, () -> {
            helper.assertTrue(pump.read(0) == SteamMachineEntity.Status.OUTPUT_BLOCKED.ordinal() && pump.read(1) == 25
                    && pump.read(5) == 0 && pump.read(6) == 0 && pump.read(7) == 0,
                    "A connected but blocked outlet was reported as working or disconnected");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 90)
    public static void driveAccountsForPartialConversionAndSavedCredit(GameTestHelper helper) {
        var rig = new Rig(helper);
        var engine = rig.pos(2, 3, 2);
        var dynamo = engine.east();
        rig.place(engine, SteamWorks.ENGINE.get(), Direction.EAST);
        rig.place(dynamo, ElectricalBlocks.DYNAMO.get(), Direction.WEST);
        var motor = (SteamEngineEntity) rig.level.getBlockEntity(engine);
        var generator = (DynamoEntity) rig.level.getBlockEntity(dynamo);
        var data = generator.saveWithoutMetadata(rig.level.registryAccess());
        data.putInt("Reserve", 1597);
        generator.loadWithComponents(data, rig.level.registryAccess());
        rig.fluid(engine, Direction.UP).fill(new FluidStack(SteamWorks.STEAM.get(), 10), FluidAction.EXECUTE);
        var output = rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, dynamo, Direction.EAST);
        helper.startSequence().thenExecuteAfter(4, () -> {
            helper.assertTrue(generator.stored() == 1600 && motor.read(1) == 9, "Engine failed to reserve exactly 3 FE: Dynamo " + generator.stored() + ", steam " + motor.read(1));
            rig.reload(engine);
            helper.assertTrue(output.extractEnergy(64, true) == 64 && generator.stored() == 1600, "Simulated drive output mutated charge");
            helper.assertTrue(output.extractEnergy(64, false) == 64 && output.extractEnergy(1, false) == 0,
                    "Drive and ordinary output did not share one budget");
        }).thenExecuteAfter(4, () -> {
            helper.assertTrue(generator.stored() == 1597 && motor.read(1) == 0, "Ten mB failed to account for exactly 64 FE through reload");
            rig.place(engine, Blocks.AIR);
            helper.assertTrue(output.extractEnergy(64, true) == 16, "Removing steam drive failed to restore the hand-crank rating");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig")
    public static void typedPipesShareBudgetAndRecoverAfterSplit(GameTestHelper helper) {
        var rig = new Rig(helper);
        var pipe = rig.pos(2, 3, 2);
        var intakePipe = pipe.east();
        var engine = intakePipe.below();
        var valve = pipe.south();
        rig.place(pipe, SteamWorks.STEAM_PIPE.get());
        rig.place(intakePipe, SteamWorks.STEAM_PIPE.get());
        rig.place(engine, SteamWorks.ENGINE.get(), Direction.EAST);
        rig.place(valve, SteamWorks.RELIEF_VALVE.get().defaultBlockState().setValue(SteamMachineBlock.FACING, Direction.SOUTH)
                .setValue(SteamMachineBlock.OPEN, true));
        var steam = new FluidStack(SteamWorks.STEAM.get(), 140);
        var handler = rig.fluid(pipe, Direction.NORTH);
        var motor = (SteamEngineEntity) rig.level.getBlockEntity(engine);
        helper.assertTrue(handler.fill(new FluidStack(Fluids.WATER, 100), FluidAction.EXECUTE) == 0, "A steam pipe accepted water");
        helper.assertTrue(handler.fill(steam, FluidAction.SIMULATE) == 100 && motor.read(1) == 0,
                "Simulated pipe flow consumed budget or filled an endpoint");
        helper.assertTrue(handler.fill(steam, FluidAction.EXECUTE) == 100 && motor.read(1) == 100
                && rig.fluid(pipe, Direction.UP).fill(steam, FluidAction.EXECUTE) == 0,
                "Pipe did not share capacity or prioritize the engine");
        rig.place(intakePipe, SteamWorks.WATER_PIPE.get());
        helper.runAfterDelay(4, () -> {
            helper.assertTrue(handler.fill(steam, FluidAction.EXECUTE) == 100 && motor.read(1) == 100,
                    "After a split, the relief valve failed to vent or the engine received steam through a water pipe");
            rig.place(intakePipe, SteamWorks.STEAM_PIPE.get());
            helper.runAfterDelay(4, () -> {
                helper.assertTrue(handler.fill(steam, FluidAction.EXECUTE) == 100 && motor.read(1) == 200,
                        "Reconnected route did not recover");
                helper.succeed();
            });
        });
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 240)
    public static void crusherRespectsBothTraysAndAutomatesBothOutputs(GameTestHelper helper) {
        var rig = new Rig(helper);
        var crusher = rig.pos(3, 3, 3);
        var coal = crusher.west();
        rig.place(crusher, ProductionMachines.ORE_CRUSHER.get(), Direction.EAST);
        rig.place(coal, ElectricalBlocks.COAL_GENERATOR.get(), Direction.WEST);
        rig.place(crusher.above(), Blocks.HOPPER);
        rig.place(crusher.below(), Blocks.HOPPER);
        rig.place(crusher.below().south(), Blocks.REDSTONE_BLOCK);
        var entity = (ProductionEntity) rig.level.getBlockEntity(crusher);
        var inventory = entity.saveWithoutMetadata(rig.level.registryAccess());
        var slots = new net.neoforged.neoforge.items.ItemStackHandler(3);
        slots.setStackInSlot(2, new ItemStack(OreMaterials.TAILINGS.get(), 64));
        inventory.put("Inventory", slots.serializeNBT(rig.level.registryAccess()));
        entity.loadWithComponents(inventory, rig.level.registryAccess());
        var feeder = (HopperBlockEntity) rig.level.getBlockEntity(crusher.above());
        feeder.setItem(0, Items.RAW_COPPER.getDefaultInstance());
        rig.feed(coal, Direction.UP, Items.COAL.getDefaultInstance());

        helper.startSequence().thenExecuteAfter(35, () -> {
            helper.assertTrue(entity.read(5) == 2 && entity.needed() == 0 && entity.stored() == 0, "A full tailings bin started a job or accepted FE");
            var extraction = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, crusher, Direction.DOWN);
            helper.assertTrue(extraction.extractItem(1, 64, false).getCount() == 64, "Lower port could not clear tailings");
        }).thenExecuteAfter(17, () -> {
            int spent = entity.spent();
            helper.assertTrue(spent > 0 && spent < 960, "Clearing the second tray did not start crushing");
            rig.reload(crusher);
            helper.assertTrue(entity.spent() == spent && entity.needed() == 960, "Reload lost reserved ore progress");
            rig.place(crusher.below().south(), Blocks.AIR);
        }).thenExecuteAfter(80, () -> {
            var receiver = (HopperBlockEntity) rig.level.getBlockEntity(crusher.below());
            helper.assertTrue(receiver.countItem(OreMaterials.CRUSHED_COPPER.get()) == 2
                    && receiver.countItem(OreMaterials.TAILINGS.get()) == 1, "Hopper did not collect exactly both outputs");
            var crushed = new SingleRecipeInput(OreMaterials.CRUSHED_COPPER.get().getDefaultInstance());
            var smelt = rig.level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, crushed, rig.level).orElseThrow().value();
            helper.assertTrue(smelt.assemble(crushed, rig.level.registryAccess()).is(Items.COPPER_INGOT),
                    "Crushed copper did not have a vanilla smelting result");
            helper.assertTrue(rig.level.getRecipeManager().byKey(ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, "tailings_aggregate")).isPresent(),
                    "Tailings had no construction recipe");
        }).thenSucceed();
    }

    @GameTest(template = "steam_works_rig")
    public static void fluidNetworkCapsLoadedTopologyUntilShortened(GameTestHelper helper) {
        var rig = new Rig(helper);
        var inlet = rig.pos(2, 5, 2);
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 8; z++) rig.place(inlet.offset(x, 0, z), SteamWorks.STEAM_PIPE.get());
        }
        rig.place(inlet.below(), SteamWorks.BOILER.get(), Direction.NORTH);
        var boiler = (BoilerEntity) rig.level.getBlockEntity(inlet.below());
        var extra = inlet.north();
        rig.place(extra, SteamWorks.STEAM_PIPE.get());
        var engine = inlet.east().below();
        rig.place(engine, SteamWorks.ENGINE.get(), Direction.NORTH);
        var port = rig.fluid(inlet, Direction.WEST);
        var supply = new FluidStack(SteamWorks.STEAM.get(), 100);
        helper.assertTrue(port.fill(supply, FluidAction.SIMULATE) == 0 && port.fill(supply, FluidAction.EXECUTE) == 0,
                "An oversized pipe network transferred fluid");
        helper.assertTrue(boiler.blocked(rig.level, SteamWorks.STEAM_PIPE.get(), SteamMachineEntity.Status.STEAM_FULL)
                == SteamMachineEntity.Status.PIPE_LIMIT, "Oversized line gave no diagnostic");
        rig.place(extra, Blocks.AIR);
        helper.assertTrue(port.fill(supply, FluidAction.EXECUTE) == 100, "Shortening the network failed to invalidate its cached route");
        helper.succeed();
    }

    @GameTest(template = "steam_works_rig")
    public static void ratedBankKeepsFullWidthCapacityAndOriginalSaveKeys(GameTestHelper helper) {
        var rig = new Rig(helper);
        var pos = rig.pos(2, 3, 2);
        rig.place(pos, UtilityBlocks.BANK.get(), Direction.NORTH);
        var rating = new BatteryBankEntity.Rating(160_000, 256, 48, 32, List.of(0, 64_000));
        var bank = new BatteryBankEntity(UtilityBlocks.BANK_ENTITY.get(), pos, rig.level.getBlockState(pos), rating);
        bank.setLevel(rig.level);
        var save = new net.minecraft.nbt.CompoundTag();
        save.putInt("Energy", 150_000);
        save.putInt("Reserve", 1);
        bank.loadWithComponents(save, rig.level.registryAccess());
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var menu = bank.createMenu(1, player.getInventory(), player);
        helper.assertTrue(menu.value(0) == 150_000 && menu.value(1) == 64_000 && menu.value(6) == 160_000
                && menu.value(7) == 256, "The bank menu truncated a future rating or reserve");
        helper.assertTrue(bank.signal() == 14 && bank.port(bank.input().getOpposite()).extractEnergy(1000, true) == 256,
                "The bank did not share its specified line rating");
        helper.assertTrue(bank.saveWithoutMetadata(rig.level.registryAccess()).getInt("Energy") == 150_000,
                "Simulation or UI changed the saved bank charge");
        helper.succeed();
    }

    @GameTest(template = "steam_works_rig")
    public static void servicePortsFollowRotationAndReplacement(GameTestHelper helper) {
        var rig = new Rig(helper);
        var pos = rig.pos(2, 3, 2);
        rig.place(pos, SteamWorks.BOILER.get(), Direction.NORTH);
        var inlet = rig.fluid(pos, Direction.SOUTH);
        var fuel = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.NORTH);
        var coal = Items.COAL.getDefaultInstance();
        var water = new FluidStack(Fluids.WATER, 100);
        rig.place(pos, SteamWorks.BOILER.get(), Direction.WEST);
        helper.assertTrue(inlet.fill(water, FluidAction.EXECUTE) == 0 && !fuel.insertItem(0, coal, false).isEmpty(),
                "Stale face accepted service after rotation");
        var current = rig.fluid(pos, Direction.EAST);
        helper.assertTrue(current.fill(water, FluidAction.EXECUTE) == 100, "New inlet rejected water");
        rig.feed(pos, Direction.WEST, coal);
        rig.place(pos, SteamWorks.PUMP.get(), Direction.WEST);
        var feed = rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, Direction.EAST);
        helper.assertTrue(current.fill(water, FluidAction.EXECUTE) == 0 && feed.receiveEnergy(8, true) == 8,
                "Replacement did not retire the old tank");
        rig.place(pos, SteamWorks.PUMP.get(), Direction.NORTH);
        helper.assertTrue(feed.receiveEnergy(8, false) == 0, "Rotated pump accepted FE on old face");
        var rear = rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, Direction.SOUTH);
        rig.place(pos, Blocks.AIR);
        helper.assertTrue(rear.receiveEnergy(8, false) == 0, "Detached pump accepted FE");
        helper.succeed();
    }

    @GameTest(template = "steam_works_rig")
    public static void valveTakesOnlyResidualSteamAndHonorsLock(GameTestHelper helper) {
        var rig = new Rig(helper);
        var root = rig.pos(3, 4, 3);
        var engine = root.below();
        var valve = root.east();
        rig.place(engine, SteamWorks.ENGINE.get(), Direction.WEST);
        rig.place(root, SteamWorks.STEAM_PIPE.get());
        rig.place(valve, SteamWorks.RELIEF_VALVE.get().defaultBlockState()
                .setValue(SteamMachineBlock.FACING, Direction.EAST).setValue(SteamMachineBlock.OPEN, true));
        var inlet = rig.fluid(engine, Direction.UP);
        var line = rig.fluid(root, Direction.NORTH);
        var relief = rig.fluid(valve, Direction.WEST);
        var steam = new FluidStack(SteamWorks.STEAM.get(), 100);
        inlet.fill(steam.copyWithAmount(977), FluidAction.EXECUTE);
        rig.place(valve.east(), Blocks.REDSTONE_BLOCK);
        helper.assertTrue(line.fill(steam, FluidAction.EXECUTE) == 23 && inlet.getFluidInTank(0).getAmount() == 1000
                && !rig.level.getBlockState(valve).getValue(SteamMachineBlock.LIT), "Locked valve wasted surplus");
        rig.place(valve.east(), Blocks.AIR);
        helper.assertTrue(line.fill(steam, FluidAction.SIMULATE) == 77
                && !rig.level.getBlockState(valve).getValue(SteamMachineBlock.LIT)
                && line.fill(steam, FluidAction.EXECUTE) == 77 && relief.fill(steam, FluidAction.EXECUTE) == 23
                && relief.fill(steam, FluidAction.EXECUTE) == 0, "Simulation or shared relief limit failed");
        helper.runAfterDelay(13, () -> {
            helper.assertTrue(!rig.level.getBlockState(valve).getValue(SteamMachineBlock.LIT), "Discharge stuck on");
            helper.succeed();
        });
    }

    @GameTest(template = "steam_works_rig")
    public static void boilerVentRequiresItsOwnLiveConfirmation(GameTestHelper helper) {
        var rig = new Rig(helper);
        var pos = rig.pos(2, 3, 2);
        rig.place(pos, SteamWorks.BOILER.get(), Direction.NORTH);
        var boiler = (BoilerEntity) rig.level.getBlockEntity(pos);
        boiler.addBucket();
        rig.feed(pos, Direction.UP, Items.COAL.getDefaultInstance());
        boiler.run(rig.level, boiler.getBlockState());
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setPos(pos.getCenter());
        var first = boiler.createMenu(1, player.getInventory(), player);
        var other = boiler.createMenu(2, player.getInventory(), player);
        helper.assertTrue(!first.clickMenuButton(player, 0) && first.clickMenuButton(player, 1)
                && !other.clickMenuButton(player, 0) && boiler.read(3) == 20, "Another viewer inherited vent authority");
        helper.assertTrue(first.clickMenuButton(player, 0) && boiler.read(3) == 0
                && boiler.read(5) == 399 && boiler.read(1) == 995, "Vent changed fuel or feed water");
        boiler.run(rig.level, boiler.getBlockState());
        helper.assertTrue(!first.clickMenuButton(player, 0) && boiler.read(3) == 20, "Confirmation was replayed");
        helper.succeed();
    }

    @GameTest(template = "steam_works_rig", timeoutTicks = 150)
    public static void starvedCrusherResumesOnePaidOrder(GameTestHelper helper) {
        var rig = new Rig(helper);
        var pos = rig.pos(2, 3, 2);
        rig.place(pos, ProductionMachines.ORE_CRUSHER.get(), Direction.NORTH);
        rig.feed(pos, Direction.UP, Items.RAW_IRON.getDefaultInstance());
        var energy = rig.level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, Direction.SOUTH);
        var crusher = (ProductionEntity) rig.level.getBlockEntity(pos);
        helper.assertTrue(energy.receiveEnergy(11, false) == 11, "Partial FE refused");
        helper.startSequence().thenExecuteAfter(8, () -> {
            rig.reload(pos);
            helper.assertTrue(crusher.spent() == 11 && crusher.needed() == 960 && crusher.read(7) == 0
                    && !rig.level.getBlockState(pos).getValue(BlockStateProperties.LIT), "Unpaid crusher advanced");
        }).thenExecuteFor(39, () -> helper.assertTrue(energy.receiveEnergy(24, false) == 24, "Missed full increment"))
          .thenExecuteAfter(1, () -> helper.assertTrue(energy.receiveEnergy(24, false) == 13, "Overpaid final work"))
          .thenExecuteAfter(3, () -> {
              rig.expect(pos, 0, OreMaterials.CRUSHED_IRON.get().getDefaultInstance(), 2);
              rig.expect(pos, 1, OreMaterials.TAILINGS.get().getDefaultInstance(), 1);
              helper.assertTrue(crusher.stored() == 0 && crusher.needed() == 0, "Order remained funded");
          }).thenSucceed();
    }

    private record Rig(GameTestHelper helper, ServerLevel level) {
        Rig(GameTestHelper helper) { this(helper, helper.getLevel()); }
        BlockPos pos(int x, int y, int z) { return helper.absolutePos(new BlockPos(x, y, z)); }
        void place(BlockPos pos, Block block) { place(pos, block.defaultBlockState()); }
        void place(BlockPos pos, Block block, Direction front) {
            place(pos, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, front));
        }
        void place(BlockPos pos, BlockState state) { level.setBlockAndUpdate(pos, state); }
        IFluidHandler fluid(BlockPos pos, Direction side) { return level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side); }
        void reload(BlockPos pos) {
            var entity = level.getBlockEntity(pos);
            entity.loadWithComponents(entity.saveWithoutMetadata(level.registryAccess()), level.registryAccess());
        }
        void feed(BlockPos pos, Direction side, ItemStack input) {
            var items = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
            helper.assertTrue(items != null && items.insertItem(0, input, false).isEmpty(), "Machine rejected test stock");
        }
        void expect(BlockPos pos, int slot, ItemStack sample, int count) {
            var store = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.DOWN);
            var stack = store == null ? ItemStack.EMPTY : store.getStackInSlot(slot);
            helper.assertTrue(stack.is(sample.getItem()) && stack.getCount() == count, "Unexpected output in slot " + slot + ": " + stack);
        }
    }
}
