package exora.client;

import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;
import static exora.client.FoundationStudy.pose;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

import exora.core.Exora;
import exora.energy.ChargingDockEntity;
import exora.energy.UtilityBlocks;
import exora.equipment.ElectricalEquipment;
import exora.equipment.EngineerEquipment;
import exora.equipment.ScannerItem;
import exora.equipment.SurveyKit;
import exora.equipment.WorkshopEquipment;
import exora.industry.ProductionEntity;
import exora.industry.ProductionMachines;
import exora.industry.ProductionRecipe;
import exora.materials.ElectricalMaterials;
import exora.materials.WorkshopMaterials;
import exora.worlds.Reserves;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Two launches, one survival player. Supply explicit stock and metered FE at the machine ports. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class EquipmentStudy {
    private static final String MODE = System.getProperty("exora.equipment");
    private static final BlockPos BENCH = new BlockPos(-1, 100, 0), DOCK = BENCH.east(2);
    private static final BlockPos ROCK = BENCH.east();
    private static boolean opened;
    private static int tick;
    private static int benchBudget, dockBudget;
    private static BlockPos column;

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    @SubscribeEvent
    public static void power(ServerTickEvent.Post event) {
        if (MODE == null || benchBudget + dockBudget == 0) return;
        var level = event.getServer().overworld();
        if (benchBudget > 0) benchBudget -= level.getCapability(Capabilities.EnergyStorage.BLOCK, BENCH, Direction.NORTH)
                .receiveEnergy(Math.min(16, benchBudget), false);
        if (dockBudget > 0) dockBudget -= level.getCapability(Capabilities.EnergyStorage.BLOCK, DOCK, Direction.NORTH)
                .receiveEnergy(Math.min(32, dockBudget), false);
    }

    private static void order(ServerLevel level, String name, ItemStack... parts) {
        var bench = (ProductionEntity) level.getBlockEntity(BENCH);
        var recipes = ProductionRecipe.workbenchRecipes(level.getRecipeManager());
        for (int i = 0; i < recipes.size(); i++) {
            if (recipes.get(bench.read(5)).id().getPath().equals("electronics_assembly/" + name)) break;
            check(bench.stepRecipe(1, bench.read(5)), "Bench selection");
        }
        var feed = level.getCapability(Capabilities.ItemHandler.BLOCK, BENCH, Direction.UP);
        for (int i = 0; i < parts.length; i++)
            check(feed.insertItem(i, parts[i], false).isEmpty(), "Bench feed " + i);
    }

    private static ItemStack take(ServerLevel level, BlockPos pos) {
        var tray = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.DOWN);
        var piece = tray.extractItem(0, 1, false);
        check(!piece.isEmpty() && tray.extractItem(0, 1, false).isEmpty(), "Expected one result at " + pos);
        return piece;
    }

    private static ItemStack piece(int index) {
        var stack = EngineerEquipment.PIECES.get(index).toStack();
        stack.getCapability(Capabilities.EnergyStorage.ITEM).receiveEnergy(4000, false);
        return stack;
    }

    private static void setup(ServerPlayer player) {
        var level = player.serverLevel();
        FoundationStudy.courtyard(player);
        player.getInventory().clearContent();
        for (var pos : List.of(BENCH, DOCK, ROCK)) level.removeBlock(pos, false);
        level.setBlockAndUpdate(BENCH, ProductionMachines.ELECTRONICS_WORKBENCH.get().defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        level.setBlockAndUpdate(DOCK, UtilityBlocks.DOCK.get().defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        pose(player, .5, 100, 3.5, -22, -7);
        player.setGameMode(GameType.SURVIVAL);
        var armor = List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
        for (int i = 0; i < 4; i++) player.setItemSlot(armor.get(i), piece(5 + i));
        for (int i = 0; i < 5; i++) player.getInventory().setItem(i, piece(i));
        var scanner = SurveyKit.SCANNER.toStack();
        scanner.getCapability(Capabilities.EnergyStorage.ITEM).receiveEnergy(4000, false);
        player.getInventory().setItem(5, scanner);
        player.getInventory().setItem(6, WorkshopEquipment.WORKSHOP_HAMMER.toStack());
        player.getInventory().setItem(7, SurveyKit.CANISTER.toStack());
        for (int i = 0; i < 9; i++) player.getInventory().setItem(9+i, piece(i));
        order(level, "engineer_drive", ElectricalMaterials.ELECTRIC_MOTOR.toStack(),
                ElectricalMaterials.BASIC_CIRCUIT.toStack(), ElectricalMaterials.COPPER_WIRE.toStack(2),
                ElectricalEquipment.BATTERY_CELL.toStack());
        benchBudget = 1280;
    }

    private static void manufacture(ServerPlayer player) {
        var level = player.serverLevel();
        var grid = CraftingInput.of(3, 1, List.of(EngineerEquipment.HEAD.toStack(), take(level, BENCH),
                WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.toStack()));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        var pick = recipe.value().assemble(grid, level.registryAccess());
        check(pick.is(EngineerEquipment.PIECES.getFirst().get()) && EngineerEquipment.charge(pick) == 0
                && benchBudget == 0, "Drive or pickaxe");
        pick.set(DataComponents.CUSTOM_NAME, Component.literal("West Gallery"));
        pick.enchant(level.registryAccess().holderOrThrow(Enchantments.EFFICIENCY), 2);
        check(level.getCapability(Capabilities.ItemHandler.BLOCK, DOCK, Direction.UP)
                .insertItem(0, pick, false).isEmpty(), "Dock feed");
        dockBudget = 64;
    }

    private static void select(ServerPlayer player, int index) {
        player.getInventory().selected = index;
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(index));
    }

    private static void work(ServerPlayer player, int stroke) {
        var level = player.serverLevel();
        if (stroke == 0) {
            ((ChargingDockEntity) level.getBlockEntity(DOCK)).control(1);
            var pick = take(level, DOCK);
            check(EngineerEquipment.charge(pick) == 64 && dockBudget == 0, "Dock payment");
            player.setItemInHand(MAIN_HAND, pick);
        }
        if (stroke <= 3) level.setBlockAndUpdate(ROCK, Blocks.STONE.defaultBlockState());
        player.swing(MAIN_HAND, true);
        if (stroke == 0) return;
        check(player.gameMode.destroyBlock(ROCK), "Break");
        var pick = player.getMainHandItem();
        check(EngineerEquipment.charge(pick) == 64 - 20*Math.min(stroke, 3)
                && EngineerEquipment.wear(pick) == Math.min(stroke, 3), "Stroke " + stroke);
        System.out.println("ENGINEER stroke " + stroke + " FE " + EngineerEquipment.charge(pick));
        if (stroke < 4) level.setBlockAndUpdate(ROCK, Blocks.ANDESITE.defaultBlockState());
    }

    private static void service(ServerPlayer player) {
        var pick = player.getMainHandItem();
        player.setItemInHand(MAIN_HAND, ItemStack.EMPTY);
        order(player.serverLevel(), "equipment_service", pick, ElectricalMaterials.CONTACT_STRIP.toStack(),
                WorkshopMaterials.IRON_PRESSED_PLATE.toStack());
    }

    private static void verify(ServerPlayer player) {
        var level = player.serverLevel();
        var fixed = take(level, BENCH);
        check(benchBudget == 0 && EngineerEquipment.wear(fixed) == 0 && EngineerEquipment.charge(fixed) == 4
                && fixed.getHoverName().getString().equals("West Gallery")
                && fixed.getEnchantmentLevel(level.registryAccess().holderOrThrow(Enchantments.EFFICIENCY)) == 2,
                "Restored gear");
        player.getInventory().setItem(8, fixed);
        System.out.println("ENGINEER restarted, serviced once, West Gallery Efficiency II 4 FE");
    }

    private static void survey(ServerPlayer player) {
        select(player, 5);
        var level = player.serverLevel();
        var scanner = player.getMainHandItem();
        player.setShiftKeyDown(true);
        for (int i = 0; i < 3; i++) scanner.use(level, player, MAIN_HAND);
        player.setShiftKeyDown(false);
        scanner.use(level, player, MAIN_HAND);
        var site = Reserves.of(level).survey(level, player.blockPosition(), true).getFirst();
        column = new BlockPos(site.x(), -61, site.z());
    }

    private static void visit(ServerPlayer player) {
        // Let normal player tickets load the flat surface before marking the column.
        player.teleportTo(player.serverLevel(), column.getX()+.5, -60, column.getZ()+3.5, 180, 41);
    }

    private static void mark(ServerLevel level) {
        check(level.hasChunkAt(column) && level.getBlockState(column).is(Blocks.GRASS_BLOCK), "Flat surface");
        level.setBlockAndUpdate(column, Blocks.GRANITE.defaultBlockState());
        for (int x : new int[]{-2, 2}) level.setBlockAndUpdate(column.offset(x, 1, -1), Blocks.LANTERN.defaultBlockState());
    }

    private static void sample(ServerPlayer player) {
        player.setShiftKeyDown(true);
        player.getMainHandItem().useOn(new UseOnContext(player, MAIN_HAND,
                new BlockHitResult(column.getCenter(), Direction.UP, column, false)));
        player.setShiftKeyDown(false);
        check(player.getInventory().getItem(7).is(SurveyKit.SAMPLE.get())
                && player.getInventory().getItem(6).getDamageValue() == 1
                && ScannerItem.charge(player.getMainHandItem()) == 3760, "Sample settlement");
    }

    private static void book(int index) {
        try {
            var api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
            var name = List.of("electrical_engineer_equipment", "electrical_equipment_service", "field_survey").get(index);
            api.getClass().getMethod("openBookEntry", ResourceLocation.class, ResourceLocation.class, int.class)
                    .invoke(api, ResourceLocation.parse("exora:guidebook"), ResourceLocation.parse("exora:"+name),
                            index == 1 ? 4 : 8);
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) throws IOException {
        if (MODE == null) return;
        var mc = Minecraft.getInstance();
        boolean restore = MODE.equals("restore");
        if (!opened) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            check(restore || MODE.equals("capture"), "Study mode");
            opened = true;
            check(ElectricalStudy.open(mc, "equipment", "Electrical-E") || !restore, "Capture first");
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.player == null || mc.level == null || server == null || mc.getOverlay() != null
                || tick == 0 && mc.screen != null) return;
        var player = server.getPlayerList().getPlayer(mc.player.getUUID());
        if (player == null) return;
        var level = server.overworld();
        tick++;
        if (tick == 1) {
            mc.getToasts().clear();
            mc.options.fov().set(55);
            mc.options.setCameraType(restore ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_FRONT);
            if (restore) server.submit(() -> {
                check(((ProductionEntity) level.getBlockEntity(BENCH)).spent() == 16, "Interrupted service");
                benchBudget = 624;
            }).join();
            else server.submit(() -> setup(player)).join();
        }
        if (restore) {
            if (tick == 9) server.submit(() -> ElectricalStudy.use(player, BENCH)).join();
            if (tick == 21) {
                var screen = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) mc.screen;
                int x = screen.getGuiLeft()+120, y = screen.getGuiTop()+59;
                net.neoforged.neoforge.client.ClientHooks.onScreenMouseClickedPre(screen, x, y, 0);
                net.neoforged.neoforge.client.ClientHooks.onScreenMouseReleasedPre(screen, x, y, 0);
            }
            if (tick == 29) capture("jei-drive");
            if (tick == 35) capture("jei-middle");
            if (tick == 30 || tick == 36) {
                var screen = mc.screen;
                int x = screen.width/2+86, y = screen.height/2-80;
                net.neoforged.neoforge.client.ClientHooks.onScreenMouseClickedPre(screen, x, y, 0);
                net.neoforged.neoforge.client.ClientHooks.onScreenMouseReleasedPre(screen, x, y, 0);
            }
            if (tick == 47) {
                check(mc.screen != null && mc.screen.getClass().getName().startsWith("mezz.jei"), "JEI assembly");
                capture("jei");
                mc.player.closeContainer();
                mc.setScreen(null);
            }
            if (tick == 60) {
                mc.options.hideGui = false;
                server.submit(() -> {
                    verify(player);
                    level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                            new net.minecraft.world.phys.AABB(ROCK).inflate(6)).forEach(net.minecraft.world.entity.Entity::discard);
                    survey(player);
                }).join();
            }
            if (tick == 80) capture("bearing");
            if (tick == 90) server.submit(() -> visit(player)).join();
            if (tick == 113) server.submit(() -> mark(level)).join();
            if (tick == 125) server.submit(() -> player.getMainHandItem().use(level, player, MAIN_HAND)).join();
            if (tick == 145) capture("lock");
            if (tick == 155) server.submit(() -> sample(player)).join();
            if (tick == 164) server.submit(() -> select(player, 7)).join();
            if (tick == 180) capture("sample");
            if (tick == 184) server.submit(() -> {
                player.getMainHandItem().use(level, player, MAIN_HAND);
                check(player.getInventory().countItem(SurveyKit.BAUXITE.get()) == 4
                        && player.getMainHandItem().is(SurveyKit.CANISTER.get()), "Unpack");
                System.out.println("ENGINEER two scans, one sample, four Bauxite, shell returned");
            }).join();
            if (tick >= 116 && tick < 196) ElectricalStudy.frame(mc, tick-16);
            if (tick == 320) server.submit(() -> server.saveEverything(true, true, true)).join();
            if (tick == 350) {
                ElectricalStudy.awaitFrames();
                finish();
            }
            if (tick >= 200 && tick < 275) {
                int page = (tick-200)/25, step = (tick-200)%25;
                if (step == 0) book(page);
                if (step == 19) {
                    check(mc.screen != null && mc.screen.getClass().getName().contains("GuiBookEntry"), "Guide");
                    capture("guide-"+page);
                    mc.setScreen(null);
                }
            }
            return;
        }
        mc.getToasts().clear();
        if (tick == 35) capture("suit");
        if (tick == 40) {
            mc.options.fov().set(48);
            server.submit(() -> player.teleportTo(level, .5, 100, 3.5, 180, 18)).join();
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = false;
        }
        if (tick == 55) capture("pick");
        if (tick >= 56 && tick < 152 && (tick-56)%24 == 0)
            server.submit(() -> select(player, 1+(tick-56)/24)).join();
        if (tick >= 78 && tick <= 150 && (tick-78)%24 == 0) capture("tool-"+tick);
        if (tick == 152) server.submit(() -> select(player, 0)).join();
        if (tick >= 45 && tick < 152) ElectricalStudy.frame(mc, tick+135);
        int workTick = tick - 56;
        if (workTick == 110) server.submit(() -> manufacture(player)).join();
        if (workTick == 126) server.submit(() -> ElectricalStudy.use(player, DOCK)).join();
        if (workTick == 141) {
            capture("dock");
            mc.player.closeContainer();
        }
        if (workTick >= 150 && workTick <= 210 && (workTick-150)%15 == 0) {
            server.submit(() -> work(player, (workTick-150)/15)).join();
            mc.player.swing(MAIN_HAND);
        }
        if (workTick == 222) {
            mc.setScreen(new InventoryScreen(mc.player));
            var screen = (InventoryScreen) mc.screen;
            var window = mc.getWindow();
            org.lwjgl.glfw.GLFW.glfwSetCursorPos(window.getWindow(),
                    (screen.getGuiLeft()+14)*window.getGuiScale(), (screen.getGuiTop()+149)*window.getGuiScale());
        }
        if (workTick == 236) {
            capture("inventory");
            mc.setScreen(null);
        }
        if (workTick == 242) server.submit(() -> { service(player); ElectricalStudy.use(player, BENCH); }).join();
        if (workTick == 253) {
            capture("preview");
            server.submit(() -> benchBudget = 16).join();
        }
        if (workTick == 262) {
            capture("service");
            mc.player.closeContainer();
        }
        if (tick >= 20 && tick < 40) ElectricalStudy.frame(mc, tick-20);
        if (workTick >= 145 && workTick < 225) ElectricalStudy.frame(mc, workTick-125);
        if (workTick == 270) {
            server.submit(() -> check(((ProductionEntity) level.getBlockEntity(BENCH)).spent() == 16, "Service debit")).join();
            ElectricalStudy.awaitFrames();
            finish();
        }
    }
}
