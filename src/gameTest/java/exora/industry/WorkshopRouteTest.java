package exora.industry;

import static exora.equipment.WorkshopEquipment.WORKSHOP_HAMMER;
import static exora.materials.ElectricalMaterials.*;
import static exora.materials.FoundryMaterials.*;
import static exora.materials.WorkshopMaterials.*;
import static net.minecraft.world.item.Items.*;

import com.mojang.authlib.GameProfile;
import exora.core.Exora;
import exora.energy.CoalGeneratorEntity;
import exora.energy.DynamoEntity;
import exora.energy.ElectricalBlocks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Exora.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WorkshopRouteTest {
    private static final class Shop {
        final GameTestHelper h;
        final ServerLevel level;
        final FakePlayer player;
        final BlockPos frame, handle;
        final Map<Item, Integer> stock = new HashMap<>();
        ItemStack hammer = ItemStack.EMPTY;

        Shop(GameTestHelper helper) {
            h = helper;
            level = h.getLevel();
            frame = h.absolutePos(new BlockPos(1, 2, 2));
            handle = frame.north();
            player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "Toolmaker"));
            player.setPos(frame.getX()+.5, frame.getY()+.81-player.getEyeHeight(), frame.getZ()-1.8);
            player.setYRot(0);
            player.setXRot(0);
        }

        void connect(net.minecraft.world.level.block.Block machine) {
            take(machine, 1);
            level.setBlockAndUpdate(frame.south(), machine.defaultBlockState()
                    .setValue(ProductionBlock.FACING, Direction.SOUTH));
        }

        void feed(int slot, ItemLike item, int count) {
            var port = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,
                    frame.south(), Direction.UP);
            h.assertTrue(port.insertItem(slot, take(item, count), false).isEmpty(), "Failed to load " + item);
        }

        void product(ItemLike item, int count) {
            var port = level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,
                    frame.south(), Direction.DOWN);
            h.assertTrue(ItemStack.matches(port.extractItem(0, 64, false), new ItemStack(item, count)), "Expected " + item);
            supply(item, count);
        }

        void assemble(ItemLike result) {
            var bench = (ProductionEntity) level.getBlockEntity(frame.south());
            var recipes = ProductionRecipe.workbenchRecipes(level.getRecipeManager());
            for (int i = 0; i < recipes.size(); i++) {
                int index = bench.read(5);
                if (recipes.get(index).value().result().is(result.asItem())) return;
                h.assertTrue(bench.stepRecipe(1, index), "Selector locked");
            }
            throw new AssertionError("Missing assembly " + result);
        }

        void mount() {
            level.setBlockAndUpdate(frame, WorkshopMachines.MECHANICAL_PRESS.get().defaultBlockState());
            level.setBlockAndUpdate(handle, WorkshopMachines.HAND_CRANK.get().defaultBlockState());
        }

        void supply(ItemLike item, int n) { stock.merge(item.asItem(), n, Integer::sum); }

        ItemStack take(ItemLike item, int n) {
            h.assertTrue(stock.merge(item.asItem(), -n, Integer::sum) >= 0, "Missing " + item);
            return new ItemStack(item, n);
        }

        // Use the real crafting result slot and keep every surviving hammer component.
        void craft(ItemLike expected, ItemLike... grid) {
            var menu = new CraftingMenu(4, player.getInventory(), ContainerLevelAccess.create(level, frame));
            player.containerMenu = menu;
            for (int i=0; i<grid.length; i++) {
                if (grid[i] == null) continue;
                if (grid[i] == WORKSHOP_HAMMER) {
                    menu.getSlot(i+1).set(hammer);
                    hammer = ItemStack.EMPTY;
                } else menu.getSlot(i+1).set(take(grid[i], 1));
            }
            menu.clicked(0, 0, ClickType.PICKUP, player);
            var result = menu.getCarried();
            h.assertTrue(result.is(expected.asItem()), "Expected " + expected + " but received " + result);
            if (expected == WORKSHOP_HAMMER) hammer = result;
            else supply(expected, result.getCount());
            menu.setCarried(ItemStack.EMPTY);
            for (int i=1; i<=9; i++) {
                var left = menu.getSlot(i).getItem();
                if (left.isEmpty()) continue;
                h.assertTrue(left.is(WORKSHOP_HAMMER) && hammer.isEmpty(), "Unexpected crafting remainder");
                hammer = left;
                menu.getSlot(i).set(ItemStack.EMPTY);
            }
            player.containerMenu = player.inventoryMenu;
        }

        MechanicalPressEntity press() { return (MechanicalPressEntity) level.getBlockEntity(frame); }

        void form(ItemStack stack) {
            player.setItemInHand(InteractionHand.OFF_HAND, hammer);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            level.getBlockState(frame).useItemOn(stack, level, player, InteractionHand.MAIN_HAND, hit(frame));
            hammer = player.getOffhandItem();
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        }

        void collect(ItemLike item, int count) {
            var out = press().removeItem(1, 64);
            h.assertTrue(out.is(item.asItem()) && out.getCount() == count, "Expected " + count + " plates, got " + out);
            supply(item, count);
        }

        BlockHitResult hit(BlockPos pos) { return new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false); }
        void tap() { level.getBlockState(handle).useWithoutItem(level, player, hit(handle)); }
        PressActions.Turn ticket() { return new PressActions.Turn(handle, press().turnKey()); }
        void pulse() {
            var request = ticket();
            h.assertTrue(request.grant() != null && PressActions.continueTurn(player, request), "No valid grip for next stroke");
            h.assertFalse(PressActions.continueTurn(player, request), "Repeated a stroke");
        }
    }

    @GameTest(template = "empty")
    public static void traceDryShopByStation(GameTestHelper h) {
        var catalog = MaterialOrders.catalog(h.getLevel());
        // Check the two plate routes and the same dry parts used in the powered FoundryTest run.
        record Route(ItemLike station, ItemStack result, int fe, ItemStack... stock) {}
        var routes = List.of(
                new Route(WorkshopMachines.MECHANICAL_PRESS, IRON_PRESSED_PLATE.toStack(), 0, IRON_METAL_BLANK.toStack()),
                new Route(ElectricalMachines.ELECTRIC_PRESS, IRON_PRESSED_PLATE.toStack(), 640, new ItemStack(IRON_INGOT)),
                new Route(ElectricalMachines.ELECTRIC_PRESS, FORMED_CASE.toStack(), 960,
                        IRON_PRESSED_PLATE.toStack(), new ItemStack(IRON_NUGGET)),
                new Route(CRAFTING_TABLE, ELECTRIC_MOTOR.toStack(), 0,
                        WOUND_COIL.toStack(), WORKSHOP_SHAFT_ASSEMBLY.toStack(), FORMED_CASE.toStack()),
                new Route(FoundryMachines.POWER_LATHE, STEEL_ROD.toStack(2), 1920, STEEL_INGOT.toStack()),
                new Route(FoundryMachines.POWER_LATHE, DRIVEN_AXLE.toStack(), 2880,
                        STEEL_INGOT.toStack(), WORKSHOP_SHAFT_ASSEMBLY.toStack()),
                new Route(FoundryMachines.ASSEMBLY_BENCH, STEEL_FRAME.toStack(), 2880,
                        STEEL_ROD.toStack(4), IRON_PRESSED_PLATE.toStack(2)),
                new Route(FoundryMachines.ASSEMBLY_BENCH, LINEAR_ACTUATOR.toStack(), 3840, STEEL_ROD.toStack(),
                        WORKSHOP_SHAFT_ASSEMBLY.toStack(), IRON_PRESSED_PLATE.toStack(), COPPER_WIRE.toStack(2)),
                new Route(FoundryMachines.ASSEMBLY_BENCH, CONTROL_ASSEMBLY.toStack(), 2880, BASIC_CIRCUIT.toStack(),
                        CONTROL_RELAY.toStack(), COPPER_WIRE.toStack(2), STEEL_INGOT.toStack()),
                new Route(FoundryMachines.ASSEMBLY_BENCH, DRIVETRAIN_ASSEMBLY.toStack(), 4800,
                        DRIVEN_AXLE.toStack(), ELECTRIC_MOTOR.toStack(), WOUND_COIL.toStack(), STEEL_ROD.toStack()));
        for (Route route : routes) {
            var bill = catalog.stream().filter(b -> b.station().is(route.station.asItem()) && b.energy()==route.fe
                    && ItemStack.matches(b.result(), route.result) && b.shortage(List.of(route.stock))==null)
                    .findFirst().orElseThrow(() -> new AssertionError("Missing dry route " + route.result));
            h.assertTrue(bill.strokes()==(route.station == WorkshopMachines.MECHANICAL_PRESS ? 4 : 0), "Stroke budget");
            for (var part : route.stock) {
                part.shrink(1);
                h.assertTrue(bill.shortage(List.of(route.stock))!=null, "Missing part ignored " + route.result);
                part.grow(1);
            }
        }
        h.succeed();
    }

    @GameTest(template = "press_rig", timeoutTicks = 230)
    public static void vanillaStockToFirstElectricalPair(GameTestHelper h) {
        firstPair(h, rig -> h.succeed());
    }

    @GameTest(template = "press_rig", timeoutTicks = 480)
    public static void firstPlateToFirstCircuit(GameTestHelper h) {
        firstPair(h, rig -> {
            // Add only Workshop products and vanilla stock. Keep the first powered copper plate.
            rig.supply(IRON_PRESSED_PLATE, 9);
            rig.supply(COPPER_PRESSED_PLATE, 4);
            rig.supply(IRON_NUGGET, 2);
            rig.supply(STICK, 2);
            rig.supply(BRICK, 7);
            rig.supply(FURNACE, 1);
            rig.supply(STRING, 1);
            rig.supply(PAPER, 2);
            rig.supply(REDSTONE, 1);
            rig.supply(CHARCOAL, 1);
            for (int i=0; i<7; i++) rig.craft(CERAMIC_INSULATOR, WORKSHOP_HAMMER, BRICK);
            for (int i=0; i<2; i++) {
                rig.craft(COPPER_WIRE, COPPER_PRESSED_PLATE, WORKSHOP_HAMMER);
                rig.craft(WORKSHOP_SHAFT_ASSEMBLY, IRON_PRESSED_PLATE, STICK, IRON_NUGGET);
            }
            rig.craft(INSULATED_CABLE, COPPER_WIRE, STRING, PAPER);
            rig.craft(ElectricalBlocks.COAL_GENERATOR, CERAMIC_INSULATOR, COPPER_WIRE, CERAMIC_INSULATOR,
                    IRON_PRESSED_PLATE, WORKSHOP_SHAFT_ASSEMBLY, IRON_PRESSED_PLATE, IRON_PRESSED_PLATE,
                    FURNACE, IRON_PRESSED_PLATE);
            rig.take(ElectricalBlocks.COAL_GENERATOR, 1);
            rig.level.removeBlock(rig.handle, false);
            rig.level.setBlockAndUpdate(rig.frame, ElectricalBlocks.COAL_GENERATOR.get().defaultBlockState());
            var generator = (CoalGeneratorEntity) rig.level.getBlockEntity(rig.frame);
            generator.createMenu(3, rig.player.getInventory(), rig.player).getSlot(0).set(rig.take(CHARCOAL, 1));
            rig.feed(0, COPPER_PRESSED_PLATE, 2);
            h.runAfterDelay(125, () -> {
                rig.product(CONTACT_STRIP, 4);
                rig.craft(ProductionMachines.WIRE_MILL, CERAMIC_INSULATOR, CONTACT_STRIP, CERAMIC_INSULATOR,
                        IRON_PRESSED_PLATE, WORKSHOP_SHAFT_ASSEMBLY, IRON_PRESSED_PLATE, null, INSULATED_CABLE);
                rig.connect(ProductionMachines.WIRE_MILL.get());
                rig.feed(0, COPPER_PRESSED_PLATE, 1);
            });
            h.runAfterDelay(161, () -> {
                rig.product(COPPER_WIRE, 6);
                rig.craft(ProductionMachines.ELECTRONICS_WORKBENCH, CERAMIC_INSULATOR, PAPER, CERAMIC_INSULATOR,
                        COPPER_WIRE, CONTACT_STRIP, COPPER_WIRE, null, IRON_PRESSED_PLATE);
                rig.connect(ProductionMachines.ELECTRONICS_WORKBENCH.get());
                rig.assemble(ELECTRICAL_CONTACT);
                rig.feed(0, CONTACT_STRIP, 1);
                rig.feed(1, COPPER_WIRE, 1);
            });
            h.runAfterDelay(188, () -> {
                rig.product(ELECTRICAL_CONTACT, 2);
                rig.assemble(BASIC_CIRCUIT);
                rig.feed(0, CERAMIC_INSULATOR, 1);
                rig.feed(1, COPPER_WIRE, 1);
                rig.feed(2, ELECTRICAL_CONTACT, 1);
                rig.feed(3, REDSTONE, 1);
            });
            h.runAfterDelay(244, () -> {
                rig.product(BASIC_CIRCUIT, 1);
                rig.take(BASIC_CIRCUIT, 1);
                rig.take(COPPER_WIRE, 4);
                rig.take(ELECTRICAL_CONTACT, 1);
                rig.take(INSULATED_CABLE, 1);
                rig.take(CONTACT_STRIP, 1);
                int debit = (400 - generator.burnRemaining()) * 24 - generator.stored();
                h.assertTrue(debit == 3520 && rig.stock.values().stream().allMatch(n -> n == 0),
                        "First circuit stock " + rig.stock + ", debit " + debit);
                h.succeed();
            });
        });
    }

    private static void firstPair(GameTestHelper h, java.util.function.Consumer<Shop> next) {
        var rig = new Shop(h);
        rig.supply(IRON_INGOT, 9);
        rig.supply(IRON_NUGGET, 5);
        rig.supply(COPPER_INGOT, 3);
        rig.supply(STICK, 5);
        rig.supply(OAK_PLANKS, 2);
        rig.supply(COBBLESTONE, 6);
        rig.supply(BRICK, 4);
        rig.craft(WORKSHOP_HAMMER, IRON_INGOT, STICK, IRON_INGOT, null, STICK);
        rig.craft(WorkshopMachines.MECHANICAL_PRESS, COBBLESTONE, IRON_INGOT, COBBLESTONE, OAK_PLANKS,
                IRON_NUGGET, OAK_PLANKS, COBBLESTONE, COBBLESTONE, COBBLESTONE);
        rig.craft(WorkshopMachines.HAND_CRANK, COPPER_INGOT, STICK, null, IRON_NUGGET);
        rig.take(WorkshopMachines.MECHANICAL_PRESS, 1);
        rig.take(WorkshopMachines.HAND_CRANK, 1);
        rig.mount();
        rig.craft(IRON_METAL_BLANK, WORKSHOP_HAMMER, IRON_INGOT);
        rig.form(rig.take(IRON_METAL_BLANK, 1));
        for (int i=0; i<32; i++) {
            int step = i;
            h.runAfterDelay(1+i*4, () -> {
                if (step == 4) {
                    rig.collect(IRON_PRESSED_PLATE, 1);
                    rig.craft(WORKSHOP_SHAFT_ASSEMBLY, IRON_PRESSED_PLATE, STICK, IRON_NUGGET);
                    rig.form(rig.take(IRON_INGOT, 5));
                }
                if (step == 24) {
                    rig.collect(IRON_PRESSED_PLATE, 5);
                    rig.form(rig.take(COPPER_INGOT, 2));
                }
                if (step % 4 == 0) rig.tap();
                else rig.pulse();
            });
        }
        h.runAfterDelay(130, () -> {
            rig.collect(COPPER_PRESSED_PLATE, 2);
            rig.craft(WORKSHOP_SHAFT_ASSEMBLY, IRON_PRESSED_PLATE, STICK, IRON_NUGGET);
            for (int i=0; i<2; i++) rig.craft(COPPER_WIRE, COPPER_PRESSED_PLATE, WORKSHOP_HAMMER);
            for (int i=0; i<4; i++) rig.craft(CERAMIC_INSULATOR, WORKSHOP_HAMMER, BRICK);
            for (boolean dynamo : new boolean[]{true, false}) {
                rig.craft(dynamo ? ElectricalBlocks.DYNAMO : ElectricalMachines.ELECTRIC_PRESS,
                        CERAMIC_INSULATOR, COPPER_WIRE, CERAMIC_INSULATOR, IRON_PRESSED_PLATE,
                        WORKSHOP_SHAFT_ASSEMBLY, IRON_PRESSED_PLATE, COPPER_WIRE, dynamo ? IRON_NUGGET : COBBLESTONE);
            }
            rig.take(ElectricalBlocks.DYNAMO, 1);
            rig.take(ElectricalMachines.ELECTRIC_PRESS, 1);
            h.assertTrue(rig.hammer.getDamageValue() == 14 && rig.stock.values().stream().allMatch(n -> n == 0),
                    "Unaccounted stock or wear " + rig.stock);

            // Move the one handle to the new pair. Buy only the stock for the next plate.
            rig.level.removeBlock(rig.handle, false);
            rig.level.setBlockAndUpdate(rig.frame, ElectricalBlocks.DYNAMO.get().defaultBlockState());
            rig.level.setBlockAndUpdate(rig.handle, WorkshopMachines.HAND_CRANK.get().defaultBlockState());
            rig.level.setBlockAndUpdate(rig.frame.south(), ElectricalMachines.ELECTRIC_PRESS.get().defaultBlockState()
                    .setValue(ElectricPressBlock.FACING, Direction.SOUTH));
            rig.supply(COPPER_INGOT, 1);
            var press = (ElectricPressEntity) rig.level.getBlockEntity(rig.frame.south());
            h.assertTrue(press.feedPort().insertItem(0, rig.take(COPPER_INGOT, 1), false).isEmpty(), "Direct copper");
        });
        for (int turn = 0; turn < 8; turn++) h.runAfterDelay(132 + turn * DynamoEntity.COOLDOWN, rig::tap);
        h.runAfterDelay(201, () -> {
            var press = (ElectricPressEntity) rig.level.getBlockEntity(rig.frame.south());
            var dynamo = (DynamoEntity) rig.level.getBlockEntity(rig.frame);
            h.assertTrue(ItemStack.matches(press.outputPort().extractItem(0, 64, false), COPPER_PRESSED_PLATE.toStack())
                    && press.needed() == 0 && press.stored() + dynamo.stored() == 0
                    && rig.hammer.getDamageValue() == 14, "First powered plate balance");
            rig.supply(COPPER_PRESSED_PLATE, 1);
            next.accept(rig);
        });
    }

    @GameTest(template = "press_rig", timeoutTicks = 310)
    public static void sixteenHoldsAndNoRunOn(GameTestHelper h) {
        batch(h, true);
    }

    @GameTest(template = "press_rig", timeoutTicks = 310)
    public static void sixtyFourTaps(GameTestHelper h) {
        batch(h, false);
    }

    private static void batch(GameTestHelper h, boolean hold) {
        var rig = new Shop(h);
        rig.mount();
        rig.hammer = WORKSHOP_HAMMER.toStack();
        rig.form(new ItemStack(IRON_INGOT, 16));
        for (int i=0; i<64; i++) {
            int stroke = i;
            h.runAfterDelay(1+4*i, () -> {
                if (!hold || stroke%4 == 0) rig.tap();
                else rig.pulse();
                h.assertTrue(rig.press().progress() == (stroke+1)%4 && rig.press().getItem(1).getCount() == (stroke+1)/4,
                        "Wrong count at stroke " + stroke);
                if (stroke%4 == 3) h.assertTrue(rig.press().turnKey() == null, "Hold crossed a blank");
            });
        }
        h.runAfterDelay(268, () -> {
            rig.collect(IRON_PRESSED_PLATE, 16);
            h.assertTrue(rig.hammer.getDamageValue() == 16 && rig.press().getItem(0).isEmpty(), "Batch cost");
            h.succeed();
        });
    }

    @GameTest(template = "press_rig")
    public static void depletedHammerAndMixedStock(GameTestHelper h) {
        var rig = new Shop(h);
        rig.mount();
        rig.hammer = WORKSHOP_HAMMER.toStack();
        rig.hammer.setDamageValue(61);
        rig.form(new ItemStack(IRON_INGOT, 18));
        h.assertTrue(rig.hammer.isEmpty() && rig.player.getMainHandItem().getCount() == 15
                && rig.press().getItem(0).getCount() == 3, "Spent through hammer break");
        rig.hammer = WORKSHOP_HAMMER.toStack();
        rig.form(new ItemStack(COPPER_INGOT, 8));
        h.assertTrue(rig.hammer.getDamageValue() == 0 && rig.player.getMainHandItem().getCount() == 8, "Mixed queue consumed stock");
        rig.press().setItem(0, IRON_METAL_BLANK.toStack(63));
        rig.form(new ItemStack(IRON_INGOT, 17));
        h.assertTrue(rig.hammer.getDamageValue() == 1 && rig.player.getMainHandItem().getCount() == 16
                && rig.press().getItem(0).getCount() == 64, "Queue overflow");
        h.succeed();
    }

    @GameTest(template = "press_rig")
    public static void earlyGripDoesNotScheduleWork(GameTestHelper h) {
        var rig = new Shop(h);
        rig.mount();
        rig.press().setItem(0, IRON_METAL_BLANK.toStack());
        rig.tap();
        var early = rig.ticket();
        h.assertFalse(PressActions.continueTurn(rig.player, early), "Skipped cooldown");
        var retry = rig.ticket();
        h.assertTrue(retry.grant() != null && !retry.equals(early), "No fresh grant");
        h.runAfterDelay(6, () -> {
            h.assertTrue(rig.press().progress() == 1 && !PressActions.continueTurn(rig.player, early), "Worked on release");
            h.assertTrue(PressActions.continueTurn(rig.player, retry) && rig.press().progress() == 2, "Retry failed");
            h.succeed();
        });
    }

    @GameTest(template = "press_rig")
    public static void noWorkFromAbandonedOrDetachedGrips(GameTestHelper h) {
        var rig = new Shop(h);
        rig.mount();
        rig.press().setItem(0, IRON_METAL_BLANK.toStack(2));
        rig.tap();
        var expired = rig.ticket();
        h.startSequence().thenExecuteAfter(24, () -> {
            h.assertTrue(rig.press().progress() == 1 && !PressActions.continueTurn(rig.player, expired),
                    "Paid a stroke with no current intent");
            rig.tap();
        }).thenExecuteAfter(5, () -> {
            var next = rig.ticket();
            var other = new FakePlayer(rig.level, new GameProfile(UUID.randomUUID(), "Foreman"));
            other.setPos(rig.player.position());
            h.assertFalse(PressActions.continueTurn(other, next), "Shared another player's grip");
            rig.level.removeBlock(rig.handle, false);
            rig.level.setBlockAndUpdate(rig.handle, WorkshopMachines.HAND_CRANK.get().defaultBlockState());
            h.assertFalse(PressActions.continueTurn(rig.player, next), "Turn crossed crank replacement");
            rig.tap();
        }).thenExecuteAfter(5, () -> {
            var press = rig.press();
            var next = rig.ticket();
            var saved = press.saveWithFullMetadata(rig.level.registryAccess());
            saved.remove("PressSchema");
            rig.level.removeBlockEntity(rig.frame);
            rig.level.setBlockEntity(net.minecraft.world.level.block.entity.BlockEntity.loadStatic(rig.frame,
                    rig.level.getBlockState(rig.frame), saved, rig.level.registryAccess()));
            h.assertTrue(rig.press().progress() == 3 && !PressActions.continueTurn(rig.player, next)
                    && !press.crank(Direction.NORTH, rig.player), "Grip survived reload");
        }).thenExecuteAfter(8, () -> {
            h.assertTrue(rig.press().progress() == 3, "Reload completed abandoned work");
            rig.tap();
            rig.collect(IRON_PRESSED_PLATE, 1);
        }).thenSucceed();
    }

    @GameTest(template = "press_rig")
    public static void recoveryScopedToOneReservation(GameTestHelper h) {
        var rig = new Shop(h);
        rig.mount();
        rig.press().setItem(0, IRON_METAL_BLANK.toStack(2));
        rig.tap();
        var owner = rig.player;
        var menu = new MechanicalPressMenu(2, owner.getInventory(), rig.press());
        owner.containerMenu = menu;
        var old = menu.recovery();
        h.assertTrue(menu.recover(owner, old), "Could not recover first blank");
        h.runAfterDelay(5, () -> {
            rig.tap();
            menu.broadcastChanges();
            var current = menu.recovery();
            h.assertFalse(menu.recover(owner, old), "Replayed an old cancellation");
            var origin = owner.position();
            owner.setPos(origin.add(0, 0, 24));
            h.assertFalse(menu.recover(owner, current), "Distant recovery");
            owner.setPos(origin);
            h.assertTrue(menu.recover(owner, current) && owner.getInventory().countItem(IRON_METAL_BLANK.get()) == 2,
                    "Reservation or queue settled twice");
            h.succeed();
        });
    }

    @GameTest(template = "press_rig")
    public static void sealUnknownPressRecords(GameTestHelper h) {
        var rig = new Shop(h);
        rig.mount();
        rig.press().setItem(0, COPPER_METAL_BLANK.toStack(2));
        rig.tap();
        var press = rig.press();
        var registry = rig.level.registryAccess();
        var good = press.saveWithoutMetadata(registry);
        for (int i = 0; i<4; i++) {
            var bad = good.copy();
            switch (i) {
                case 0 -> bad.putInt("PressSchema", 999);
                case 1 -> bad.getCompound("Job").remove("Operator");
                case 2 -> bad.getCompound("Job").putInt("Progress", 5);
                case 3 -> bad.getCompound("Job").remove("Blank");
            }
            press.loadWithComponents(bad, registry);
            h.assertTrue(press.sealed() && !press.accessible(rig.player)
                    && press.getSlotsForFace(Direction.UP).length == 0
                    && press.saveWithoutMetadata(registry).equals(bad), "Lost unsupported press data");
        }
        press.loadWithComponents(good, registry);
        h.assertTrue(press.progress() == 1 && press.ownsJob(rig.player) && press.getItem(0).getCount() == 1,
                "Supported record did not recover");
        h.succeed();
    }
}
