package exora.client;

import com.sun.management.ThreadMXBean;
import exora.core.Exora;
import exora.industry.FoundryEntity;
import exora.logistics.Handling;
import exora.materials.FoundryMaterials;
import net.minecraft.core.Direction;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Fixed camera over loaded production blocks. Includes live payment, stock, sounds and network updates. */
@EventBusSubscriber(modid = Exora.MOD_ID, value = Dist.CLIENT)
public final class MachiningCost {
    private static final boolean LINE = "cost".equals(System.getProperty("exora.handling"));
    private static final boolean ASSEMBLY = "cost".equals(System.getProperty("exora.assembly"));
    private static final int[] COUNTS = {0, 1, 1, 16, 16, 64, 64, 64};
    private static final long[] samples = new long[180];
    private static final ThreadMXBean bean = ManagementFactory.getPlatformMXBean(ThreadMXBean.class);
    private static int stage = -1, settle, frame;
    private static long startBytes, last;
    private static boolean measuring;
    private static final StringBuilder csv = new StringBuilder(
            "count,mode,p50_ms,p95_ms,render_bytes_per_frame,server_rolling_ms\n");

    private static int running;

    private static BlockPos pos(int i) {
        return new BlockPos(20 + i % 8 - 4, 100, (i / 8 - 4) * 2);
    }

    private static void clear(ServerLevel level) {
        for (int i = 0; i < 64; i++) {
            level.removeBlock(pos(i), false);
            if (LINE) level.removeBlock(pos(i).north(), false);
        }
        // Discard stock dropped on dismantling the previous array in this study world.
        for (var item : level.getEntitiesOfClass(ItemEntity.class, new AABB(14, 99, -10, 26, 104, 10)))
            item.discard();
    }

    static void power(ServerLevel level) {
        for (int i = 0; i < running; i++) {
            if (LINE) HandlingStudy.port(level, pos(i)).insertItem(0, FoundryMaterials.DRIVEN_AXLE.toStack(), false);
            else MachiningStudy.supply(level, pos(i), 24);
        }
    }

    static void tick(Minecraft mc) throws IOException {
        var server = mc.getSingleplayerServer();
        if (stage == COUNTS.length) {
            Files.writeString(Path.of("studies", "cost.csv"), csv.toString());
            System.out.println((LINE ? "HANDLING COST " : ASSEMBLY ? "ASSEMBLY COST " : "TURNING COST ") + csv);
            mc.options.screenEffectScale().set(1.0);
            server.submit(() -> {
                running = 0;
                clear(server.overworld());
            }).join();
            FoundationStudy.finish();
            return;
        }
        if (stage == -1) {
            stage = 0;
            mc.options.fov().set(50);
            var id = mc.player.getUUID();
            server.submit(() -> {
                var player = server.getPlayerList().getPlayer(id);
                player.setGameMode(GameType.CREATIVE);
                FoundationStudy.pose(player, 20, 112, 13, 180, 45);
                for (int x = 8; x < 32; x++) for (int z = -13; z < 15; z++)
                    server.overworld().setBlock(new BlockPos(x, 99, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            }).join();
        }
        if (settle == 0) {
            int count = COUNTS[stage];
            mc.options.screenEffectScale().set(stage == 7 ? 0.0 : 1.0);
            server.submit(() -> {
                var level = server.overworld();
                running = stage == 7 || stage % 2 == 0 ? count : 0;
                clear(level);
                for (int i = 0; i < count; i++) {
                    var p = pos(i);
                    if (LINE) {
                        var block = i % 2 == 0 ? Handling.BELT_CONVEYOR : Handling.FILTER_GATE;
                        HandlingStudy.place(level,p,block.get(),Direction.NORTH);
                        HandlingStudy.place(level,p.north(),Handling.BUFFER_CRATE.get(),Direction.SOUTH);
                        if (i % 2 == 1) HandlingStudy.sample(server.getPlayerList().getPlayer(mc.player.getUUID()),
                                p,FoundryMaterials.STEEL_ROD.toStack());
                    } else if (ASSEMBLY) {
                        AssemblyStudy.install(level, p, net.minecraft.core.Direction.SOUTH);
                        if (running > 0) AssemblyStudy.feed(level, p, 0, 12);
                    } else {
                        MachiningStudy.install(level, p);
                        if (running > 0) MachiningStudy.load(level, p, 32, false);
                    }
                }
            }).join();
        }
        if (++settle == 42) {
            if (LINE) server.submit(() -> {
                for (int i = 0; i < COUNTS[stage]; i++) {
                    int items = HandlingStudy.port(server.overworld(),pos(i).north()).getStackInSlot(0).getCount();
                    if (running == 0 ? items != 0 : items < 2) throw new AssertionError("No flow " + i);
                }
            }).join();
            else for (int i = 0; i < COUNTS[stage]; i++) {
                if (!(mc.level.getBlockEntity(pos(i)) instanceof FoundryEntity lathe)
                        || lathe.cutting() != (stage % 2 == 0 || stage == 7))
                    throw new AssertionError("Missing work " + i);
            }
            if (stage == 6) FoundationStudy.capture("grid");
            measuring = true;
            frame = -60;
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
