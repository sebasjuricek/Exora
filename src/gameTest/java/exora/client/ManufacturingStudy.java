package exora.client;

import static exora.client.ElectricalStudy.use;
import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;
import static exora.client.FoundationStudy.pose;
import static exora.materials.ElectricalMaterials.*;

import exora.core.Exora;
import exora.energy.CoalGeneratorEntity;
import exora.energy.ElectricalBlocks;
import exora.energy.PowerMeterEntity;
import exora.industry.ProductionEntity;
import exora.industry.ProductionMachines;
import exora.industry.ProductionRecipe;
import exora.industry.client.MachineScreen;
import exora.materials.WorkshopMaterials;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

/** Two opt-in runs in a marked flat world. The guide run reopens the film's disconnected batch. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class ManufacturingStudy {
    private static final String MODE = System.getProperty("exora.manufacturing");
    private static final Path RECEIPT = Path.of("studies", "batch");
    private static final BlockPos GEN = new BlockPos(-2, 100, 0);
    private static final BlockPos METER = GEN.east().north();
    private static final BlockPos MILL = GEN.east(2);
    private static final BlockPos OVEN = MILL.east();
    private static final BlockPos BENCH = OVEN.east();
    private static boolean started;
    private static int tick;
    private static int saveAt;
    private static int completed;

    private static void face(ServerLevel level, BlockPos pos, Block block) {
        level.setBlockAndUpdate(pos, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
    }

    private static void load(ServerLevel level, BlockPos pos, ItemStack... items) {
        var input = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
        for (int i=0; i<items.length; i++)
            if (!input.insertItem(i, items[i], false).isEmpty()) throw new AssertionError("Rejected " + items[i]);
    }

    private static void prepare(ServerPlayer player) {
        FoundationStudy.courtyard(player);
        var level = player.serverLevel();
        for (var pos : BlockPos.betweenClosed(GEN.west().north(), BENCH)) level.removeBlock(pos, false);
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(MILL).inflate(6)).forEach(net.minecraft.world.entity.Entity::discard);
        face(level, GEN, ElectricalBlocks.COAL_GENERATOR.get());
        face(level, METER, ElectricalBlocks.POWER_METER.get());
        face(level, MILL, ProductionMachines.WIRE_MILL.get());
        face(level, OVEN, ProductionMachines.ELECTRIC_FURNACE.get());
        face(level, BENCH, ProductionMachines.ELECTRONICS_WORKBENCH.get());
        level.setBlockAndUpdate(GEN.north(), ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        for (int x=0; x<3; x++)
            level.setBlockAndUpdate(MILL.north().east(x), ElectricalBlocks.REINFORCED_CABLE.get().defaultBlockState());
        var bench = (ProductionEntity) level.getBlockEntity(BENCH);
        var recipes = ProductionRecipe.workbenchRecipes(level.getRecipeManager());
        for (int i=0; i<recipes.size() && !recipes.get(bench.read(5)).value().result().is(BASIC_CIRCUIT); i++)
            bench.stepRecipe(1, bench.read(5));
        load(level, MILL, WorkshopMaterials.COPPER_PRESSED_PLATE.toStack(2));
        load(level, OVEN, new ItemStack(Items.CLAY_BALL, 12));
        player.getInventory().clearContent();
        int slot = 9;
        for (var item : java.util.List.of(FORMED_CASE, CONTACT_STRIP, ELECTRICAL_CONTACT, BASIC_CIRCUIT,
                CAPACITOR, WOUND_COIL, CONTROL_RELAY, ELECTRIC_MOTOR, ASH))
            player.getInventory().setItem(slot++, item.toStack());
    }

    private static String balance(ServerLevel level) {
        var bench = (ProductionEntity) level.getBlockEntity(BENCH);
        var generator = (CoalGeneratorEntity) level.getBlockEntity(GEN);
        var tray = level.getCapability(Capabilities.ItemHandler.BLOCK, BENCH, Direction.DOWN);
        if (bench.spent() <= 0 || bench.needed() != 800) throw new AssertionError("Expected partial circuit");
        return bench.spent() + "/" + bench.stored() + "/" + tray.getStackInSlot(0).getCount()
                + "/" + generator.burnRemaining() + "/" + generator.stored();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) throws IOException {
        if (MODE == null) return;
        var mc = Minecraft.getInstance();
        boolean film = MODE.equals("film");
        if (!started) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            if (!film && !MODE.equals("guide")) throw new IllegalArgumentException(MODE);
            started = true;
            ElectricalStudy.open(mc, "manufacturing", "Electrical-B");
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.player == null || mc.level == null || server == null || mc.getOverlay() != null) return;
        if (tick == 0 && mc.screen != null) return;
        var id = mc.player.getUUID();
        tick++;
        if (tick == 1) {
            if (film) Files.deleteIfExists(RECEIPT);
            else {
                String saved = Files.readString(RECEIPT);
                String actual = server.submit(() -> balance(server.overworld())).join();
                if (!actual.equals(saved)) throw new AssertionError("Restart " + saved + " -> " + actual);
                completed = Integer.parseInt(saved.split("/")[2]);
                System.out.println("MANUFACTURING restored " + actual);
            }
            server.submit(() -> {
                var player = server.getPlayerList().getPlayer(id);
                if (film) prepare(player);
                else {
                    server.overworld().setBlockAndUpdate(BENCH.north(), ElectricalBlocks.REINFORCED_CABLE.get().defaultBlockState());
                    server.overworld().removeBlock(GEN.west(), false);
                }
                pose(player, -2.1, 100, 2.55, 202, 24);
            }).join();
            mc.options.screenEffectScale().set(1.0);
        }
        if (tick == 38 && film)
            server.submit(() -> load(server.overworld(), GEN, new ItemStack(Items.CHARCOAL, 2))).join();
        if (tick == 54) capture("firebox");
        if (tick == 63) server.submit(() -> pose(server.getPlayerList().getPlayer(id), .5, 100.52, 4.62, 180, 21)).join();
        if (tick == 84) capture("shop");
        if (tick == 89) server.submit(() -> pose(server.getPlayerList().getPlayer(id), -.04, 100, 2.62, 205, 23)).join();
        if (tick == 110) capture("drawing");
        if (tick == 124 && film) server.submit(() -> {
            var level = server.overworld();
            var wire = level.getCapability(Capabilities.ItemHandler.BLOCK, MILL, Direction.DOWN).extractItem(0, 6, false);
            if (!ItemStack.matches(wire, COPPER_WIRE.toStack(6))) throw new AssertionError("Expected drawn wire");
            load(level, BENCH, CERAMIC_INSULATOR.toStack(6), wire, ELECTRICAL_CONTACT.toStack(6),
                    new ItemStack(Items.REDSTONE, 6));
        }).join();
        if (tick == 120) server.submit(() -> pose(server.getPlayerList().getPlayer(id), 3.3, 100, 2.1, 153, 25)).join();
        if (tick == 139) capture("assembly");
        if (film && tick >= 32 && tick < 152) ElectricalStudy.frame(mc, tick - 32);
        if (tick == 153) server.submit(() -> {
            var level = server.overworld();
            if (((PowerMeterEntity) level.getBlockEntity(METER)).peakReading() != 24) throw new AssertionError("Line peak");
            pose(server.getPlayerList().getPlayer(id), .5, 101.6, -3.75, 0, 43);
        }).join();
        if (tick == 167) {
            capture("line");
            mc.getToasts().clear();
            mc.options.hideGui = false;
            server.submit(() -> use(server.getPlayerList().getPlayer(id), METER)).join();
        }
        if (tick == 181) {
            var menu = ((MachineScreen) mc.screen).getMenu();
            if (menu.value(0) != 24 || menu.value(5) != 32) throw new AssertionError("Meter " + menu.value(0));
            capture("meter");
            mc.player.closeContainer();
        }
        if (tick == 186) server.submit(() -> use(server.getPlayerList().getPlayer(id), GEN)).join();
        if (tick == 197) {
            capture("generator");
            mc.player.closeContainer();
            server.submit(() -> pose(server.getPlayerList().getPlayer(id), 2.5, 100, 2.65, 180, 22)).join();
        }
        if (tick == 205) server.submit(() -> use(server.getPlayerList().getPlayer(id), BENCH)).join();
        if (tick == 220) {
            if (!film) {
                var output = ((MachineScreen) mc.screen).getMenu().getSlot(4).getItem();
                if (!output.is(BASIC_CIRCUIT) || output.getCount() <= completed)
                    throw new AssertionError("Restored circuit did not complete");
                System.out.println("MANUFACTURING circuits after restart " + output.getCount());
            }
            capture("bench");
            ((MachineScreen) mc.screen).keyPressed(GLFW.GLFW_KEY_P, 0, 0);
        }
        if (tick == 227) {
            capture("ports");
            var screen = (MachineScreen) mc.screen;
            screen.keyPressed(GLFW.GLFW_KEY_P, 0, 0);
            if (!film) {
                int x = screen.getGuiLeft()+120, y = screen.getGuiTop()+61;
                net.neoforged.neoforge.client.ClientHooks.onScreenMouseClickedPre(screen, x, y, 0);
                net.neoforged.neoforge.client.ClientHooks.onScreenMouseReleasedPre(screen, x, y, 0);
            }
        }
        if (tick == 239) {
            if (!film) {
                if (!mc.screen.getClass().getName().startsWith("mezz.jei")) throw new AssertionError("Missing JEI");
                capture("recipes");
            }
            mc.player.closeContainer();
            mc.setScreen(null);
            if (film) {
                ElectricalStudy.awaitFrames();
                mc.options.hideGui = true;
                mc.options.screenEffectScale().set(0.0);
                server.submit(() -> {
                    server.overworld().setDayTime(18000);
                    pose(server.getPlayerList().getPlayer(id), .5, 100.52, 4.62, 180, 21);
                }).join();
            }
        }
        if (film) {
            if (tick == 254) capture("night");
            if (tick > 365) throw new AssertionError("No partial circuit to disconnect");
            if (tick >= 255 && saveAt == 0 && server.submit(() -> {
                var level = server.overworld();
                var bench = (ProductionEntity) level.getBlockEntity(BENCH);
                if (bench.spent() < 64 || bench.spent() > 740) return false;
                level.setBlockAndUpdate(GEN.west(), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState());
                level.removeBlock(BENCH.north(), false);
                level.setDayTime(5000);
                return true;
            }).join()) {
                saveAt = tick + 4;
            }
            if (tick == saveAt) {
                var saved = server.submit(() -> balance(server.overworld())).join();
                Files.writeString(RECEIPT, saved);
                System.out.println("MANUFACTURING saved " + saved);
                finish();
            }
            return;
        }
        if (tick < 248) return;
        int spread = (tick - 248) / 20;
        int step = (tick - 248) % 20;
        if (step == 0) {
            String entry = switch (spread) {
                case 0, 1 -> "electrical_repeat_power";
                case 2, 3 -> "electrical_repeat_stock";
                default -> "electrical_components";
            };
            int page = new int[]{2, 4, 2, 4, 0, 4, 6, 8}[spread];
            try {
                var api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
                api.getClass().getMethod("openBookEntry", ResourceLocation.class, ResourceLocation.class, int.class)
                        .invoke(api, ResourceLocation.parse("exora:guidebook"), ResourceLocation.parse("exora:" + entry), page);
            } catch (ReflectiveOperationException ex) {
                throw new AssertionError(ex);
            }
        }
        if (step == 13) {
            if (!mc.screen.getClass().getName().contains("GuiBookEntry")) throw new AssertionError("Missing book entry");
            capture("guide-" + spread);
            mc.setScreen(null);
            if (spread == 7) finish();
        }
    }
}
