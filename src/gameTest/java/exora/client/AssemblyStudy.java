package exora.client;

import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;
import static exora.client.MachiningStudy.check;
import static net.minecraft.core.Direction.*;

import exora.core.Exora;
import exora.industry.AssemblyContractTest;
import exora.industry.AssemblyMenu;
import exora.industry.AssemblyStroke;
import exora.industry.FoundryBlock;
import exora.industry.FoundryEntity;
import exora.industry.FoundryKind;
import exora.industry.FoundryRecipe;
import exora.industry.client.FoundryScreen;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.lwjgl.glfw.GLFW;

/** Real station selection, two rates, four table profiles and a large equipment mounting rail. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class AssemblyStudy {
    private static final String MODE = System.getProperty("exora.assembly");
    private static final String[] JOBS = {"01_steel_frame", "04_drivetrain_assembly", "03_control_assembly",
            "02_linear_actuator", "pumpjack"};
    private static final Direction[] FACES = {WEST, SOUTH, EAST, NORTH, SOUTH};
    private static final int[] remaining = new int[JOBS.length];
    private static int tick;
    private static boolean opened;

    private static BlockPos pos(int i) { return new BlockPos(i, 100, 0); }

    static void install(ServerLevel level, BlockPos p, Direction front) {
        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(p, FoundryKind.BENCH.block().defaultBlockState().setValue(FoundryBlock.FACING, front));
    }

    private static RecipeHolder<FoundryRecipe> recipe(ServerLevel level, int index) {
        return FoundryRecipe.choices(level.getRecipeManager(), FoundryKind.BENCH).stream()
                .filter(r -> r.id().getPath().equals("mechanized_assembly/" + JOBS[index])).findFirst().orElseThrow();
    }

    static void feed(ServerLevel level, BlockPos pos, int index, int count) {
        var order = recipe(level, index);
        var bench = (FoundryEntity) level.getBlockEntity(pos);
        if (index == 2)
            check(bench.assemblyView().recipe().orElseThrow().equals(order.id()), "Search did not select control");
        else AssemblyContractTest.select(bench, order.id());
        var input = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, UP);
        var parts = order.value().parts();
        for (int i = 0; i < parts.size(); i++) {
            var part = parts.get(i);
            var stack = part.ingredient().getItems()[0].copyWithCount(part.count() * count);
            check(input.insertItem(i, stack, false).isEmpty(), "Rejected " + stack);
        }
    }

    @SubscribeEvent public static void power(ServerTickEvent.Pre event) {
        if (MODE == null) return;
        var level = event.getServer().overworld();
        if (MODE.equals("cost")) MachiningCost.power(level);
        else for (int i = 0; i < JOBS.length; i++)
            if (remaining[i] > 0)
                remaining[i] -= MachiningStudy.supply(level, pos(i), Math.min(remaining[i], i == 1 ? 24 : 48));
    }

    @SubscribeEvent public static void run(ClientTickEvent.Post event) throws IOException {
        if (MODE == null) return;
        var mc = Minecraft.getInstance();
        boolean restore = MODE.equals("restore");
        if (!opened) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            opened = true;
            check(restore || MODE.equals("capture") || MODE.equals("cost"), "Mode");
            check(ElectricalStudy.open(mc, "assembly", "Assembly-A4") || !restore, "Capture first");
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.player == null || mc.level == null || server == null || mc.getOverlay() != null
                || tick == 0 && mc.screen != null) return;
        var player = server.getPlayerList().getPlayer(mc.player.getUUID());
        if (player == null) return;
        if (MODE.equals("cost")) {
            MachiningCost.tick(mc);
            return;
        }
        var level = server.overworld();
        tick++;
        if (tick == 1) {
            mc.getToasts().clear();
            mc.options.fov().set(36);
            mc.options.screenEffectScale().set(1.0);
            server.submit(() -> {
                FoundationStudy.courtyard(player);
                player.getInventory().clearContent();
                if (!restore) {
                    for (int i = 0; i < JOBS.length; i++) install(level, pos(i), SOUTH);
                    level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                            new net.minecraft.world.phys.AABB(pos(2)).inflate(6)).forEach(e -> e.discard());
                }
                FoundationStudy.pose(player, 1, 100, 3.12, 180, 23);
            }).join();
        }
        if (tick < 24) return;
        if (restore) {
            if (tick == 35) {
                capture("restart");
                server.submit(() -> {
                    for (int i = 0; i < JOBS.length; i++) {
                        var bench = (FoundryEntity) level.getBlockEntity(pos(i));
                        check(bench.read(1) == recipe(level, i).value().energy() - 1, "Lost work " + i);
                        remaining[i] = 1;
                    }
                }).join();
            }
            if (tick == 48) {
                capture("empty");
                server.submit(() -> {
                    for (int i = 0; i < JOBS.length; i++) {
                        var result = level.getCapability(Capabilities.ItemHandler.BLOCK, pos(i), i%2 == 0 ? NORTH : DOWN);
                        var taken = result.extractItem(0, 64, false);
                        check(ItemStack.matches(taken, recipe(level, i).value().result())
                                && result.extractItem(0, 64, false).isEmpty(), "Wrong result " + i);
                        System.out.println("JIG delivered " + taken);
                    }
                    ElectricalStudy.use(player, pos(0));
                }).join();
            }
            if (tick == 60) {
                var receipt = ((AssemblyMenu) mc.player.containerMenu).report();
                check(receipt != null && receipt.port() == 1 && receipt.hand() == 0, "No pickup");
                capture("receipt");
                mc.player.closeContainer();
            }
            if (tick == 67) server.submit(() -> {
                for (int i = 0; i < 4; i++) {
                    install(level, pos(i), FACES[i]);
                    feed(level, pos(i), 0, 1);
                    remaining[i] = 2880;
                }
                FoundationStudy.pose(player, 2, 100.9, 4.85, 180, 24);
            }).join();
            if (tick == 88) {
                capture("facings");
                mc.options.screenEffectScale().set(0.0);
                server.submit(() -> level.setDayTime(18000)).join();
            }
            if (tick == 111) {
                capture("night");
                for (int i = 0; i < 4; i++) {
                    var station = (FoundryEntity) mc.level.getBlockEntity(pos(i));
                    check(station.jig() == AssemblyStroke.FRAME && station.jigPose(0, false).angle() == 0, "Effects");
                }
            }
            if (tick == 201) {
                mc.options.screenEffectScale().set(1.0);
                server.submit(() -> {
                    level.setDayTime(5000);
                    for (int i = 0; i < 4; i++) {
                        var port = level.getCapability(Capabilities.ItemHandler.BLOCK, pos(i), FACES[i].getOpposite());
                        check(ItemStack.matches(port.extractItem(0, 64, false), recipe(level, 0).value().result()),
                                "Rotated return");
                    }
                }).join();
                finish();
            }
            return;
        }
        if (tick == 36) {
            capture("idle");
            server.submit(() -> ElectricalStudy.use(player, pos(2))).join();
        }
        if (tick == 48) {
            var screen = (FoundryScreen) mc.screen;
            screen.keyPressed(GLFW.GLFW_KEY_F, 0, GLFW.GLFW_MOD_CONTROL);
        }
        if (tick == 52) {
            capture("catalog");
            for (char ch : "relay".toCharArray()) mc.screen.charTyped(ch, 0);
        }
        if (tick == 55) {
            capture("search");
            mc.screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
        }
        if (tick == 66) {
            capture("feeds");
            mc.player.closeContainer();
        }
        if (tick == 72) server.submit(() -> {
            for (int i = 0; i < JOBS.length; i++) {
                feed(level, pos(i), i, 1);
                remaining[i] = recipe(level, i).value().energy() * 3 / 10;
            }
        }).join();
        if (tick == 89) capture("working");
        if (tick == 102) capture("independent");
        if (tick == 140) {
            for (int i = 0; i < JOBS.length; i++) {
                var bench = (FoundryEntity) mc.level.getBlockEntity(pos(i));
                check(bench.jig() != null && !bench.cutting() && bench.jigPose(0, true).down() > 0, "Lost hold");
            }
            capture("held");
            server.submit(() -> FoundationStudy.pose(player, -.41, 100.2, 2.44, 202, 33)).join();
        }
        if (tick == 154) {
            capture("frame");
            server.submit(() -> FoundationStudy.pose(player, 2.38, 100.15, 2.46, 157, 31)).join();
        }
        if (tick == 168) {
            capture("drive");
            server.submit(() -> FoundationStudy.pose(player, 3.85, 100.25, 3.75, 165, 26)).join();
        }
        if (tick == 182) {
            capture("controls");
            server.submit(() -> ElectricalStudy.use(player, pos(2))).join();
        }
        if (tick == 194) {
            capture("paid");
            mc.player.closeContainer();
            server.submit(() -> {
                for (int i = 0; i < JOBS.length; i++) {
                    int cost = recipe(level, i).value().energy();
                    remaining[i] = cost - cost*3/10 - 1;
                }
            }).join();
        }
        if (tick == 235) capture("second");
        if (tick == 345) {
            server.submit(() -> {
                for (int i = 0; i < JOBS.length; i++)
                    check(remaining[i] == 0, "Unpaid station");
            }).join();
            finish();
        }
    }

    private AssemblyStudy() {}
}
