package exora.client;

import static exora.client.FoundationStudy.capture;
import static exora.client.FoundationStudy.finish;
import static exora.client.MachiningStudy.check;
import static exora.materials.FoundryMaterials.*;
import static net.minecraft.core.Direction.*;

import exora.core.Exora;
import exora.industry.FoundryMachines;
import exora.logistics.ConveyorEntity;
import exora.logistics.Handling;
import exora.logistics.HandlingBlock;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.items.IItemHandler;

/** Disposable workshop. Save real parcels on entry, halfway and after a three-unit delivery. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class HandlingStudy {
    private static final String MODE = System.getProperty("exora.handling");
    private static final BlockPos GATE = new BlockPos(0,100,0);
    private static final BlockPos START = new BlockPos(-5,100,5), HALF = START.east(3);
    private static final BlockPos BOX = new BlockPos(5,100,1);
    private static final Direction[] FACES = {NORTH,EAST,SOUTH,WEST};
    private static int tick;
    private static boolean opened, braking;

    static void place(ServerLevel level, BlockPos pos, Block block, Direction facing) {
        level.setBlockAndUpdate(pos, block.defaultBlockState().setValue(HandlingBlock.FACING, facing));
    }

    static IItemHandler port(ServerLevel level, BlockPos pos) {
        return level.getCapability(Capabilities.ItemHandler.BLOCK, pos, UP);
    }

    static void sample(ServerPlayer player, BlockPos pos, ItemStack sample) {
        var level = player.serverLevel();
        level.getBlockState(pos).useItemOn(sample, level, player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), UP, pos, false));
    }

    private static void toggle(ServerPlayer player, BlockPos pos) {
        player.setShiftKeyDown(true);
        ElectricalStudy.use(player, pos);
        player.setShiftKeyDown(false);
    }

    private static void feed(ServerLevel level, BlockPos pos, ItemStack stack) {
        check(port(level,pos).insertItem(0, stack, false).isEmpty(), "Feed at " + pos);
    }

    private static ConveyorEntity belt(ServerLevel level, BlockPos pos) {
        return (ConveyorEntity) level.getBlockEntity(pos);
    }

    private static int travel(ServerLevel level, BlockPos pos) {
        return belt(level, pos).saveWithoutMetadata(level.registryAccess()).getInt("Travel");
    }

    @SubscribeEvent public static void power(ServerTickEvent.Pre event) {
        if (MODE == null) return;
        var level = event.getServer().overworld();
        if (MODE.equals("cost")) MachiningCost.power(level);
        if (braking && travel(level, HALF) == 5) {
            braking = false;
            level.setBlockAndUpdate(HALF.below(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        }
    }

    private static void prepare(ServerPlayer player) {
        var level = player.serverLevel();
        FoundationStudy.courtyard(player);
        player.getInventory().clearContent();
        for (var pos : BlockPos.betweenClosed(-6,100,-2,9,100,7))
            if (!level.getBlockState(pos).isAir()) level.removeBlock(pos,false);
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(GATE).inflate(12)).forEach(e -> e.discard());
        place(level,GATE,Handling.FILTER_GATE.get(),NORTH);
        place(level,GATE.south(),Handling.BELT_CONVEYOR.get(),NORTH);
        place(level,GATE.south(2),Handling.BELT_CONVEYOR.get(),NORTH);
        place(level,GATE.south(3),FoundryMachines.POWER_LATHE.get(),SOUTH);
        place(level,GATE.west(),Handling.INDUSTRIAL_CONTROLLER.get(),SOUTH);
        place(level,GATE.east(),FoundryMachines.ASSEMBLY_BENCH.get(),SOUTH);
        place(level,GATE.north(),Handling.BUFFER_CRATE.get(),SOUTH);
        feed(level,GATE.east(),STEEL_ROD.toStack(61));
        for (int i=0; i<3; i++) {
            var p = BOX.east(i);
            place(level,p,Handling.BUFFER_CRATE.get(),SOUTH);
            if (i != 1) toggle(player,p);
            if (i > 0) for (int slot=0; slot<18; slot++)
                check(port(level,p).insertItem(slot,STEEL_ROD.toStack(i==1 && slot==17 ? 63 : 64),false).isEmpty(),"Fill crate");
        }
        place(level,BOX.west(),Handling.INDUSTRIAL_CONTROLLER.get(),SOUTH);
        place(level,BOX.east(3),Handling.INDUSTRIAL_CONTROLLER.get(),SOUTH);
        toggle(player,BOX.east(3));
        for (int i=0; i<4; i++) {
            var p = START.east(i*3);
            place(level,p,Handling.FILTER_GATE.get(),FACES[i]);
            sample(player,p,STEEL_ROD.toStack());
            place(level,p.relative(FACES[i].getClockWise()),Handling.BUFFER_CRATE.get(),SOUTH);
        }
        var named = STEEL_ROD.toStack(6);
        named.set(DataComponents.CUSTOM_NAME,Component.literal("Heat 14"));
        sample(player,HALF,named);
        feed(level,START,STEEL_ROD.toStack(4));
        level.setBlockAndUpdate(START.below(),Blocks.REDSTONE_BLOCK.defaultBlockState());
        feed(level,HALF,named);
        braking = true;
        feed(level,START.east(6),DRIVEN_AXLE.toStack());
        feed(level,START.east(9),DRIVETRAIN_ASSEMBLY.toStack());
        FoundationStudy.pose(player,-2.05,101.52,4.1,214,30);
    }

    private static void verify(ServerLevel level) {
        check(travel(level, START)==0 && belt(level,START).cargo().getCount()==4,"Start");
        var mid = belt(level,HALF);
        check(travel(level,HALF)==5 && mid.cargo().getCount()==6 && mid.sample().getCount()==1
                && mid.sample().has(DataComponents.CUSTOM_NAME) && mid.turns() && mid.entry()==WEST, "Halfway");
        check(belt(level,GATE).cargo().getCount()==5 && port(level,GATE.east()).getStackInSlot(0).getCount()==64
                && belt(level,GATE).turns() && belt(level,GATE).flow()==ConveyorEntity.Flow.FULL, "Partial");
        check(level.getBlockState(BOX.east(2)).getValue(HandlingBlock.RESERVED)
                && level.getBlockState(BOX.east(2)).getValue(HandlingBlock.LIT)
                && level.getBlockState(BOX.east(3)).getValue(HandlingBlock.LIT), "Indicators");
        System.out.println("FLOW start=4 halfway=6 partial=5 bench=64 reserve=on hold=on");
    }

    @SubscribeEvent public static void run(ClientTickEvent.Post event) throws IOException {
        if (MODE == null) return;
        var mc = Minecraft.getInstance();
        boolean restore = MODE.equals("restore");
        if (!opened) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            opened = true;
            check(restore || MODE.equals("capture") || MODE.equals("cost") || MODE.equals("guide"), "Mode");
            check(ElectricalStudy.open(mc, "handling", "Handling-A5") || !restore, "Capture first");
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
        if (MODE.equals("guide")) {
            if (tick == 1) {
                mc.options.hideGui = false;
                mc.getToasts().clear();
            }
            // Inspect both crafting spreads, operation, the line diagram and recovery.
            int page = (tick - 30) / 22 * 2;
            if (tick >= 30 && (tick - 30) % 22 == 0) FoundryStudy.book("mechanized_handling", page);
            if (tick >= 30 && (tick - 30) % 22 == 17) {
                check(mc.screen != null && mc.screen.getClass().getName().contains("GuiBookEntry"), "Guide " + page);
                capture("guide-" + page);
                mc.setScreen(null);
                if (page == 10) finish();
            }
            return;
        }
        if (tick==1) {
            mc.getToasts().clear();
            mc.options.fov().set(40);
            mc.options.screenEffectScale().set(1.0);
            server.submit(() -> {
                if (restore) FoundationStudy.pose(player,-2.05,101.52,4.1,214,30);
                else prepare(player);
            }).join();
        }
        if (restore) {
            if (tick==38) {
                capture("restart");
                server.submit(() -> {
                    verify(level);
                    for (var p : new BlockPos[]{START, HALF})
                        level.setBlockAndUpdate(p.below(),Blocks.SMOOTH_STONE.defaultBlockState());
                    player.setShiftKeyDown(true);
                    ElectricalStudy.use(player,GATE);
                    player.setShiftKeyDown(false);
                    check(player.getInventory().countItem(STEEL_ROD.get())==5, "Recovery");
                }).join();
            }
            if (tick==85) {
                capture("recovered");
                server.submit(() -> {
                    check(port(level,START.east()).getStackInSlot(0).getCount()==4, "Entry release");
                    var named = port(level,HALF.south()).getStackInSlot(0);
                    check(named.getCount()==6 && named.has(DataComponents.CUSTOM_NAME), "Named release");
                    check(port(level,GATE.north()).getStackInSlot(0).is(DRIVEN_AXLE.get())
                            && belt(level,GATE).cargo().getCount()==2, "Sort after recovery");
                    System.out.println("FLOW restored 4 + 6, recovered 5, straight axle, held 2");
                }).join();
                finish();
            }
            return;
        }
        if (tick==35) {
            capture("empty");
            server.submit(() -> {
                sample(player,GATE,STEEL_ROD.toStack());
                feed(level,GATE,STEEL_ROD.toStack(8));
                feed(level,GATE.south(),DRIVEN_AXLE.toStack());
                feed(level,GATE.south(2),STEEL_ROD.toStack(2));
            }).join();
        }
        if (tick==41) capture("moving");
        if (tick==65) {
            capture("line");
            server.submit(() -> FoundationStudy.pose(player,2.32,101.28,2.65,140,34)).join();
        }
        if (tick==84) {
            capture("gate");
            server.submit(() -> FoundationStudy.pose(player,.5,102.2,1.65,180,70)).join();
            mc.options.hideGui=false;
        }
        if (tick==106) {
            capture("remedy");
            mc.options.hideGui=true;
            server.submit(() -> FoundationStudy.pose(player,6.5,100.85,5.76,180,24)).join();
        }
        if (tick==126) {
            capture("yard");
            server.submit(() -> FoundationStudy.pose(player,8.38,100.85,3.92,176,32)).join();
        }
        if (tick==144) {
            capture("hold");
            server.submit(() -> FoundationStudy.pose(player,0,107.75,9.1,180,69)).join();
        }
        if (tick==164) {
            capture("rotations");
            mc.options.screenEffectScale().set(0.0);
            server.submit(() -> FoundationStudy.pose(player,-1.1,101.45,7.76,168,42)).join();
        }
        if (tick==185) {
            capture("half");
            server.submit(() -> {
                level.setDayTime(18000);
                FoundationStudy.pose(player,-2.05,101.52,4.1,214,30);
            }).join();
        }
        if (tick==208) {
            capture("night");
            mc.options.screenEffectScale().set(1.0);
            server.submit(() -> {
                level.setDayTime(5000);
                verify(level);
            }).join();
            finish();
        }
    }

    private HandlingStudy() {}
}
