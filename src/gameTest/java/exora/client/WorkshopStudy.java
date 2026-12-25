package exora.client;

import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;
import static exora.client.FoundationStudy.pose;
import static exora.materials.WorkshopMaterials.*;

import exora.core.Exora;
import exora.energy.HandCrankBlock;
import exora.equipment.WorkshopEquipment;
import exora.industry.MechanicalPressBlock;
import exora.industry.MechanicalPressEntity;
import exora.industry.WorkshopMachines;
import exora.industry.client.MechanicalPressScreen;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

/** Opt-in production check. Only opens its own marked disposable world. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class WorkshopStudy {
    private static final String MODE = System.getProperty("exora.workshop");
    private static final String WORLD = "Workshop-04a";
    private static final Path OUTPUT = Path.of("studies");
    private static final Path RECEIPT = OUTPUT.resolve("pending");
    private static final BlockPos FRAME = new BlockPos(0, 100, 0);
    private static boolean started, use, restore, down;
    private static int tick, startup;
    private static volatile boolean batch;
    private static volatile int completed;
    private static long first;
    private static int holds, gap;

    @SubscribeEvent
    public static void keys(ClientTickEvent.Pre e) {
        if (MODE == null || tick == 0) return;
        var key = Minecraft.getInstance().options.keyUse;
        key.setDown(use);
        // Like MouseHandler, send the rising edge as well as maintaining the held state.
        if (use && !down) net.minecraft.client.KeyMapping.click(key.getKey());
        down = use;
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) throws IOException {
        if (MODE == null) return;
        var mc = Minecraft.getInstance();
        if (!started) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            started = true;
            Files.createDirectories(OUTPUT);
            Path marker = OUTPUT.resolve("fixture");
            Path world = Path.of("saves", WORLD);
            boolean restart = Files.exists(world);
            if (!Path.of("").toRealPath().endsWith(Path.of("run", "workshop"))
                    || restart && (!Files.exists(marker) || !Files.readString(marker).equals(WORLD) || Files.isSymbolicLink(world)))
                throw new IllegalStateException("Expected the isolated Workshop directory");
            restore = restart && Files.exists(RECEIPT);
            mc.options.pauseOnLostFocus = false;
            mc.options.fov().set(48);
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
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        tick++;
        if (tick == 1 && restore) {
            verify(1, 1, 1);
            System.out.println("WORKSHOP real restart confirmed");
            Files.delete(RECEIPT);
            tick = 6;
        }
        if (tick == 9 && restore) open();
        if (tick == 19 && restore) {
            if (panel().getMenu().progress() != 1 || !panel().getMenu().canCancel()) throw new AssertionError("Lost owner");
            mc.player.closeContainer();
            restore = false;
            tick = 0;
            return;
        }
        if (restore) return;
        if ("cost".equals(MODE)) {
            WorkshopCost.tick(mc, tick);
            return;
        }
        if (startup < 80) {
            startup++;
            if (startup == 1 || startup == 21 || startup == 80) {
                server.submit(() -> {
                    var start = new WorkshopStart(server.getPlayerList().getPlayer(id), FRAME);
                    if (startup == 1) start.prepare();
                    else if (startup == 21) start.install();
                    else start.finish();
                }).join();
            }
            if (startup == 38) use = true;
            if (startup == 68) use = false;
            if (startup == 80) tick = 0;
            return;
        }
        if ("guide".equals(MODE) && tick >= 120) {
            guide(mc);
            return;
        }
        if (tick > 186) {
            if ("film".equals(MODE)) film(mc, tick - 187);
            else measure(mc);
            return;
        }
        switch (tick) {
            case 1 -> server.execute(() -> prepare(server.getPlayerList().getPlayer(id)));
            case 37 -> {
                capture("bare");
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(id);
                    var level = player.serverLevel();
                    player.setGameMode(GameType.SURVIVAL);
                    player.teleportTo(level, .5, 100, 3.4, 180, 24);
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COPPER_INGOT, 4));
                    player.setItemInHand(InteractionHand.OFF_HAND, WorkshopEquipment.WORKSHOP_HAMMER.toStack());
                    player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, hit());
                    if (player.getOffhandItem().getDamageValue() != 4 || !player.getMainHandItem().isEmpty())
                        throw new AssertionError("Survival batch payment");
                    player.getInventory().setItem(1, player.getOffhandItem());
                    player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                    level.setBlockAndUpdate(FRAME.south(), WorkshopMachines.HAND_CRANK.get().defaultBlockState()
                            .setValue(HandCrankBlock.FACING, Direction.SOUTH));
                });
            }
            case 51 -> {
                verify(0, 4, 0);
                System.out.println("WORKSHOP grip " + mc.hitResult + " focus " + mc.isWindowActive());
                use = true;
            }
            case 81 -> use = false;
            case 88 -> {
                verify(0, 3, 1);
                use = true;
            }
            case 90 -> use = false;
            case 103 -> {
                verify(1, 2, 1);
                mc.options.hideGui = false;
                open();
            }
            case 115 -> {
                var menu = panel().getMenu();
                if (!menu.canCancel() || menu.progress() != 1 || !menu.expectedProduct().is(COPPER_PRESSED_PLATE))
                    throw new AssertionError("View mismatch");
                capture("panel");
                panel().keyPressed(GLFW.GLFW_KEY_P, 0, 0);
            }
            case 121 -> {
                capture("ports");
                panel().keyPressed(GLFW.GLFW_KEY_P, 0, 0);
                recover();
            }
            case 126 -> {
                capture("confirm");
                recover();
            }
            case 136 -> {
                verify(0, 2, 1);
                if (!mc.player.getInventory().contains(COPPER_METAL_BLANK.toStack())) throw new AssertionError("No return");
                capture("ready");
                mc.player.closeContainer();
                mc.options.hideGui = true;
                mc.player.getInventory().selected = 8;
            }
            case 146 -> {
                int selected = mc.player.getInventory().selected;
                server.submit(() -> {
                    var player = server.getPlayerList().getPlayer(id);
                    if (selected != 8 || player.getInventory().selected != selected || !player.getMainHandItem().isEmpty())
                        throw new AssertionError("Client and server must agree on the empty hand after recovery");
                }).join();
                use = true;
            }
            case 148 -> use = false;
            case 157 -> {
                verify(1, 1, 1);
                // Keep the measurement in survival. Camera teleports and mode switches can invalidate the ray.
                if ("batch".equals(MODE)) {
                    tick = 186;
                    return;
                }
                server.execute(() -> {
                    var player = server.getPlayerList().getPlayer(id);
                    player.setGameMode(GameType.CREATIVE);
                    pose(player, -.58, 99.79, 2.11, 214, 24);
                });
            }
            case 172 -> {
                capture("press");
                server.execute(() -> pose(server.getPlayerList().getPlayer(id), .5, 99.58, 2.29, 180, 14));
            }
            case 186 -> {
                capture("front");
                System.out.println("WORKSHOP client passed");
                if ("film".equals(MODE)) {
                    server.execute(() -> {
                        var player = server.getPlayerList().getPlayer(id);
                        var level = server.overworld();
                        var press = (MechanicalPressEntity) level.getBlockEntity(FRAME);
                        press.clearContent();
                        press.setItem(0, COPPER_METAL_BLANK.toStack());
                        pose(player, -.85, 99.56, 2.07, 221, 18);
                    });
                } else {
                    Files.writeString(RECEIPT, "1 1 1");
                    finish();
                }
            }
        }
    }

    // Use the public API reflectively here because Patchouli is runtime-only, even in the development source set.
    private static void guide(Minecraft mc) {
        if (tick == 120) {
            var panel = panel();
            int x = panel.getGuiLeft() + 96, y = panel.getGuiTop() + 61;
            net.neoforged.neoforge.client.ClientHooks.onScreenMouseClickedPre(panel, x, y, 0);
            net.neoforged.neoforge.client.ClientHooks.onScreenMouseReleasedPre(panel, x, y, 0);
        }
        if (tick == 135) {
            System.out.println("WORKSHOP recipes " + mc.screen);
            if (mc.screen == null || !mc.screen.getClass().getName().startsWith("mezz.jei"))
                throw new AssertionError("Press gauge did not open JEI");
            capture("jei");
            mc.player.closeContainer();
            mc.setScreen(null);
        }
        if (tick == 148 || tick == 169) {
            try {
                var type = net.minecraft.resources.ResourceLocation.class;
                var api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
                api.getClass().getMethod("openBookEntry", type, type, int.class).invoke(api,
                        net.minecraft.resources.ResourceLocation.parse("exora:guidebook"),
                        net.minecraft.resources.ResourceLocation.parse("exora:workshop_press"), tick == 148 ? 0 : 2);
            } catch (ReflectiveOperationException ex) {
                throw new AssertionError(ex);
            }
        }
        if (tick == 161 || tick == 181) {
            System.out.println("WORKSHOP guide " + mc.screen);
            if (mc.screen == null || !mc.screen.getClass().getName().contains("GuiBookEntry"))
                throw new AssertionError("Missing Workshop book entry");
            capture(tick == 161 ? "guide" : "setup");
            mc.setScreen(null);
            if (tick == 181) finish();
        }
    }

    private static void measure(Minecraft mc) {
        // Finish the interrupted plate, then time sixteen full holds with a deliberate release between them.
        if (tick == 200) use = true;
        if (tick == 224) use = false;
        if (tick == 233) {
            verify(0, 1, 2);
            var server = mc.getSingleplayerServer();
            server.submit(() -> {
                var press = (MechanicalPressEntity) server.overworld().getBlockEntity(FRAME);
                press.removeItem(1, 2);
                press.setItem(0, COPPER_METAL_BLANK.toStack(16));
            }).join();
            batch = true;
        }
        if (tick <= 233) return;
        if (tick > 800) throw new AssertionError("Stalled at " + completed + " with " + holds + " holds");
        if (completed == 16) {
            use = batch = false;
            verify(0, 0, 16);
            if (holds != 16) throw new AssertionError("Unexpected hold count " + holds);
            finish();
        } else if (holds == completed) {
            use = false;
            if (++gap >= 6) {
                use = true;
                gap = 0;
                holds++;
            }
        }
    }

    @SubscribeEvent
    public static void observe(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (!batch) return;
        var level = event.getServer().overworld();
        var press = (MechanicalPressEntity) level.getBlockEntity(FRAME);
        if (first == 0 && press.getItem(0).getCount() < 16) first = level.getGameTime();
        int count = press.getItem(1).getCount();
        if (count != completed) {
            System.out.println("WORKSHOP plate " + count + " elapsed " + (level.getGameTime() - first));
            completed = count;
        }
    }

    private static void film(Minecraft mc, int time) {
        if (time < 16) return;
        int frame = time - 16;
        if (frame == 100) {
            verify(0, 0, 2);
            finish();
            return;
        }
        capture("frame-" + frame);
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        if (frame == 43) server.execute(() -> pose(server.getPlayerList().getPlayer(id), -.50, 99.74, 2.29, 209, 21));
        if (frame == 11 || frame == 21 || frame == 31 || frame == 55 || frame == 61 || frame == 67 || frame == 73) {
            server.execute(() -> {
                var level = server.overworld();
                var handle = FRAME.south();
                level.getBlockState(handle).useWithoutItem(level, server.getPlayerList().getPlayer(id),
                        new BlockHitResult(Vec3.atCenterOf(handle), Direction.SOUTH, handle, false));
            });
        }
    }

    private static void prepare(ServerPlayer player) {
        FoundationStudy.courtyard(player);
        WorkshopCost.clear(player.serverLevel());
        var level = player.serverLevel();
        level.setBlockAndUpdate(FRAME.south(), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(FRAME, Blocks.AIR.defaultBlockState());
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(FRAME).inflate(5))
                .forEach(net.minecraft.world.entity.Entity::discard);
        level.setBlockAndUpdate(FRAME, WorkshopMachines.MECHANICAL_PRESS.get().defaultBlockState()
                .setValue(MechanicalPressBlock.FACING, Direction.SOUTH));
        level.setBlockAndUpdate(FRAME.north(2).west(), Blocks.CRAFTING_TABLE.defaultBlockState());
        level.setBlockAndUpdate(FRAME.north(2).east(), Blocks.BARREL.defaultBlockState());
        level.setBlockAndUpdate(FRAME.north(2), Blocks.FURNACE.defaultBlockState());
        player.getInventory().clearContent();
        // A returning player may still have slot 8 cached by MultiPlayerGameMode. Reset both ends.
        player.getInventory().selected = 0;
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(0));
        player.getInventory().setItem(2, IRON_METAL_BLANK.toStack(2));
        player.getInventory().setItem(3, IRON_PRESSED_PLATE.toStack());
        player.getInventory().setItem(4, WORKSHOP_SHAFT_ASSEMBLY.toStack());
        player.getInventory().setItem(5, exora.materials.ElectricalMaterials.COPPER_WIRE.toStack());
        player.getInventory().setItem(6, exora.materials.ElectricalMaterials.CERAMIC_INSULATOR.toStack());
        player.setGameMode(GameType.CREATIVE);
        pose(player, -.58, 100, 2.11, 214, 30);
    }

    private static BlockHitResult hit() {
        return new BlockHitResult(Vec3.atCenterOf(FRAME), Direction.SOUTH, FRAME, false);
    }

    private static void verify(int progress, int blanks, int plates) {
        var server = Minecraft.getInstance().getSingleplayerServer();
        server.submit(() -> {
            var level = server.overworld();
            var press = (MechanicalPressEntity) level.getBlockEntity(FRAME);
            var tag = press.saveWithoutMetadata(level.registryAccess());
            System.out.println("WORKSHOP tick " + tick + " " + tag);
            if (tag.getCompound("Job").getInt("Progress") != progress || press.getItem(0).getCount() != blanks
                    || press.getItem(1).getCount() != plates) throw new AssertionError("Wrong stock " + tag);
        }).join();
    }

    private static void open() {
        var mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var level = server.overworld();
            level.getBlockState(FRAME).useWithoutItem(level, server.getPlayerList().getPlayer(id), hit());
        });
    }

    private static MechanicalPressScreen panel() { return (MechanicalPressScreen) Minecraft.getInstance().screen; }

    private static void recover() {
        var screen = panel();
        int x = screen.getGuiLeft()+110, y = screen.getGuiTop()+87;
        screen.mouseClicked(x, y, 0);
        screen.mouseReleased(x, y, 0);
    }
}
