package exora.industry;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.energy.CoalGeneratorEntity;
import exora.energy.ElectricalBlocks;
import exora.energy.GeneratorCondition;
import exora.energy.LocalCableBlock;
import exora.energy.LocalPowerGrid;
import exora.energy.PowerMeterEntity;
import exora.energy.ReinforcedCableBlock;
import exora.materials.ElectricalMaterials;
import exora.materials.WorkshopMaterials;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PhaseBProductionTest {
    @GameTest(template = "empty")
    public static void recipeGraphAndCatalogValues(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var pressing = level.getRecipeManager().getAllRecipesFor(ElectricalMachines.PRESSING.get());
        helper.assertTrue(pressing.size() == 4, "Expected two Phase A plates and two Phase B components");
        helper.assertTrue(pressing.stream().filter(holder -> holder.value().energy() == 640).count() == 2,
                "Phase A plate recipes must remain at 640 FE");
        helper.assertTrue(pressing.stream().filter(holder -> holder.value().energy() == 960).count() == 2,
                "Formed Case and Contact Strip must cost 960 FE");
        helper.assertTrue(pressing.stream().anyMatch(holder -> holder.value().addition().test(new ItemStack(Items.IRON_NUGGET))),
                "Formed Case must require an iron nugget fitting");

        var milling = level.getRecipeManager().getAllRecipesFor(ElectricalMachines.WIRE_MILLING.get());
        helper.assertTrue(milling.size() == 1, "Wire Mill needs one plate recipe");
        helper.assertTrue(milling.getFirst().value().energy() == 480
                        && milling.getFirst().value().result().is(ElectricalMaterials.COPPER_WIRE.get())
                        && milling.getFirst().value().result().getCount() == 6,
                "Wire Mill must turn one plate into six wire for 480 FE");

        var assembling = level.getRecipeManager().getAllRecipesFor(ElectricalMachines.ASSEMBLING.get());
        helper.assertTrue(assembling.size() == 6, "Expected six Electronics Workbench recipes");
        int[] costs = {320, 480, 640, 640, 960, 480};
        for (int cost : costs)
            helper.assertTrue(assembling.stream().anyMatch(holder -> holder.value().energy() == cost),
                    "Missing workbench cost " + cost);
        helper.assertTrue(level.getRecipeManager().getRecipeFor(RecipeType.SMELTING,
                        new SingleRecipeInput(new ItemStack(Items.RAW_IRON)), level).isPresent(),
                "Electric Furnace must be able to use vanilla smelting recipes");

        assertCraft(helper, "coal_generator", List.of(
                plate(), ceramic(), plate(),
                plate(), shaft(), plate(),
                wire(), new ItemStack(Items.FURNACE), wire()));
        assertCraft(helper, "electric_furnace", List.of(
                plate(), ItemStack.EMPTY, plate(),
                plate(), new ItemStack(Items.FURNACE), plate(),
                ceramic(), wire(), ceramic()));
        assertCraft(helper, "wire_mill", List.of(
                plate(), new ItemStack(ElectricalMaterials.CONTACT_STRIP.get()), plate(),
                plate(), shaft(), plate(),
                ceramic(), new ItemStack(ElectricalMaterials.INSULATED_CABLE.get()), ceramic()));
        assertCraft(helper, "electronics_workbench", List.of(
                plate(), new ItemStack(ElectricalMaterials.CONTACT_STRIP.get()), plate(),
                wire(), new ItemStack(Items.CRAFTING_TABLE), wire(),
                new ItemStack(Items.PAPER), shaft(), ceramic()));
        assertCraft(helper, "reinforced_cable", shapeless(
                new ItemStack(ElectricalMaterials.INSULATED_CABLE.get()),
                new ItemStack(ElectricalMaterials.INSULATED_CABLE.get()),
                new ItemStack(WorkshopMaterials.COPPER_PRESSED_PLATE.get()),
                ceramic(), new ItemStack(ElectricalMaterials.FORMED_CASE.get())));
        assertCraft(helper, "power_meter", shapeless(
                wire(), new ItemStack(Items.REDSTONE), ceramic(), plate(), new ItemStack(Items.GLASS)));
        assertCraft(helper, "electric_motor", shapeless(
                new ItemStack(ElectricalMaterials.WOUND_COIL.get()), shaft(),
                new ItemStack(ElectricalMaterials.FORMED_CASE.get())));
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 400)
    public static void generatorBurnsFuelIntoAshAndFeedsFurnace(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos generatorPos = pos(helper, 1, 1, 1);
        BlockPos cablePos = pos(helper, 2, 1, 1);
        BlockPos furnacePos = pos(helper, 3, 1, 1);
        place(level, generatorPos, ElectricalBlocks.COAL_GENERATOR.get().defaultBlockState());
        place(level, cablePos, ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        place(level, furnacePos, ElectricalMachines.ELECTRIC_FURNACE.get().defaultBlockState()
                .setValue(ProcessingBlock.FACING, Direction.EAST));
        CoalGeneratorEntity generator = (CoalGeneratorEntity) level.getBlockEntity(generatorPos);
        ElectricFurnaceEntity furnace = (ElectricFurnaceEntity) level.getBlockEntity(furnacePos);
        generator.slots().setStackInSlot(CoalGeneratorEntity.FUEL, new ItemStack(Items.BAMBOO_BLOCK));
        furnace.slots().setStackInSlot(0, new ItemStack(Items.RAW_IRON, 8));

        helper.startSequence().thenExecuteAfter(280, () -> {
            helper.assertTrue(generator.totalBurn() == 200 && generator.burnTime() == 0,
                    "Bamboo must burn for exactly 200 ticks");
            helper.assertTrue(generator.slots().getStackInSlot(CoalGeneratorEntity.FUEL).isEmpty(),
                    "Fuel must be consumed once");
            helper.assertTrue(generator.slots().getStackInSlot(CoalGeneratorEntity.ASH).is(ElectricalMaterials.ASH.get())
                            && generator.slots().getStackInSlot(CoalGeneratorEntity.ASH).getCount() == 1,
                    "A completed burn must leave exactly one ash");
            helper.assertTrue(furnace.slots().getStackInSlot(1).is(Items.IRON_INGOT)
                            && furnace.slots().getStackInSlot(1).getCount() == 6,
                    "Six 800 FE smelts must complete from generator power");
        }).thenSucceed();
    }


    @GameTest(template = "empty")
    public static void generatorPausesAtFullReserveAndRedstone(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos generatorPos = pos(helper, 1, 1, 1);
        place(level, generatorPos, ElectricalBlocks.COAL_GENERATOR.get().defaultBlockState());
        CoalGeneratorEntity generator = (CoalGeneratorEntity) level.getBlockEntity(generatorPos);
        generator.slots().setStackInSlot(CoalGeneratorEntity.FUEL, new ItemStack(Items.COAL));
        for (int tick = 0; tick < 110; tick++) generator.tick(level);
        helper.assertTrue(generator.stored() == CoalGeneratorEntity.CAPACITY,
                "Generator must fill its 2,400 FE reserve");
        helper.assertTrue(generator.condition() == GeneratorCondition.RESERVE_FULL,
                "A full reserve must pause the burn");
        int beforeRedstone = generator.burnTime();
        place(level, generatorPos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        for (int tick = 0; tick < 5; tick++) generator.tick(level);
        helper.assertTrue(generator.condition() == GeneratorCondition.PAUSED
                        && generator.burnTime() == beforeRedstone,
                "Redstone must pause the burn without deleting progress");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 480)
    public static void generatorAshBackpressureAndCompletion(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos generatorPos = pos(helper, 1, 1, 1);
        BlockPos furnacePos = pos(helper, 2, 1, 1);
        place(level, generatorPos, ElectricalBlocks.COAL_GENERATOR.get().defaultBlockState());
        place(level, furnacePos, ElectricalMachines.ELECTRIC_FURNACE.get().defaultBlockState()
                .setValue(ProcessingBlock.FACING, Direction.EAST));
        CoalGeneratorEntity generator = (CoalGeneratorEntity) level.getBlockEntity(generatorPos);
        ElectricFurnaceEntity furnace = (ElectricFurnaceEntity) level.getBlockEntity(furnacePos);
        generator.slots().setStackInSlot(CoalGeneratorEntity.FUEL, new ItemStack(Items.COAL));
        furnace.slots().setStackInSlot(0, new ItemStack(Items.RAW_IRON, 16));
        helper.startSequence()
                .thenExecuteAfter(390, () -> generator.slots().setStackInSlot(
                        CoalGeneratorEntity.ASH, new ItemStack(ElectricalMaterials.ASH.get(), 64)))
                .thenExecuteAfter(20, () -> {
                    helper.assertTrue(generator.burnTime() == 0 && generator.totalBurn() == 400,
                            "Coal burn must complete at 400 ticks: burn=" + generator.burnTime()
                                    + " total=" + generator.totalBurn() + " stored=" + generator.stored()
                                    + " output=" + furnace.slots().getStackInSlot(1).getCount()
                                    + " input=" + furnace.slots().getStackInSlot(0).getCount());
                    helper.assertTrue(generator.condition() == GeneratorCondition.ASH_BLOCKED,
                            "A full ash slot must block the generator instead of duplicating ash");
                    helper.assertTrue(generator.slots().getStackInSlot(CoalGeneratorEntity.ASH).getCount() == 64,
                            "Blocked ash must remain a single stack");
                    helper.succeed();
                });
    }

    @GameTest(template = "empty", timeoutTicks = 110)
    public static void wireMillAndWorkbenchConsumeExactPower(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos millPos = pos(helper, 3, 1, 1);
        place(level, pos(helper, 1, 1, 1), ElectricalBlocks.COAL_GENERATOR.get().defaultBlockState());
        place(level, pos(helper, 2, 1, 1), ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        place(level, millPos, ElectricalMachines.WIRE_MILL.get().defaultBlockState()
                .setValue(ProcessingBlock.FACING, Direction.EAST));
        ((CoalGeneratorEntity) level.getBlockEntity(pos(helper, 1, 1, 1))).slots()
                .setStackInSlot(CoalGeneratorEntity.FUEL, new ItemStack(Items.BAMBOO_BLOCK));
        WireMillEntity mill = (WireMillEntity) level.getBlockEntity(millPos);
        mill.slots().setStackInSlot(0, new ItemStack(WorkshopMaterials.COPPER_PRESSED_PLATE.get()));

        BlockPos benchPos = pos(helper, 3, 1, 4);
        place(level, pos(helper, 1, 1, 4), ElectricalBlocks.COAL_GENERATOR.get().defaultBlockState());
        place(level, pos(helper, 2, 1, 4), ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        place(level, benchPos, ElectricalMachines.ELECTRONICS_WORKBENCH.get().defaultBlockState()
                .setValue(ProcessingBlock.FACING, Direction.EAST));
        ((CoalGeneratorEntity) level.getBlockEntity(pos(helper, 1, 1, 4))).slots()
                .setStackInSlot(CoalGeneratorEntity.FUEL, new ItemStack(Items.BAMBOO_BLOCK));
        ElectronicsWorkbenchEntity bench = (ElectronicsWorkbenchEntity) level.getBlockEntity(benchPos);
        bench.slots().setStackInSlot(0, new ItemStack(ElectricalMaterials.CONTACT_STRIP.get()));
        bench.slots().setStackInSlot(1, new ItemStack(ElectricalMaterials.COPPER_WIRE.get()));
        helper.assertTrue(bench.matchCount() == 1 && bench.cost() == 320,
                "Contact Strip plus wire must be one 320 FE assembly");
        bench.slots().setStackInSlot(2, new ItemStack(ElectricalMaterials.COPPER_WIRE.get()));
        helper.assertTrue(bench.matchCount() == 0,
                "Workbench must reject extra occupied trays instead of consuming them");
        bench.slots().setStackInSlot(2, ItemStack.EMPTY);

        helper.startSequence().thenExecuteAfter(60, () -> {
            helper.assertTrue(mill.slots().getStackInSlot(0).isEmpty() && mill.slots().getStackInSlot(1).getCount() == 6,
                    "Wire Mill must consume one plate and produce six wire");
            helper.assertTrue(mill.stored() == 0 && mill.spent() == 0, "Wire Mill must settle its energy and job");
            helper.assertTrue(bench.slots().getStackInSlot(4).is(ElectricalMaterials.ELECTRICAL_CONTACT.get())
                            && bench.slots().getStackInSlot(4).getCount() == 2,
                    "Electrical Contact assembly must yield two contacts");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 110)
    public static void hopperRulesBackpressureAndOutputExtraction(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos furnacePos = pos(helper, 3, 2, 1);
        place(level, pos(helper, 1, 2, 1), ElectricalBlocks.COAL_GENERATOR.get().defaultBlockState());
        place(level, pos(helper, 2, 2, 1), ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        place(level, furnacePos, ElectricalMachines.ELECTRIC_FURNACE.get().defaultBlockState()
                .setValue(ProcessingBlock.FACING, Direction.EAST));
        place(level, furnacePos.above(), Blocks.HOPPER.defaultBlockState());
        ((CoalGeneratorEntity) level.getBlockEntity(pos(helper, 1, 2, 1))).slots()
                .setStackInSlot(CoalGeneratorEntity.FUEL, new ItemStack(Items.COAL));
        ElectricFurnaceEntity furnace = (ElectricFurnaceEntity) level.getBlockEntity(furnacePos);
        var top = (HopperBlockEntity) level.getBlockEntity(furnacePos.above());
        top.setItem(0, new ItemStack(Items.RAW_IRON, 2));
        HopperBlockEntity.pushItemsTick(level, furnacePos.above(), level.getBlockState(furnacePos.above()), top);
        helper.assertTrue(furnace.slots().getStackInSlot(0).getCount() == 1,
                "Upper hopper must feed the input side");
        helper.assertTrue(furnace.feedPort().extractItem(0, 1, true).isEmpty(),
                "Input side must not allow extraction");
        helper.assertTrue(furnace.outputPort().insertItem(0, new ItemStack(Items.IRON_INGOT), true).getCount() == 1,
                "Output side must reject insertion");
        furnace.slots().setStackInSlot(1, new ItemStack(Items.IRON_INGOT, 64));

        helper.startSequence().thenExecuteAfter(2, () -> {
            helper.assertTrue(furnace.condition() == ProcessingCondition.BLOCKED,
                    "Full output must backpressure the machine; condition=" + furnace.condition()
                            + " input=" + furnace.slots().getStackInSlot(0)
                            + " output=" + furnace.slots().getStackInSlot(1)
                            + " job=" + furnace.needed() + "/" + furnace.spent());
            furnace.slots().setStackInSlot(1, ItemStack.EMPTY);
            helper.assertTrue(furnace.energyPort(Direction.WEST).receiveEnergy(16, false) == 16,
                    "Cleared output must reopen the energy port");
            place(level, furnacePos.below(), Blocks.HOPPER.defaultBlockState());
        }).thenExecuteAfter(55, () -> {
            var bottom = (HopperBlockEntity) level.getBlockEntity(furnacePos.below());
            helper.assertTrue(bottom.getItem(0).is(Items.IRON_INGOT),
                    "Lower hopper must extract output without inserting into it");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 80)
    public static void powerMeterAndCableTiers(GameTestHelper helper) {
        helper.assertTrue(LocalPowerGrid.RATE == 32 && LocalPowerGrid.LIMIT == 256,
                "Phase A cable baseline must not change");
        helper.assertTrue(ElectricalBlocks.LOCAL_CABLE.get().transferRate() == 32
                        && ElectricalBlocks.REINFORCED_CABLE.get().transferRate() == 128
                        && ElectricalBlocks.POWER_METER.get().transferRate() == 128,
                "Cable tiers and inline meter must publish the documented rates");
        helper.assertTrue(ElectricalBlocks.LOCAL_CABLE.get() instanceof LocalCableBlock
                && ElectricalBlocks.REINFORCED_CABLE.get() instanceof ReinforcedCableBlock,
                "Cable blocks must be registered through the shared conductor implementation");

        ServerLevel level = helper.getLevel();
        BlockPos generatorPos = pos(helper, 1, 1, 1);
        BlockPos meterPos = pos(helper, 2, 1, 1);
        BlockPos furnacePos = pos(helper, 3, 1, 1);
        place(level, generatorPos, ElectricalBlocks.COAL_GENERATOR.get().defaultBlockState());
        place(level, meterPos, ElectricalBlocks.POWER_METER.get().defaultBlockState());
        place(level, furnacePos, ElectricalMachines.ELECTRIC_FURNACE.get().defaultBlockState()
                .setValue(ProcessingBlock.FACING, Direction.EAST));
        CoalGeneratorEntity generator = (CoalGeneratorEntity) level.getBlockEntity(generatorPos);
        PowerMeterEntity meter = (PowerMeterEntity) level.getBlockEntity(meterPos);
        ElectricFurnaceEntity furnace = (ElectricFurnaceEntity) level.getBlockEntity(furnacePos);
        generator.slots().setStackInSlot(CoalGeneratorEntity.FUEL, new ItemStack(Items.BAMBOO_BLOCK));
        furnace.slots().setStackInSlot(0, new ItemStack(Items.RAW_IRON, 4));
        helper.startSequence().thenExecuteAfter(12, () -> {
            helper.assertTrue(meter.lastTransfer() == 20 && meter.average() > 0 && meter.direction() == 1,
                    "Inline meter must record the exact accepted transfer and supplying direction");
            helper.assertTrue(meter.limit() == 128 && meter.signal() >= 0 && meter.signal() <= 15,
                    "Meter limit and comparator range must stay bounded");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void persistenceAndBreakRecovery(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos generatorPos = pos(helper, 1, 1, 1);
        place(level, generatorPos, ElectricalBlocks.COAL_GENERATOR.get().defaultBlockState());
        CoalGeneratorEntity generator = (CoalGeneratorEntity) level.getBlockEntity(generatorPos);
        generator.slots().setStackInSlot(CoalGeneratorEntity.FUEL, new ItemStack(Items.COAL));
        for (int tick = 0; tick < 10; tick++) generator.tick(level);
        int stored = generator.stored();
        int burn = generator.burnTime();
        reload(level, generatorPos);
        CoalGeneratorEntity reloaded = (CoalGeneratorEntity) level.getBlockEntity(generatorPos);
        helper.assertTrue(reloaded.stored() == stored && reloaded.burnTime() == burn
                        && reloaded.slots().getStackInSlot(CoalGeneratorEntity.FUEL).isEmpty(),
                "Generator reserve and burn progress must survive reload");

        BlockPos millPos = pos(helper, 1, 1, 4);
        place(level, millPos, ElectricalMachines.WIRE_MILL.get().defaultBlockState()
                .setValue(ProcessingBlock.FACING, Direction.EAST));
        WireMillEntity mill = (WireMillEntity) level.getBlockEntity(millPos);
        mill.slots().setStackInSlot(0, new ItemStack(WorkshopMaterials.COPPER_PRESSED_PLATE.get()));
        IEnergyStorage power = level.getCapability(Capabilities.EnergyStorage.BLOCK, millPos, Direction.WEST);
        helper.assertTrue(power != null && power.receiveEnergy(16, false) == 16, "Mill must accept test power");
        mill.run(level, level.getBlockState(millPos));
        helper.assertTrue(mill.needed() == 480 && mill.spent() == 16, "Mill job must start and reserve its input");
        reload(level, millPos);
        WireMillEntity reloadedMill = (WireMillEntity) level.getBlockEntity(millPos);
        helper.assertTrue(reloadedMill.needed() == 480 && reloadedMill.spent() == 16,
                "Active mill job and progress must survive reload");

        BlockPos brokenPos = pos(helper, 1, 1, 7);
        place(level, brokenPos, ElectricalMachines.WIRE_MILL.get().defaultBlockState()
                .setValue(ProcessingBlock.FACING, Direction.EAST));
        WireMillEntity broken = (WireMillEntity) level.getBlockEntity(brokenPos);
        broken.slots().setStackInSlot(0, new ItemStack(WorkshopMaterials.COPPER_PRESSED_PLATE.get()));
        IEnergyStorage brokenPower = level.getCapability(Capabilities.EnergyStorage.BLOCK, brokenPos, Direction.WEST);
        helper.assertTrue(brokenPower != null && brokenPower.receiveEnergy(16, false) == 16,
                "Break-recovery rig must accept power");
        broken.run(level, level.getBlockState(brokenPos));
        level.destroyBlock(brokenPos, false);
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(brokenPos).inflate(2));
        helper.assertTrue(drops.stream().anyMatch(entity -> entity.getItem().is(WorkshopMaterials.COPPER_PRESSED_PLATE.get())),
                "Breaking an active machine must recover its reserved input");
        helper.succeed();
    }


    @GameTest(template = "empty")
    public static void processingMenuReflectsLiveMachine(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos benchPos = pos(helper, 1, 1, 1);
        place(level, benchPos, ElectricalMachines.ELECTRONICS_WORKBENCH.get().defaultBlockState()
                .setValue(ProcessingBlock.FACING, Direction.EAST));
        ElectronicsWorkbenchEntity bench = (ElectronicsWorkbenchEntity) level.getBlockEntity(benchPos);
        bench.slots().setStackInSlot(0, new ItemStack(ElectricalMaterials.CONTACT_STRIP.get()));
        bench.slots().setStackInSlot(1, new ItemStack(ElectricalMaterials.COPPER_WIRE.get()));

        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "PhaseBMenuTester"));
        ProcessingMenu menu = new ProcessingMenu(ProcessingKind.ELECTRONICS_WORKBENCH, 1, player.getInventory(),
                bench, net.minecraft.world.inventory.ContainerLevelAccess.create(level, benchPos));
        helper.assertTrue(menu.matches() == 1 && menu.cost() == 320 && menu.stored() == 0,
                "Menu must show the live match and cost before work starts");
        helper.assertTrue(bench.energyPort(Direction.WEST).receiveEnergy(16, false) == 16,
                "Bench must accept rear power for the menu test");
        bench.run(level, level.getBlockState(benchPos));
        menu.broadcastChanges();
        helper.assertTrue(menu.spent() == 16 && menu.needed() == 320,
                "Menu broadcast must expose live job progress");
        helper.assertTrue(menu.condition() == ProcessingCondition.WORKING,
                "Menu broadcast must expose the live working state");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void phaseACompatibilityIsPreserved(GameTestHelper helper) {
        helper.assertTrue(exora.energy.DynamoEntity.STROKE == 80 && exora.energy.DynamoEntity.RATE == 16,
                "Phase A dynamo values must not change");
        helper.assertTrue(exora.industry.ElectricPressEntity.RATE == 16
                        && exora.industry.ElectricPressEntity.CAPACITY == 640,
                "Phase A press values must not change");
        var player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "PhaseBEngineer"));
        player.setPos(helper.absolutePos(BlockPos.ZERO).getCenter());
        ElectricPressMenu menu = new ElectricPressMenu(1, player.getInventory());
        helper.assertTrue(menu.slots.size() == 39, "Press menu must keep three machine slots and 36 player slots");
        helper.assertTrue(menu.getSlot(0).getContainerSlot() == 0 && menu.getSlot(1).getContainerSlot() == 1
                        && menu.getSlot(38).getContainerSlot() == 2,
                "Press menu slot indices 0, 1 and 38 must keep their Phase A meaning");
        var pressing = helper.getLevel().getRecipeManager().getAllRecipesFor(ElectricalMachines.PRESSING.get());
        helper.assertTrue(pressing.stream().filter(holder -> holder.value().energy() == 640).count() == 2,
                "Phase A plate recipes remain available");
        helper.succeed();
    }

    private static ItemStack plate() { return new ItemStack(WorkshopMaterials.IRON_PRESSED_PLATE.get()); }
    private static ItemStack ceramic() { return new ItemStack(ElectricalMaterials.CERAMIC_INSULATOR.get()); }
    private static ItemStack wire() { return new ItemStack(ElectricalMaterials.COPPER_WIRE.get()); }
    private static ItemStack shaft() { return new ItemStack(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get()); }

    private static List<ItemStack> shapeless(ItemStack... items) {
        List<ItemStack> input = new ArrayList<>(List.of(
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY,
                ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY));
        for (int index = 0; index < items.length; index++) input.set(index, items[index]);
        return input;
    }

    private static void assertCraft(GameTestHelper helper, String name, List<ItemStack> input) {
        var result = helper.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING,
                CraftingInput.of(3, 3, input), helper.getLevel());
        helper.assertTrue(result.isPresent() && result.get().value().getResultItem(helper.getLevel().registryAccess())
                        .is(switch (name) {
                            case "coal_generator" -> ElectricalBlocks.COAL_GENERATOR.asItem();
                            case "electric_furnace" -> ElectricalMachines.ELECTRIC_FURNACE.asItem();
                            case "wire_mill" -> ElectricalMachines.WIRE_MILL.asItem();
                            case "electronics_workbench" -> ElectricalMachines.ELECTRONICS_WORKBENCH.asItem();
                            case "reinforced_cable" -> ElectricalBlocks.REINFORCED_CABLE.asItem();
                            case "power_meter" -> ElectricalBlocks.POWER_METER.asItem();
                            case "electric_motor" -> ElectricalMaterials.ELECTRIC_MOTOR.get();
                            default -> throw new IllegalArgumentException(name);
                        }),
                "Crafting recipe missing or wrong result for " + name);
    }

    private static BlockPos pos(GameTestHelper helper, int x, int y, int z) {
        return helper.absolutePos(new BlockPos(x, y, z));
    }

    private static void place(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlockAndUpdate(pos, state);
    }

    private static void reload(ServerLevel level, BlockPos pos) {
        var tag = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
        level.removeBlockEntity(pos);
        level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess()));
    }
}