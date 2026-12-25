package exora.industry;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.energy.DynamoBlock;
import exora.energy.DynamoEntity;
import exora.energy.ElectricalBlocks;
import exora.energy.LocalPowerGrid;
import exora.equipment.WorkshopEquipment;
import exora.materials.ElectricalMaterials;
import exora.materials.WorkshopMaterials;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FirstLocalCircuitTest {
    private static final int PLATE_ENERGY = 640;
    private static final int TURNS_PER_PLATE = PLATE_ENERGY / DynamoEntity.STROKE;

    @GameTest(template = "empty")
    public static void electricalSurvivalRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = player(level, "NewEngineer", helper.absolutePos(BlockPos.ZERO));
        var table = new CraftingMenu(1, player.getInventory(),
                ContainerLevelAccess.create(level, helper.absolutePos(BlockPos.ZERO)));
        table.getSlot(1).set(new ItemStack(WorkshopEquipment.WORKSHOP_HAMMER.get()));
        table.getSlot(2).set(new ItemStack(WorkshopMaterials.COPPER_PRESSED_PLATE.get()));
        table.clicked(0, 0, ClickType.QUICK_MOVE, player);
        helper.assertTrue(player.getInventory().countItem(ElectricalMaterials.COPPER_WIRE.get()) == 2
                && table.getSlot(1).getItem().getDamageValue() == 1, "Wire recipe must return the worn hammer and two wire");
        table.getSlot(2).set(new ItemStack(Items.BRICK));
        table.clicked(0, 0, ClickType.QUICK_MOVE, player);
        helper.assertTrue(player.getInventory().countItem(ElectricalMaterials.CERAMIC_INSULATOR.get()) == 1
                && table.getSlot(1).getItem().getDamageValue() == 2, "Brick shaping must spend one hammer use");
        ItemStack wire = new ItemStack(ElectricalMaterials.COPPER_WIRE.get());
        ItemStack insulator = new ItemStack(ElectricalMaterials.CERAMIC_INSULATOR.get());
        ItemStack insulated = craft(helper, 3, List.of(wire, new ItemStack(Items.PAPER), new ItemStack(Items.STRING)),
                ElectricalMaterials.INSULATED_CABLE.get(), 2);
        ItemStack fastener = new ItemStack(Items.IRON_NUGGET);
        craft(helper, 3, List.of(insulated.copyWithCount(1), insulator, fastener), ElectricalBlocks.LOCAL_CABLE.asItem(), 4);
        ItemStack plate = new ItemStack(WorkshopMaterials.IRON_PRESSED_PLATE.get());
        ItemStack shaft = new ItemStack(WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.get());
        craft(helper, 3, List.of(insulator, wire, insulator, plate, shaft, plate, wire, fastener, ItemStack.EMPTY),
                ElectricalBlocks.DYNAMO.asItem(), 1);
        craft(helper, 3, List.of(insulator, wire, insulator, plate, shaft, plate, wire, new ItemStack(Items.COBBLESTONE), ItemStack.EMPTY),
                ElectricalMachines.ELECTRIC_PRESS.asItem(), 1);
        var pressing = level.getRecipeManager().getAllRecipesFor(ElectricalMachines.PRESSING.get());
        helper.assertTrue(pressing.stream().filter(holder -> holder.id().getPath().endsWith("_plate") && holder.value().energy() == PLATE_ENERGY).count() == 2,
                "Both press recipes must cost exactly 640 FE");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 140)
    public static void electricalCircuitReloadAndTwoOperators(GameTestHelper helper) {
        var rig = new Rig(helper);
        FakePlayer second = player(rig.level, "SecondEngineer", rig.pressPos);
        rig.menu(rig.operator);
        ElectricPressMenu otherMenu = rig.menu(second);
        rig.operator.getInventory().setItem(9, new ItemStack(WorkshopMaterials.COPPER_METAL_BLANK.get()));
        rig.operator.containerMenu.clicked(2, 0, ClickType.QUICK_MOVE, rig.operator);
        helper.assertTrue(otherMenu.getSlot(0).getItem().is(WorkshopMaterials.COPPER_METAL_BLANK.get()),
                "Second menu does not observe the same input");
        helper.assertTrue(rig.level.getBlockState(rig.handle).canSurvive(rig.level, rig.handle)
                && !rig.dynamo().acceptsCrank(Direction.EAST), "The crank must fit only the front");
        rig.turn(rig.operator);
        rig.turn(second);
        helper.assertTrue(rig.dynamo().stored() == 80, "Shared crank accepted two strokes in one tick");

        var sequence = helper.startSequence().thenExecuteAfter(8, () -> {
            helper.assertTrue(rig.press().spent() == 80 && rig.dynamo().stored() == 0, "First stroke lost FE");
            rig.level.setBlockAndUpdate(rig.cable, Blocks.AIR.defaultBlockState());
            rig.turn(second);
            reload(rig.level, rig.dynamoPos);
            reload(rig.level, rig.pressPos);
            helper.assertTrue(!otherMenu.stillValid(second), "Menu for replaced block entity remained usable");
        }).thenExecuteAfter(8, () -> {
            helper.assertTrue(rig.press().spent() == 80 && rig.dynamo().stored() == 80,
                    "Disconnected circuit or reload changed saved balances");
            helper.assertTrue(rig.press().condition() == ElectricPressEntity.Condition.DISCONNECTED,
                    "An unplugged press did not distinguish a disconnected port from an unpowered line");
            rig.level.setBlockAndUpdate(rig.cable, ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
            rig.turn(rig.operator);
        });
        for (int turn = 3; turn < TURNS_PER_PLATE; turn++) {
            FakePlayer operator = turn % 2 == 0 ? rig.operator : second;
            sequence.thenExecuteAfter(8, () -> rig.turn(operator));
        }
        sequence.thenExecuteAfter(13, () -> {
            var first = rig.menu(rig.operator);
            var other = rig.menu(second);
            helper.assertTrue(rig.dynamo().stored() == 0 && rig.press().stored() == 0,
                    "A plate did not consume exactly the eight strokes");
            helper.assertTrue(first.getSlot(1).getItem().getCount() == 1 && rig.press().needed() == 0,
                    "First press did not finish exactly one plate");
            first.clicked(1, 0, ClickType.QUICK_MOVE, rig.operator);
            other.clicked(1, 0, ClickType.QUICK_MOVE, second);
            helper.assertTrue(rig.operator.getInventory().countItem(WorkshopMaterials.COPPER_PRESSED_PLATE.get()) == 1
                    && second.getInventory().countItem(WorkshopMaterials.COPPER_PRESSED_PLATE.get()) == 0,
                    "Two menus duplicated a shared result");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void electricalPortsShareCableBudget(GameTestHelper helper) {
        var rig = new Rig(helper);
        BlockPos branch = rig.cable.north();
        rig.placePress(branch, Direction.NORTH);
        BlockPos thirdCable = rig.cable.above().south();
        BlockPos thirdPress = thirdCable.east();
        rig.level.setBlockAndUpdate(rig.cable.south(), ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        rig.level.setBlockAndUpdate(thirdCable, ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        rig.placePress(thirdPress, Direction.EAST);

        rig.load(rig.pressPos, Items.GOLD_INGOT, false);
        rig.load(rig.pressPos, WorkshopMaterials.IRON_METAL_BLANK.get(), true);
        rig.load(branch, WorkshopMaterials.IRON_METAL_BLANK.get(), true);
        rig.load(thirdPress, WorkshopMaterials.IRON_METAL_BLANK.get(), true);
        helper.assertTrue(rig.power(rig.dynamoPos, Direction.WEST) == null && rig.power(rig.dynamoPos, null) == null
                && rig.power(rig.pressPos, Direction.EAST) == null && rig.power(rig.pressPos, Direction.UP) == null,
                "Power capability leaked to a non-electrical face");
        rig.turn(rig.operator);
        var rear = rig.power(rig.dynamoPos, Direction.EAST);
        helper.assertTrue(rear.extractEnergy(100, true) == 16 && rig.dynamo().stored() == 80,
                "Dynamo simulation changed the reserve");
        helper.assertTrue(rear.extractEnergy(10, false) == 10 && rear.extractEnergy(100, false) == 6
                && rear.extractEnergy(100, false) == 0, "Dynamo rate is not a shared per-tick cap");
        var cable = rig.power(rig.cable, Direction.WEST);
        helper.assertTrue(cable.receiveEnergy(40, true) == 16 && total(rig, branch, thirdPress) == 0,
                "Cable simulation stored FE or exceeded the receiving port limit");
        helper.assertTrue(cable.receiveEnergy(40, false) == 16 && cable.receiveEnergy(40, false) == 16
                && cable.receiveEnergy(40, false) == 0 && total(rig, branch, thirdPress) == 32,
                "Branches did not share a 32 FE/t cable budget");
        helper.assertTrue(cable.getEnergyStored() == 0 && cable.getMaxEnergyStored() == 0, "Cable acquired a hidden buffer");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void electricalOversizedCircuitStops(GameTestHelper helper) {
        var rig = new Rig(helper);
        for (int y = 1; y <= LocalPowerGrid.LIMIT; y++)
            rig.level.setBlock(rig.cable.above(y), ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState(), 2);
        rig.load(rig.pressPos, WorkshopMaterials.IRON_METAL_BLANK.get(), true);
        var cable = rig.power(rig.cable, Direction.WEST);
        helper.assertTrue(LocalPowerGrid.exceedsLimit(rig.level, rig.cable)
                && cable.receiveEnergy(16, false) == 0
                && rig.press().condition() == ElectricPressEntity.Condition.CIRCUIT_LIMIT, "Oversized circuit passed FE");
        rig.level.setBlockAndUpdate(rig.cable.above(LocalPowerGrid.LIMIT), Blocks.AIR.defaultBlockState());
        helper.assertTrue(!LocalPowerGrid.exceedsLimit(rig.level, rig.cable) && cable.receiveEnergy(16, false) == 16,
                "Shortening an oversized circuit did not recover it");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 145)
    public static void electricalDirectPowerHoppersAndRedstone(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.level.setBlockAndUpdate(rig.pressPos, Blocks.AIR.defaultBlockState());
        rig.placePress(rig.cable, Direction.EAST);
        var press = (ElectricPressEntity) rig.level.getBlockEntity(rig.cable);
        rig.level.setBlockAndUpdate(rig.cable.above(), Blocks.HOPPER.defaultBlockState());
        rig.level.setBlockAndUpdate(rig.cable.below(), Blocks.HOPPER.defaultBlockState());
        var top = (HopperBlockEntity) rig.level.getBlockEntity(rig.cable.above());
        var bottom = (HopperBlockEntity) rig.level.getBlockEntity(rig.cable.below());
        top.setItem(0, new ItemStack(WorkshopMaterials.IRON_METAL_BLANK.get(), 2));
        BlockPos signal = rig.cable.south();
        rig.level.setBlockAndUpdate(signal, Blocks.REDSTONE_BLOCK.defaultBlockState());
        rig.turn(rig.operator);

        var sequence = helper.startSequence().thenExecuteAfter(9, () -> {
            helper.assertTrue(press.spent() == 0 && rig.dynamo().stored() == 80 && press.condition() == ElectricPressEntity.Condition.PAUSED,
                    "Redstone did not pause new work or the upper hopper failed to load");
            rig.level.setBlockAndUpdate(signal, Blocks.AIR.defaultBlockState());
            rig.turn(rig.operator);
        }).thenExecuteAfter(8, () -> {
            helper.assertTrue(press.spent() > 0 && press.getBlockState().getValue(ElectricPressBlock.LIT), "Direct rear-to-rear FE did not animate an active press");
            rig.level.setBlockAndUpdate(signal, Blocks.REDSTONE_BLOCK.defaultBlockState());
            rig.turn(rig.operator);
        });
        for (int turn = 3; turn < TURNS_PER_PLATE; turn++)
            sequence.thenExecuteAfter(8, () -> rig.turn(rig.operator));
        sequence.thenExecuteAfter(24, () -> {
            helper.assertTrue(bottom.countItem(WorkshopMaterials.IRON_PRESSED_PLATE.get()) == 1
                    && press.condition() == ElectricPressEntity.Condition.PAUSED
                    && press.slots().getStackInSlot(0).getCount() == 1 && press.spent() == 0,
                    "An active job did not finish or paused queued stock or output was mishandled");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void electricalPressRecoversReservedStockOnBreak(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.load(rig.pressPos, WorkshopMaterials.IRON_METAL_BLANK.get(), true);
        rig.load(rig.pressPos, WorkshopMaterials.IRON_METAL_BLANK.get(), true);
        rig.turn(rig.operator);
        helper.startSequence().thenExecuteAfter(6, () -> {
            helper.assertTrue(rig.press().spent() > 0, "No job was in flight before dismantling");
            rig.level.destroyBlock(rig.pressPos, false);
            int blanks = rig.level.getEntitiesOfClass(ItemEntity.class, new AABB(rig.pressPos).inflate(2)).stream()
                    .map(ItemEntity::getItem).filter(s -> s.is(WorkshopMaterials.IRON_METAL_BLANK.get()))
                    .mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(blanks == 2, "Breaking did not recover one queued and one reserved blank");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void electricalBackpressureAndExternalPull(GameTestHelper helper) {
        var rig = new Rig(helper);
        rig.load(rig.pressPos, WorkshopMaterials.IRON_METAL_BLANK.get(), true);
        rig.press().slots().setStackInSlot(1, new ItemStack(WorkshopMaterials.COPPER_PRESSED_PLATE.get()));
        rig.turn(rig.operator);
        var cable = rig.power(rig.cable, Direction.EAST);
        helper.assertTrue(cable.extractEnergy(32, true) == 16 && rig.dynamo().stored() == 80,
                "Cable extraction simulation lost FE or bypassed the source rate");
        helper.assertTrue(cable.extractEnergy(32, false) == 16 && rig.dynamo().stored() == 64,
                "Cable extraction did not debit the actual source");
        helper.startSequence().thenExecuteAfter(8, () -> {
            helper.assertTrue(rig.press().condition() == ElectricPressEntity.Condition.BLOCKED
                    && rig.press().spent() == 0 && rig.dynamo().stored() == 64,
                    "Incompatible output reserved a blank or accepted operating FE");
            var bottom = rig.level.getCapability(Capabilities.ItemHandler.BLOCK, rig.pressPos, Direction.DOWN);
            var blank = new ItemStack(WorkshopMaterials.IRON_METAL_BLANK.get());
            helper.assertTrue(bottom.insertItem(0, blank, false).getCount() == 1, "Bottom port accepted an input");
            helper.assertTrue(bottom.extractItem(0, 1, false).is(WorkshopMaterials.COPPER_PRESSED_PLATE.get()),
                    "Bottom port did not clear the blocking stack");
        }).thenExecuteAfter(8, () -> {
            helper.assertTrue(rig.press().spent() == 64 && rig.press().needed() == PLATE_ENERGY,
                    "Clearing output did not resume with the exact remaining energy");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void ingotReservationAndStalePorts(GameTestHelper helper) {
        var rig = new Rig(helper);
        var press = rig.press();
        var input = press.feedPort();
        var output = press.outputPort();
        var rear = rig.power(rig.pressPos, Direction.WEST);
        var ingots = new ItemStack(Items.IRON_INGOT, 2);
        helper.assertTrue(input.insertItem(0, ingots.copy(), true).isEmpty()
                && input.getStackInSlot(0).isEmpty(), "Ingot simulation mutated queue");
        input.insertItem(0, ingots.copy(), false);
        press.slots().setStackInSlot(1, WorkshopMaterials.IRON_PRESSED_PLATE.toStack(64));
        helper.assertTrue(rear.receiveEnergy(16, false) == 0 && press.condition() == ElectricPressEntity.Condition.BLOCKED,
                "Full tray accepted power");
        output.extractItem(0, 1, false);
        helper.assertTrue(rear.receiveEnergy(7, false) == 7, "Partial supply");
        helper.startSequence().thenExecuteAfter(2, () -> {
            helper.assertTrue(press.spent() == 7 && press.needed() == 640 && input.getStackInSlot(0).getCount() == 1,
                    "Single ingot reservation");
            press.slots().setStackInSlot(1, WorkshopMaterials.IRON_PRESSED_PLATE.toStack(64));
            reload(rig.level, rig.pressPos);
            helper.assertTrue(output.extractItem(0, 64, false).isEmpty() && !input.insertItem(0, ingots, false).isEmpty()
                    && rear.receiveEnergy(16, false) == 0, "Stale port moved resources");
            rig.turn(rig.operator);
        }).thenExecuteAfter(9, () -> {
            helper.assertTrue(rig.dynamo().stored() == 80 && rig.press().spent() == 7
                    && rig.press().condition() == ElectricPressEntity.Condition.BLOCKED, "Blocked job consumed FE");
            rig.press().outputPort().extractItem(0, 64, false);
        }).thenExecuteAfter(8, () -> {
            helper.assertTrue(rig.press().spent() == 87 && rig.dynamo().stored() == 0, "Resume lost FE");
            rig.level.destroyBlock(rig.pressPos, false);
            int recovered = rig.level.getEntitiesOfClass(ItemEntity.class, new AABB(rig.pressPos).inflate(2)).stream()
                    .map(ItemEntity::getItem).filter(s -> s.is(Items.IRON_INGOT)).mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(recovered == 2, "Wrong queued plus reserved ingots");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void cableFollowsTerminals(GameTestHelper helper) {
        var rig = new Rig(helper);
        var oldRear = rig.power(rig.pressPos, Direction.WEST);
        var line = rig.power(rig.cable, Direction.WEST);
        rig.load(rig.pressPos, Items.COPPER_INGOT, true);
        helper.startSequence().thenExecuteAfter(3, () -> {
            var state = rig.level.getBlockState(rig.cable);
            helper.assertTrue(state.getValue(BlockStateProperties.WEST) && state.getValue(BlockStateProperties.EAST)
                    && !state.getValue(BlockStateProperties.UP), "Wrong cable arms");
            rig.placePress(rig.pressPos, Direction.SOUTH);
            helper.assertTrue(oldRear.receiveEnergy(16, false) == 0 && line.receiveEnergy(16, true) == 0,
                    "Rotated terminal accepted FE");
        }).thenExecuteAfter(3, () -> {
            helper.assertFalse(rig.level.getBlockState(rig.cable).getValue(BlockStateProperties.EAST), "Ghost arm");
            rig.placePress(rig.pressPos, Direction.EAST);
        }).thenExecuteAfter(3, () -> {
            helper.assertTrue(rig.level.getBlockState(rig.cable).getValue(BlockStateProperties.EAST)
                    && line.receiveEnergy(16, true) == 16, "Reconnected terminal");
            rig.level.removeBlock(rig.cable, false);
            helper.assertTrue(line.receiveEnergy(16, false) == 0, "Removed cable routed");
        }).thenSucceed();
    }

    @GameTest(template = "empty")
    public static void paidIngotSurvivesPackRemoval(GameTestHelper helper) {
        var rig = new Rig(helper);
        var manager = rig.level.getRecipeManager();
        var original = List.copyOf(manager.getRecipes());
        var registries = rig.level.registryAccess();
        var press = rig.press();
        rig.load(rig.pressPos, Items.IRON_INGOT, true);
        rig.load(rig.pressPos, Items.IRON_INGOT, true);
        rig.power(rig.pressPos, Direction.WEST).receiveEnergy(16, false);
        press.run(rig.level, press.getBlockState());
        var saved = press.saveWithFullMetadata(registries);
        helper.assertTrue(saved.getCompound("Job").getInt("Spent") == 16, "No paid job");
        // Model a saved order with only one tick remaining. Restore packs before yielding to other tests.
        saved.getCompound("Job").putInt("Spent", PLATE_ENERGY - 7);
        var id = saved.getCompound("Job").getString("Recipe");
        try {
            manager.replaceRecipes(original.stream().filter(r -> !r.id().toString().equals(id)).toList());
            rig.level.removeBlockEntity(rig.pressPos);
            rig.level.setBlockEntity(BlockEntity.loadStatic(rig.pressPos, rig.level.getBlockState(rig.pressPos), saved, registries));
            var restored = rig.press();
            helper.assertTrue(rig.power(rig.pressPos, Direction.WEST).receiveEnergy(16, false) == 7, "Overpaid tail");
            restored.run(rig.level, restored.getBlockState());
            helper.assertTrue(ItemStack.matches(restored.outputPort().getStackInSlot(0), WorkshopMaterials.IRON_PRESSED_PLATE.toStack())
                    && restored.condition() == ElectricPressEntity.Condition.INVALID
                    && restored.feedPort().getStackInSlot(0).getCount() == 1
                    && rig.power(rig.pressPos, Direction.WEST).receiveEnergy(16, true) == 0, "Repriced or repeated a removed order");
        } finally {
            manager.replaceRecipes(original);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void ceramicFacesInEveryRotation(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(2, 2, 2));
        for (var block : List.of(ElectricalBlocks.DYNAMO.get(), ElectricalMachines.ELECTRIC_PRESS.get())) {
            for (Direction face : Direction.Plane.HORIZONTAL) {
                var state = block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, face);
                level.setBlockAndUpdate(pos, state);
                var rear = face.getOpposite();
                var hit = state.getShape(level, pos).clip(pos.relative(rear).getCenter(), pos.getCenter(), pos);
                helper.assertTrue(hit != null && hit.getDirection() == rear && hit.getLocation().distanceTo(pos.getCenter()) == .5,
                        "Cannot target ceramic terminal " + rear);
                for (var side : Direction.values()) {
                    var power = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, side);
                    helper.assertTrue((power != null) == (side == rear), "Wrong FE face " + side);
                }
            }
        }
        helper.succeed();
    }

    private static int total(Rig rig, BlockPos branch, BlockPos third) {
        return rig.press().stored() + ((ElectricPressEntity) rig.level.getBlockEntity(branch)).stored()
                + ((ElectricPressEntity) rig.level.getBlockEntity(third)).stored();
    }

    private static ItemStack craft(GameTestHelper helper, int width, List<ItemStack> items, Item expected, int count) {
        var input = CraftingInput.of(width, items.size() / width, items);
        var level = helper.getLevel();
        var result = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow()
                .value().assemble(input, level.registryAccess());
        helper.assertTrue(result.is(expected) && result.getCount() == count, "Wrong result for " + expected);
        return result;
    }

    private static FakePlayer player(ServerLevel level, String name, BlockPos pos) {
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), name));
        player.setPos(Vec3.atCenterOf(pos));
        return player;
    }

    private static void reload(ServerLevel level, BlockPos pos) {
        var tag = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
        level.removeBlockEntity(pos);
        level.setBlockEntity(BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess()));
    }

    private static final class Rig {
        final ServerLevel level;
        final BlockPos dynamoPos, handle, cable, pressPos;
        final FakePlayer operator;

        Rig(GameTestHelper helper) {
            level = helper.getLevel();
            dynamoPos = helper.absolutePos(new BlockPos(1, 2, 2));
            handle = dynamoPos.west();
            cable = dynamoPos.east();
            pressPos = cable.east();
            // GameTest waits for ticking chunks only inside the template. The entire crank line must fit.
            helper.assertTrue(helper.getBounds().contains(Vec3.atCenterOf(handle))
                    && helper.getBounds().contains(Vec3.atCenterOf(pressPos)), "Crank line outside test structure");
            operator = player(level, "Engineer", pressPos);
            level.setBlockAndUpdate(dynamoPos, ElectricalBlocks.DYNAMO.get().defaultBlockState().setValue(DynamoBlock.FACING, Direction.WEST));
            level.setBlockAndUpdate(handle, WorkshopMachines.HAND_CRANK.get().defaultBlockState()
                    .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
            level.setBlockAndUpdate(cable, ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
            placePress(pressPos, Direction.EAST);
        }

        void placePress(BlockPos pos, Direction front) {
            level.setBlockAndUpdate(pos, ElectricalMachines.ELECTRIC_PRESS.get().defaultBlockState()
                    .setValue(ElectricPressBlock.FACING, front));
        }

        void load(BlockPos pos, Item item, boolean accepted) {
            var port = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
            ItemStack input = new ItemStack(item);
            if (port.insertItem(0, input, false).isEmpty() != accepted)
                throw new AssertionError("Unexpected top-port filtering for " + item);
            if (!port.extractItem(0, 1, true).isEmpty()) throw new AssertionError("Top port allowed extraction");
        }

        void turn(FakePlayer viewer) {
            level.getBlockState(handle).useWithoutItem(level, viewer,
                    new BlockHitResult(Vec3.atCenterOf(handle), Direction.WEST, handle, false));
        }

        DynamoEntity dynamo() { return (DynamoEntity) level.getBlockEntity(dynamoPos); }
        ElectricPressEntity press() { return (ElectricPressEntity) level.getBlockEntity(pressPos); }
        net.neoforged.neoforge.energy.IEnergyStorage power(BlockPos pos, Direction side) {
            return level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, side);
        }

        ElectricPressMenu menu(FakePlayer viewer) {
            ElectricPressMenu menu = new ElectricPressMenu(1, viewer.getInventory(), press(), ContainerLevelAccess.create(level, pressPos));
            viewer.containerMenu = menu;
            return menu;
        }
    }
}
