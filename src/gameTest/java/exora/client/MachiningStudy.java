package exora.client;

import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;
import static net.minecraft.core.Direction.*;

import exora.core.Exora;
import exora.industry.FoundryBlock;
import exora.industry.FoundryEntity;
import exora.industry.FoundryMachines;
import exora.industry.FoundryMenu;
import exora.industry.Turning;
import exora.industry.client.FoundryScreen;
import exora.materials.FoundryMaterials;
import exora.materials.WorkshopMaterials;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Two live endpoints, independent supplies and one restart during cutter withdrawal. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class MachiningStudy {
    private static final String MODE = System.getProperty("exora.machining");
    private static final BlockPos RODS = new BlockPos(0, 100, 0), AXLE = RODS.east();
    private static final Direction[] FACES = {WEST, SOUTH, EAST, NORTH};
    private static int tick, rods, axle, row;
    private static boolean opened;

    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    static void install(ServerLevel level, BlockPos pos) {
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos, FoundryMachines.POWER_LATHE.get().defaultBlockState().setValue(FoundryBlock.FACING, SOUTH));
    }

    static void load(ServerLevel level, BlockPos pos, int count, boolean fit) {
        var feed = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, UP);
        check(feed.insertItem(0, FoundryMaterials.STEEL_INGOT.toStack(count), false).isEmpty(), "Steel refused");
        if (fit) check(feed.insertItem(1, WorkshopMaterials.WORKSHOP_SHAFT_ASSEMBLY.toStack(), false).isEmpty(), "Shaft refused");
    }

    static int supply(ServerLevel level, BlockPos pos, int amount) {
        return level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, WEST).receiveEnergy(amount, false);
    }

    @SubscribeEvent public static void power(ServerTickEvent.Pre event) {
        if (MODE == null) return;
        var level = event.getServer().overworld();
        if (MODE.equals("cost")) {
            MachiningCost.power(level);
            return;
        }
        if (row > 0) {
            for (int i = 0; i < FACES.length; i++)
                check(supply(level, RODS.east(3+i), 24) == 24, "Rotated supply");
            row--;
        }
        if (rods > 0) rods -= supply(level, RODS, Math.min(48, rods));
        if (axle > 0) axle -= supply(level, AXLE, Math.min(24, axle));
    }

    private static void balance(ServerLevel level) {
        var first = (FoundryEntity) level.getBlockEntity(RODS);
        var second = (FoundryEntity) level.getBlockEntity(AXLE);
        check(first.read(1) == 1536 && second.read(1) == 960, "Wrong saved cuts");
        System.out.println("CUT held rods " + first.read(1) + " axle " + second.read(1));
    }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) throws IOException {
        if (MODE == null) return;
        boolean restore = MODE.equals("restore");
        var mc = Minecraft.getInstance();
        if (!opened) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            opened = true;
            check(restore || MODE.equals("capture") || MODE.equals("cost"), "Mode");
            check(ElectricalStudy.open(mc, "machining", "Precision-A3") || !restore, "Capture first");
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.player == null || mc.level == null || server == null || mc.getOverlay() != null
                || tick == 0 && mc.screen != null) return;
        var player = server.getPlayerList().getPlayer(mc.player.getUUID());
        if (player == null) return;
        var level = server.overworld();
        if (MODE.equals("cost")) {
            MachiningCost.tick(mc);
            return;
        }
        tick++;
        if (tick == 1) {
            mc.getToasts().clear();
            mc.options.fov().set(37);
            mc.options.screenEffectScale().set(1.0);
            server.submit(() -> {
                FoundationStudy.courtyard(player);
                player.getInventory().clearContent();
                if (restore) balance(level);
                else {
                    install(level, RODS);
                    install(level, AXLE);
                }
                player.teleportTo(level, 1, 100, 3.12, 180, 21);
            }).join();
        }
        if (tick < 24) return;
        var left = (FoundryEntity) mc.level.getBlockEntity(RODS);
        var right = (FoundryEntity) mc.level.getBlockEntity(AXLE);
        if (restore) {
            if (tick == 32) {
                check(left.toolPose(0, true).phase() == Turning.Phase.WITHDRAW && !left.cutting()
                        && !right.cutting(), "Lost withdrawal on restart");
                capture("restart");
                server.submit(() -> {
                    rods = 384;
                    axle = 1920;
                }).join();
            }
            if (tick == 49) {
                check(left.turning() == null && right.cutting(), "Shared clock");
                capture("independent");
                server.submit(() -> player.teleportTo(level, 1.95, 100, 2.22, 165, 32)).join();
            }
            if (tick == 72) capture("shoulder");
            if (tick == 96) capture("axle-end");
            if (tick == 125) {
                check(left.turning() == null && right.turning() == null, "Phantom blank");
                capture("empty");
                server.submit(() -> {
                    var pair = level.getCapability(Capabilities.ItemHandler.BLOCK, RODS, DOWN).extractItem(0, 64, false);
                    var drive = level.getCapability(Capabilities.ItemHandler.BLOCK, AXLE, NORTH).extractItem(0, 64, false);
                    check(ItemStack.matches(pair, FoundryMaterials.STEEL_ROD.toStack(2))
                            && ItemStack.matches(drive, FoundryMaterials.DRIVEN_AXLE.toStack()), "Wrong returns");
                    System.out.println("CUT recovered " + pair + " and " + drive);
                    for (int i = 0; i < FACES.length; i++) {
                        var pos = RODS.east(3+i);
                        level.setBlockAndUpdate(pos, FoundryMachines.POWER_LATHE.get().defaultBlockState()
                                .setValue(FoundryBlock.FACING, FACES[i]));
                        load(level, pos, 1, false);
                    }
                    FoundationStudy.pose(player, 5, 100.6, 4.65, 180, 22);
                    row = 80;
                }).join();
            }
            if (tick == 148) {
                capture("facings");
                mc.options.screenEffectScale().set(0.0);
                server.submit(() -> level.setDayTime(18000)).join();
            }
            if (tick == 181) {
                for (int i = 0; i < FACES.length; i++) {
                    var lathe = (FoundryEntity) mc.level.getBlockEntity(RODS.east(3+i));
                    check(lathe.cutting() && lathe.toolPose(0, false).turn() == 0, "Moving without effects");
                }
                capture("night");
                mc.options.screenEffectScale().set(1.0);
            }
            if (tick == 218) {
                server.submit(() -> {
                    for (int i = 0; i < FACES.length; i++) {
                        var pos = RODS.east(3+i);
                        var back = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, FACES[i].getOpposite());
                        check(ItemStack.matches(back.extractItem(0, 64, false), FoundryMaterials.STEEL_ROD.toStack(2)),
                                "Rotated return");
                        level.removeBlock(pos, false);
                    }
                    level.setDayTime(5000);
                }).join();
                finish();
            }
            return;
        }
        if (tick == 35) {
            capture("idle");
            server.submit(() -> ElectricalStudy.use(player, AXLE)).join();
        }
        if (tick == 45) {
            check(mc.screen instanceof FoundryScreen, "Missing native panel");
            for (var widget : mc.screen.children())
                if (widget instanceof Button b && b.getMessage().getString().equals(">")) b.onPress();
        }
        if (tick == 56) {
            check(((FoundryMenu) mc.player.containerMenu).value(5) == 1, "Axle selection");
            capture("setup");
            mc.player.closeContainer();
        }
        if (tick == 65) server.submit(() -> {
            load(level, RODS, 1, false);
            load(level, AXLE, 1, true);
            rods = 1536;
            axle = 960;
        }).join();
        if (tick == 82) {
            check(left.turning() == Turning.RODS && right.turning() == Turning.AXLE, "Order profiles");
            capture("cutting");
        }
        if (tick == 97) capture("parting");
        if (tick == 115) {
            check(!left.cutting() && !right.cutting() && left.toolPose(0, true).phase() == Turning.Phase.WITHDRAW,
                    "Lost paid stop");
            capture("held");
            mc.options.screenEffectScale().set(0.0);
        }
        if (tick == 124) {
            capture("reduced");
            check(left.toolPose(0, false).turn() == 0 && right.toolPose(0, false).turn() == 0, "Motion off");
            mc.options.screenEffectScale().set(1.0);
            server.submit(() -> player.teleportTo(level, -.2, 100, 2.35, 201, 30)).join();
        }
        if (tick == 140) {
            capture("rods");
            server.submit(() -> {
                balance(level);
                ElectricalStudy.use(player, RODS);
            }).join();
        }
        if (tick == 152) {
            capture("panel");
            mc.player.closeContainer();
        }
        if (tick == 160) finish();
    }

    private MachiningStudy() {}
}
