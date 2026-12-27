package exora.client;

import static exora.client.ElectricalStudy.use;
import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;
import static exora.client.FoundationStudy.pose;

import exora.core.Exora;
import exora.energy.BoilerEntity;
import exora.energy.DynamoEntity;
import exora.energy.ElectricPumpEntity;
import exora.energy.ElectricalBlocks;
import exora.energy.SteamEngineEntity;
import exora.energy.SteamWorks;
import exora.energy.client.SteamScreen;
import exora.industry.ProductionEntity;
import exora.industry.ProductionMachines;
import exora.industry.client.MachineScreen;
import exora.materials.OreMaterials;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

/** Isolated bucket-start plant. Reopen the cut line with the optional mods and recover both products. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class SteamStudy {
    private static final String MODE = System.getProperty("exora.steam");
    private static final Path RECEIPT = Path.of("studies", "cut");
    private static final BlockPos ENGINE = new BlockPos(0, 101, 0);
    private static final BlockPos BOILER = ENGINE.west(2), PUMP = ENGINE.west(4), CUT = ENGINE.east(2);
    private static final BlockPos DYNAMO = ENGINE.east(), MILL = CUT.east(), VALVE = ENGINE.west().above().north();
    private static boolean started;
    private static int before;
    private static int tick;

    private static void face(ServerLevel level, BlockPos pos, Block block, Direction direction) {
        level.setBlockAndUpdate(pos, block.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, direction));
    }

    private static void put(ServerLevel level, BlockPos pos, Block block) {
        level.setBlockAndUpdate(pos, block.defaultBlockState());
    }

    private static void feed(ServerLevel level, BlockPos pos, ItemStack stack) {
        var port = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
        if (!port.insertItem(0, stack, false).isEmpty()) throw new AssertionError("Feed " + pos);
    }

    private static void prepare(ServerPlayer player) {
        FoundationStudy.courtyard(player);
        var level = player.serverLevel();
        for (var pos : BlockPos.betweenClosed(PUMP.west().north(2).below(), MILL.south().above(2)))
            put(level, pos.immutable(), Blocks.AIR);
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(ENGINE).inflate(8)).forEach(net.minecraft.world.entity.Entity::discard);
        player.getInventory().clearContent();
        int i = 9;
        for (var item : java.util.List.of(Items.WATER_BUCKET.getDefaultInstance(), Items.CHARCOAL.getDefaultInstance(),
                SteamWorks.WATER_PIPE.toStack(), SteamWorks.STEAM_PIPE.toStack(), SteamWorks.RELIEF_VALVE.toStack(),
                Items.RAW_IRON.getDefaultInstance(), OreMaterials.CRUSHED_IRON.toStack(),
                OreMaterials.CRUSHED_COPPER.toStack(), OreMaterials.TAILINGS.toStack()))
            player.getInventory().setItem(i++, item);
        for (int x = -4; x <= 3; x++)
            put(level, ENGINE.offset(x, -1, 0), Blocks.POLISHED_DEEPSLATE);
        put(level, PUMP.below().west(), Blocks.POLISHED_DEEPSLATE);
        put(level, PUMP.below().north(), Blocks.POLISHED_DEEPSLATE);
        put(level, PUMP.below().south(), Blocks.GLASS);
        put(level, PUMP.below(2), Blocks.STONE);
        put(level, PUMP.below(), Blocks.WATER);
        face(level, PUMP, SteamWorks.PUMP.get(), Direction.SOUTH);
        face(level, BOILER, SteamWorks.BOILER.get(), Direction.SOUTH);
        face(level, ENGINE, SteamWorks.ENGINE.get(), Direction.EAST);
        face(level, DYNAMO, ElectricalBlocks.DYNAMO.get(), Direction.WEST);
        face(level, MILL, ProductionMachines.ORE_CRUSHER.get(), Direction.SOUTH);
        for (var pos : java.util.List.of(PUMP.above(), PUMP.above().north(), PUMP.east().above().north(),
                BOILER.above().north(), BOILER.north())) put(level, pos, SteamWorks.WATER_PIPE.get());
        for (int n = 0; n <= 2; n++) put(level, BOILER.above().east(n), SteamWorks.STEAM_PIPE.get());
        face(level, VALVE, SteamWorks.RELIEF_VALVE.get(), Direction.NORTH);
        for (int n = 0; n <= 6; n++) put(level, PUMP.north(2).east(n), ElectricalBlocks.REINFORCED_CABLE.get());
        for (var pos : java.util.List.of(PUMP.north(), CUT, CUT.north(), MILL.north()))
            put(level, pos, ElectricalBlocks.REINFORCED_CABLE.get());
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        player.setItemInHand(hand, Items.WATER_BUCKET.getDefaultInstance());
        level.getBlockState(BOILER).useItemOn(player.getItemInHand(hand), level, player, hand,
                new net.minecraft.world.phys.BlockHitResult(BOILER.getCenter(), Direction.SOUTH, BOILER, false));
        player.setItemInHand(hand, ItemStack.EMPTY);
        if (((BoilerEntity) level.getBlockEntity(BOILER)).read(1) != 1000) throw new AssertionError("Prime");
        feed(level, BOILER, new ItemStack(Items.CHARCOAL, 2));
        feed(level, MILL, new ItemStack(Items.RAW_COPPER, 20));
    }

    private static int count(ServerLevel level, int slot) {
        return level.getCapability(Capabilities.ItemHandler.BLOCK, MILL, Direction.DOWN).getStackInSlot(slot).getCount();
    }

    private static String balance(ServerLevel level) {
        var boiler = (BoilerEntity) level.getBlockEntity(BOILER);
        var engine = (SteamEngineEntity) level.getBlockEntity(ENGINE);
        var pump = (ElectricPumpEntity) level.getBlockEntity(PUMP);
        var dynamo = (DynamoEntity) level.getBlockEntity(DYNAMO);
        var mill = (ProductionEntity) level.getBlockEntity(MILL);
        int done = count(level, 1);
        int unspent = level.getCapability(Capabilities.ItemHandler.BLOCK, MILL, Direction.UP).getStackInSlot(0).getCount();
        if (done < 1 || count(level, 0) != done * 2 || unspent + done + (mill.needed() > 0 ? 1 : 0) != 20
                || pump.read(1) + boiler.read(1) <= 1000 || !level.getFluidState(PUMP.below()).isSource())
            throw new AssertionError("Incorrect stock or no pumped water " + done + " " + unspent);
        return java.util.List.of(boiler.read(1), boiler.read(3), boiler.read(5), engine.read(1), engine.read(4),
                pump.read(1), pump.read(3), dynamo.stored(), mill.stored(), mill.spent(), count(level, 0), done).toString();
    }

    private static void isolate(ServerLevel level, boolean hold) {
        put(level, CUT, hold ? Blocks.AIR : ElectricalBlocks.REINFORCED_CABLE.get());
        for (var pos : java.util.List.of(PUMP, BOILER, ENGINE)) put(level, pos.south(),
                hold ? Blocks.REDSTONE_BLOCK : Blocks.AIR);
    }

    private static void book(Minecraft mc, int index) {
        String entry = switch (index) {
            case 0, 1 -> "electrical_steam_drive";
            case 2 -> "electrical_water_and_venting";
            default -> "electrical_ore_crushing";
        };
        try {
            var api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
            api.getClass().getMethod("openBookEntry", ResourceLocation.class, ResourceLocation.class, int.class)
                    .invoke(api, ResourceLocation.parse("exora:guidebook"), ResourceLocation.parse("exora:" + entry),
                            new int[]{2, 4, 4, 0, 4}[index]);
        } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) throws IOException {
        if (MODE == null) return;
        var mc = Minecraft.getInstance();
        boolean recipes = MODE.equals("recipes");
        boolean restore = MODE.equals("restore") || recipes;
        if (!started) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            if (!restore && !MODE.equals("capture")) throw new IllegalArgumentException(MODE);
            started = true;
            if (restore && !Files.isRegularFile(RECEIPT)) throw new IllegalStateException("Run capture first");
            ElectricalStudy.open(mc, "steam", "Electrical-D");
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.player == null || mc.level == null || server == null || mc.getOverlay() != null
                || tick == 0 && mc.screen != null) return;
        var player = server.getPlayerList().getPlayer(mc.player.getUUID());
        if (player == null) return;
        var level = server.overworld();
        if (recipes && tick == 0) tick = 115;
        tick++;
        if (tick == 1) {
            mc.getToasts().clear();
            if (restore) {
                var actual = server.submit(() -> balance(level)).join();
                if (!Files.readString(RECEIPT).equals(actual)) throw new AssertionError("Restart " + actual);
                before = server.submit(() -> count(level, 1)).join();
                System.out.println("PLANT restored " + actual);
            }
            server.submit(() -> {
                if (!restore) prepare(player);
                pose(player, .85, 102.54, 6.45, 172, 22);
            }).join();
        }
        if (restore) {
            if (tick >= 30 && tick < 110) ElectricalStudy.frame(mc, tick + 150);
            if (tick == 49) capture("isolated");
            if (tick == 50) server.submit(() -> isolate(level, false)).join();
            if (tick == 110) {
                ElectricalStudy.awaitFrames();
                capture("repaired");
                server.submit(() -> {
                    System.out.println("PLANT repaired " + balance(level));
                    var port = level.getCapability(Capabilities.ItemHandler.BLOCK, MILL, Direction.DOWN);
                    var fines = port.extractItem(1, 64, false);
                    var crushed = port.extractItem(0, 64, false);
                    if (fines.getCount() <= before || !fines.is(OreMaterials.TAILINGS.get()) || !crushed.is(OreMaterials.CRUSHED_COPPER.get())
                            || crushed.getCount() != 2 * fines.getCount()) throw new AssertionError("Recovery");
                    System.out.println("PLANT collected " + fines + " " + crushed);
                }).join();
            }
            if (tick >= 116 && tick < 216) {
                int panel = (tick - 116) / 25, step = (tick - 116) % 25;
                BlockPos pos = new BlockPos[]{BOILER, ENGINE, PUMP, MILL}[panel];
                if (step == 0) server.submit(() -> pose(player, pos.getX() + .5, 101, 2.6, 180, 21)).join();
                if (step == 4) {
                    mc.getToasts().clear();
                    mc.options.hideGui = false;
                    server.submit(() -> use(player, pos)).join();
                }
                if (step == 11) {
                    var screen = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) mc.screen;
                    int x = screen.getGuiLeft() + new int[]{140, 122, 92, 90}[panel];
                    int y = screen.getGuiTop() + new int[]{58, 58, 86, 60}[panel];
                    net.neoforged.neoforge.client.ClientHooks.onScreenMouseClickedPre(screen, x, y, 0);
                    net.neoforged.neoforge.client.ClientHooks.onScreenMouseReleasedPre(screen, x, y, 0);
                }
                if (step == 20) {
                    if (mc.screen == null || !mc.screen.getClass().getName().startsWith("mezz.jei"))
                        throw new AssertionError("No JEI display " + panel);
                    capture("recipe-" + panel);
                    mc.player.closeContainer();
                    mc.setScreen(null);
                }
            }
            if (recipes && tick == 216) {
                finish();
                return;
            }
            if (tick >= 220) {
                int spread = (tick - 220) / 20, step = (tick - 220) % 20;
                if (step == 0) book(mc, spread);
                if (step == 14) {
                    if (mc.screen == null || !mc.screen.getClass().getName().contains("GuiBookEntry"))
                        throw new AssertionError("Missing book entry");
                    capture("guide-" + spread);
                    mc.setScreen(null);
                    if (spread == 4) finish();
                }
            }
            return;
        }
        if (tick == 48) capture("plant");
        if (tick == 55) server.submit(() -> pose(player, -3.37, 100.91, 3.16, 195, 21)).join();
        if (tick == 75) capture("intake");
        if (tick == 86) server.submit(() -> {
            pose(player, -.93, 100.43, 1.64, 230, 16);
            use(player, VALVE);
        }).join();
        if (tick == 108) capture("shaft");
        if (tick == 111) server.submit(() -> pose(player, -.66, 100.04, .53, 269, 13)).join();
        if (tick == 120) capture("throw");
        if (tick == 133) server.submit(() -> pose(player, -1.51, 101.99, 3.02, 191, 30)).join();
        if (tick == 152) capture("fire");
        if (tick == 171) server.submit(() -> pose(player, 2.99, 100.2, 2.22, 194, 12)).join();
        if (tick == 186 || tick == 190 || tick == 193) capture("crusher-" + tick);
        if (tick >= 32 && tick < 212) ElectricalStudy.frame(mc, tick - 32);
        if (tick == 212) ElectricalStudy.awaitFrames();
        if (tick >= 215 && tick < 315) {
            int panel = (tick - 215) / 25, step = (tick - 215) % 25;
            BlockPos pos = new BlockPos[]{BOILER, ENGINE, PUMP, MILL}[panel];
            if (step == 0) server.submit(() -> pose(player, pos.getX() + .5, 101, 2.6, 180, 21)).join();
            if (step == 4) {
                mc.getToasts().clear();
                mc.options.hideGui = false;
                server.submit(() -> use(player, pos)).join();
            }
            if (step == 14) {
                if (!(mc.screen instanceof SteamScreen || mc.screen instanceof MachineScreen))
                    throw new AssertionError("No panel " + panel);
                capture("panel-" + panel);
                mc.screen.keyPressed(GLFW.GLFW_KEY_P, 0, 0);
            }
            if (step == 20) {
                capture("ports-" + panel);
                mc.player.closeContainer();
                mc.options.hideGui = true;
            }
        }
        if (tick == 316) server.submit(() -> isolate(level, true)).join();
        if (tick == 332) {
            var saved = server.submit(() -> balance(level)).join();
            Files.writeString(RECEIPT, saved);
            System.out.println("PLANT cut " + saved);
            finish();
        }
    }
}
