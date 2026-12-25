package exora.client;

import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;
import static exora.client.FoundationStudy.pose;
import static exora.materials.WorkshopMaterials.*;

import exora.core.Exora;
import exora.energy.DynamoBlock;
import exora.energy.DynamoEntity;
import exora.energy.ElectricalBlocks;
import exora.energy.HandCrankBlock;
import exora.energy.client.DynamoScreen;
import exora.industry.ElectricPressBlock;
import exora.industry.ElectricPressEntity;
import exora.industry.ElectricalMachines;
import exora.industry.WorkshopMachines;
import exora.industry.client.ElectricPressScreen;
import exora.materials.ElectricalMaterials;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

/** Opt-in production check. Only opens its own marked disposable world. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class ElectricalStudy {
    private static final String MODE = System.getProperty("exora.electrical");
    private static final String WORLD = "Electrical-A";
    private static final Path OUTPUT = Path.of("studies");
    private static final Path RECEIPT = OUTPUT.resolve("pending");
    private static final BlockPos FRAME = new BlockPos(1, 100, 0);
    private static final BlockPos DYNAMO = new BlockPos(-1, 100, 0);
    private static final BlockPos GRIP = DYNAMO.south();
    private static boolean started, restore;
    private static int tick;
    private static final ArrayList<CompletableFuture<Void>> frames = new ArrayList<>();

    static boolean open(Minecraft mc, String directory, String worldName) throws IOException {
        Files.createDirectories(OUTPUT);
        Path marker = OUTPUT.resolve("fixture");
        Path world = Path.of("saves", worldName);
        boolean restart = Files.exists(world);
        if (!Path.of("").toRealPath().endsWith(Path.of("run", directory))
                || restart && (!Files.exists(marker) || !Files.readString(marker).equals(worldName) || Files.isSymbolicLink(world)))
            throw new IllegalStateException("Expected the isolated study directory");
        mc.options.pauseOnLostFocus = false;
        mc.options.fov().set(48);
        mc.options.hideGui = true;
        if (restart) mc.createWorldOpenFlows().openWorld(worldName, mc::stop);
        else {
            Files.writeString(marker, worldName);
            var settings = new LevelSettings(worldName, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                    new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(worldName, settings, new WorldOptions(121020L, false, false),
                    reg -> reg.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                            .createWorldDimensions(), mc.screen);
        }
        return restart;
    }

    static void awaitFrames() { frames.forEach(CompletableFuture::join); }

    static void frame(Minecraft mc, int n) {
        var pixels = Screenshot.takeScreenshot(mc.getMainRenderTarget());
        frames.add(CompletableFuture.runAsync(() -> {
            try (pixels) {
                pixels.writeToFile(OUTPUT.resolve("frame-" + n + ".png"));
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }, net.minecraft.Util.ioPool()));
    }

    private static int remaining;
    private static long turnAt;
    private static void start(ServerPlayer player, int turns) {
        turnAt = player.serverLevel().getGameTime();
        remaining = turns;
    }

    @SubscribeEvent
    public static void drive(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (MODE == null || remaining == 0 || event.getServer().overworld().getGameTime() < turnAt) return;
        use(event.getServer().getPlayerList().getPlayers().getFirst(), GRIP);
        remaining--;
        turnAt += 9;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) throws IOException {
        if (MODE == null) return;
        var mc = Minecraft.getInstance();
        if (!started) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            started = true;
            restore = open(mc, "electrical", WORLD) && Files.exists(RECEIPT);
            return;
        }
        if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null || mc.getOverlay() != null) return;
        if (tick == 0 && mc.screen != null) return;
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        tick++;
        if (tick == 1) {
            server.submit(() -> {
                var player = server.getPlayerList().getPlayer(id);
                if (restore) {
                    var press = (ElectricPressEntity) player.serverLevel().getBlockEntity(FRAME);
                    if (press.spent() != 240 || press.needed() != 640) throw new AssertionError("Lost job on restart");
                    System.out.println("ELECTRICAL restart at 240 FE");
                } else prepare(player);
                var level = player.serverLevel();
                level.removeBlock(new BlockPos(0, 101, -4), false);
                level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                        new net.minecraft.world.phys.AABB(FRAME).inflate(6)).forEach(net.minecraft.world.entity.Entity::discard);
                pose(player, .5, 100, 3.85, 180, 18);
            }).join();
            if (restore) Files.delete(RECEIPT);
            mc.options.screenEffectScale().set(1.0);
        }
        if (tick == 45) {
            capture("pair");
            server.submit(() -> pose(server.getPlayerList().getPlayer(id), -1.68, 99.83, 2.72, 208, 18)).join();
        }
        if (tick == 58) {
            capture("dynamo");
            server.submit(() -> pose(server.getPlayerList().getPlayer(id), .5, 101.12, -3.5, 0, 35)).join();
        }
        if (tick == 73) {
            capture("rear");
            server.submit(() -> pose(server.getPlayerList().getPlayer(id), -1.76, 99.84, 2.52, 212, 20)).join();
        }
        if (tick >= 88 && tick < 168) {
            int frame = tick - 88;
            if (frame == 33)
                server.submit(() -> pose(server.getPlayerList().getPlayer(id), .52, 99.68, 2.44, 207, 17)).join();
            if (frame == 4) server.submit(() -> start(server.getPlayerList().getPlayer(id), restore ? 5 : 8)).join();
            if ("film".equals(MODE)) frame(mc, frame);
            if (frame == 51 && !"film".equals(MODE)) capture("press");
        }
        if (tick == 170) server.submit(() -> {
            var level = server.overworld();
            var output = level.getCapability(Capabilities.ItemHandler.BLOCK, FRAME, Direction.DOWN);
            var press = (ElectricPressEntity) level.getBlockEntity(FRAME);
            var dynamo = (DynamoEntity) level.getBlockEntity(DYNAMO);
            if (!ItemStack.matches(output.getStackInSlot(0), IRON_PRESSED_PLATE.toStack())
                    || press.spent() + press.stored() + dynamo.stored() != 0)
                throw new AssertionError("First plate balance " + press.saveWithoutMetadata(level.registryAccess()));
            System.out.println("ELECTRICAL one ingot, one plate, zero surplus");
            output.extractItem(0, 1, false);
            if (restore) level.getCapability(Capabilities.ItemHandler.BLOCK, FRAME, Direction.UP)
                    .insertItem(0, new ItemStack(Items.IRON_INGOT), false);
            start(server.getPlayerList().getPlayer(id), 3);
        }).join();
        if (tick == 200) {
            mc.options.hideGui = false;
            server.submit(() -> use(server.getPlayerList().getPlayer(id), FRAME)).join();
        }
        if (tick == 214) {
            var screen = (ElectricPressScreen) mc.screen;
            if (screen.getMenu().spent() != 240 || !screen.getMenu().product().is(IRON_PRESSED_PLATE))
                throw new AssertionError("Wrong menu reading " + screen.getMenu().spent() + " " + screen.getMenu().product());
            capture("panel");
            screen.keyPressed(GLFW.GLFW_KEY_P, 0, 0);
        }
        if (tick == 221) {
            capture("ports");
            var screen = (ElectricPressScreen) mc.screen;
            screen.keyPressed(GLFW.GLFW_KEY_P, 0, 0);
            if ("guide".equals(MODE)) {
                int x = screen.getGuiLeft()+96, y = screen.getGuiTop()+61;
                net.neoforged.neoforge.client.ClientHooks.onScreenMouseClickedPre(screen, x, y, 0);
                net.neoforged.neoforge.client.ClientHooks.onScreenMouseReleasedPre(screen, x, y, 0);
            }
        }
        if (tick == 235) {
            if ("guide".equals(MODE)) {
                if (!mc.screen.getClass().getName().startsWith("mezz.jei")) throw new AssertionError("Missing JEI");
                capture("recipes");
            }
            mc.player.closeContainer();
            mc.setScreen(null);
        }
        if (tick == 244) server.submit(() -> use(server.getPlayerList().getPlayer(id), DYNAMO)).join();
        if (tick == 255) {
            if (!(mc.screen instanceof DynamoScreen)) throw new AssertionError("No panel");
            capture("reserve");
            mc.player.closeContainer();
            if (!"guide".equals(MODE)) {
                awaitFrames();
                mc.options.hideGui = true;
                mc.options.screenEffectScale().set(0.0);
                server.submit(() -> {
                    server.overworld().setDayTime(18000);
                    pose(server.getPlayerList().getPlayer(id), .5, 100, 3.85, 180, 18);
                }).join();
            }
        }
        if (!"guide".equals(MODE)) {
            if (tick == 277) {
                capture("night");
                mc.options.screenEffectScale().set(1.0);
                server.submit(() -> server.overworld().setDayTime(5000)).join();
                Files.writeString(RECEIPT, "240");
                finish();
            }
            return;
        }
        if (tick < 265) return;
        int spread = (tick - 265) / 20;
        int step = (tick - 265) % 20;
        if (step == 0) {
            String entry = switch (spread) {
                case 2 -> "workshop_assembly";
                case 3 -> "electrical_repeat_stock";
                default -> "electrical_overview";
            };
            int page = switch (spread) {
                case 1 -> 6;
                case 3, 4 -> 0;
                default -> 4;
            };
            try {
                var type = net.minecraft.resources.ResourceLocation.class;
                var api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
                api.getClass().getMethod("openBookEntry", type, type, int.class).invoke(api,
                        net.minecraft.resources.ResourceLocation.parse("exora:guidebook"),
                        net.minecraft.resources.ResourceLocation.parse("exora:" + entry), page);
            } catch (ReflectiveOperationException ex) {
                throw new AssertionError(ex);
            }
        }
        if (step == 13) {
            if (!mc.screen.getClass().getName().contains("GuiBookEntry")) throw new AssertionError("Missing book entry");
            capture(switch (spread) {
                case 0 -> "wiring";
                case 1 -> "guide";
                case 2 -> "shaft";
                case 3 -> "stock";
                default -> "materials";
            });
            mc.setScreen(null);
            if (spread == 4) finish();
        }
    }

    static void use(ServerPlayer player, BlockPos pos) {
        var level = player.serverLevel();
        level.getBlockState(pos).useWithoutItem(level, player,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.SOUTH, pos, false));
    }

    private static void prepare(ServerPlayer player) {
        FoundationStudy.courtyard(player);
        var level = player.serverLevel();
        for (var pos : BlockPos.betweenClosed(DYNAMO.north(), FRAME.south())) level.removeBlock(pos, false);
        level.setBlockAndUpdate(DYNAMO, ElectricalBlocks.DYNAMO.get().defaultBlockState()
                .setValue(DynamoBlock.FACING, Direction.SOUTH));
        level.setBlockAndUpdate(GRIP, WorkshopMachines.HAND_CRANK.get().defaultBlockState()
                .setValue(HandCrankBlock.FACING, Direction.SOUTH));
        level.setBlockAndUpdate(FRAME, ElectricalMachines.ELECTRIC_PRESS.get().defaultBlockState()
                .setValue(ElectricPressBlock.FACING, Direction.SOUTH));
        for (int x = 0; x < 3; x++) level.setBlockAndUpdate(DYNAMO.north().east(x),
                ElectricalBlocks.LOCAL_CABLE.get().defaultBlockState());
        var input = level.getCapability(Capabilities.ItemHandler.BLOCK, FRAME, Direction.UP);
        if (!input.insertItem(0, new ItemStack(Items.IRON_INGOT, 2), false).isEmpty()) throw new AssertionError("Feed");
        player.getInventory().clearContent();
        player.getInventory().setItem(1, ElectricalMaterials.COPPER_WIRE.toStack());
        player.getInventory().setItem(2, ElectricalMaterials.CERAMIC_INSULATOR.toStack());
        player.getInventory().setItem(3, ElectricalMaterials.INSULATED_CABLE.toStack());
        player.getInventory().setItem(4, ElectricalBlocks.LOCAL_CABLE.toStack());
        player.getInventory().setItem(5, WORKSHOP_SHAFT_ASSEMBLY.toStack());
        player.getInventory().setItem(6, ElectricalBlocks.DYNAMO.toStack());
        player.getInventory().setItem(7, ElectricalMachines.ELECTRIC_PRESS.toStack());
    }
}
