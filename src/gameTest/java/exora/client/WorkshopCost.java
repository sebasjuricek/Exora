package exora.client;

import com.sun.management.ThreadMXBean;
import exora.core.Exora;
import exora.energy.HandCrankBlock;
import exora.industry.MechanicalPressBlock;
import exora.industry.MechanicalPressEntity;
import exora.industry.WorkshopMachines;
import exora.materials.WorkshopMaterials;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Fixed camera over loaded production blocks. Replay only the visual stroke events, without audio or work. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class WorkshopCost {
    private static final int[] COUNTS = {0, 1, 1, 16, 16, 64, 64, 64};
    private static final long[] samples = new long[180];
    private static final ThreadMXBean bean = ManagementFactory.getPlatformMXBean(ThreadMXBean.class);
    private static int stage = -1, settle, frame;
    private static long startBytes, last;
    private static boolean measuring;
    private static final StringBuilder csv = new StringBuilder(
            "count,mode,p50_ms,p95_ms,render_bytes_per_frame,server_rolling_ms\n");

    private static BlockPos pos(int i) { return new BlockPos(20+i%8-4, 100, (i/8-4)*2); }

    static void clear(net.minecraft.server.level.ServerLevel level) {
        for (int i=0; i<64; i++) {
            var p = pos(i);
            level.setBlockAndUpdate(p.south(), Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
        }
    }

    static void tick(Minecraft mc, int tick) throws IOException {
        if (stage == COUNTS.length) {
            Files.writeString(Path.of("studies", "cost.csv"), csv.toString());
            mc.options.screenEffectScale().set(1.0);
            FoundationStudy.finish();
            return;
        }
        if (stage == -1) {
            stage = 0;
            var server = mc.getSingleplayerServer();
            var id = mc.player.getUUID();
            server.execute(() -> {
                var player = server.getPlayerList().getPlayer(id);
                player.setGameMode(GameType.CREATIVE);
                FoundationStudy.pose(player, 20, 112, 13, 180, 45);
                for (int x=8; x<32; x++) for (int z=-13; z<15; z++)
                    server.overworld().setBlock(new BlockPos(x, 99, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            });
        }
        if (settle == 0) {
            int count = COUNTS[stage];
            var server = mc.getSingleplayerServer();
            if (stage == 7) mc.options.screenEffectScale().set(0.0);
            server.execute(() -> {
                var level = server.overworld();
                for (int i=0; i<64; i++) {
                    var p = pos(i);
                    if (i >= count) {
                        level.setBlockAndUpdate(p.south(), Blocks.AIR.defaultBlockState());
                        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    } else {
                        level.setBlockAndUpdate(p, WorkshopMachines.MECHANICAL_PRESS.get().defaultBlockState()
                                .setValue(MechanicalPressBlock.FACING, Direction.SOUTH));
                        level.setBlockAndUpdate(p.south(), WorkshopMachines.HAND_CRANK.get().defaultBlockState()
                                .setValue(HandCrankBlock.FACING, Direction.SOUTH));
                        ((MechanicalPressEntity) level.getBlockEntity(p)).setItem(0, WorkshopMaterials.IRON_METAL_BLANK.toStack());
                    }
                }
            });
        }
        if (++settle == 42) {
            for (int i=0; i<COUNTS[stage]; i++) {
                if (!(mc.level.getBlockEntity(pos(i)) instanceof MechanicalPressEntity press)
                        || press.displayedStock().isEmpty() || mc.level.getBlockEntity(pos(i).south()) == null)
                    throw new AssertionError("Missing pair " + i);
            }
            if (stage == 5) FoundationStudy.capture("grid");
            measuring = true;
            frame = -60;
        }
        if (stage > 0 && (stage%2 == 0 || stage == 7) && tick%4 == 0) {
            for (int i=0; i<COUNTS[stage]; i++) {
                var p = pos(i);
                mc.level.getBlockState(p).triggerEvent(mc.level, p, 0, 0);
                mc.level.getBlockState(p.south()).triggerEvent(mc.level, p.south(), 0, 0);
            }
        }
    }

    @SubscribeEvent
    public static void sample(RenderFrameEvent.Post e) {
        if (!measuring) return;
        long now = System.nanoTime();
        if (frame == 0) startBytes = bean.getCurrentThreadAllocatedBytes();
        if (frame >= 0) samples[frame] = now - last;
        last = now;
        if (++frame != samples.length) return;
        long bytes = (bean.getCurrentThreadAllocatedBytes()-startBytes)/samples.length;
        Arrays.sort(samples);
        csv.append(String.format(Locale.ROOT, "%d,%s,%.3f,%.3f,%d,%.3f%n", COUNTS[stage],
                stage == 7 ? "motion-off" : stage == 0 || stage%2 == 1 ? "idle" : "moving",
                samples[89]/1e6, samples[170]/1e6, bytes,
                Minecraft.getInstance().getSingleplayerServer().getAverageTickTimeNanos()/1e6));
        stage++;
        settle = 0;
        measuring = false;
    }
}
