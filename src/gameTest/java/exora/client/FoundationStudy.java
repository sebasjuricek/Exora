package exora.client;

import exora.core.Exora;
import exora.industry.AssemblyMenu;
import exora.industry.FoundryEntity;
import exora.industry.FoundryKind;
import exora.industry.FoundryRecipe;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Opt-in, disposable integrated-server study. Only ever opens the marked fixture in run/foundation. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class FoundationStudy {
    static final String MODE = System.getProperty("exora.foundation");
    static final Path OUTPUT = Path.of("studies");
    private static final String WORLD = "Exora-Study";
    private static final BlockPos BENCH = new BlockPos(2, 100, 4);
    private static final ResourceLocation TARGET = ResourceLocation.parse("exora:mechanized_assembly/02_linear_actuator");
    private static boolean started, restart;
    private static int tick, age;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) throws IOException {
        if (MODE == null) return;
        var mc = Minecraft.getInstance();
        if (++age % 200 == 0) System.out.println("Foundation tick " + tick + " screen " + mc.screen);
        if (!started) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            started = true;
            Files.createDirectories(OUTPUT);
            Path marker = OUTPUT.resolve("fixture");
            Path world = Path.of("saves", WORLD);
            restart = Files.exists(world);
            if (!Path.of("").toRealPath().endsWith(Path.of("run", "foundation"))
                    || restart && (!Files.exists(marker) || !Files.readString(marker).equals(WORLD) || Files.isSymbolicLink(world)))
                throw new IllegalStateException("Expected the isolated study directory");
            mc.options.pauseOnLostFocus = false;
            mc.options.fov().set(52);
            mc.options.hideGui = true;
            if (restart) mc.createWorldOpenFlows().openWorld(WORLD, mc::stop);
            else {
                Files.writeString(marker, WORLD);
                var settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                        new GameRules(), WorldDataConfiguration.DEFAULT);
                mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(121020L, false, false),
                        reg -> reg.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                                .createWorldDimensions(), mc.screen);
            }
            return;
        }
        if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null || mc.getOverlay() != null) return;
        if (tick == 0 && mc.screen != null) return;
        tick++;
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        switch (tick) {
            case 1 -> server.execute(() -> prepare(server.getPlayerList().getPlayer(id)));
            case 34 -> server.execute(() -> {
                var player = server.getPlayerList().getPlayer(id);
                var bench = (FoundryEntity) player.serverLevel().getBlockEntity(BENCH);
                player.openMenu(bench);
            });
            case 52 -> {
                mc.options.hideGui = false;
                var menu = (AssemblyMenu) mc.player.containerMenu;
                if (!restart) PacketDistributor.sendToServer(menu.selection().choose(TARGET));
            }
            case 65 -> {
                var menu = (AssemblyMenu) mc.player.containerMenu;
                if (!menu.observation().recipe().orElseThrow().equals(TARGET)) throw new AssertionError("Wrong client ID");
                if (!restart) server.execute(() -> {
                    var level = server.overworld();
                    var recipe = (FoundryRecipe) level.getRecipeManager().byKey(TARGET).orElseThrow().value();
                    var feed = level.getCapability(Capabilities.ItemHandler.BLOCK, BENCH, Direction.UP);
                    for (int i = 0; i < recipe.parts().size(); i++) {
                        var part = recipe.parts().get(i);
                        var pair = part.examples().getFirst().copyWithCount(2 * part.count());
                        if (!feed.insertItem(i, pair, false).isEmpty()) throw new AssertionError("Feed rejected");
                    }
                    level.getCapability(Capabilities.EnergyStorage.BLOCK, BENCH, Direction.WEST).receiveEnergy(37, false);
                });
            }
            case 82 -> {
                var menu = (AssemblyMenu) mc.player.containerMenu;
                var view = menu.observation();
                if (!view.recipe().orElseThrow().equals(TARGET) || view.spent() != 37
                        || menu.getSlot(0).getItem().getCount() != 1) throw new AssertionError("Lost stock or payment " + view);
                String owner = view.instance().toString();
                var receipt = OUTPUT.resolve("owner.txt");
                if (restart && !owner.equals(Files.readString(receipt))) throw new AssertionError("Owner changed");
                Files.writeString(receipt, owner);
                System.out.println("FOUNDATION " + (restart ? "RESTORED " : "NEW ") + view);
                capture("bench");
            }
            case 92 -> {
                mc.player.closeContainer();
                mc.options.hideGui = true;
                StudyModels.scene = StudyModels.Scene.PAIR;
                server.execute(() -> pose(server.getPlayerList().getPlayer(id), .84, 100, 1.88, 156, 27));
            }
            case 120 -> {
                capture("enamel");
                StudyModels.limestone = true;
            }
            case 130 -> capture("limestone");
            case 138 -> finish();
        }
    }

    static void pose(ServerPlayer player, double x, double y, double z, float yaw, float pitch) {
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        player.teleportTo(player.serverLevel(), x, y, z, yaw, pitch);
    }

    private static void prepare(ServerPlayer player) {
        var level = player.serverLevel();
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, level.getServer());
        level.setDayTime(5000);
        level.setWeatherParameters(8000, 0, false, false);
        for (int x = -13; x <= 13; x++) for (int z = -13; z <= 9; z++) {
            var tile = x % 6 == -3 || z == -3 ? Blocks.POLISHED_DEEPSLATE
                    : (x + z) % 3 == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE;
            level.setBlock(new BlockPos(x, 99, z), tile.defaultBlockState(), 2);
        }
        for (int x = -13; x <= 13; x++) for (int y = 0; y < 10; y++) {
            var wall = x % 5 == 0 ? Blocks.POLISHED_DEEPSLATE : y == 0 ? Blocks.DEEPSLATE_BRICKS
                    : y == 2 ? Blocks.CUT_COPPER : y == 3 || y == 7 ? Blocks.POLISHED_ANDESITE
                    : y > 3 && y < 7 ? Blocks.LIGHT_BLUE_STAINED_GLASS_PANE : Blocks.BRICKS;
            level.setBlock(new BlockPos(x, 100 + y, -6), wall.defaultBlockState(), 2);
            level.setBlock(new BlockPos(-8, 100 + y, x), wall.defaultBlockState(), 2);
        }
        for (int x = -8; x <= 8; x += 4) {
            level.setBlockAndUpdate(new BlockPos(x, 100, -4), Blocks.SPRUCE_PLANKS.defaultBlockState());
            level.setBlockAndUpdate(new BlockPos(x + 1, 100, -4), Blocks.CUT_COPPER.defaultBlockState());
            level.setBlockAndUpdate(new BlockPos(x, 101, -4), Blocks.LANTERN.defaultBlockState());
        }
        if (!restart) level.setBlockAndUpdate(BENCH, FoundryKind.BENCH.block().defaultBlockState());
        pose(player, 1.5, 100, 5.8, 165, 20);
    }

    static void capture(String name) {
        var mc = Minecraft.getInstance();
        try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            image.writeToFile(OUTPUT.resolve(name + ".png"));
            System.out.println("CAPTURE " + name);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    static void finish() {
        var mc = Minecraft.getInstance();
        mc.level.disconnect();
        mc.disconnect();
        mc.stop();
    }
}
