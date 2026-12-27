package exora.energy;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.equipment.ElectricalEquipment;
import exora.materials.ElectricalMaterials;
import exora.materials.IndustrialBlocks;
import exora.materials.OreMaterials;
import exora.materials.WorkshopMaterials;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class StatusIndicatorAndConstructionTest {
    @GameTest(template = "empty", timeoutTicks = 60)
    public static void indicatorProbesAnIsolatedLineWithoutUsingEnergy(GameTestHelper helper) {
        var level = helper.getLevel();
        var lamp = helper.absolutePos(new BlockPos(1, 2, 2));
        var cable = lamp.east();
        var cutoff = cable.east();
        var source = cutoff.east();
        place(level, lamp, ElectricalBlocks.STATUS_INDICATOR.get(), Direction.WEST);
        level.setBlockAndUpdate(cable, ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        place(level, cutoff, UtilityBlocks.SWITCH.get(), Direction.SOUTH);
        place(level, source, ElectricalBlocks.DYNAMO.get(), Direction.EAST);
        var dynamo = (DynamoEntity) level.getBlockEntity(source);
        var player = player(level, lamp);
        helper.assertTrue(dynamo.crank(Direction.EAST, player), "Dynamo did not accept a hand stroke");

        helper.startSequence().thenExecuteAfter(10, () -> {
            helper.assertTrue(!lit(level, lamp), "Indicator reported supply through the open switch");
            helper.assertTrue(level.getBlockState(cable).getValue(BlockStateProperties.WEST), "Cable did not attach to the indicator's rear");
            use(level, cutoff, Direction.SOUTH, player);
        }).thenExecuteAfter(10, () -> {
            helper.assertTrue(lit(level, lamp), "Indicator failed to report the available supply with the switch closed");
            helper.assertTrue(dynamo.stored() == DynamoEntity.STROKE, "Indicator consumed energy while monitoring the line");
            var port = level.getCapability(Capabilities.EnergyStorage.BLOCK, cable, Direction.WEST);
            helper.assertTrue(port.extractEnergy(DynamoEntity.RATE, true) == DynamoEntity.RATE,
                    "Monitoring changed the available output or route allowance");
            helper.assertTrue(level.getCapability(Capabilities.EnergyStorage.BLOCK, lamp, Direction.EAST) == null,
                    "Indicator exposes an FE endpoint");
            use(level, cutoff, Direction.SOUTH, player);
        }).thenExecuteAfter(10, () -> {
            helper.assertTrue(!lit(level, lamp), "Indicator stayed lit after the circuit was isolated");
            helper.assertTrue(dynamo.stored() == DynamoEntity.STROKE, "Indicator changed reserve when the circuit opened");
        }).thenSucceed();
    }

    @GameTest(template = "empty", timeoutTicks = 50)
    public static void indicatorModesFollowTheRearInput(GameTestHelper helper) {
        var level = helper.getLevel();
        var lamp = helper.absolutePos(new BlockPos(2, 2, 2));
        var rear = lamp.east();
        var player = player(level, lamp);
        place(level, lamp, ElectricalBlocks.STATUS_INDICATOR.get(), Direction.WEST);
        place(level, rear, ElectricalBlocks.COAL_GENERATOR.get(), Direction.NORTH);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STONE));
        helper.assertTrue(use(level, lamp, Direction.WEST, player) == InteractionResult.PASS
                && level.getBlockState(lamp).getValue(StatusIndicatorBlock.MODE) == StatusIndicatorBlock.Mode.POWER,
                "Indicator handled a held item instead of preserving normal block placement");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        use(level, lamp, Direction.WEST, player);
        helper.assertTrue(level.getBlockState(lamp).getValue(StatusIndicatorBlock.MODE) == StatusIndicatorBlock.Mode.MACHINE
                && !lit(level, lamp), "An idle generator lit the machine indicator");
        level.getCapability(Capabilities.ItemHandler.BLOCK, rear, Direction.UP).insertItem(0, new ItemStack(Items.COAL), false);

        helper.startSequence().thenExecuteAfter(10, () -> {
            helper.assertTrue(lit(level, lamp), "A generator burning fuel did not light the machine indicator");
            use(level, lamp, Direction.WEST, player);
            helper.assertTrue(!lit(level, lamp), "Changing to Redstone retained the previous lamp state");
            level.setBlockAndUpdate(lamp.west(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            helper.assertTrue(!lit(level, lamp), "Indicator accepted redstone at its front");
            level.setBlockAndUpdate(rear, Blocks.REDSTONE_BLOCK.defaultBlockState());
            helper.assertTrue(lit(level, lamp), "Rear redstone did not light the indicator");

            player.setShiftKeyDown(true);
            use(level, lamp, Direction.UP, player);
            BlockState current = level.getBlockState(lamp);
            helper.assertTrue(current.getValue(StatusIndicatorBlock.MODE) == StatusIndicatorBlock.Mode.REDSTONE,
                    "Sneak-use changed the indicator mode");
            var encoded = NbtUtils.writeBlockState(current);
            var decoded = NbtUtils.readBlockState(level.registryAccess().lookupOrThrow(Registries.BLOCK), encoded);
            helper.assertTrue(decoded == current, "Indicator block-state serialization lost its mode, facing or reading");
            helper.assertTrue(!current.isSignalSource(), "Indicator echoed the input as a redstone signal");

            level.setBlockAndUpdate(rear, Blocks.AIR.defaultBlockState());
        }).thenExecuteAfter(10, () -> helper.assertTrue(!lit(level, lamp), "Indicator did not clear after removing the signal"))
                .thenSucceed();
    }

    @GameTest(template = "empty")
    public static void constructionRecipesUseWorkshopPartsAndByproducts(GameTestHelper helper) {
        var plate = WorkshopMaterials.IRON_PRESSED_PLATE.toStack();
        var copper = WorkshopMaterials.COPPER_PRESSED_PLATE.toStack();
        var nugget = new ItemStack(Items.IRON_NUGGET);
        var ash = ElectricalMaterials.ASH.toStack();
        var tailings = OreMaterials.TAILINGS.toStack();
        var cobblestone = new ItemStack(Items.COBBLESTONE);
        var empty = ItemStack.EMPTY;
        var ashAggregate = craft(helper, "ash_aggregate", 3, 3, cross(ash, cobblestone));
        helper.assertTrue(ashAggregate.is(IndustrialBlocks.ASH_AGGREGATE.get().asItem()) && ashAggregate.getCount() == 4,
                "Four Ash and cobblestone must make four Ash Aggregate");
        var tailingsAggregate = craft(helper, "tailings_aggregate", 3, 3, cross(tailings, cobblestone));
        helper.assertTrue(tailingsAggregate.is(OreMaterials.AGGREGATE.get().asItem()) && tailingsAggregate.getCount() == 4,
                "Tailings Aggregate recipe changed");
        var floor = craft(helper, "industrial_flooring", 3, 3, cross(tailingsAggregate.copyWithCount(1), plate));
        helper.assertTrue(floor.is(IndustrialBlocks.INDUSTRIAL_FLOORING.get().asItem()) && floor.getCount() == 4,
                "Four Tailings Aggregate and one plate must make four floor blocks");
        var casing = craft(helper, "iron_casing", 3, 3, cross(plate, nugget));
        helper.assertTrue(casing.is(IndustrialBlocks.IRON_CASING.get().asItem()) && casing.getCount() == 8, "Iron casings did not craft");
        var panels = craft(helper, "copper_panel", 3, 3, cross(copper, nugget));
        helper.assertTrue(panels.is(IndustrialBlocks.COPPER_PANEL.get().asItem()) && panels.getCount() == 8, "Copper panels did not craft");
        var bars = new ItemStack(Items.IRON_BARS);
        var grating = craft(helper, "metal_grating", 3, 2, List.of(plate, empty, plate, bars, nugget, bars));
        helper.assertTrue(grating.is(IndustrialBlocks.METAL_GRATING.get().asItem()) && grating.getCount() == 6, "Metal grating did not craft");
        var gratingPos = helper.absolutePos(new BlockPos(1, 2, 1));
        var gratingState = IndustrialBlocks.METAL_GRATING.get().defaultBlockState();
        helper.getLevel().setBlockAndUpdate(gratingPos, gratingState);
        helper.assertTrue(gratingState.getLightBlock(helper.getLevel(), gratingPos) == 0
                && Block.isShapeFullBlock(gratingState.getCollisionShape(helper.getLevel(), gratingPos)),
                "Metal grating must let light through and support a full walking surface");
        var cell = ElectricalEquipment.BATTERY_CELL.toStack();
        var setter = List.of(empty, plate, empty, WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.toStack(),
                ElectricalMaterials.ELECTRIC_MOTOR.toStack(), ElectricalMaterials.BASIC_CIRCUIT.toStack(), empty, cell, empty);
        var built = craft(helper, "construction_setter", 3, 3, setter);
        helper.assertTrue(built.is(ElectricalEquipment.SETTER.get()) && built.getCount() == 1
                && built.getOrDefault(ElectricalEquipment.CHARGE.get(), -1) == 0, "Steel-free Setter bill");
        cell.set(ElectricalEquipment.CHARGE.get(), 1);
        helper.assertTrue(craft(helper, "construction_setter", 3, 3, setter).isEmpty(), "Craft consumed a charged cell");
        var indicator = craft(helper, "electrical_status_indicator", 3, 3, List.of(empty, new ItemStack(Items.GLASS_PANE), empty,
                ElectricalMaterials.ELECTRICAL_CONTACT.toStack(), new ItemStack(Items.REDSTONE),
                ElectricalMaterials.CERAMIC_INSULATOR.toStack(), empty, plate, empty));
        helper.assertTrue(indicator.is(ElectricalBlocks.STATUS_INDICATOR.get().asItem()) && indicator.getCount() == 1,
                "Status indicator did not craft");
        helper.succeed();
    }

    private static List<ItemStack> cross(ItemStack arm, ItemStack center) {
        var empty = ItemStack.EMPTY;
        return List.of(empty, arm, empty, arm, center, arm, empty, arm, empty);
    }

    private static ItemStack craft(GameTestHelper helper, String id, int width, int height, List<ItemStack> slots) {
        var level = helper.getLevel();
        var key = ResourceLocation.fromNamespaceAndPath(Exora.MOD_ID, id);
        var recipe = (CraftingRecipe) level.getRecipeManager().byKey(key).orElseThrow().value();
        var input = CraftingInput.of(width, height, slots);
        return recipe.matches(input, level) ? recipe.assemble(input, level.registryAccess()) : ItemStack.EMPTY;
    }

    private static FakePlayer player(ServerLevel level, BlockPos pos) {
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "IndicatorTest"));
        player.setPos(Vec3.atCenterOf(pos));
        return player;
    }

    private static void place(ServerLevel level, BlockPos pos, Block block, Direction front) {
        level.setBlockAndUpdate(pos, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, front));
    }

    private static InteractionResult use(ServerLevel level, BlockPos pos, Direction face, FakePlayer player) {
        return level.getBlockState(pos).useWithoutItem(level, player, new BlockHitResult(Vec3.atCenterOf(pos), face, pos, false));
    }

    private static boolean lit(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getValue(StatusIndicatorBlock.LIT);
    }
}
